/*
 * Copyright (C) 2026 The LAEVATAIN Development Team
 *
 * Licensed under the MIT License (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at:
 *
 *          https://opensource.org/licenses/MIT
 */
package laevatain.util;

import java.awt.Component;
import java.awt.Window;
import java.awt.im.InputContext;

import javax.swing.SwingUtilities;

/**
 * Turns the IME off for controls which only take keyboard navigation.
 *
 * <p>
 * {@code enableInputMethods(false)} stops AWT from handing composition to the field, while
 * {@link InputContext#setCompositionEnabled(boolean)} asks the native input method to close its
 * composition window. Both are best effort: platforms without an IME, or which do not support
 * controlling it, simply ignore the request.
 * </p>
 */
public final class Ime {

    private Ime() {
    }

    /** Stops composition on the given component and clears an already-open IME window. */
    public static void disable(Component component) {
        if (component == null) {
            return;
        }
        setCompositionEnabled(component, false);
        try {
            component.enableInputMethods(false);
        } catch (RuntimeException ignored) {
            // The input methods are disabled as far as the platform allows.
        }
    }

    /** Enables input methods on the given component and opens the IME window. */
    public static void enable(Component component) {
        if (component == null) {
            return;
        }
        try {
            component.enableInputMethods(true);
        } catch (RuntimeException ignored) {
            // The input methods are enabled as far as the platform allows.
        }
        setCompositionEnabled(component, true);
    }

    /**
     * Closes the IME window without disabling input methods, so the user can reopen it explicitly
     * with an IME hotkey such as the conversion or kana key while the component keeps focus.
     */
    public static void close(Component component) {
        setCompositionEnabled(component, false);
    }

    private static void setCompositionEnabled(Component component, boolean enabled) {
        if (component == null) {
            return;
        }
        Window window = component instanceof Window w ? w : SwingUtilities.getWindowAncestor(component);
        if (window == null) {
            return;
        }
        try {
            InputContext context = window.getInputContext();
            if (context != null) {
                context.setCompositionEnabled(enabled);
            }
        } catch (RuntimeException | LinkageError ignored) {
            // No controllable IME on this platform.
        }
    }
}
