/*
 * Copyright (C) 2026 The LAEVATAIN Development Team
 *
 * Licensed under the MIT License (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *          https://opensource.org/licenses/MIT
 */
package laevatain.preference;

/** Persisted selection and window placement of an {@code ARXActivityWorkspace}. */
public class ActivityWorkspaceSettings extends Preferences {

    /** Identifier of the activity shown in the main window, or empty for the default activity. */
    public final Preference<String> activity = initialize("");

    /** One line per detached activity: id, x, y, width and height, separated by tabs. */
    public final Preference<String> detachedWindows = initialize("");

    /** Main window's normal bounds and maximized flag, separated by tabs. */
    public final Preference<String> mainWindow = initialize("");

    ActivityWorkspaceSettings() {
    }

    /** Returns the shared, restored settings instance. */
    public static ActivityWorkspaceSettings get() {
        return Preferences.of(ActivityWorkspaceSettings.class);
    }
}
