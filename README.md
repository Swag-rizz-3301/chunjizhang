# 淳记账 (ChunJiZhang)

一款原生 Android 本地记账 App，iOS 26 式液态玻璃（Liquid Glass）全 UI。

- **本地记账**：数据只存手机本地 SQLite，无网络权限，不上传、不联网
- 明细 / 分析 / 查询 / 资产四页：支出收入分类、账户、支出日历、构成占比、导出/导入同步文件
- 液态玻璃材质、iOS 式弹簧动画、长按抖动编辑与拖拽排序、滚轮咔嚓声+触感
- 包名 `com.justin.jizhang`，minSdk 26，targetSdk 34，单文件 Java 实现（无 Gradle，`javac + d8 + aapt2` 手工构建）

## 构建

需要 JDK 17 与 Android SDK build-tools 34。工具链路径可用环境变量 `ANDROID_TOOLS` 指定（默认 `~/workspace/tools`，内含 `jdk17/` 与 `android-sdk/`）。

```bash
export KEYSTORE_PASSWORD=你的签名密码
bash build.sh
```

首次构建会在本目录生成自己的 `jizhang.keystore`（请勿提交到 Git）。成品输出为 `chunjizhang.apk`；覆盖安装可保留本地数据，不要卸载重装。

> 注：图标 PNG 与滚轮音效 WAV 等二进制资源未随源码上传，构建前需自行在 `res/drawable-nodpi/`、`res/mipmap-*/`、`res/raw/` 下补齐同名文件（ic_launcher_full、ic_wechat、ic_alipay、wheel_tick 等）。

## 开发者

张子淳 (Justin) 与 Muse 一起开发。

## 第三方致谢

液态玻璃 AGSL 数学移植自 Kyant0/AndroidLiquidGlass（Apache License 2.0），详见 THIRD_PARTY_NOTICES.md。
