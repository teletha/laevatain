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

import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.font.TextAttribute;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.function.Supplier;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.Icon;
import javax.swing.JComponent;
import javax.swing.JPanel;

import com.formdev.flatlaf.util.UIScale;

import laevatain.api.ComponentHelper;
import laevatain.component.ARXLabel;
import laevatain.preference.Icons;
import laevatain.preference.Theme;
import laevatain.util.InspectorSupport;
import net.miginfocom.swing.MigLayout;

/**
 * A vertical strip of square activity buttons, like the navigation rail of a modern editor.
 * <p>
 * The bar owns the visual state of its entries: hover feedback, the selected accent line, unread
 * dots and numeric badges. It does not decide which entry is selected: a pointer click reports the
 * entry through {@link #onSelect(Consumer)} and the host calls {@link #selected(String)} after it
 * switches its own content. This keeps a click on an entry shown in a separate window from moving
 * the selection of the main window. Middle clicks are reported separately through
 * {@link #onMiddleClick(Consumer)}, and a host configures any right-click menu on the returned
 * {@link Item} with the ordinary Swing popup API.
 * </p>
 */
public final class ARXActivityBar extends JPanel implements ComponentHelper<ARXActivityBar> {

    private static final int BUTTON_SIZE = 48;

    private static final int ICON_SIZE = 20;

    private static final int TOP_GAP = 8;

    private static final Supplier<Font> DEFAULT_BADGE_FONT = () -> Theme.font(Font.BOLD, 8);

    private final Map<String, Item> items = new LinkedHashMap<>();

    private final Component spacer = Box.createVerticalGlue();

    private Consumer<Item> onSelect = item -> {
    };

    private Consumer<Item> onMiddleClick = item -> {
    };

    private Supplier<Font> badgeFont = DEFAULT_BADGE_FONT;

    private String selected;

    public ARXActivityBar() {
        setOpaque(true);
        setBackground(Theme.SIDEBAR);
        setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, Theme.BORDER));
        setPreferredSize(new Dimension(BUTTON_SIZE, 0));
        setLayout(new MigLayout("insets 0, gap 0, fill, flowy, hideMode 3"));
        add(Box.createVerticalStrut(TOP_GAP), "align left");
        add(spacer, "pushy, growy, align left");
        InspectorSupport.register(this);
    }

    /** Appends an activity with the standard 20px muted icon. */
    public Item addIcon(String id, String iconName, String caption, JComponent panel) {
        return add(id, activityIcon(iconName), caption, panel);
    }

    static Icon activityIcon(String name) {
        return Icons.of(name, ICON_SIZE, Theme.MUTED);
    }

    /**
     * Appends an activity and returns its entry, so the host can attach a popup menu or update its
     * badges later.
     *
     * @param id stable identifier used for selection and badge updates
     * @param icon the glyph shown in the button
     * @param caption the tooltip and detached-window title
     * @param panel the content shown when the activity is selected
     * @return the new entry
     */
    public Item add(String id, Icon icon, String caption, JComponent panel) {
        Objects.requireNonNull(id, "id");
        if (items.containsKey(id)) {
            throw new IllegalArgumentException("Duplicate activity: " + id);
        }
        Item item = new Item(id, icon, caption, panel, badgeFont);
        item.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent event) {
                if (event.getButton() == MouseEvent.BUTTON1) {
                    onSelect.accept(item);
                } else if (event.getButton() == MouseEvent.BUTTON2) {
                    onMiddleClick.accept(item);
                }
            }

            @Override
            public void mouseEntered(MouseEvent event) {
                item.setHovered(true);
            }

            @Override
            public void mouseExited(MouseEvent event) {
                item.setHovered(false);
            }
        });
        items.put(id, item);
        remove(spacer);
        add(item, "align left");
        add(spacer, "pushy, growy, align left");
        revalidate();
        repaint();
        return item;
    }

    /** The entry registered under the identifier, or null when there is none. */
    public Item item(String id) {
        return id == null ? null : items.get(id);
    }

    /** Hides or shows a registered entry without losing its place or its badge state. */
    public void setItemVisible(String id, boolean visible) {
        Item item = items.get(id);
        if (item != null && item.isVisible() != visible) {
            if (!visible) {
                item.setHovered(false);
            }
            item.setVisible(visible);
            revalidate();
            repaint();
        }
    }

    /** Whether the named entry is currently shown in the bar. */
    public boolean isItemVisible(String id) {
        Item item = items.get(id);
        return item != null && item.isVisible();
    }

    /** Every entry in display order. */
    public List<Item> items() {
        return List.copyOf(items.values());
    }

    /** Receives the entry on every pointer click with the primary button. */
    public void setOnSelect(Consumer<Item> handler) {
        onSelect = handler == null ? item -> {
        } : handler;
    }

    /** Configures the primary-click callback. Null clears it. */
    public ARXActivityBar onSelect(Consumer<Item> handler) {
        setOnSelect(handler);
        return this;
    }

    /** Receives the entry on every pointer click with the middle button. */
    public void setOnMiddleClick(Consumer<Item> handler) {
        onMiddleClick = handler == null ? item -> {
        } : handler;
    }

    /** Configures the middle-click callback. Null clears it. */
    public ARXActivityBar onMiddleClick(Consumer<Item> handler) {
        setOnMiddleClick(handler);
        return this;
    }

    /**
     * Sets the font family used to draw task count badges. The size and weight stay the compact
     * badge style. Null restores the default theme font.
     */
    public ARXActivityBar badgeFont(Supplier<Font> provider) {
        badgeFont = provider == null ? DEFAULT_BADGE_FONT : provider;
        for (Item item : items.values()) {
            item.badgeFont = badgeFont;
        }
        repaint();
        return this;
    }

    /**
     * Highlights one entry without invoking the click callback. Null or an unknown identifier
     * clears the highlight.
     */
    public void setSelected(String id) {
        Item next = items.get(id);
        selected = next == null ? null : id;
        for (Item item : items.values()) {
            item.setSelected(item == next);
        }
        repaint();
    }

    /** Marks one entry as selected without invoking the click callback. */
    public ARXActivityBar selected(String id) {
        setSelected(id);
        return this;
    }

    /** The selected identifier, or null when no entry is highlighted. */
    public String getSelected() {
        return selected;
    }

    /** Shows or hides the unread notification dot on the named entry. */
    public void setUnread(String id, boolean unread) {
        Item item = items.get(id);
        if (item != null) {
            item.setUnread(unread);
        }
    }

    /** Sets the running task count badge on the named entry. Zero hides the badge. */
    public void setCount(String id, int count) {
        Item item = items.get(id);
        if (item != null) {
            item.setCount(count);
        }
    }

    /** One square activity button and the content it represents. */
    public static final class Item extends JPanel implements ComponentHelper<Item> {

        private final String id;

        private final String caption;

        private final JComponent panel;

        private final Icon icon;

        private Supplier<Font> badgeFont;

        private boolean selected;

        private boolean hovered;

        private boolean unread;

        private int count;

        Item(String id, Icon icon, String caption, JComponent panel, Supplier<Font> badgeFont) {
            this.id = id;
            this.icon = icon;
            this.caption = Objects.requireNonNull(caption, "caption");
            this.panel = Objects.requireNonNull(panel, "panel");
            this.badgeFont = badgeFont;
            setOpaque(true);
            // A fixed square target keeps the icon centred whatever the font size is. MigLayout
            // scales unit-less insets with the base font, so padding here moved the icon instead.
            setLayout(new MigLayout("insets 0, hideMode 3"));
            Dimension size = new Dimension(BUTTON_SIZE, BUTTON_SIZE);
            setPreferredSize(size);
            setMinimumSize(size);
            setMaximumSize(size);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setToolTipText(caption);
            ARXLabel glyph = new ARXLabel(icon);
            glyph.setInheritsPopupMenu(true);
            add(glyph, "push, align center");
            paintState();
            InspectorSupport.register(this);
        }

        /** The stable identifier used for selection and badge updates. */
        public String id() {
            return id;
        }

        /** The tooltip and detached-window title. */
        public String caption() {
            return caption;
        }

        /** The glyph rendered in this button and reused for its detached window icon. */
        public Icon icon() {
            return icon;
        }

        /** The content this activity shows or moves into its detached window. */
        public JComponent panel() {
            return panel;
        }

        /** Whether this entry currently owns the accent line. */
        public boolean isSelected() {
            return selected;
        }

        void setSelected(boolean value) {
            if (selected != value) {
                selected = value;
                paintState();
            }
        }

        void setHovered(boolean value) {
            if (hovered != value) {
                hovered = value;
                paintState();
            }
        }

        /** Whether the unread notification dot is shown. */
        public boolean isUnread() {
            return unread;
        }

        /** Shows or hides the unread notification dot. */
        public void setUnread(boolean value) {
            if (unread != value) {
                unread = value;
                repaint();
            }
        }

        /** The current task count badge, zero when none is shown. */
        public int getCount() {
            return count;
        }

        /** Sets the task count badge. Zero or a negative value hides it. */
        public void setCount(int value) {
            int next = Math.max(0, value);
            if (count != next) {
                count = next;
                repaint();
            }
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            if (selected) {
                graphics.setColor(Theme.ACCENT);
                graphics.fillRect(0, 0, 3, getHeight());
            }
        }

        @Override
        protected void paintChildren(Graphics graphics) {
            super.paintChildren(graphics);
            if (!unread && count == 0) {
                return;
            }
            Graphics2D g = (Graphics2D) graphics.create();
            try {
                g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (count > 0) {
                    String text = count > 99 ? "99+" : Integer.toString(count);
                    Font base = badgeFont.get();
                    if (base == null) {
                        base = DEFAULT_BADGE_FONT.get();
                    }
                    g.setFont(base.deriveFont(Font.BOLD, Theme.font(Font.BOLD, 8).getSize())
                            .deriveFont(Map.of(TextAttribute.WEIGHT, TextAttribute.WEIGHT_EXTRABOLD)));
                    FontMetrics metrics = g.getFontMetrics();
                    int textWidth = metrics.stringWidth(text);
                    int diameter = Math.max(UIScale.scale(16), textWidth + 2 * UIScale.scale(4));
                    int x = getWidth() - diameter - UIScale.scale(2);
                    int y = UIScale.scale(2);
                    g.setColor(Theme.DANGER);
                    g.fillOval(x, y, diameter, diameter);
                    g.setColor(Color.WHITE);
                    g.drawString(text, x + (diameter - textWidth) / 2,
                            y + (diameter - metrics.getHeight()) / 2 + metrics.getAscent());
                }
                if (!unread) {
                    return;
                }
                int dot = UIScale.scale(5);
                int ring = UIScale.scale(2);
                int maxX = Math.max(ring, getWidth() - dot - ring);
                int maxY = Math.max(ring, getHeight() - dot - ring);
                int x = Math.min(Math.max(getWidth() / 2 + UIScale.scale(5), ring), maxX);
                int y = Math.min(Math.max(getHeight() / 2 - UIScale.scale(5) - dot, ring), maxY);
                g.setColor(getBackground());
                g.fillOval(x - ring, y - ring, dot + ring * 2, dot + ring * 2);
                g.setColor(Theme.DANGER);
                g.fillOval(x, y, dot, dot);
            } finally {
                g.dispose();
            }
        }

        private void paintState() {
            setBackground(selected ? Theme.ACCENT_SOFT : hovered ? Theme.HOVER : Theme.SIDEBAR);
            repaint();
        }
    }
}
