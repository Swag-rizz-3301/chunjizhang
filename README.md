# 淳记账 (ChunJiZhang)

[中文](#中文) | [English](#english)

[![Latest release](https://img.shields.io/github/v/release/Swag-rizz-3301/chunjizhang)](https://github.com/Swag-rizz-3301/chunjizhang/releases/latest)
[![Downloads](https://img.shields.io/github/downloads/Swag-rizz-3301/chunjizhang/total)](https://github.com/Swag-rizz-3301/chunjizhang/releases)
[![License: GPL v3](https://img.shields.io/badge/License-GPLv3-blue.svg)](LICENSE)
[![Platform](https://img.shields.io/badge/Platform-Android%208.0%2B-green.svg)](https://github.com/Swag-rizz-3301/chunjizhang/releases/latest)

## 中文

一款原生 Android 本地记账 App，iOS 26 式液态玻璃（Liquid Glass）全 UI。

- **本地记账**：数据只存手机本地 SQLite，无网络权限，不上传、不联网
- 明细 / 分析 / 查询 / 资产四页：支出收入分类、账户、支出日历、构成占比、导出/导入同步文件
- 液态玻璃材质、iOS 式弹簧动画、长按抖动编辑与拖拽排序、滚轮咔嚓声+触感
- 23 套界面主题（含夜晚深蓝、加州落日、像素游戏、卡通贴纸），底部导航/分段胶囊可按住拖拽滑动，弹力放大胶囊实时变色
- 包名 `com.justin.jizhang`，minSdk 26，targetSdk 34，单文件 Java 实现（无 Gradle，`javac + d8 + aapt2` 手工构建）

### 下载

- **最新版 APK（v17.106）**：[jizhang-v17106.apk](https://github.com/Swag-rizz-3301/chunjizhang/releases/download/v17.106/jizhang-v17106.apk)
- 全部版本：[Releases](https://github.com/Swag-rizz-3301/chunjizhang/releases)

覆盖安装可保留本地数据，不要卸载重装。

### 更新日志

#### v17.106（2026-12-29）

- 液态玻璃按 Kyant0/AndroidLiquidGlass 的效果链升级：vibrancy → blur → lens，加入解析式背景闭式高斯模糊
- 套用上游 catalog 的 blur/lens 参数与 Highlight 高光公式，放大胶囊按压时加入 InnerShadow 内阴影
- 未直接引入 Compose 库，未恢复真实背景采样，避免滚动频闪与延迟；原有图标、胶囊等距白轮廓与功能保持不变
### 构建

需要 JDK 17 与 Android SDK build-tools 34。工具链路径可用环境变量 `ANDROID_TOOLS` 指定（默认 `~/workspace/tools`，内含 `jdk17/` 与 `android-sdk/`）。

```bash
export KEYSTORE_PASSWORD=你的签名密码
bash build.sh
```

首次构建会在本目录生成自己的 `jizhang.keystore`（请勿提交到 Git）。成品输出为 `chunjizhang.apk`；覆盖安装可保留本地数据，不要卸载重装。

> 注：图标 PNG 与滚轮音效 WAV 等二进制资源未随源码上传，构建前需自行在 `res/drawable-nodpi/`、`res/mipmap-*/`、`res/raw/` 下补齐同名文件（ic_launcher_full、ic_wechat、ic_alipay、wheel_tick 等）。

### 开发者

Swag-rizz-3301

### 第三方致谢

液态玻璃 AGSL 数学移植自 Kyant0/AndroidLiquidGlass（Apache License 2.0），详见 THIRD_PARTY_NOTICES.md。

### 许可证

Copyright (C) 2026 Swag-rizz-3301

本项目采用 [GNU General Public License v3.0 or later](LICENSE)（GPL-3.0-or-later）开源。你可以使用、修改和分发本项目，但分发修改版或衍生作品时，必须以相同许可证公开源代码。

---

## English

A native Android bookkeeping app with a full iOS 26-style Liquid Glass UI. All data stays on your phone.

- **Local-first bookkeeping**: data is stored only in on-device SQLite. The app has no network permission — nothing is uploaded, ever.
- Four tabs — Details / Analysis / Search / Assets: expense & income categories, accounts, a spending calendar, composition breakdowns, and export/import sync files
- Liquid Glass materials, iOS-style spring animations, long-press jiggle editing with drag-to-reorder, and picker wheels with click sounds and haptics
- 23 interface themes (including Night Deep Blue, California Sunset, Pixel Game, and Cartoon Stickers); the bottom navigation and segmented capsules can be pressed and dragged, with an elastic enlarged capsule that changes color in real time
- Package `com.justin.jizhang`, minSdk 26, targetSdk 34, single-file Java implementation (no Gradle — hand-built with `javac + d8 + aapt2`)

### Download

- **Latest APK (v17.106)**: [jizhang-v17106.apk](https://github.com/Swag-rizz-3301/chunjizhang/releases/download/v17.106/jizhang-v17106.apk)
- All versions: [Releases](https://github.com/Swag-rizz-3301/chunjizhang/releases)

Install over the existing app to keep local data — do not uninstall first.

### Changelog

#### v17.106 (2026-12-29)

- Liquid Glass upgraded following Kyant0/AndroidLiquidGlass: vibrancy → blur → lens, with a closed-form Gaussian blur over the analytic backdrop
- Upstream catalog blur/lens parameters and Highlight formula; enlarged capsules gain a press InnerShadow
- The Compose library itself is not included and real backdrop sampling is not restored, avoiding scroll flicker and lag; existing icons, equal-spaced white-outlined capsules, and features are unchanged
### Building

Requires JDK 17 and Android SDK build-tools 34. The toolchain path can be set with the `ANDROID_TOOLS` environment variable (default `~/workspace/tools`, containing `jdk17/` and `android-sdk/`).

```bash
export KEYSTORE_PASSWORD=your-signing-password
bash build.sh
```

The first build generates your own `jizhang.keystore` in this directory (do not commit it to Git). The output is `chunjizhang.apk`; install it over the existing app to keep local data — do not uninstall first.

> Note: binary assets such as icon PNGs and the wheel-click WAV are not included in this repository. Before building, supply files with the same names under `res/drawable-nodpi/`, `res/mipmap-*/`, and `res/raw/` (ic_launcher_full, ic_wechat, ic_alipay, wheel_tick, etc.).

### Developer

Swag-rizz-3301

### Third-party credits

The Liquid Glass AGSL mathematics is ported from Kyant0/AndroidLiquidGlass (Apache License 2.0). See THIRD_PARTY_NOTICES.md for details.

### License

Copyright (C) 2026 Swag-rizz-3301

This project is open-sourced under the [GNU General Public License v3.0 or later](LICENSE) (GPL-3.0-or-later). You may use, modify, and distribute it, but if you distribute a modified or derivative work, you must make its source code available under the same license.
