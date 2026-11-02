<img src="https://plugins.jetbrains.com/files/12693/65249/icon/pluginIcon_dark.svg" height="100" alt="Plugin's icon"/>

# Flutter Suite

[![Build](https://github.com/mengporly-git/flutter_suite/actions/workflows/build.yml/badge.svg)](https://github.com/mengporly-git/flutter_suite/actions/workflows/build.yml)

<!-- Plugin description -->

**Flutter Suite** is a community-maintained fork of [Flutter Enhancement Suite](https://github.com/marius-h/flutter_enhancement_suite), originally created by Marius Höfler. This fork is maintained by Mengpor Ly and updates the plugin for IntelliJ IDEA and Android Studio 2026.

Source code is available in the [Flutter Suite repository](https://github.com/mengporly-git/flutter_suite). Each plugin archive also includes its corresponding source and build files in `META-INF/flutter-suite-source.zip` inside the plugin JAR. Licensed under GPL-3.0; the original copyright and attribution are retained.

Simplify pubspec.yaml management, auto-complete pub packages & view package's changelogs, and documentation. Boost your workflow with editor features like parameter name and variable type hints, widget creation & extraction, snippets, and icon previews. 
<p>
Download now to enhance your Flutter development experience!
<p>

## pubspec.yaml Features

<h3>Autocomplete Pub Packages</h3>
<p>When you're adding a new package to your pubspec.yaml file, the plugin will figure out what you're looking for. When pressing enter the package with its current version number will appear magically!</p>
<p>To help you with choosing a pub package or plugin, the number of likes will be shown behind them. If the plugin is a <i>"Flutter Favorite"</i>, the thumbs up icon is highlighted.</p>
<p>
<img src="https://i.imgur.com/cS4TpVg.png" width="400" alt="Autocomplete pub packages screenshot"/>
<p>

<h3>Update Pub Packages</h3>
<p>Whenever there's a new version available for a package, it will tell you. Just press <code>alt+⮐</code> or <code>⌥+⮐</code> and choose <em>"Update package"</em>.</p>
<p>
<img src="https://i.imgur.com/a1AgcP3.png" width="400" alt="Update pub packages screenshot"/>
<p>

<h3>View Pub Package's Documentation</h3>
<p>Just hover over the package's name in the pubspec.yaml - it's as easy as that!</p>
<p>
<img src="https://i.imgur.com/gvbceOC.png" width="400" alt="View package's documentation screenshot"/>
<p>

<h3>View Pub Package's Changelog</h3>
<p>You want to update a package but don't know what has changed in the meantime?</p>
<p>No problem! Just hover over its version number to view the changelog.</p>
<p>
<img src="https://i.imgur.com/1k40iSC.png" width="400" alt="View package's changelog screenshot"/>
<p>

<h3>Open a package's page on pub.dev</h3>
<p>No more need to copy a package's name and pasting it into the searchbar on pub.dev!</p>
<p>No you can just get there by pressing <code>ctrl+B</code> or <code>⌘+B</code> while the cursor is on the package's name.</p>
<p>

## Editor Features

<h3>Parameter and Variable Type Hints</h3>
<p>These hints are provided by Dart plugin 510 or newer with Dart SDK 3.14 or newer. Enable them under <i>Editor | Inlay Hints | Dart</i>. Flutter Suite uses the built-in providers to avoid duplicate hints and obsolete analysis-server APIs.</p>
<p>

<h3>Insights of Usages, Implementations and Code Contributors</h3>
<p>Gain visibility into the frequency of usage for your classes, functions, and variables within your codebase and track code contributors effortlessly for VCS-enabled projects.</p>
<p>
<img src="https://i.imgur.com/8dADwDK.png" width="400" alt="See insights of usages and code contributors"/>
<img src="https://i.imgur.com/hSEKvXH.png" width="400" alt="See insights of usages and code contributors"/>
<p>

<h3>Quickly make classes, functions and variables private or public</h3>
<p>For all of you who got tired pressing <code>⇧+F6</code> and adding or removing the underscore: You're finally redeemed!</p>
<p>Just use <code>alt+⮐</code> or <code>⌥+⮐</code> to make it private or public.</p>
<img src="https://i.imgur.com/kfvT5FT.png" width="400" alt="Quickly make classes, functions and variables private or public"/>
<p>

<h3>Extract widgets to a new file</h3>
<p>Just use <code>ctrl+alt+E</code> or <code>⌘+⌥+⮐</code> to extract the widget to a new file.</p>
<p>

<h3>Generate Widgets</h3>
<p>When creating a new file, choose the <em>"New Flutter Widget"</em> option.
Enter the name for your widget and select its type.</p>
<p>
<img src="https://i.imgur.com/FKQtOVa.png" width="400" alt="Generate widgets screenshot"/>
<p>

<h3>Easily navigate around</h3>
<p>Shows breadcrumbs in your editor to easily navigate through Dart files.</p>
<p>
<img src="https://i.imgur.com/fN1TVOo.png" width="400" alt="Dart breadcrumb navigation support"/>
<p>

<h3>Dart & Flutter Code Snippets</h3>
A bunch of snippets/LiveTemplates for quicker coding. Use <code>ctrl+Q</code> or <code>F1</code> when hovering over a snippet to get a preview of it.<br>
<ul>
    <li>Dart snippets (<a href="https://github.com/marius-h/flutter_enhancement_suite/blob/master/SNIPPETS.md#dart-code-snippets">Show snippets</a>)</li>
    <li>Flutter snippets (<a href="https://github.com/marius-h/flutter_enhancement_suite/blob/master/SNIPPETS.md#flutter-widget-snippets">Show snippets</a>)</li>
    <li>Flutter Hooks snippets (<a href="https://github.com/marius-h/flutter_enhancement_suite/blob/master/SNIPPETS.md#flutter-hooks-snippets">Show snippets</a>)</li>
</ul>
<p>

<h3>Icon Previews</h3>
<p>Preview icons from different icon packs in the sidebar.<br>

> <strong>Please note:</strong> This requires you to add the package <a href="https://pub.dev/packages/flutter_vector_icons">flutter_vector_icons</a> to your pub dependencies. The only compatible iconpacks for now are FontAwesome, Ionicons and MaterialCommunityIcons.</p>
<p>
<img src="https://i.imgur.com/JB9MkjA.png" width="400" alt="Icon previews screenshot"/>
<p>

<!-- Plugin description end -->

## Compatibility

Flutter Suite 1.8 requires IntelliJ Platform build 261 or newer (IntelliJ IDEA 2026.1+ and Android Studio based on that platform), with the Flutter, Dart, and YAML plugins enabled. Flutter Suite uses its own plugin ID (`com.mengporly.flutter_suite`) and is distributed separately from Flutter Enhancement Suite. Disable or uninstall Flutter Enhancement Suite before enabling this fork to avoid duplicate editor extensions.

## :arrow_down:&nbsp;How to install?

For a locally built release, open _Settings | Plugins_, use the gear menu's _Install Plugin from Disk…_, and select `build/distributions/flutter-suite-1.8.0.zip`. Restart the IDE if prompted.

Once the release is published, you can install it from IntelliJ IDEA or Android Studio:

1. Open _Preferences_
2. Choose _Plugins_
3. Select the _Marketplace_ tab
4. Search for **Flutter Suite**
5. Click on _install_

## :card_file_box:&nbsp;How can I contribute to this plugin?

* Create a [bug report](https://github.com/mengporly-git/flutter_suite/issues/new?assignees=&labels=bug&template=i-encountered-a-bug-while-using-the-plugin.md&title=) when accounting a bug
* Create a [feature request](https://github.com/mengporly-git/flutter_suite/issues/new?assignees=&labels=enhancement&template=i-d-like-to-request-a-feature.md&title=)
* Open up a [pull request](https://github.com/mengporly-git/flutter_suite/pulls)

## Building and verifying

Use JDK 21 and the Gradle wrapper:

```sh
./gradlew check buildPlugin
./gradlew verifyPlugin
```

The default SDK is IntelliJ IDEA 2026.1.3. Plugin Verifier checks IntelliJ IDEA 2026.1.3 and 2026.2.3. To check installed IDEs instead, pass `-PverificationLocalPath="/path/to/Android Studio.app"` (or comma-separated IDE paths).

To build against a local IDE and its installed Flutter/Dart plugins, pass `-PplatformLocalPath="/path/to/Android Studio.app"` and `-PplatformLocalPlugins="/path/to/plugins/Dart,/path/to/plugins/flutter-intellij"`. For a 2026.2 SDK, run Gradle with JDK 25 and add `-PjavaVersion=25`; the plugin still emits Java 21 bytecode for the 2026.1 baseline.
