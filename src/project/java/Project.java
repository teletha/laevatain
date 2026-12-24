/*
 * Copyright (C) 2026 The LAEVATAIN Development Team
 *
 * Licensed under the MIT License (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *          https://opensource.org/licenses/MIT
 */
import static bee.api.License.*;

import javax.lang.model.SourceVersion;

public class Project extends bee.api.Project {

    {
        product("io.github.teletha", "laevatain", ref("version.txt"));
        describe("""
                **Laevatain** is a reusable Swing component kit for desktop applications running on Java 25.

                - **Components** — FlatLaf based buttons, inputs, selection controls, menus, tables, lists, dialogs, scroll panes, splitters, tabs, spinners, toasts and a calendar, with a fluent styling API.
                - **Actions and shortcuts** — an action registry with rebindable key bindings, conflict detection and a shortcut editor.
                - **Preferences and settings** — typed preferences, localized labels and a searchable settings pane.
                - **Themes and icons** — light and dark palettes, live font scaling, bundled SVG icons and optional IntelliJ themes discovered from the class path.
                - **Tasks** — cancellable background work with progress, state tracking and a virtual thread pool.
                - **Localization and utilities** — interface language switching with bundled Japanese captions, UI inspector support and Swing helpers.
                """);
        license(MIT);
        versionControlSystem("https://github.com/teletha/laevatain");
        require(SourceVersion.latest(), SourceVersion.RELEASE_25);

        require("io.github.teletha", "sinobu");
        require("com.formdev", "flatlaf");
        require("com.formdev", "flatlaf-extras");
        require("com.github.weisj", "jsvg");
        require("com.formdev", "flatlaf-intellij-themes").atProvided();
        require("com.miglayout", "miglayout-swing");
        require("net.java.dev.jna", "jna");
        require("net.java.dev.jna", "jna-platform");
        require("io.github.teletha", "antibug").atTest();
    }
}
