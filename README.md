<p align="center">
    <a href="https://docs.oracle.com/en/java/javase/25/"><img src="https://img.shields.io/badge/Java-Release%2025-green"/></a>
    <span>&nbsp;</span>
    <a href="https://jitpack.io/#io.github.teletha/laevatain"><img src="https://img.shields.io/jitpack/version/io.github.teletha/laevatain?label=Repository&color=green"></a>
    <span>&nbsp;</span>
    <a href="https://teletha.github.io/laevatain"><img src="https://img.shields.io/website.svg?down_color=red&down_message=CLOSE&label=Official%20Site&up_color=green&up_message=OPEN&url=https%3A%2F%2Fteletha.github.io%2Flaevatain"></a>
</p>

## Summary
**Laevatain** is a reusable Swing component kit for desktop applications running on Java 25.

- **Components** — FlatLaf based buttons, inputs, selection controls, menus, tables, lists, dialogs, scroll panes, splitters, tabs, spinners, toasts and a calendar, with a fluent styling API.
- **Actions and shortcuts** — an action registry with rebindable key bindings, conflict detection and a shortcut editor.
- **Preferences and settings** — typed preferences, localized labels and a searchable settings pane.
- **Themes and icons** — light and dark palettes, live font scaling, bundled SVG icons and optional IntelliJ themes discovered from the class path.
- **Tasks** — cancellable background work with progress, state tracking and a virtual thread pool.
- **Localization and utilities** — interface language switching with bundled Japanese captions, UI inspector support and Swing helpers.
<p align="right"><a href="#top">back to top</a></p>






## Prerequisites
Laevatain runs on all major operating systems and requires only [Java version 25](https://docs.oracle.com/en/java/javase/25/) or later to run.
To check, please run `java -version` on your terminal.
<p align="right"><a href="#top">back to top</a></p>

## Install
For any code snippet below, please substitute the version given with the version of Laevatain you wish to use.
#### [Maven](https://maven.apache.org/)
Add JitPack repository at the end of repositories element in your build.xml:
```xml
<repository>
    <id>jitpack.io</id>
    <url>https://jitpack.io</url>
</repository>
```
Add it into in the dependencies element like so:
```xml
<dependency>
    <groupId>io.github.teletha</groupId>
    <artifactId>laevatain</artifactId>
    <version>1.1.0</version>
</dependency>
```
#### [Gradle](https://gradle.org/)
Add JitPack repository at the end of repositories in your build.gradle:
```gradle
repositories {
    maven { url "https://jitpack.io" }
}
```
Add it into the dependencies section like so:
```gradle
dependencies {
    implementation 'io.github.teletha:laevatain:1.1.0'
}
```
#### [SBT](https://www.scala-sbt.org/)
Add JitPack repository at the end of resolvers in your build.sbt:
```scala
resolvers += "jitpack" at "https://jitpack.io"
```
Add it into the libraryDependencies section like so:
```scala
libraryDependencies += "io.github.teletha" % "laevatain" % "1.1.0"
```
#### [Leiningen](https://leiningen.org/)
Add JitPack repository at the end of repositories in your project().clj:
```clj
:repositories [["jitpack" "https://jitpack.io"]]
```
Add it into the dependencies section like so:
```clj
:dependencies [[io.github.teletha/laevatain "1.1.0"]]
```
#### [Bee](https://teletha.github.io/bee)
Add it into your project definition class like so:
```java
require("io.github.teletha", "laevatain", "1.1.0");
```
<p align="right"><a href="#top">back to top</a></p>


## Contributing
Contributions are what make the open source community such an amazing place to learn, inspire, and create. Any contributions you make are **greatly appreciated**.
If you have a suggestion that would make this better, please fork the repo and create a pull request. You can also simply open an issue with the tag "enhancement".
Don't forget to give the project a star! Thanks again!

1. Fork the Project
2. Create your Feature Branch (`git checkout -b feature/AmazingFeature`)
3. Commit your Changes (`git commit -m 'Add some AmazingFeature'`)
4. Push to the Branch (`git push origin feature/AmazingFeature`)
5. Open a Pull Request

The overwhelming majority of changes to this project don't add new features at all. Optimizations, tests, documentation, refactorings -- these are all part of making this product meet the highest standards of code quality and usability.
Contributing improvements in these areas is much easier, and much less of a hassle, than contributing code for new features.

### Bug Reports
If you come across a bug, please file a bug report. Warning us of a bug is possibly the most valuable contribution you can make to Laevatain.
If you encounter a bug that hasn't already been filed, [please file a report](https://github.com/teletha/laevatain/issues/new) with an [SSCCE](http://sscce.org/) demonstrating the bug.
If you think something might be a bug, but you're not sure, ask on StackOverflow or on [laevatain-discuss](https://github.com/teletha/laevatain/discussions).
<p align="right"><a href="#top">back to top</a></p>


## Dependency
Laevatain depends on the following products on runtime.
* [flatlaf-3.8.1](https://mvnrepository.com/artifact/com.formdev/flatlaf/3.8.1)
* [flatlaf-extras-3.8.1](https://mvnrepository.com/artifact/com.formdev/flatlaf-extras/3.8.1)
* [jna-5.19.1](https://mvnrepository.com/artifact/net.java.dev.jna/jna/5.19.1)
* [jna-platform-5.19.1](https://mvnrepository.com/artifact/net.java.dev.jna/jna-platform/5.19.1)
* [jsvg-2.2.1](https://mvnrepository.com/artifact/com.github.weisj/jsvg/2.2.1)
* [miglayout-core-11.5.3](https://mvnrepository.com/artifact/com.miglayout/miglayout-core/11.5.3)
* [miglayout-swing-11.5.3](https://mvnrepository.com/artifact/com.miglayout/miglayout-swing/11.5.3)
* [sinobu-4.16.0](https://mvnrepository.com/artifact/io.github.teletha/sinobu/4.16.0)
<p align="right"><a href="#top">back to top</a></p>


## License
Copyright (C) 2027 The LAEVATAIN Development Team

MIT License

Permission is hereby granted, free of charge, to any person obtaining a copy
of this software and associated documentation files (the "Software"), to deal
in the Software without restriction, including without limitation the rights
to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
copies of the Software, and to permit persons to whom the Software is
furnished to do so, subject to the following conditions:

The above copyright notice and this permission notice shall be included in all
copies or substantial portions of the Software.

THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
SOFTWARE.
<p align="right"><a href="#top">back to top</a></p>
