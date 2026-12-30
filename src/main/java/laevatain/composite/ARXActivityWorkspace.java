/*
 * Copyright (C) 2026 The LAEVATAIN Development Team
 *
 * Licensed under the MIT License (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *          https://opensource.org/licenses/MIT
 */
package laevatain.composite;

import java.awt.BasicStroke;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.GraphicsConfiguration;
import java.awt.GraphicsDevice;
import java.awt.GraphicsEnvironment;
import java.awt.Image;
import java.awt.Insets;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.Toolkit;
import java.awt.Window;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Supplier;

import javax.swing.Icon;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.WindowConstants;

import com.formdev.flatlaf.extras.FlatSVGIcon;

import laevatain.api.ComponentHelper;
import laevatain.component.ARXContextMenu;
import laevatain.component.ARXLabel;
import laevatain.component.ARXPanel;
import laevatain.preference.ActivityWorkspaceSettings;
import laevatain.preference.Theme;
import laevatain.util.InspectorSupport;
import laevatain.util.Language;
import net.miginfocom.swing.MigLayout;

/**
 * An activity bar together with its switchable content and detachable windows.
 * <p>
 * Each activity registered with {@link #add(String, Icon, String, JComponent)} gets a card in a
 * shared {@link CardLayout}. Selecting it—by the bar, {@link #select(String)} or a restored
 * preference—shows that card in the main window, updates its icon and title, and remembers the
 * choice. When the host window is known, the activity can be detached into its own {@link JFrame}
 * by a middle click or the bar's context menu; closing that window restores the same component to
 * the main window, and window bounds survive a restart.
 * </p>
 * <p>
 * Application-specific concerns stay with the host through small hooks: {@link #onShow(Consumer)}
 * runs when an activity becomes visible, {@link #onHide(Consumer)} when a docked activity yields the
 * main content, {@link #windowSetup(Consumer)} prepares each detached frame, and
 * {@link #applicationMenu(Supplier)} and {@link #activityMenu(String, JMenu)} build and move the
 * menus of detached windows. Selection and detached bounds are stored in
 * {@link ActivityWorkspaceSettings}; {@link #restoreMainWindow()} also remembers the host frame.
 * </p>
 */
public final class ARXActivityWorkspace extends JPanel implements ComponentHelper<ARXActivityWorkspace> {

    private static final String EMPTY_ACTIVITY = "empty";

    /** Window icon plate and glyph shades, kept fixed so icons read on OS chrome in every theme. */
    private static final Color WINDOW_ICON_PLATE = new Color(0xF7F8FA);

    private static final Color WINDOW_ICON_BORDER = new Color(0xDDE3EA);

    private static final Color WINDOW_ICON_GLYPH = new Color(0x243043);

    private final ARXActivityBar bar = new ARXActivityBar();

    private final CardLayout cardLayout = new CardLayout();

    private final JPanel cards = new ARXPanel(cardLayout);

    private final ActivityWorkspaceSettings settings = ActivityWorkspaceSettings.get();

    private final Map<String, JFrame> detachedWindows = new LinkedHashMap<>();

    private final Map<String, JMenu> menus = new HashMap<>();

    private final Map<String, Integer> menuIndices = new HashMap<>();

    private Consumer<ARXActivityBar.Item> onShow = activity -> {
    };

    private Consumer<ARXActivityBar.Item> onHide = activity -> {
    };

    private Consumer<JFrame> windowSetup = window -> {
    };

    private Supplier<JMenu> applicationMenuProvider;

    private Supplier<List<Image>> defaultWindowIcons;

    private Supplier<List<Image>> mainWindowIcons;

    private String defaultTitle = "";

    private String defaultActivity;

    private ARXActivityBar.Item activeActivity;

    private boolean disposed;

    private boolean mainWindowManaged;

    public ARXActivityWorkspace() {
        setLayout(new MigLayout("insets 0, gap 0, hideMode 3"));
        ARXLabel empty = new ARXLabel(Language.translate("All panels are open in separate windows."));
        empty.setHorizontalAlignment(SwingConstants.CENTER);
        empty.setForeground(Theme.MUTED);
        cards.add(empty, EMPTY_ACTIVITY);
        bar.onSelect(this::clicked);
        bar.onMiddleClick(this::detachActivity);
        add(bar, "dock west, growy");
        add(cards, "grow, push");
        InspectorSupport.register(this);
    }

    /** Registers an activity with the standard 20px muted icon. */
    public ARXActivityBar.Item addIcon(String id, String iconName, String caption, JComponent panel) {
        return add(id, ARXActivityBar.activityIcon(iconName), caption, panel);
    }

    /**
     * Registers a new activity and adds its panel as a card. The returned entry can be customized
     * further; the workspace installs the detach/restore context menu itself.
     */
    public ARXActivityBar.Item add(String id, Icon icon, String caption, JComponent panel) {
        ARXActivityBar.Item activity = bar.add(id, icon, caption, panel);
        cards.add(panel, id);
        activity.setComponentPopupMenu(ARXContextMenu.of(menu -> {
            if (!detachedWindows.containsKey(activity.id())) {
                menu.menu(Language.translate("Open in a separate window").get()).action(() -> detachActivity(activity));
            } else {
                menu.menu(Language.translate("Return to the main window").get()).action(() -> reattachActivity(activity));
            }
        }));
        return activity;
    }

    /** The activity bar, e.g. to set its badge font. */
    public ARXActivityBar bar() {
        return bar;
    }

    /** The entry registered under the identifier, or null when there is none. */
    public ARXActivityBar.Item item(String id) {
        return bar.item(id);
    }

    /**
     * Shows the named activity. A docked activity replaces the main content; a detached one is
     * brought to the front without changing the main selection.
     */
    public void select(String id) {
        ARXActivityBar.Item activity = require(id);
        clicked(activity);
    }

    /** Detaches the named activity into its own window, or brings that window forward. */
    public void detach(String id) {
        detachActivity(require(id));
    }

    /** Restores the named activity into the main window. */
    public void reattach(String id) {
        reattachActivity(require(id));
    }

    /** Whether the named activity currently lives in a separate window. */
    public boolean isDetached(String id) {
        return id != null && detachedWindows.containsKey(id);
    }

    /** Shows or hides the unread notification dot on the named entry. */
    public void setUnread(String id, boolean unread) {
        bar.setUnread(id, unread);
    }

    /** Sets the running task count badge on the named entry. Zero hides the badge. */
    public void setCount(String id, int count) {
        bar.setCount(id, count);
    }

    /** Receives each activity when it becomes visible, whether docked or detached. Null clears. */
    public void setOnShow(Consumer<ARXActivityBar.Item> handler) {
        onShow = handler == null ? activity -> {
        } : handler;
    }

    /** Configures the visibility callback. Null clears it. */
    public ARXActivityWorkspace onShow(Consumer<ARXActivityBar.Item> handler) {
        setOnShow(handler);
        return this;
    }

    /**
     * Receives a docked activity when it yields the main content to another activity, and a
     * detached activity when it returns while another activity stays selected. Null clears.
     */
    public void setOnHide(Consumer<ARXActivityBar.Item> handler) {
        onHide = handler == null ? activity -> {
        } : handler;
    }

    /** Configures the hide callback. Null clears it. */
    public ARXActivityWorkspace onHide(Consumer<ARXActivityBar.Item> handler) {
        setOnHide(handler);
        return this;
    }

    /** Called with each detached frame after its listeners are installed and before it is shown. */
    public ARXActivityWorkspace windowSetup(Consumer<JFrame> setup) {
        windowSetup = setup == null ? window -> {
        } : setup;
        return this;
    }

    /** Supplies the application menu prepended to the menu bar of every detached window. */
    public ARXActivityWorkspace applicationMenu(Supplier<JMenu> provider) {
        applicationMenuProvider = provider;
        return this;
    }

    /** The title of the host window when no activity is docked. */
    public ARXActivityWorkspace defaultTitle(String title) {
        defaultTitle = title == null ? "" : title;
        return this;
    }

    /** The activity shown when none was remembered, or the remembered one is detached. */
    public ARXActivityWorkspace defaultActivity(String id) {
        defaultActivity = id;
        return this;
    }

    /** Supplies the host window icons used when no activity is docked or an unknown id is asked. */
    public ARXActivityWorkspace defaultWindowIcons(Supplier<List<Image>> provider) {
        defaultWindowIcons = provider;
        return this;
    }

    /** Supplies a fixed main window icon set independent of the selected activity. */
    public ARXActivityWorkspace mainWindowIcons(Supplier<List<Image>> provider) {
        mainWindowIcons = provider;
        updateWindowIcons();
        return this;
    }

    /**
     * Associates a menu of the host's menu bar with an activity. While the activity is detached the
     * menu moves into its window and returns to its former position in the main menu bar on
     * reattachment.
     */
    public ARXActivityWorkspace activityMenu(String id, JMenu menu) {
        if (id != null && menu != null) {
            menus.put(id, menu);
            JMenuBar host = menuBar();
            menuIndices.put(id, host == null ? -1 : indexOf(host, menu));
        }
        return this;
    }

    /**
     * Opts in to main window placement. Call after installing the workspace in its frame and
     * setting the default size, before showing the frame. The placement is saved when it closes.
     */
    public void restoreMainWindow() {
        JFrame owner = frame();
        if (owner == null || mainWindowManaged) {
            return;
        }
        mainWindowManaged = true;
        MainWindowPlacement placement = MainWindowPlacement.parse(settings.mainWindow.get());
        if (placement != null) {
            owner.setBounds(fitMainWindow(owner, placement.bounds(), screenShowing(placement.bounds())));
            if (placement.maximized()) {
                owner.setExtendedState(JFrame.MAXIMIZED_BOTH);
            }
        }
        new MainWindowTracker(owner);
    }

    /** Restores detached windows and the remembered docked selection. */
    public void restore() {
        Map<String, Rectangle> saved = detachedWindowBounds();
        for (ARXActivityBar.Item activity : bar.items()) {
            Rectangle bounds = saved.get(activity.id());
            if (bounds != null) {
                createDetachedWindow(activity, bounds);
            }
        }
        String selected = settings.activity.get();
        showDocked(bar.items().stream()
                .filter(button -> !detachedWindows.containsKey(button.id()) && button.id().equals(selected)).findFirst()
                .orElseGet(this::defaultDockedActivity));
    }

    /** Shows restored detached windows which have not been made visible yet. */
    public void showDetachedWindows() {
        for (ARXActivityBar.Item activity : bar.items()) {
            JFrame window = detachedWindows.get(activity.id());
            if (window != null && !window.isVisible()) {
                showDetachedActivity(activity);
            }
        }
    }

    /** Disposes every detached window and stops further detaching. */
    public void disposeDetachedWindows() {
        disposed = true;
        for (JFrame window : detachedWindows.values()) {
            window.dispose();
        }
        detachedWindows.clear();
    }

    /** Applies a font scale ratio to every detached window. */
    public void scaleDetachedWindows(float ratio) {
        for (JFrame window : detachedWindows.values()) {
            Theme.scaleFonts(window, ratio);
        }
    }

    /** Re-applies the host window title from the active activity or the default title. */
    public void updateWindowTitle() {
        JFrame owner = frame();
        if (owner != null) {
            owner.setTitle(activeActivity == null ? defaultTitle : activeActivity.caption());
        }
    }

    /** Re-applies the host window icons, for example after a settings change. */
    public void updateWindowIcons() {
        JFrame owner = frame();
        if (owner != null) {
            List<Image> icons = mainWindowIcons != null ? mainWindowIcons.get()
                    : activeActivity == null || activeActivity.icon() == null ? defaultIcons() : windowImages(activeActivity.icon());
            if (icons != null) {
                owner.setIconImages(icons);
            }
        }
    }

    /**
     * The window icons for the named activity, or the host's default icons when it is unknown.
     */
    public List<Image> windowIcons(String id) {
        ARXActivityBar.Item activity = bar.item(id);
        if (activity != null && activity.icon() != null) {
            return windowImages(activity.icon());
        }
        List<Image> icons = defaultIcons();
        return icons == null ? List.of() : icons;
    }

    private ARXActivityBar.Item require(String id) {
        ARXActivityBar.Item activity = bar.item(id);
        if (activity == null) {
            throw new IllegalArgumentException("Unknown activity: " + id);
        }
        return activity;
    }

    private void clicked(ARXActivityBar.Item activity) {
        JFrame detached = detachedWindows.get(activity.id());
        if (detached != null) {
            bringToFront(detached);
            showActivity(activity);
        } else {
            showDocked(activity);
            JFrame owner = frame();
            if (owner != null && owner.isShowing()) {
                bringToFront(owner);
            }
        }
    }

    private ARXActivityBar.Item defaultDockedActivity() {
        ARXActivityBar.Item preferred = defaultActivity == null ? null : bar.item(defaultActivity);
        if (preferred != null && !detachedWindows.containsKey(preferred.id())) {
            return preferred;
        }
        return bar.items().stream().filter(button -> !detachedWindows.containsKey(button.id())).findFirst().orElse(null);
    }

    private void showDocked(ARXActivityBar.Item activity) {
        if (activeActivity != null && activeActivity != activity && !detachedWindows.containsKey(activeActivity.id())) {
            onHide.accept(activeActivity);
        }
        activeActivity = activity;
        updateWindowIcons();
        String id = activity == null ? EMPTY_ACTIVITY : activity.id();
        cardLayout.show(cards, id);
        bar.selected(activity == null ? null : id);
        if (activity != null) {
            settings.activity.set(id);
            showActivity(activity);
        }
        updateWindowTitle();
        cards.revalidate();
        cards.repaint();
    }

    private void showActivity(ARXActivityBar.Item activity) {
        onShow.accept(activity);
    }

    private void detachActivity(ARXActivityBar.Item activity) {
        if (disposed) {
            return;
        }
        if (detachedWindows.containsKey(activity.id())) {
            select(activity.id());
            return;
        }
        createDetachedWindow(activity, null);
        if (activeActivity == activity) {
            showDocked(defaultDockedActivity());
        }
        showDetachedActivity(activity);
    }

    private void createDetachedWindow(ARXActivityBar.Item activity, Rectangle savedBounds) {
        JFrame owner = frame();
        GraphicsDevice display = savedBounds == null ? null : screenShowing(savedBounds);
        GraphicsConfiguration screen = display != null ? display.getDefaultConfiguration()
                : owner != null && owner.getGraphicsConfiguration() != null ? owner.getGraphicsConfiguration()
                        : GraphicsEnvironment.getLocalGraphicsEnvironment().getDefaultScreenDevice().getDefaultConfiguration();
        JFrame window = new JFrame(activity.caption(), screen);
        if (activity.icon() != null) {
            window.setIconImages(windowImages(activity.icon()));
        }
        window.setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
        window.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent event) {
                if (detachedWindows.get(activity.id()) == window) {
                    reattachActivity(activity);
                }
            }
        });
        windowSetup.accept(window);
        JMenuBar applicationMenu = new JMenuBar();
        if (applicationMenuProvider != null) {
            JMenu application = applicationMenuProvider.get();
            if (application != null) {
                applicationMenu.add(application);
            }
        }
        JMenu activityMenu = menus.get(activity.id());
        if (activityMenu != null && owner != null && owner.getJMenuBar() != null) {
            JMenuBar ownerBar = owner.getJMenuBar();
            Integer index = menuIndices.get(activity.id());
            if (index == null || index < 0) {
                menuIndices.put(activity.id(), indexOf(ownerBar, activityMenu));
            }
            ownerBar.remove(activityMenu);
            applicationMenu.add(activityMenu);
        }
        window.setJMenuBar(applicationMenu);
        detachedWindows.put(activity.id(), window);
        // The detached window itself is the activity's presence; keep the bar for docked activities.
        bar.setItemVisible(activity.id(), false);
        activity.setToolTipText(Language.translate("{0} (separate window)", activity.caption()).get());
        window.add(activity.panel());
        // CardLayout hides inactive cards; the same panel must become visible in its new host.
        activity.panel().setVisible(true);
        Rectangle usable = usableBounds(screen.getDevice());
        int width = savedBounds == null ? Math.max(720, owner == null ? 720 : owner.getWidth() * 4 / 5) : savedBounds.width;
        int height = savedBounds == null ? Math.max(500, owner == null ? 500 : owner.getHeight() * 4 / 5)
                : savedBounds.height;
        window.setSize(Math.min(width, usable.width), Math.min(height, usable.height));
        if (display == null) {
            window.setLocationRelativeTo(owner);
        } else {
            window.setLocation(Math.clamp(savedBounds.x, usable.x, usable.x + usable.width - window.getWidth()),
                    Math.clamp(savedBounds.y, usable.y, usable.y + usable.height - window.getHeight()));
        }
        window.addComponentListener(new ComponentAdapter() {
            @Override
            public void componentMoved(ComponentEvent event) {
                saveDetachedBounds(activity, window);
            }

            @Override
            public void componentResized(ComponentEvent event) {
                saveDetachedBounds(activity, window);
            }
        });
    }

    private void showDetachedActivity(ARXActivityBar.Item activity) {
        JFrame window = detachedWindows.get(activity.id());
        if (window == null) {
            return;
        }
        window.setVisible(true);
        saveDetachedBounds(activity, window);
        showActivity(activity);
    }

    private void saveDetachedBounds(ARXActivityBar.Item activity, JFrame window) {
        if (!disposed && detachedWindows.get(activity.id()) == window && window.isShowing()
                && (window.getExtendedState() & JFrame.ICONIFIED) == 0) {
            rememberDetachedWindow(activity.id(), window.getBounds());
        }
    }

    private void reattachActivity(ARXActivityBar.Item activity) {
        JFrame window = detachedWindows.get(activity.id());
        if (disposed || window == null) {
            return;
        }
        detachedWindows.remove(activity.id());
        rememberDetachedWindow(activity.id(), null);
        bar.setItemVisible(activity.id(), true);
        activity.setToolTipText(activity.caption());
        cards.add(activity.panel(), activity.id());
        restoreMenu(activity);
        window.dispose();
        if (activeActivity == null) {
            showDocked(activity);
            return;
        }
        onHide.accept(activity);
        cards.revalidate();
        cards.repaint();
    }

    private void restoreMenu(ARXActivityBar.Item activity) {
        JMenu menu = menus.get(activity.id());
        JMenuBar host = menuBar();
        if (menu == null || host == null || indexOf(host, menu) >= 0) {
            return;
        }
        Integer index = menuIndices.get(activity.id());
        if (index != null && index >= 0) {
            host.add(menu, Math.min(index, host.getMenuCount()));
        } else {
            host.add(menu);
        }
    }

    private static int indexOf(JMenuBar bar, JMenu menu) {
        for (int i = 0; i < bar.getMenuCount(); i++) {
            if (bar.getMenu(i) == menu) {
                return i;
            }
        }
        return -1;
    }

    private JFrame frame() {
        Window window = SwingUtilities.getWindowAncestor(this);
        return window instanceof JFrame frame ? frame : null;
    }

    private JMenuBar menuBar() {
        JFrame owner = frame();
        return owner == null ? null : owner.getJMenuBar();
    }

    private List<Image> defaultIcons() {
        return defaultWindowIcons == null ? null : defaultWindowIcons.get();
    }

    private Map<String, Rectangle> detachedWindowBounds() {
        Map<String, Rectangle> windows = new LinkedHashMap<>();
        for (String line : settings.detachedWindows.get().split("\\R")) {
            String[] fields = line.split("\t", -1);
            if (fields.length != 5 || fields[0].isBlank()) {
                continue;
            }
            try {
                Rectangle bounds = new Rectangle(Integer.parseInt(fields[1]), Integer.parseInt(fields[2]),
                        Integer.parseInt(fields[3]), Integer.parseInt(fields[4]));
                if (!bounds.isEmpty()) {
                    windows.put(fields[0], bounds);
                }
            } catch (NumberFormatException ignored) {
                // Skip invalid saved bounds without losing the other windows.
            }
        }
        return windows;
    }

    private void rememberDetachedWindow(String id, Rectangle bounds) {
        Map<String, Rectangle> windows = detachedWindowBounds();
        if (bounds == null) {
            windows.remove(id);
        } else {
            windows.put(id, bounds);
        }
        StringBuilder saved = new StringBuilder();
        windows.forEach((activity, window) -> saved.append(activity).append('\t').append(window.x).append('\t')
                .append(window.y).append('\t').append(window.width).append('\t').append(window.height).append('\n'));
        settings.detachedWindows.set(saved.toString());
    }

    /** Draws an activity glyph at the sizes a window manager asks for. */
    private static List<Image> windowImages(Icon icon) {
        int[] sizes = {16, 20, 32, 48, 128};
        List<Image> images = new ArrayList<>(sizes.length);
        for (int size : sizes) {
            images.add(windowImage(icon, size));
        }
        return images;
    }

    /**
     * Draws one activity glyph on a small contrast plate at an exact native pixel size. The plate
     * and glyph keep fixed shades instead of {@link Theme} colours: the title bar and task bar
     * belong to the operating system, which can stay light while the application switches to dark
     * mode. A themed glyph turns pale in dark mode and then disappears on that light chrome, while
     * a dark glyph on a light plate reads on either one.
     */
    private static BufferedImage windowImage(Icon icon, int size) {
        BufferedImage image = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D graphics = image.createGraphics();
        try {
            graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            graphics.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
            graphics.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
            int arc = Math.max(3, Math.round(size * 0.22f));
            graphics.setColor(WINDOW_ICON_PLATE);
            graphics.fillRoundRect(0, 0, size, size, arc, arc);
            graphics.setColor(WINDOW_ICON_BORDER);
            graphics.setStroke(new BasicStroke(1f));
            graphics.drawRoundRect(0, 0, size - 1, size - 1, arc, arc);
            int glyph = Math.max(1, Math.round(size * 0.9f));
            int offset = (size - glyph) / 2;
            Graphics2D scaled = (Graphics2D) graphics.create();
            try {
                scaled.translate(offset, offset);
                scaled.scale(glyph / (double) Math.max(1, icon.getIconWidth()),
                        glyph / (double) Math.max(1, icon.getIconHeight()));
                if (icon instanceof FlatSVGIcon svg) {
                    // Copy before retinting: the toolbar glyph keeps its themed colour.
                    FlatSVGIcon tinted = new FlatSVGIcon(svg);
                    tinted.setColorFilter(new FlatSVGIcon.ColorFilter(ignored -> WINDOW_ICON_GLYPH));
                    tinted.paintIcon(null, scaled, 0, 0);
                } else {
                    icon.paintIcon(null, scaled, 0, 0);
                }
            } finally {
                scaled.dispose();
            }
        } finally {
            graphics.dispose();
        }
        return image;
    }

    private static void bringToFront(JFrame window) {
        int state = window.getExtendedState();
        if ((state & JFrame.ICONIFIED) != 0) {
            window.setExtendedState(state & ~JFrame.ICONIFIED);
        }
        if (!window.isFocused()) {
            window.toFront();
        }
    }

    /** Screen holding most of the given rectangle, or null when it is off every display. */
    private static GraphicsDevice screenShowing(Rectangle bounds) {
        GraphicsDevice best = null;
        int bestArea = 0;
        for (GraphicsDevice device : GraphicsEnvironment.getLocalGraphicsEnvironment().getScreenDevices()) {
            Rectangle overlap = device.getDefaultConfiguration().getBounds().intersection(bounds);
            int area = overlap.width * overlap.height;
            if (area > bestArea) {
                bestArea = area;
                best = device;
            }
        }
        return best;
    }

    /** Usable area of a screen, excluding task bars and docks. A null device means the primary. */
    private static Rectangle usableBounds(GraphicsDevice device) {
        if (device == null) {
            device = GraphicsEnvironment.getLocalGraphicsEnvironment().getDefaultScreenDevice();
        }
        Rectangle bounds = device.getDefaultConfiguration().getBounds();
        Insets insets = Toolkit.getDefaultToolkit().getScreenInsets(device.getDefaultConfiguration());
        bounds.x += insets.left;
        bounds.y += insets.top;
        bounds.width -= insets.left + insets.right;
        bounds.height -= insets.top + insets.bottom;
        return bounds;
    }

    private static Rectangle fitMainWindow(JFrame owner, Rectangle saved, GraphicsDevice display) {
        Rectangle screen = usableBounds(display);
        int width = Math.max(owner.getMinimumSize().width, Math.min(saved.width, screen.width));
        int height = Math.max(owner.getMinimumSize().height, Math.min(saved.height, screen.height));
        int roomX = Math.max(0, screen.width - width);
        int roomY = Math.max(0, screen.height - height);
        int x = display == null ? screen.x + roomX / 2 : Math.clamp(saved.x, screen.x, screen.x + roomX);
        int y = display == null ? screen.y + roomY / 2 : Math.clamp(saved.y, screen.y, screen.y + roomY);
        return new Rectangle(x, y, width, height);
    }

    private record MainWindowPlacement(Rectangle bounds, boolean maximized) {

        private static MainWindowPlacement parse(String saved) {
            String[] fields = saved.split("\t", -1);
            if (fields.length != 5) {
                return null;
            }
            try {
                Rectangle bounds = new Rectangle(Integer.parseInt(fields[0]), Integer.parseInt(fields[1]),
                        Integer.parseInt(fields[2]), Integer.parseInt(fields[3]));
                return bounds.isEmpty() ? null : new MainWindowPlacement(bounds, Boolean.parseBoolean(fields[4]));
            } catch (NumberFormatException invalid) {
                return null;
            }
        }

        private String encode() {
            return bounds.x + "\t" + bounds.y + "\t" + bounds.width + "\t" + bounds.height + "\t" + maximized;
        }
    }

    private final class MainWindowTracker extends ComponentAdapter {

        private final JFrame owner;

        private Rectangle normalBounds;

        private boolean opened;

        private MainWindowTracker(JFrame owner) {
            this.owner = owner;
            normalBounds = owner.getBounds();
            owner.addComponentListener(this);
            owner.addWindowListener(new WindowAdapter() {
                @Override
                public void windowOpened(WindowEvent event) {
                    opened = true;
                    rememberNormalBounds();
                }

                @Override
                public void windowClosed(WindowEvent event) {
                    if (opened) {
                        rememberNormalBounds();
                        boolean maximized = (owner.getExtendedState() & JFrame.MAXIMIZED_BOTH) == JFrame.MAXIMIZED_BOTH;
                        settings.mainWindow.set(new MainWindowPlacement(normalBounds, maximized).encode());
                        settings.store();
                    }
                }
            });
        }

        @Override
        public void componentMoved(ComponentEvent event) {
            rememberNormalBounds();
        }

        @Override
        public void componentResized(ComponentEvent event) {
            rememberNormalBounds();
        }

        private void rememberNormalBounds() {
            if (owner.getExtendedState() == JFrame.NORMAL && !owner.getBounds().isEmpty()) {
                normalBounds = owner.getBounds();
            }
        }
    }
}
