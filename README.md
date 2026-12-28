# 淳记账 (ChunJiZhang)

一款原生 Android 本地记账 App，iOS 26 式液态玻璃（Liquid Glass）全 UI。

- **本地记账**：数据只存手机本地 SQLite，无网络权限，不上传、不联网
- 明细 / 分析 / 查询 / 资产四页：支出收入分类、账户、支出日历、构成占比、导出/导入同步文件
- 液态玻璃材质、iOS 式弹簧动画、长按抖动编辑与拖拽排序、滚轮咔嚓声+触感
- 23 套界面主题（含夜晚深蓝、加州落日、像素游戏、卡通贴纸），底部导航/分段胶囊可按住拖拽滑动，弹力放大胶囊实时变色
- 包名 `com.justin.jizhang`，minSdk 26，targetSdk 34，单文件 Java 实现（无 Gradle，`javac + d8 + aapt2` 手工构建）

## 更新日志

### v17.48（2026-12-28）

- 新增主题：纯净白 × 浅灰（柔化护眼）、夜晚 × 深蓝、加州落日 × 太平洋、像素游戏 × 街机霓虹、卡通贴纸 × 奶油泡泡，共 23 套
- 底部导航、查询「全部/支出/收入」、记一笔「支出/收入」改为按住即可拖拽滑动：弹力胶囊放大超出边框、弹簧追随与惯性落位，拖拽时颜色实时渐变
- 全套简约线条图标（分类/账户/底部导航/预算/日期时间），红包图标只留 ¥
- 资产账户长按抖动拖拽排序、深红 × 删除；账户月收支金额自动缩放完整显示
- 大量细节打磨：胶囊字体居中、上下间隔一致、边框不重叠、加号居中、深色主题提示字白色、日期标题单行完整显示

## 构建

需要 JDK 17 与 Android SDK build-tools 34。工具链路径可用环境变量 `ANDROID_TOOLS` 指定（默认 `~/workspace/tools`，内含 `jdk17/` 与 `android-sdk/`）。

```bash
export KEYSTORE_PASSWORD=你的签名密码
bash build.sh
```

首次构建会在本目录生成自己的 `jizhang.keystore`（请勿提交到 Git）。成品输出为 `chunjizhang.apk`；覆盖安装可保留本地数据，不要卸载重装。

> 注：图标 PNG 与滚轮音效 WAV 等二进制资源未随源码上传，构建前需自行在 `res/drawable-nodpi/`、`res/mipmap-*/`、`res/raw/` 下补齐同名文件（ic_launcher_full、ic_wechat、ic_alipay、wheel_tick 等）。

## 开发者

Swag-rizz-3301

## 第三方致谢

液态玻璃 AGSL 数学移植自 Kyant0/AndroidLiquidGlass（Apache License 2.0），详见 THIRD_PARTY_NOTICES.md。
