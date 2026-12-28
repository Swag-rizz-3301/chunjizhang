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

- **最新版 APK（v17.53）**：[jizhang-v1753.apk](https://github.com/Swag-rizz-3301/chunjizhang/releases/download/v17.53/jizhang-v1753.apk)
- 全部版本：[Releases](https://github.com/Swag-rizz-3301/chunjizhang/releases)

覆盖安装可保留本地数据，不要卸载重装。

### 更新日志

#### v17.55（2026-12-28）

- 修复界面颜色主题胶囊长按进入编辑模式后拖拽卡住、拖完一个拖不了第二个：可连续拖拽排序，顺序照常保存

#### v17.54（2026-12-28）

- 修复查询「全部/支出/收入」、记一笔「支出/收入」滑动时另外两个标签闪一下：标签颜色全程平滑渐变，松手落位不再跳变

#### v17.53（2026-12-28）

- 修复底部导航、查询「全部/支出/收入」、记一笔「支出/收入」长按拖拽滑动时感觉两次震动：滑到新格子只震一次，松手不额外震动，回弹过冲不重复震

#### v17.52（2026-12-28）

- 上述三处拖拽触感改为单次震动

#### v17.51（2026-12-28）

- 彩蛋弹窗文案改为 GitHub 账号名 Swag-rizz-3301（全部主题）

#### v17.50（2026-12-28）

- 查询页搜索框放大镜改为简约线条图标（全部主题）
- 资产页页脚开发者改为 GitHub 账号名 Swag-rizz-3301（全部主题）

#### v17.48（2026-12-28）

- 新增主题：纯净白 × 浅灰（柔化护眼）、夜晚 × 深蓝、加州落日 × 太平洋、像素游戏 × 街机霓虹、卡通贴纸 × 奶油泡泡，共 23 套
- 底部导航、查询「全部/支出/收入」、记一笔「支出/收入」改为按住即可拖拽滑动：弹力胶囊放大超出边框、弹簧追随与惯性落位，拖拽时颜色实时渐变
- 全套简约线条图标（分类/账户/底部导航/预算/日期时间），红包图标只留 ¥
- 资产账户长按抖动拖拽排序、深红 × 删除；账户月收支金额自动缩放完整显示
- 大量细节打磨：胶囊字体居中、上下间隔一致、边框不重叠、加号居中、深色主题提示字白色、日期标题单行完整显示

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

- **Latest APK (v17.53)**: [jizhang-v1753.apk](https://github.com/Swag-rizz-3301/chunjizhang/releases/download/v17.53/jizhang-v1753.apk)
- All versions: [Releases](https://github.com/Swag-rizz-3301/chunjizhang/releases)

Install over the existing app to keep local data — do not uninstall first.

### Changelog

#### v17.55 (2026-12-28)

- Fixed theme capsules in the Interface Colors dialog getting stuck in long-press edit mode — after dragging one, a second could not be dragged. Consecutive drag-to-reorder now works and the order is still saved

#### v17.54 (2026-12-28)

- Fixed the other two labels flashing while dragging the Search "All / Expense / Income" and record "Expense / Income" segments: label colors now blend smoothly throughout, with no jump on release

#### v17.53 (2026-12-28)

- Fixed the double-vibration feel when press-dragging the bottom navigation, the Search "All / Expense / Income" segment, and the record dialog's "Expense / Income" segment: one haptic tick per cell crossed, no extra tick on release, and no repeats from spring overshoot

#### v17.52 (2026-12-28)

- Drag haptics on the three controls above are now a single vibration

#### v17.51 (2026-12-28)

- Easter-egg dialog now shows the GitHub account name Swag-rizz-3301 (all themes)

#### v17.50 (2026-12-28)

- Search box magnifier on the Search tab is now a minimalist line icon (all themes)
- Developer credit in the Assets footer now shows the GitHub account name Swag-rizz-3301 (all themes)

#### v17.48 (2026-12-28)

- New themes: Pure White × Light Gray (softened, eye-friendly), Night × Deep Blue, California Sunset × Pacific, Pixel Game × Arcade Neon, and Cartoon Stickers × Cream Bubbles — 23 themes in total
- Bottom navigation, the Search "All / Expense / Income" segment, and the record dialog's "Expense / Income" segment now support press-and-drag: an elastic capsule that enlarges beyond its container, follows with spring physics, lands with inertia, and blends colors in real time while dragging
- A full set of minimalist line icons (categories / accounts / bottom navigation / budget / date & time); the red-packet icon keeps only the ¥ symbol
- Asset accounts support long-press jiggle drag-to-reorder and deep-red × deletion; monthly income/expense amounts auto-scale so they always display in full
- Extensive detail polish: centered capsule text, equal top/bottom spacing, non-overlapping borders, a perfectly centered ＋ button, white hint text on dark themes, and single-line date titles that never truncate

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
