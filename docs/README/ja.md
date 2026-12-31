<p align="right">
  <a href="/docs/README/en.md">
  English
  </a>
  <span> | </span>
  <a href="/README.md">
  简体中文
  </a>
  <span> | </span>
  <a href="/docs/README/zh-tw.md">
  正體中文
  </a>
  <span> | </span>
  <strong>日本語</strong>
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
    <a href="#説明">
    説明
    </a>
    <span> | </span>
    <a href="#ダウンロード">
    ダウンロード
    </a>
    <span> | </span>
    <a href="#スクリーンショット">
    スクリーンショット
    </a>
    <span> | </span>
    <a href="#感謝">
    感謝
    </a>
    <span> | </span>
    <a href="#ライセンス">
    ライセンス
    </a>
  </h3>
</div>

# 説明

軽量で高性能な EhViewer のフォークです。**kaede** がメンテナンスしています。

[Material 3 Expressive](https://m3.material.io/) と[ダイナミックカラー](https://m3.material.io/styles/color/dynamic-color/overview)に対応しています。

- Material 3 Expressive、ダイナミックカラー、ライト・ダークテーマ、新しい Eh アダプティブアイコン。
- スマートフォンの4項目ボトムナビゲーション、タブレットの固定ナビゲーションレール、ホーム内タブのスワイプ切り替え。
- タブレット向け詳細画面、ダウンロード、履歴、2ペイン設定画面。固定比率の枠で表紙全体を表示。
- 閲覧中のシーク用サムネイル共有キャッシュ、左右両方向の見開き表示と自動ページ組み合わせ。
- 閲覧設定、検索、クイック検索、メニュー、ナビゲーションとパフォーマンスの改善。

# ダウンロード

このフォークは Default 版のみをビルドします。Android 8.0（API 26）以降、ARM64（`arm64-v8a`）に対応し、Android 17（API 37）および 16 KiB メモリページをサポートします。

<a href="https://github.com/xxz3312/EhViewer/releases">
<img alt="Get it on GitHub" src="https://github.com/FooIbar/EhViewer-art/blob/master/get-it-on-github.svg" width="200px"/>
</a>

[1.15.0 リリースノート](/docs/releases/1.15.0.md)

# スクリーンショット

以下は上流プロジェクトの参考スクリーンショットです。1.15.0 では UI を刷新したため、新しいスクリーンショットは準備中です。

![screenshots-01](https://github.com/FooIbar/EhViewer-art/blob/master/screenshots-01.webp)
![screenshots-02](https://github.com/FooIbar/EhViewer-art/blob/master/screenshots-02.webp)

# 感謝

[EhViewer / FooIbar](https://github.com/FooIbar/EhViewer) · [JHenTai](https://github.com/jiangtian616/JHenTai)

使用しているライブラリ

- [Arrow](https://arrow-kt.io/)
- [AOSP & AndroidX](https://source.android.com/)
- [Kotlin & KotlinX](https://kotlinlang.org/)
- [Material Icons](https://github.com/google/material-design-icons)
- [Ktor](https://ktor.io/)
- [Coil](https://coil-kt.github.io/coil/)
- [Compose Destinations](https://composedestinations.rafaelcosta.xyz/)
- [libarchive](https://www.libarchive.org/)

# ライセンス

    Copyright 2014-2019 Hippo Seven
    Copyright 2020-2022 NekoInverter
    Copyright 2022-2023 Tarsin Norbin
    Copyright 2023-2024 Foolbar

    EhViewer is free software: you can redistribute it and/or modify it under the terms of the GNU General Public License as published by the Free Software Foundation, either version 3 of the License, or (at your option) any later version.

    EhViewer is distributed in the hope that it will be useful, but WITHOUT ANY WARRANTY; without even the implied warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the GNU General Public License for more details.

    You should have received a copy of the GNU General Public License along with EhViewer. If not, see <https://www.gnu.org/licenses/>.
