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

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.awt.event.MouseMotionListener;
import java.beans.PropertyChangeListener;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import javax.swing.AbstractAction;
import javax.swing.ActionMap;
import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.DefaultListSelectionModel;
import javax.swing.InputMap;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JList;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.plaf.basic.ComboPopup;

import laevatain.preference.Theme;
import laevatain.util.Language;

/**
 * The drop-down half of an {@link ARXComboBox}: a list hosted by an {@link ARXPopup} anchored below
 * the box. Selection, keyboard navigation and focus stay with the list; the combo keeps its normal
 * model, renderer and action events.
 */
final class ARXComboPopup implements ComboPopup {

    private static final int MAX_HEIGHT = 280;

    private static final String PREVIOUS = "arx.combo.previous";

    private static final String NEXT = "arx.combo.next";

    private static final String COMMIT = "arx.combo.commit";

    private final JComboBox<Object> combo;

    private final JList<Object> list;

    private final ARXPopup popup;

    private final PropertyChangeListener watcher;

    private final ARXSearchField search;

    private final List<Integer> matches = new ArrayList<>();

    private final JPanel results;

    /** Paints the selected and hovered rows edge to edge, using the row renderer for the content. */
    private final ARXComboItemRenderer renderer = new ARXComboItemRenderer();

    /** Installed on both the combo and its arrow button by BasicComboBoxUI. */
    private final MouseAdapter mouse = new MouseAdapter() {
        @Override
        public void mousePressed(MouseEvent event) {
            if (SwingUtilities.isLeftMouseButton(event) && combo.isEnabled() && combo.isShowing()) {
                combo.setPopupVisible(!isVisible());
            }
        }
    };

    ARXComboPopup(JComboBox<Object> combo) {
        this.combo = combo;
        this.list = new JList<>(combo.getModel());
        list.setName("ComboBox.list");
        list.setSelectionMode(DefaultListSelectionModel.SINGLE_SELECTION);
        list.setFocusable(true);
        list.setOpaque(false);
        // No horizontal padding: the highlight can reach both sides of the popup.
        list.setBorder(BorderFactory.createEmptyBorder(6, 0, 6, 0));
        list.setSelectionBackground(color("ARX.selection", "Component.selectionBackground", new Color(46, 107, 230, 80)));
        list.setCellRenderer(renderer);

        JScrollPane scroller = new JScrollPane(list,
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scroller.setBorder(BorderFactory.createEmptyBorder());
        scroller.setFocusable(false);
        scroller.getViewport().setOpaque(false);

        list.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseReleased(MouseEvent event) {
                int index = list.locationToIndex(event.getPoint());
                if (SwingUtilities.isLeftMouseButton(event) && index >= 0
                        && list.getCellBounds(index, index).contains(event.getPoint())) {
                    select(index);
                }
            }

            @Override
            public void mouseExited(MouseEvent event) {
                setHover(-1);
            }
        });
        list.addMouseMotionListener(new MouseAdapter() {
            @Override
            public void mouseMoved(MouseEvent event) {
                setHover(list.locationToIndex(event.getPoint()));
            }
        });

        installNavigation(list);
        JComponent content = scroller;
        if (combo.getClientProperty(ARXComboBox.SEARCH_PLACEHOLDER) instanceof String placeholder) {
            search = new ARXSearchField(Language.translate(placeholder), null);
            search.getDocument().addDocumentListener(new DocumentListener() {
                @Override
                public void insertUpdate(DocumentEvent event) {
                    filter();
                }

                @Override
                public void removeUpdate(DocumentEvent event) {
                    filter();
                }

                @Override
                public void changedUpdate(DocumentEvent event) {
                    filter();
                }
            });
            installNavigation(search);
            results = new JPanel(new CardLayout());
            results.setOpaque(false);
            results.add(scroller, "items");
            ARXLabel empty = new ARXLabel(Language.translate("No matching items"));
            empty.setHorizontalAlignment(JLabel.CENTER);
            empty.setForeground(Theme.MUTED);
            results.add(empty, "empty");
            JPanel panel = new JPanel(new BorderLayout());
            panel.setOpaque(false);
            JPanel searchRow = new JPanel(new BorderLayout());
            searchRow.setOpaque(false);
            searchRow.setBorder(BorderFactory.createEmptyBorder(6, 8, 2, 8));
            searchRow.add(search);
            panel.add(searchRow, BorderLayout.NORTH);
            panel.add(results, BorderLayout.CENTER);
            content = panel;
        } else {
            search = null;
            results = null;
        }

        watcher = event -> {
            switch (event.getPropertyName()) {
            case "renderer" -> syncLook();
            case "font" -> list.setFont(combo.getFont());
            case "model" -> {
                if (search == null) {
                    list.setModel(combo.getModel());
                } else {
                    filter();
                }
            }
            default -> {
            }
            }
        };
        combo.addPropertyChangeListener(watcher);

        JComponent popupContent = content;
        this.popup = new ARXPopup(combo, () -> popupContent)
                .anchor(combo, ARXPopup.Side.BOTTOM)
                .gap(2)
                .duration(160, 110)
                .border(8, ARXPopup.Shadow.NONE)
                .animation(ARXPopup.Animation.DIRECTIONAL);
    }

    private void installNavigation(JComponent target) {
        InputMap inputs = target.getInputMap(JComponent.WHEN_FOCUSED);
        ActionMap actions = target.getActionMap();
        inputs.put(KeyStroke.getKeyStroke(KeyEvent.VK_UP, 0), PREVIOUS);
        inputs.put(KeyStroke.getKeyStroke(KeyEvent.VK_DOWN, 0), NEXT);
        inputs.put(KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, 0), COMMIT);
        actions.put(PREVIOUS, new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent event) {
                move(-1);
            }
        });
        actions.put(NEXT, new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent event) {
                move(1);
            }
        });
        actions.put(COMMIT, new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent event) {
                select(list.getSelectedIndex());
            }
        });

    }

    private void filter() {
        String query = search.getText().strip().toLowerCase(Locale.ROOT);
        var source = combo.getModel();
        var filtered = new DefaultListModel<>();
        matches.clear();
        for (int index = 0; index < source.getSize(); index++) {
            Object item = source.getElementAt(index);
            if (String.valueOf(item).toLowerCase(Locale.ROOT).contains(query)) {
                matches.add(index);
                filtered.addElement(item);
            }
        }
        list.setModel(filtered);
        setHover(-1);
        int selected = matches.indexOf(combo.getSelectedIndex());
        if (!matches.isEmpty()) {
            list.setSelectedIndex(Math.max(0, selected));
            list.ensureIndexIsVisible(list.getSelectedIndex());
        }
        ((CardLayout) results.getLayout()).show(results, matches.isEmpty() ? "empty" : "items");
    }

    private void setHover(int index) {
        renderer.hover(index);
        list.repaint();
    }

    private static Color color(String key, String fallback, Color defaultValue) {
        Color value = UIManager.getColor(key);
        if (value == null) {
            value = UIManager.getColor(fallback);
        }
        return value == null ? defaultValue : value;
    }

    /** Keeps the drop-down in step with renderers assigned after construction. */
    private void syncLook() {
        if (combo.getRenderer() != null) {
            renderer.delegate(combo.getRenderer());
        }
    }

    private void move(int delta) {
        int size = list.getModel().getSize();
        if (size == 0) {
            return;
        }
        int next = Math.max(0, Math.min(size - 1, list.getSelectedIndex() + delta));
        list.setSelectedIndex(next);
        list.ensureIndexIsVisible(next);
    }

    private void select(int index) {
        if (index >= 0 && index < list.getModel().getSize()) {
            list.setSelectedIndex(index);
            combo.setSelectedIndex(search == null ? index : matches.get(index));
        } else if (search != null) {
            return;
        }
        hide();
    }

    @Override
    public void show() {
        if (!combo.isEnabled() || !combo.isShowing()) {
            return;
        }
        if (search == null) {
            list.setModel(combo.getModel());
        } else {
            search.setText("");
            filter();
        }
        syncLook();
        list.setFont(combo.getFont());
        // Follow the button rhythm so rows keep their height when the font or theme changes.
        int rowHeight = Theme.buttonHeight(list.getFont());
        if (list.getFixedCellHeight() != rowHeight) {
            list.setFixedCellHeight(rowHeight);
        }
        int selected = search == null ? combo.getSelectedIndex() : list.getSelectedIndex();
        if (selected >= 0 && selected < list.getModel().getSize()) {
            list.setSelectedIndex(selected);
            list.ensureIndexIsVisible(selected);
        }
        int width = Math.max(combo.getWidth(), 80);
        int height = Math.max(46, Math.min(list.getPreferredSize().height, MAX_HEIGHT));
        popup.size(width, height + (search == null ? 0 : search.getParent().getPreferredSize().height));
        popup.show();
        SwingUtilities.invokeLater((search == null ? list : search)::requestFocusInWindow);
    }

    @Override
    public void hide() {
        popup.close();
    }

    @Override
    public boolean isVisible() {
        return popup.isShowing();
    }

    @Override
    public JList<Object> getList() {
        return list;
    }

    @Override
    public MouseListener getMouseListener() {
        return mouse;
    }

    @Override
    public MouseMotionListener getMouseMotionListener() {
        return null;
    }

    @Override
    public KeyListener getKeyListener() {
        return null;
    }

    @Override
    public void uninstallingUI() {
        combo.removePropertyChangeListener(watcher);
        popup.closeImmediately();
    }

}
