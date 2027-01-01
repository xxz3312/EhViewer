<p align="right">
  <a href="/docs/README/en.md">
  English
  </a>
  <span> | </span>
  <strong>简体中文</strong>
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
    <img src="https://img.shields.io/badge/release-1.15.1-blue" alt="Release">
  </a>
  <a href="https://github.com/xxz3312/EhViewer/issues">
    <img src="https://img.shields.io/badge/issues-GitHub-blue" alt="Issues">
  </a>
</p>

<div align="center">
  <h3>
    <a href="#描述">
    描述
    </a>
    <span> | </span>
    <a href="#下载">
    下载
    </a>
    <span> | </span>
    <a href="#截图">
    截图
    </a>
    <span> | </span>
    <a href="#感谢">
    感谢
    </a>
    <span> | </span>
    <a href="#许可证">
    许可证
    </a>
  </h3>
</div>

# 描述

致力于高性能的现代 EhViewer 分支，由 **kaede** 维护。

已适配 [Material 3 Expressive](https://m3.material.io/) 及其[动态取色系统](https://m3.material.io/styles/color/dynamic-color/overview)。

- M3 Expressive 界面，支持系统动态取色、深浅色模式及新款 Eh 自适应主题图标。
- 手机四项底栏、平板固定侧栏；主页、订阅、热门、排行、历史支持滑动切换。
- 平板画廊详情、下载、历史与双栏设置自适应布局，固定比例封面框完整显示图片。
- 阅读进度条提供共享缓存的缩略图预览，新增左右两种方向的书本式双页阅读和自动合页。
- 优化阅读设置、搜索、快速搜索、弹出菜单、导航交互和性能。

# 下载

本分支仅构建标准版：Android 8.0（API 26）及以上，64 位 ARM（`arm64-v8a`），适配 Android 17（API 37）及 16 KiB 内存页。

<a href="https://github.com/xxz3312/EhViewer/releases">
<img alt="Get it on GitHub" src="https://github.com/FooIbar/EhViewer-art/blob/master/get-it-on-github.svg" width="200px"/>
</a>

[1.15.1 更新说明](/docs/releases/1.15.1.md) · [1.15.0 更新说明](/docs/releases/1.15.0.md)

## 编译

使用 JDK 21、Android SDK 37、项目配置的 NDK/CMake 以及 Rust ARM64 Android target：

```sh
./gradlew :app:prepareLibraryDefinitionsDefaultRelease --rerun
./gradlew assembleDefaultRelease
./gradlew spotlessCheck lintDefaultRelease
```

APK 输出于 `app/build/outputs/apk/default/release/app-default-release.apk`。如需重新生成基准配置文件，请连接 ARM64 Android 设备并运行 `./gradlew generateBaselineProfile`。正式发布前自动验证 16 KiB 对齐和 APK 签名。

# 截图

以下为原项目的历史截图，仅供参考。1.15.0 已重新设计界面，新版截图待更新。

![screenshots-01](https://github.com/FooIbar/EhViewer-art/blob/master/screenshots-01.webp)
![screenshots-02](https://github.com/FooIbar/EhViewer-art/blob/master/screenshots-02.webp)

# 感谢

[EhViewer / FooIbar](https://github.com/FooIbar/EhViewer) · [JHenTai](https://github.com/jiangtian616/JHenTai)

本项目受到了诸多开源项目的帮助

- [Arrow](https://arrow-kt.io/)
- [AOSP & AndroidX](https://source.android.com/)
- [Kotlin & KotlinX](https://kotlinlang.org/)
- [Material Icons](https://github.com/google/material-design-icons)
- [Ktor](https://ktor.io/)
- [Coil](https://coil-kt.github.io/coil/)
- [Compose Destinations](https://composedestinations.rafaelcosta.xyz/)
- [libarchive](https://www.libarchive.org/)

# 许可证

    Copyright 2014-2019 Hippo Seven
    Copyright 2020-2022 NekoInverter
    Copyright 2022-2023 Tarsin Norbin
    Copyright 2023-2024 Foolbar

    EhViewer is free software: you can redistribute it and/or modify it under the terms of the GNU General Public License as published by the Free Software Foundation, either version 3 of the License, or (at your option) any later version.

    EhViewer is distributed in the hope that it will be useful, but WITHOUT ANY WARRANTY; without even the implied warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the GNU General Public License for more details.

    You should have received a copy of the GNU General Public License along with EhViewer. If not, see <https://www.gnu.org/licenses/>.
