/*
 * Copyright (C) 2026 The LAEVATAIN Development Team
 *
 * Licensed under the MIT License (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *          https://opensource.org/licenses/MIT
 */
package laevatain.component;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.Insets;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

import javax.swing.JLabel;
import javax.swing.JProgressBar;
import javax.swing.JRootPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

import com.formdev.flatlaf.FlatLightLaf;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import laevatain.preference.Theme;
import laevatain.task.Task;

class ARXToastTest {

    private javax.swing.LookAndFeel previous;

    private Object previousPadding;

    @BeforeEach
    void installLookAndFeel() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            previous = UIManager.getLookAndFeel();
            previousPadding = UIManager.get(Theme.Key.BUTTON_PADDING);
            FlatLightLaf.setup();
            UIManager.put(Theme.Key.BUTTON_PADDING, new Insets(6, 12, 6, 12));
        });
    }

    @AfterEach
    void restoreLookAndFeel() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            UIManager.put(Theme.Key.BUTTON_PADDING, previousPadding);
            try {
                UIManager.setLookAndFeel(previous);
            } catch (Exception ignored) {
                // Keep the test environment as it was found.
            }
        });
    }

    @Test
    void progressItemDoesNotResizeTheToast() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            JRootPane root = new JRootPane();
            root.setSize(600, 400);
            root.doLayout();
            ARXToast toast = new ARXToast(root.getContentPane()).display(ARXToast.Display.WINDOW);
            try {
                toast.showProgressWithItem("Scanning");
                toast.updateProgress(25, "1 / 4", "Photos", "1.2秒");
                JLabel item = findLabel(root.getLayeredPane(), "Photos");
                assertNotNull(item);
                var size = item.getParent().getSize();
                assertTrue(item.getWidth() > 0);
                JLabel elapsed = findLabel(root.getLayeredPane(), "1.2秒");
                assertNotNull(elapsed);
                assertEquals(item.getX() + item.getWidth(), elapsed.getX() + elapsed.getWidth());

                String longName = "フォルダ名".repeat(40);
                toast.updateProgress(25, "1 / 4", longName, "1.2秒");
                assertEquals(size, item.getParent().getSize());
                assertTrue(item.getPreferredSize().width > item.getWidth());
                assertEquals(longName, item.getToolTipText());

                toast.completeProgress("4 件を更新", true, null, "1.5秒");
                assertEquals("1.5秒", elapsed.getText());
            } finally {
                toast.closeImmediately();
            }
        });
    }

    @Test
    void taskItemDoesNotResizeTheToast() throws Exception {
        JRootPane root = new JRootPane();
        Task<Void> task = Task.run("Copy", context -> {});
        AtomicReference<ARXToast> shown = new AtomicReference<>();
        String longName = "950e2fd0188dc79384777290a0185dba8c3350a0.gif ほか 2 件";
        try {
            SwingUtilities.invokeAndWait(() -> {
                root.setSize(600, 400);
                root.doLayout();
                ARXToast toast = new ARXToast(root.getContentPane()).display(ARXToast.Display.WINDOW);
                shown.set(toast);
                toast.show(task, "ファイルをコピー中", () -> List.of());
                task.setProgress(494, 83190, "完了 494 / 83190");
                task.setItem("a.bin");
            });
            JLabel first = awaitLabel(() -> findLabel(root.getLayeredPane(), "a.bin"));
            assertNotNull(first);
            assertNotNull(findLabel(root.getLayeredPane(), "完了 494 / 83190"));
            AtomicReference<Dimension> shortSize = new AtomicReference<>();
            SwingUtilities.invokeAndWait(() -> {
                shortSize.set(first.getParent().getSize());
                task.setItem(longName);
            });
            JLabel item = awaitLabel(() -> findLabel(root.getLayeredPane(), longName));
            assertNotNull(item, "the long file name should replace the short one");
            SwingUtilities.invokeAndWait(() -> {
                assertEquals(shortSize.get(), item.getParent().getSize(),
                        "the task file name must not widen the toast");
                assertTrue(item.getPreferredSize().width > item.getWidth(), "the long name should be clipped to the row");
                assertEquals(longName, item.getToolTipText());
            });
        } finally {
            SwingUtilities.invokeAndWait(() -> shown.get().closeImmediately());
        }
    }

    /** A detail bar glides toward a new value instead of jumping there in one frame. */
    @Test
    void detailBarAnimatesTowardItsNewValue() throws Exception {
        JRootPane root = new JRootPane();
        Task<Void> task = Task.run("Copy", context -> {});
        AtomicReference<List<ARXToast.Detail>> details = new AtomicReference<>(
                List.of(new ARXToast.Detail("moving.bin", "0 B / 4.0 MB", 0, ARXToast.Detail.State.MOVING)));
        AtomicReference<ARXToast> shown = new AtomicReference<>();
        try {
            SwingUtilities.invokeAndWait(() -> {
                root.setSize(600, 400);
                root.doLayout();
                ARXToast toast = new ARXToast(root.getContentPane()).display(ARXToast.Display.WINDOW);
                shown.set(toast);
                toast.show(task, "ファイルをコピー中", details::get);
                findText(root.getLayeredPane(), "詳細").doClick();
            });
            assertNotNull(awaitLabel(() -> findLabel(root.getLayeredPane(), "moving.bin")));
            AtomicReference<JProgressBar> detailBar = new AtomicReference<>();
            SwingUtilities.invokeAndWait(() -> {
                detailBar.set(findDetailBar(root, "moving.bin"));
                assertNotNull(detailBar.get(), "the detail row should have a progress bar");
                details.set(List.of(new ARXToast.Detail("moving.bin", "4.0 MB / 4.0 MB", 100,
                        ARXToast.Detail.State.MOVING)));
                task.setItem("next.bin");
            });
            assertNotNull(awaitLabel(() -> findLabel(root.getLayeredPane(), "4.0 MB / 4.0 MB")));
            boolean intermediate = false;
            int value = 0;
            long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(2);
            while (System.nanoTime() < deadline && value < 100) {
                FutureTask<Integer> read = new FutureTask<>(() -> detailBar.get().getValue());
                SwingUtilities.invokeLater(read);
                value = read.get(5, TimeUnit.SECONDS);
                if (value > 0 && value < 100) {
                    intermediate = true;
                }
                if (value < 100) {
                    Thread.sleep(8);
                }
            }
            assertEquals(100, value, "the bar should finish at its target");
            assertTrue(intermediate, "the bar should pass through intermediate values while animating");
        } finally {
            if (shown.get() != null) {
                SwingUtilities.invokeAndWait(shown.get()::closeImmediately);
            }
        }
    }

    private static JProgressBar findDetailBar(Container root, String name) {
        JLabel label = findLabel(root, name);
        assertNotNull(label);
        for (Component child : label.getParent().getComponents()) {
            if (child instanceof JProgressBar bar) {
                return bar;
            }
        }
        return null;
    }

    /** The elapsed clock keeps ticking even when the operation reports no new progress. */
    @Test
    void elapsedClockTicksWithoutFurtherProgressEvents() throws Exception {
        JRootPane root = new JRootPane();
        CountDownLatch release = new CountDownLatch(1);
        Task<Void> task = Task.run("Copy", context -> {
            context.elapsed("経過 0:00");
            context.progress(1, 10, "working");
            try {
                release.await();
            } catch (InterruptedException interrupted) {
                Thread.currentThread().interrupt();
            }
        });
        AtomicReference<ARXToast> shown = new AtomicReference<>();
        Thread worker = Thread.startVirtualThread(task::run);
        try {
            SwingUtilities.invokeAndWait(() -> {
                root.setSize(600, 400);
                root.doLayout();
                ARXToast toast = new ARXToast(root.getContentPane()).display(ARXToast.Display.WINDOW);
                shown.set(toast);
                toast.show(task, "Copy");
            });
            JLabel elapsed = awaitLabel(() -> {
                JLabel label = findLabel(root.getLayeredPane(), "経過 0:00");
                return label != null && label.isVisible() ? label : null;
            });
            assertNotNull(elapsed, "the initial elapsed figure should appear");
            String text = "経過 0:00";
            long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(4);
            while ("経過 0:00".equals(text) && System.nanoTime() < deadline) {
                FutureTask<String> read = new FutureTask<>(elapsed::getText);
                SwingUtilities.invokeLater(read);
                text = read.get(5, TimeUnit.SECONDS);
                Thread.sleep(50);
            }
            assertNotEquals("経過 0:00", text, "the elapsed clock should tick without progress events");
        } finally {
            release.countDown();
            worker.join(5000);
            if (shown.get() != null) {
                SwingUtilities.invokeAndWait(shown.get()::closeImmediately);
            }
        }
    }

    @Test
    void completionSurvivesTheLastProgressEventAndReopening() throws Exception {
        JRootPane root = new JRootPane();
        Task<Void> task = Task.run("Delete", context -> {});
        AtomicReference<ARXToast> shown = new AtomicReference<>();
        try {
            SwingUtilities.invokeAndWait(() -> {
                root.setSize(600, 400);
                root.doLayout();
                ARXToast toast = new ARXToast(root.getContentPane()).display(ARXToast.Display.WINDOW);
                shown.set(toast);
                toast.show(task);
                task.run();
            });
            SwingUtilities.invokeAndWait(() -> {
                assertCompleted(root);
                shown.get().show(task);
                assertCompleted(root);
            });
        } finally {
            if (shown.get() != null) {
                SwingUtilities.invokeAndWait(shown.get()::closeImmediately);
            }
        }
    }

    /** A caller which hands the toast per-item lines gets a toggle which expands them. */
    @Test
    void detailsExpandWithoutWaitingForTheSnapshotOnTheEdt() throws Exception {
        JRootPane root = new JRootPane();
        Task<Void> task = Task.run("Copy", context -> {
            context.item("currently-moving.bin");
            context.progress(1, 4, "完了 1 / 4");
        });
        List<ARXToast.Detail> details = List.of(new ARXToast.Detail("slow.bin", "1.0 MB / 4.0 MB", 40,
                ARXToast.Detail.State.MOVING), new ARXToast.Detail("quick.bin", "0 B / 2.0 MB", 0,
                ARXToast.Detail.State.WAITING), new ARXToast.Detail("third.bin", "0 B / 1.0 MB", 0,
                ARXToast.Detail.State.WAITING), new ARXToast.Detail("fourth.bin", "0 B / 1.0 MB", 0,
                ARXToast.Detail.State.WAITING), new ARXToast.Detail("fifth.bin", "0 B / 1.0 MB", 0,
                ARXToast.Detail.State.WAITING), new ARXToast.Detail("sixth.bin", "0 B / 1.0 MB", 0,
                ARXToast.Detail.State.WAITING), new ARXToast.Detail("seventh.bin", "0 B / 1.0 MB", 0,
                ARXToast.Detail.State.WAITING));
        CountDownLatch snapshotStarted = new CountDownLatch(1);
        CountDownLatch releaseSnapshot = new CountDownLatch(1);
        AtomicReference<ARXToast> shown = new AtomicReference<>();
        try {
            SwingUtilities.invokeAndWait(() -> {
                root.setSize(600, 400);
                root.doLayout();
                ARXToast toast = new ARXToast(root.getContentPane()).display(ARXToast.Display.WINDOW);
                shown.set(toast);
                toast.show(task, "ファイルをコピー中", () -> {
                    snapshotStarted.countDown();
                    try {
                        return releaseSnapshot.await(10, TimeUnit.SECONDS) ? details : List.of();
                    } catch (InterruptedException stopped) {
                        Thread.currentThread().interrupt();
                        return List.of();
                    }
                });
            });
            FutureTask<Void> expand = new FutureTask<>(() -> {
                ARXButton toggle = findText(root.getLayeredPane(), "詳細");
                assertNotNull(toggle, "a task with details should offer them");
                assertFalse(rowShown(root, "slow.bin"), "the rows start folded away");
                toggle.doClick();
                return null;
            });
            SwingUtilities.invokeLater(expand);
            assertTrue(snapshotStarted.await(5, TimeUnit.SECONDS));
            expand.get(5, TimeUnit.SECONDS);

            releaseSnapshot.countDown();
            awaitRows(root, 2);

            SwingUtilities.invokeAndWait(() -> {
                JLabel slow = findLabel(root.getLayeredPane(), "1.0 MB / 4.0 MB");
                JLabel quick = findLabel(root.getLayeredPane(), "0 B / 2.0 MB");
                JLabel more = findLabel(root.getLayeredPane(), "… ほか 1 件");
                slow.getParent().doLayout();
                int right = slow.getX() + slow.getWidth();
                assertEquals(right, quick.getX() + quick.getWidth(),
                        "detail values should share their right edge");
                assertEquals(right, more.getX() + more.getWidth(),
                        "the rest-of-details line should share the value edge");
                findText(root.getLayeredPane(), "閉じる").doClick();
                assertEquals(0, countRows(root));
            });
        } finally {
            releaseSnapshot.countDown();
            if (shown.get() != null) {
                SwingUtilities.invokeAndWait(shown.get()::closeImmediately);
            }
        }
    }

    /** The expanded rows use the existing toast width, whatever file names or values they carry. */
    @Test
    void detailNamesDoNotResizeTheToast() throws Exception {
        JRootPane root = new JRootPane();
        Task<Void> task = Task.run("Copy", context -> {});
        String shortName = "a.bin";
        String longName = "950e2fd0188dc7938477290a0185dba8c3350a0.gif";
        AtomicReference<List<ARXToast.Detail>> details = new AtomicReference<>(
                List.of(new ARXToast.Detail(shortName, "1.0 MB / 2.0 MB", 50, ARXToast.Detail.State.MOVING)));
        AtomicReference<ARXToast> shown = new AtomicReference<>();
        try {
            SwingUtilities.invokeAndWait(() -> {
                root.setSize(600, 400);
                root.doLayout();
                ARXToast toast = new ARXToast(root.getContentPane()).display(ARXToast.Display.WINDOW);
                shown.set(toast);
                toast.show(task, "ファイルをコピー中", details::get);
            });
            SwingUtilities.invokeAndWait(() -> {
                findText(root.getLayeredPane(), "詳細").doClick();
            });
            assertNotNull(awaitLabel(() -> findLabel(root.getLayeredPane(), "1.0 MB / 2.0 MB")),
                    "the expanded row should appear");
            AtomicReference<Dimension> expandedSize = new AtomicReference<>();
            AtomicReference<Dimension> expandedHeight = new AtomicReference<>();
            SwingUtilities.invokeAndWait(() -> {
                JLabel value = findLabel(root.getLayeredPane(), "1.0 MB / 2.0 MB");
                assertNotNull(value);
                assertNotNull(findLabel(root.getLayeredPane(), shortName));
                Container content = value.getParent().getParent();
                expandedSize.set(content.getSize());
                expandedHeight.set(content.getPreferredSize());

                details.set(List.of(new ARXToast.Detail(longName, "1.0 MB / 2.0 MB", 50,
                        ARXToast.Detail.State.MOVING)));
                task.setItem("another.bin");
            });
            JLabel longLabel = awaitLabel(() -> findLabelByTooltip(root.getLayeredPane(), longName));
            assertNotNull(longLabel, "the long detail name should replace the short one");
            JLabel finalLongLabel = longLabel;
            SwingUtilities.invokeAndWait(() -> {
                JLabel value = findLabel(root.getLayeredPane(), "1.0 MB / 2.0 MB");
                Container content = value.getParent().getParent();
                assertEquals(expandedSize.get(), content.getSize(), "detail names must not widen the toast");
                assertEquals(expandedHeight.get(), content.getPreferredSize(),
                        "detail names must not change the toast's preferred size");
                assertTrue(finalLongLabel.getWidth() > 0, "the detail name should be laid out");
                assertNotEquals(longName, finalLongLabel.getText(), "the long name should be ellipsized to fit");
            });
        } finally {
            if (shown.get() != null) {
                SwingUtilities.invokeAndWait(shown.get()::closeImmediately);
            }
        }
    }

    private static JLabel awaitLabel(java.util.function.Supplier<JLabel> lookup) throws Exception {
        long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(5);
        while (System.nanoTime() < deadline) {
            FutureTask<JLabel> task = new FutureTask<>(lookup::get);
            SwingUtilities.invokeLater(task);
            JLabel found = task.get(5, TimeUnit.SECONDS);
            if (found != null) {
                return found;
            }
            Thread.sleep(20);
        }
        return null;
    }

    /** A bounded snapshot still reports how many entries are hidden behind the visible rows. */
    @Test
    void detailSnapshotKeepsTheRemainingCountFromItsTotal() throws Exception {
        JRootPane root = new JRootPane();
        Task<Void> task = Task.run("Copy", context -> {});
        AtomicReference<ARXToast> shown = new AtomicReference<>();
        try {
            SwingUtilities.invokeAndWait(() -> {
                root.setSize(600, 400);
                root.doLayout();
                ARXToast toast = new ARXToast(root.getContentPane()).display(ARXToast.Display.WINDOW);
                shown.set(toast);
                toast.showDetails(task, "Copy", () -> new ARXToast.DetailSnapshot(
                        List.of(new ARXToast.Detail("moving.bin", "1.0 MB / 2.0 MB", 50,
                                ARXToast.Detail.State.MOVING)),
                        83000));
                findText(root.getLayeredPane(), "詳細").doClick();
            });
            assertNotNull(awaitLabel(() -> findLabel(root.getLayeredPane(), "moving.bin")));
            SwingUtilities.invokeAndWait(() -> assertNotNull(
                    findLabel(root.getLayeredPane(), "… ほか 82999 件"),
                    () -> "the remaining count should come from the snapshot total"));
        } finally {
            if (shown.get() != null) {
                SwingUtilities.invokeAndWait(shown.get()::closeImmediately);
            }
        }
    }

    /** Running rows stay visible ahead of waiting and settled rows when the list is capped. */
    @Test
    void detailsPreferMovingRowsOverWaitingAndSettledOnes() throws Exception {
        JRootPane root = new JRootPane();
        Task<Void> task = Task.run("Copy", context -> {});
        List<ARXToast.Detail> details = List.of(
                new ARXToast.Detail("waiting.bin", "0 B / 2.0 MB", 0, ARXToast.Detail.State.WAITING),
                new ARXToast.Detail("skipped.bin", "0 B / 1.0 MB", 0, ARXToast.Detail.State.SKIPPED),
                new ARXToast.Detail("failed.bin", "0 B / 1.0 MB", 0, ARXToast.Detail.State.FAILED),
                new ARXToast.Detail("moving.bin", "1.0 MB / 2.0 MB", 50, ARXToast.Detail.State.MOVING));
        AtomicReference<ARXToast> shown = new AtomicReference<>();
        try {
            SwingUtilities.invokeAndWait(() -> {
                root.setSize(600, 400);
                root.doLayout();
                ARXToast toast = new ARXToast(root.getContentPane()).display(ARXToast.Display.WINDOW);
                shown.set(toast);
                toast.show(task, "ファイルをコピー中", () -> details);
                findText(root.getLayeredPane(), "詳細").doClick();
            });
            long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(5);
            while (System.nanoTime() < deadline) {
                FutureTask<Boolean> ready = new FutureTask<>(() -> findLabel(root.getLayeredPane(), "moving.bin") != null
                        && findLabel(root.getLayeredPane(), "waiting.bin") != null
                        && findLabel(root.getLayeredPane(), "failed.bin") != null
                        && findLabel(root.getLayeredPane(), "skipped.bin") != null);
                SwingUtilities.invokeLater(ready);
                if (ready.get(5, TimeUnit.SECONDS)) {
                    break;
                }
                Thread.sleep(20);
            }
            SwingUtilities.invokeAndWait(() -> {
                JLabel moving = findLabel(root.getLayeredPane(), "moving.bin");
                JLabel waiting = findLabel(root.getLayeredPane(), "waiting.bin");
                JLabel failed = findLabel(root.getLayeredPane(), "failed.bin");
                JLabel skipped = findLabel(root.getLayeredPane(), "skipped.bin");
                assertNotNull(moving, "the running row should be listed");
                assertNotNull(waiting, "the waiting row should be listed");
                assertNotNull(failed, "the failed row should be listed");
                assertNotNull(skipped, "the skipped row should be listed");
                moving.getParent().doLayout();
                assertTrue(moving.getY() < waiting.getY(), "running rows should come before waiting rows");
                assertTrue(waiting.getY() < failed.getY(), "waiting rows should come before failed rows");
                assertTrue(failed.getY() < skipped.getY(), "failed rows should come before skipped rows");
            });
        } finally {
            if (shown.get() != null) {
                SwingUtilities.invokeAndWait(shown.get()::closeImmediately);
            }
        }
    }

    /** A task toast can replace its running title with the sentence shown when it finishes. */
    @Test
    void taskTitleCanBecomeItsCompletionSentence() throws Exception {
        JRootPane root = new JRootPane();
        Task<Void> task = Task.run("Move", context -> {});
        AtomicReference<ARXToast> shown = new AtomicReference<>();
        try {
            SwingUtilities.invokeAndWait(() -> {
                root.setSize(600, 400);
                root.doLayout();
                ARXToast toast = new ARXToast(root.getContentPane()).display(ARXToast.Display.WINDOW);
                shown.set(toast);
                toast.show(task, "ファイルを移動中");
                toast.updateProgressTitle("ファイルを移動しました");
                assertNotNull(findLabel(root.getLayeredPane(), "ファイルを移動しました"),
                        "the task title should reflect its completion");
            });
        } finally {
            if (shown.get() != null) {
                SwingUtilities.invokeAndWait(shown.get()::closeImmediately);
            }
        }
    }

    private static void awaitRows(JRootPane root, int expected) throws Exception {
        long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(5);
        while (System.nanoTime() < deadline) {
            FutureTask<Integer> rows = new FutureTask<>(() -> countRows(root));
            SwingUtilities.invokeLater(rows);
            if (rows.get(5, TimeUnit.SECONDS) == expected) {
                return;
            }
            Thread.sleep(20);
        }
        fail("Expected " + expected + " visible detail rows");
    }

    /** Counts the item names which are visible right now in the expanded area. */
    private static int countRows(JRootPane root) {
        int[] count = {0};
        for (String name : new String[] {"slow.bin", "quick.bin"}) {
            if (rowShown(root, name)) {
                count[0]++;
            }
        }

        return count[0];
    }

    /** A row counts as shown when it exists and every container above it is visible. */
    private static boolean rowShown(Container parent, String name) {
        JLabel label = findLabel(parent, name);
        for (Component at = label; at != null && !(at instanceof java.awt.Window); at = at.getParent()) {
            if (!at.isVisible()) {
                return false;
            }
        }

        return label != null;
    }

    private static JLabel findLabel(Container parent, String text) {
        for (Component child : parent.getComponents()) {
            if (child instanceof JLabel label && text.equals(label.getText())) {
                return label;
            }
            if (child instanceof Container container) {
                JLabel found = findLabel(container, text);
                if (found != null) {
                    return found;
                }
            }
        }

        return null;
    }

    private static JLabel findLabelByTooltip(Container parent, String tooltip) {
        for (Component child : parent.getComponents()) {
            if (child instanceof JLabel label && tooltip.equals(label.getToolTipText())) {
                return label;
            }
            if (child instanceof Container container) {
                JLabel found = findLabelByTooltip(container, tooltip);
                if (found != null) {
                    return found;
                }
            }
        }

        return null;
    }

    private static ARXButton findText(Container parent, String text) {
        for (Component child : parent.getComponents()) {
            if (child instanceof ARXButton button && text.equals(button.getText())) {
                return button;
            }
            if (child instanceof Container container) {
                ARXButton found = findText(container, text);
                if (found != null) {
                    return found;
                }
            }
        }

        return null;
    }

    /** dark() runs after the layer was built with the light surface; the card must follow it. */
    @Test
    void darkStyleRecoloursTheCard() throws Exception {
        JRootPane root = new JRootPane();
        AtomicReference<ARXToast> shown = new AtomicReference<>();
        try {
            SwingUtilities.invokeAndWait(() -> {
                root.setSize(600, 400);
                root.doLayout();
                ARXToast toast = new ARXToast(root.getContentPane()).display(ARXToast.Display.WINDOW).dark();
                shown.set(toast);
                toast.show(ARXToast.Severity.INFO, "再生操作", "ループ再生 オフ");
            });
            java.lang.reflect.Field layerField = ARXToast.class.getDeclaredField("layer");
            layerField.setAccessible(true);
            Object layer = layerField.get(shown.get());
            java.lang.reflect.Field backgroundField = ARXLayer.class.getDeclaredField("background");
            backgroundField.setAccessible(true);
            java.awt.Color color = (java.awt.Color) backgroundField.get(layer);
            assertTrue(color.getRed() < 60 && color.getGreen() < 60 && color.getBlue() < 60,
                    () -> "expected a dark card, found " + color);
        } finally {
            if (shown.get() != null) {
                SwingUtilities.invokeAndWait(shown.get()::closeImmediately);
            }
        }
    }

    /** Re-showing one toast replaces its rows; the new message must be laid out, not left at 0x0. */
    @Test
    void reusedToastShowsItsNewMessage() throws Exception {
        JRootPane root = new JRootPane();
        AtomicReference<ARXToast> shown = new AtomicReference<>();
        try {
            SwingUtilities.invokeAndWait(() -> {
                root.setSize(600, 400);
                root.doLayout();
                ARXToast toast = new ARXToast(root.getContentPane()).display(ARXToast.Display.WINDOW).dark().timeout(0);
                shown.set(toast);
                toast.show(ARXToast.Severity.INFO, "再生操作", "音量 80%");
                toast.show(ARXToast.Severity.INFO, "再生操作", "音量 90%");
            });
            SwingUtilities.invokeAndWait(() -> {
                ARXWrapLabel message = findMessage(root.getLayeredPane(), "音量 90%");
                assertNotNull(message, "the replaced message should be in the toast");
                assertTrue(message.getWidth() > 0 && message.getHeight() > 0,
                        () -> "the reused message was not laid out: " + message.getSize());
            });
        } finally {
            if (shown.get() != null) {
                SwingUtilities.invokeAndWait(shown.get()::closeImmediately);
            }
        }
    }

    @Test
    void closeImmediatelyRemovesTheToastWithoutAnExitAnimation() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            JRootPane root = new JRootPane();
            root.setSize(600, 400);
            root.doLayout();
            ARXToast toast = new ARXToast(root.getContentPane()).display(ARXToast.Display.WINDOW).timeout(0);
            try {
                toast.show(ARXToast.Severity.INFO, "通知", "メッセージ");
                assertTrue(toast.isShowing());
                assertNotNull(findMessage(root.getLayeredPane(), "メッセージ"));

                toast.closeImmediately();
                assertFalse(toast.isShowing());
                assertNull(findMessage(root.getLayeredPane(), "メッセージ"));
            } finally {
                toast.closeImmediately();
            }
        });
    }

    private static ARXWrapLabel findMessage(Container parent, String text) {
        for (Component child : parent.getComponents()) {
            if (child instanceof ARXWrapLabel label && text.equals(label.getText())) {
                return label;
            }
            if (child instanceof Container container) {
                ARXWrapLabel found = findMessage(container, text);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

    private static void assertCompleted(JRootPane root) {
        JProgressBar bar = find(root.getLayeredPane(), JProgressBar.class);
        assertFalse(bar.isIndeterminate());
        assertEquals(100, bar.getValue());
        assertFalse(find(root.getLayeredPane(), ARXButton.class).isEnabled());
    }

    private static <T extends Component> T find(Container parent, Class<T> type) {
        for (Component child : parent.getComponents()) {
            if (type.isInstance(child)) {
                return type.cast(child);
            }
            if (child instanceof Container container) {
                T found = find(container, type);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }
}
