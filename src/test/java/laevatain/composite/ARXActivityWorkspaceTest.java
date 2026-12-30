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

import static org.junit.jupiter.api.Assertions.*;

import java.awt.GraphicsEnvironment;
import java.awt.Rectangle;
import java.awt.Toolkit;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;

import javax.swing.ImageIcon;
import javax.swing.JFrame;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;

import laevatain.preference.ActivityWorkspaceSettings;

class ARXActivityWorkspaceTest {

    @Test
    void mainWindowRestoresItsLastNormalBoundsAndMaximizedState() throws Exception {
        Assumptions.assumeFalse(GraphicsEnvironment.isHeadless());
        var settings = ActivityWorkspaceSettings.get();
        String previous = settings.mainWindow.get();
        Rectangle screen = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        var expected = new Rectangle(screen.x + 100, screen.y + 100, 480, 320);
        boolean maximize = Toolkit.getDefaultToolkit().isFrameStateSupported(JFrame.MAXIMIZED_BOTH);
        JFrame[] original = new JFrame[1];
        try {
            SwingUtilities.invokeAndWait(() -> {
                settings.mainWindow.set("");
                original[0] = new JFrame();
                var workspace = new ARXActivityWorkspace();
                original[0].setContentPane(workspace);
                original[0].setBounds(expected.x - 30, expected.y - 30, 400, 280);
                workspace.restoreMainWindow();
                original[0].setVisible(true);
                original[0].setBounds(expected);
            });
            SwingUtilities.invokeAndWait(() -> {
                if (maximize) original[0].setExtendedState(JFrame.MAXIMIZED_BOTH);
            });
            SwingUtilities.invokeAndWait(() -> original[0].dispose());
            SwingUtilities.invokeAndWait(() -> {
                var reopened = new JFrame();
                try {
                    var workspace = new ARXActivityWorkspace();
                    reopened.setContentPane(workspace);
                    workspace.restoreMainWindow();
                    assertEquals(expected, reopened.getBounds());
                    assertEquals(maximize ? JFrame.MAXIMIZED_BOTH : JFrame.NORMAL, reopened.getExtendedState());
                } finally {
                    reopened.dispose();
                }
            });
        } finally {
            SwingUtilities.invokeAndWait(() -> {
                if (original[0] != null) original[0].dispose();
                settings.mainWindow.set(previous);
            });
        }
    }

    @Test
    void selectingSwitchesCardsNotifiesHooksAndRemembersTheChoice() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            ActivityWorkspaceSettings settings = ActivityWorkspaceSettings.get();
            String previousActivity = settings.activity.get();
            String previousWindows = settings.detachedWindows.get();
            try {
                settings.activity.set("");
                settings.detachedWindows.set("");
                ARXActivityWorkspace workspace = new ARXActivityWorkspace().defaultActivity("b");
                JPanel first = new JPanel();
                JPanel second = new JPanel();
                ARXActivityBar.Item one = workspace.addIcon("a", "mdi:folder", "A", first);
                ImageIcon custom = icon();
                ARXActivityBar.Item two = workspace.add("b", custom, "B", second);
                assertEquals(20, one.icon().getIconWidth());
                assertEquals(20, one.icon().getIconHeight());
                assertSame(custom, two.icon());
                List<String> shown = new ArrayList<>();
                List<String> hidden = new ArrayList<>();
                workspace.onShow(activity -> shown.add(activity.id()))
                        .onHide(activity -> hidden.add(activity.id()));

                assertNotNull(one.getComponentPopupMenu());
                assertNotNull(two.getComponentPopupMenu());
                assertNull(workspace.bar().getSelected());

                workspace.select("a");
                assertTrue(first.isVisible());
                assertFalse(second.isVisible());
                assertEquals("a", workspace.bar().getSelected());
                assertEquals("a", settings.activity.get());

                workspace.setUnread("a", true);
                workspace.setCount("a", 4);
                assertTrue(one.isUnread());
                assertEquals(4, one.getCount());

                workspace.select("b");
                assertFalse(first.isVisible());
                assertTrue(second.isVisible());
                assertEquals("b", workspace.bar().getSelected());
                assertEquals(List.of("a", "b"), shown);
                assertEquals(List.of("a"), hidden);

                assertThrows(IllegalArgumentException.class, () -> workspace.select("missing"));
                assertThrows(IllegalArgumentException.class, () -> workspace.detach("missing"));
                assertThrows(IllegalArgumentException.class, () -> workspace.reattach("missing"));
            } finally {
                settings.activity.set(previousActivity);
                settings.detachedWindows.set(previousWindows);
            }
        });
    }

    @Test
    void restoreUsesSavedSelectionAndFallsBackToDefaultActivity() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            ActivityWorkspaceSettings settings = ActivityWorkspaceSettings.get();
            String previousActivity = settings.activity.get();
            String previousWindows = settings.detachedWindows.get();
            try {
                settings.detachedWindows.set("");
                ARXActivityWorkspace workspace = new ARXActivityWorkspace().defaultActivity("second");
                JPanel first = new JPanel();
                JPanel second = new JPanel();
                workspace.add("first", icon(), "First", first);
                workspace.add("second", icon(), "Second", second);

                settings.activity.set("first");
                workspace.restore();
                assertEquals("first", workspace.bar().getSelected());
                assertTrue(first.isVisible());
                assertFalse(second.isVisible());

                settings.activity.set("unknown");
                workspace.restore();
                assertEquals("second", workspace.bar().getSelected());
                assertTrue(second.isVisible());
                assertFalse(first.isVisible());
            } finally {
                settings.activity.set(previousActivity);
                settings.detachedWindows.set(previousWindows);
            }
        });
    }

    @Test
    void restoreCreatesDetachedWindowAndReattachMovesPanelAndMenuBack() throws Exception {
        Assumptions.assumeFalse(GraphicsEnvironment.isHeadless());
        SwingUtilities.invokeAndWait(() -> {
            ActivityWorkspaceSettings settings = ActivityWorkspaceSettings.get();
            String previousActivity = settings.activity.get();
            String previousWindows = settings.detachedWindows.get();
            JFrame owner = new JFrame("Owner");
            try {
                settings.activity.set("files");
                settings.detachedWindows.set("viewer\t100\t100\t400\t300\n");
                JMenu application = new JMenu("App");
                JMenu library = new JMenu("Library");
                JMenu other = new JMenu("Other");
                JMenuBar bar = new JMenuBar();
                bar.add(application);
                bar.add(library);
                bar.add(other);
                owner.setJMenuBar(bar);
                owner.setSize(800, 600);

                var mainIcon = icon().getImage();
                var newMainIcon = icon().getImage();
                var mainIcons = new ArrayList<>(List.of(mainIcon));
                ARXActivityWorkspace workspace = new ARXActivityWorkspace().defaultTitle("Owner")
                        .defaultActivity("viewer").applicationMenu(() -> new JMenu("Detached App"))
                        .mainWindowIcons(() -> List.copyOf(mainIcons))
                        .activityMenu("viewer", library);
                List<JFrame> created = new ArrayList<>();
                workspace.windowSetup(created::add);
                JPanel files = new JPanel();
                JPanel viewer = new JPanel();
                workspace.add("files", icon(), "Files", files);
                workspace.add("viewer", icon(), "Viewer", viewer);
                owner.add(workspace);
                workspace.restore();

                assertTrue(workspace.isDetached("viewer"));
                assertTrue(workspace.bar().isItemVisible("files"));
                assertFalse(workspace.bar().isItemVisible("viewer"));
                assertSame(workspace.bar().item("viewer"), workspace.item("viewer"));
                assertEquals(1, created.size());
                JFrame detached = created.get(0);
                assertSame(detached, SwingUtilities.getWindowAncestor(viewer));
                assertFalse(detached.isVisible());
                assertEquals(2, bar.getMenuCount());
                assertSame(other, bar.getMenu(1));
                assertEquals(2, detached.getJMenuBar().getMenuCount());
                assertEquals("Detached App", detached.getJMenuBar().getMenu(0).getText());
                assertSame(library, detached.getJMenuBar().getMenu(1));
                assertEquals("files", workspace.bar().getSelected());
                assertTrue(files.isVisible());
                assertTrue(viewer.isVisible());
                assertEquals("Files", owner.getTitle());
                assertEquals(List.of(mainIcon), owner.getIconImages());
                assertNotEquals(owner.getIconImages(), detached.getIconImages());

                mainIcons.set(0, newMainIcon);
                workspace.updateWindowIcons();
                assertEquals(List.of(newMainIcon), owner.getIconImages());

                workspace.reattach("viewer");
                assertFalse(workspace.isDetached("viewer"));
                assertTrue(workspace.bar().isItemVisible("viewer"));
                assertEquals(List.of(newMainIcon), owner.getIconImages());
                assertFalse(detached.isDisplayable());
                assertEquals(3, bar.getMenuCount());
                assertSame(library, bar.getMenu(1));
                assertSame(other, bar.getMenu(2));
                assertSame(bar, owner.getJMenuBar());
                assertSame(workspace, SwingUtilities.getAncestorOfClass(workspace.getClass(), viewer));

                workspace.select("viewer");
                assertTrue(viewer.isVisible());
                assertFalse(files.isVisible());
                assertEquals("viewer", settings.activity.get());
                assertEquals("Viewer", owner.getTitle());
            } finally {
                owner.dispose();
                settings.activity.set(previousActivity);
                settings.detachedWindows.set(previousWindows);
            }
        });
    }

    private static ImageIcon icon() {
        return new ImageIcon(new BufferedImage(1, 1, BufferedImage.TYPE_INT_ARGB));
    }
}
