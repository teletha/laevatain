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

import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;

import javax.swing.Icon;
import javax.swing.ImageIcon;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

import org.junit.jupiter.api.Test;

import laevatain.preference.Theme;

class ARXActivityBarTest {

    @Test
    void entriesExposeTheirContentAndReportPointerActionsWithoutSelecting() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            ARXActivityBar bar = new ARXActivityBar();
            JPanel filesPanel = new JPanel();
            JPanel gitPanel = new JPanel();
            Icon filesIcon = icon();
            ARXActivityBar.Item files = bar.add("files", filesIcon, "Files", filesPanel);
            ARXActivityBar.Item git = bar.add("git", icon(), "Git", gitPanel);

            assertThrows(IllegalArgumentException.class, () -> bar.add("files", icon(), "Duplicate", new JPanel()));
            assertNull(bar.item("missing"));
            assertNull(bar.item(null));
            assertSame(files, bar.item("files"));
            assertEquals(List.of(files, git), bar.items());
            assertEquals("files", files.id());
            assertEquals("Files", files.caption());
            assertSame(filesIcon, files.icon());
            assertSame(filesPanel, files.panel());
            assertEquals("Files", files.getToolTipText());
            assertEquals(new Dimension(48, 48), files.getPreferredSize());

            List<ARXActivityBar.Item> clicks = new ArrayList<>();
            List<ARXActivityBar.Item> middle = new ArrayList<>();
            bar.onSelect(clicks::add).onMiddleClick(middle::add);
            click(files, MouseEvent.BUTTON1);
            click(git, MouseEvent.BUTTON2);
            assertEquals(List.of(files), clicks);
            assertEquals(List.of(git), middle);
            assertNull(bar.getSelected());

            bar.onSelect(null).onMiddleClick(null);
            click(files, MouseEvent.BUTTON1);
            click(git, MouseEvent.BUTTON2);
            assertEquals(List.of(files), clicks);
            assertEquals(List.of(git), middle);
        });
    }

    @Test
    void visibilityHidesAnEntryWithoutUnregisteringIt() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            ARXActivityBar bar = new ARXActivityBar();
            ARXActivityBar.Item files = bar.add("files", icon(), "Files", new JPanel());
            ARXActivityBar.Item viewer = bar.add("viewer", icon(), "Viewer", new JPanel());

            assertTrue(bar.isItemVisible("viewer"));
            bar.setItemVisible("viewer", false);

            assertFalse(bar.isItemVisible("viewer"));
            assertFalse(viewer.isVisible());
            assertTrue(files.isVisible());
            assertSame(viewer, bar.item("viewer"));
            assertEquals(List.of(files, viewer), bar.items());
            bar.setUnread("viewer", true);
            assertTrue(viewer.isUnread());

            bar.setItemVisible("viewer", true);
            assertTrue(bar.isItemVisible("viewer"));
            assertTrue(viewer.isVisible());
            assertFalse(bar.isItemVisible("missing"));
        });
    }

    @Test
    void selectionAndHoverChangeOnlyTheirOwnBackgrounds() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            ARXActivityBar bar = new ARXActivityBar();
            ARXActivityBar.Item files = bar.add("files", icon(), "Files", new JPanel());
            ARXActivityBar.Item git = bar.add("git", icon(), "Git", new JPanel());

            assertSame(Theme.SIDEBAR, files.getBackground());
            bar.selected("git");
            assertEquals("git", bar.getSelected());
            assertTrue(git.isSelected());
            assertFalse(files.isSelected());
            assertSame(Theme.ACCENT_SOFT, git.getBackground());
            assertSame(Theme.SIDEBAR, files.getBackground());

            enter(files);
            assertSame(Theme.HOVER, files.getBackground());
            bar.selected("files");
            assertSame(Theme.ACCENT_SOFT, files.getBackground());
            assertSame(Theme.SIDEBAR, git.getBackground());
            exit(files);
            assertSame(Theme.ACCENT_SOFT, files.getBackground());
            bar.setSelected("missing");
            assertNull(bar.getSelected());
            assertFalse(files.isSelected());
            assertSame(Theme.SIDEBAR, files.getBackground());
        });
    }

    @Test
    void unreadAndCountBadgesAreTrackedPerEntryAndPainted() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            ARXActivityBar bar = new ARXActivityBar();
            ARXActivityBar.Item files = bar.add("files", icon(), "Files", new JPanel());
            files.setSize(48, 48);

            assertFalse(files.isUnread());
            assertEquals(0, files.getCount());
            assertEquals(0, countColor(paint(files), Theme.DANGER.getRGB()));

            bar.setUnread("files", true);
            assertTrue(files.isUnread());
            bar.setCount("files", 12);
            assertEquals(12, files.getCount());
            assertTrue(countColor(paint(files), Theme.DANGER.getRGB()) > 0);

            bar.badgeFont(() -> new Font(Font.DIALOG, Font.PLAIN, 16));
            bar.setCount("files", 150);
            assertEquals(150, files.getCount());
            assertTrue(countColor(paint(files), Theme.DANGER.getRGB()) > 0);

            bar.setUnread("files", false);
            assertFalse(files.isUnread());
            bar.setCount("files", -1);
            assertEquals(0, files.getCount());
            assertEquals(0, countColor(paint(files), Theme.DANGER.getRGB()));

            bar.badgeFont(null);
            bar.setUnread("missing", true);
            bar.setCount("missing", 3);
            assertFalse(files.isUnread());
            assertEquals(0, files.getCount());
        });
    }

    private static Icon icon() {
        return new ImageIcon(new BufferedImage(1, 1, BufferedImage.TYPE_INT_ARGB));
    }

    private static void click(ARXActivityBar.Item item, int button) {
        item.dispatchEvent(new MouseEvent(item, MouseEvent.MOUSE_CLICKED, System.currentTimeMillis(), 0, 10, 10, 1, false,
                button));
    }

    private static void enter(ARXActivityBar.Item item) {
        item.dispatchEvent(new MouseEvent(item, MouseEvent.MOUSE_ENTERED, System.currentTimeMillis(), 0, 10, 10, 0, false));
    }

    private static void exit(ARXActivityBar.Item item) {
        item.dispatchEvent(new MouseEvent(item, MouseEvent.MOUSE_EXITED, System.currentTimeMillis(), 0, 10, 10, 0, false));
    }

    private static BufferedImage paint(ARXActivityBar.Item item) {
        BufferedImage image = new BufferedImage(item.getWidth(), item.getHeight(), BufferedImage.TYPE_INT_ARGB);
        Graphics2D graphics = image.createGraphics();
        try {
            item.paint(graphics);
        } finally {
            graphics.dispose();
        }
        return image;
    }

    private static int countColor(BufferedImage image, int rgb) {
        int count = 0;
        for (int y = 0; y < image.getHeight(); y++) {
            for (int x = 0; x < image.getWidth(); x++) {
                if (image.getRGB(x, y) == rgb) {
                    count++;
                }
            }
        }
        return count;
    }
}
