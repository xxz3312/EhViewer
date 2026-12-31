<p align="right">
  <strong>English</strong>
  <span> | </span>
  <a href="/README.md">
  简体中文
  </a>
  <span> | </span>
  <a href="/docs/README/zh-tw.md">
  正體中文
  </a>
  <span> | </span>
  <a href="/docs/README/ja.md">
  日本語
  </a>
</p>

<h1 align="center">
  <img src="/docs/README/launcher_icon-web.svg" width="200" alt="EhViewer">
  <br>EhViewer<br>
</h1>

<p align="center">
  <a href="https://github.com/xxz3312/EhViewer/actions/workflows/ci.yml">
    <img src="https://github.com/xxz3312/EhViewer/actions/workflows/ci.yml/badge.svg" alt="Github Actions">
  </a>
  <a href="/LICENSE">
    <img src="https://img.shields.io/badge/license-GPL--3.0-blue" alt="LICENSE">
  </a>
  <a href="https://github.com/xxz3312/EhViewer/releases">
    <img src="https://img.shields.io/badge/release-1.15.0-blue" alt="Release">
  </a>
  <a href="https://github.com/xxz3312/EhViewer/issues">
    <img src="https://img.shields.io/badge/issues-GitHub-blue" alt="Issues">
  </a>
</p>

<div align="center">
  <h3>
    <a href="#description">
    Description
    </a>
    <span> | </span>
    <a href="#download">
    Download
    </a>
    <span> | </span>
    <a href="#screenshot">
    Screenshot
    </a>
    <span> | </span>
    <a href="#thanks">
    Thanks
    </a>
    <span> | </span>
    <a href="#license">
    License
    </a>
  </h3>
</div>

# Description

A modern EhViewer fork dedicated to high performance, maintained by **kaede**.

with [Material 3 Expressive](https://m3.material.io/) and [Dynamic Color](https://m3.material.io/styles/color/dynamic-color/overview) support.

- Material 3 Expressive, dynamic color, light/dark themes and a new adaptive themed launcher icon.
- Four primary destinations; bottom navigation on phones and a fixed navigation rail on tablets. Swipe between Home, Subscriptions, Popular, Toplists and History.
- Adaptive tablet gallery details, downloads, history and two-pane settings; complete covers in fixed-size frames.
- Shared thumbnail previews when seeking in the reader; left-to-right and right-to-left book-style double-page reading with automatic spread handling.
- Reader settings, search, quick search, menus, navigation and performance refinements.

# Download

This fork builds the Default variant only: Android 8.0 (API 26) or later, ARM64 (`arm64-v8a`), targeting Android 17 (API 37) with 16 KiB page-size support.

<a href="https://github.com/xxz3312/EhViewer/releases">
<img alt="Get it on GitHub" src="https://github.com/FooIbar/EhViewer-art/blob/master/get-it-on-github.svg" width="200px"/>
</a>

[1.15.0 Release notes](/docs/releases/1.15.0.md)

## Build

Use JDK 21, Android SDK 37, the NDK/CMake versions configured by the project and the Rust ARM64 Android target. Run:

```sh
./gradlew :app:prepareLibraryDefinitionsDefaultRelease --rerun
./gradlew assembleDefaultRelease
./gradlew spotlessCheck lintDefaultRelease
```

The APK is located at `app/build/outputs/apk/default/release/app-default-release.apk`. To regenerate the baseline profile, connect an ARM64 Android device and run `./gradlew generateBaselineProfile`. The release workflow checks 16 KiB alignment and APK signing before publishing.

# Screenshot

Original upstream screenshots for reference. The 1.15.0 interface has been redesigned; updated screenshots are pending.

![screenshots-01](https://github.com/FooIbar/EhViewer-art/blob/master/screenshots-01.webp)
![screenshots-02](https://github.com/FooIbar/EhViewer-art/blob/master/screenshots-02.webp)

# Thanks

[EhViewer / FooIbar](https://github.com/FooIbar/EhViewer) · [JHenTai](https://github.com/jiangtian616/JHenTai)

Here is the libraries

- [Arrow](https://arrow-kt.io/)
- [AOSP & AndroidX](https://source.android.com/)
- [Kotlin & KotlinX](https://kotlinlang.org/)
- [Material Icons](https://github.com/google/material-design-icons)
- [Ktor](https://ktor.io/)
- [Coil](https://coil-kt.github.io/coil/)
- [Compose Destinations](https://composedestinations.rafaelcosta.xyz/)
- [libarchive](https://www.libarchive.org/)

# License

    Copyright 2014-2019 Hippo Seven
    Copyright 2020-2022 NekoInverter
    Copyright 2022-2023 Tarsin Norbin
    Copyright 2023-2024 Foolbar

    EhViewer is free software: you can redistribute it and/or modify it under the terms of the GNU General Public License as published by the Free Software Foundation, either version 3 of the License, or (at your option) any later version.

    EhViewer is distributed in the hope that it will be useful, but WITHOUT ANY WARRANTY; without even the implied warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the GNU General Public License for more details.

    You should have received a copy of the GNU General Public License along with EhViewer. If not, see <https://www.gnu.org/licenses/>.
