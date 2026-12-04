[English](README.md) · [简体中文](README.zh-CN.md)

# UNiNPUT · Android 输入法

> **地表理论最强输入法**，真·零重码，可以输入任何字符，且输入生僻字时，可以有与输入常用字时同样的高速。

> **是否厌烦了您的输入数据被大公司窃取？**本输入法回归最本源的机械输入，用您的手机直接听得懂的方式不经任何候选匹配且完全离线地与您的手机交流！隐私癖的究极解决方案！

一个真正的 Android Unicode 码点输入法：敲 1–6 位十六进制码点，预览 Android
实际渲染的字符，回车落字。没有候选词、没有联想、不联网。

**当前版本 1.0.0** · 包名 `dev.oparlth.uninput` · minSdk 21 · targetSdk 36
· MIT · [GitHub Releases](https://github.com/JerryABCD06/UNiNPUT/releases/latest)

| 设置页 | U+4F60 → 你 | 立体主题 |
| --- | --- | --- |
| ![设置页](docs/screenshots/01-settings.png) | ![预览](docs/screenshots/03-preview-cjk.png) | ![立体主题](docs/screenshots/48-current-icons.png) |

| 四套主题 | Material 莫奈 | 制作者页 |
| --- | --- | --- |
| ![四套主题](docs/screenshots/49-theme-styles.png) | ![Material 莫奈](docs/screenshots/50-material-monet.png) | ![制作者页](docs/screenshots/62-credits.png) |

## 它是什么

- **真输入法**：`InputMethodService` + `commitText()`，不是网页套壳，也不是候选词键盘。
- 16 个十六进制键、退格、回车；竖屏 4×4，横屏自动变成 8×2。
- 深色预览条显示码点和 Android 实际渲染的字形（含彩色 emoji）；非法码点与不可见字符有独立状态。
- 长按退格连续删除；可选的长按重复音效与震动节拍同步。
- 只申请 `android.permission.VIBRATE`，无网络、无剪贴板、不记录输入。内置字体，APK 约 482 KB。
- 构建完全离线：`aapt2 → javac → d8 → zip → zipalign → apksigner`。

## 功能

- **四套主题**：立体、Material You 蓝、Material 莫奈、平面。
  - 立体保留暖纸/墨色键帽和硬阴影。
  - Material You 蓝使用固定的 Material 3 蓝色板。
  - Material 莫奈在 Android 12+ 读取系统 `system_accent*` / `system_neutral*` 动态色。
  - 平面使用内置 Abstract Geometric Typeface 和描边键帽。
- **外观**：紧凑/忠实预览条、紧凑/标准/高/方形键高、柔和阴影、按压动画、深色模式和安全区。
- **输入反馈**：震动、点按音效（关 / AOSP 咚咚声 / 自定义音频）、音量条，以及可选的退格长按重复音效。
- **入口**：点按预览左侧 Logo／齿轮打开设置；可切换为齿轮；可隐藏桌面图标，不影响 IME 和设置页。
- **语言**：英文 / 简体中文；Android 13+ 跟随系统或应用单独语言。
- **制作者页**：作者、MIT 许可和完整第三方许可说明。

## 安装

从 [Releases](https://github.com/JerryABCD06/UNiNPUT/releases/latest) 下载签名 APK，
然后在系统设置中启用 UNiNPUT：

```powershell
adb install -r UNiNPUT-1.0.0.apk
adb shell ime enable dev.oparlth.uninput/.CodepointImeService
adb shell ime set dev.oparlth.uninput/.CodepointImeService
```

也可以打开「UNiNPUT」应用，依次点 **01 启用键盘 → 02 选择键盘**，然后在测试框里试打。

> Android 在应用更新后可能重置默认输入法；升级后重新选择 UNiNPUT，或再次执行 `ime set`。

## 用法

| 操作 | 码点缓冲为空 | 码点缓冲非空 |
| --- | --- | --- |
| `0–9 A–F` | 追加一位（最多 6 位；第 7 位会清空缓冲并闪橙框） | 同上 |
| 回车 | 换行，或触发应用的搜索 / 发送 / 完成 | 校验并提交字符；非法码点清空缓冲 |
| 退格 | 删除光标左侧字符（长按连续删除） | 删除一位 |
| 点按预览左侧 Logo／齿轮 | 打开设置页 | 同左 |

- 支持 `U+0000 — U+10FFFF`，拒绝代理区间 `D800–DFFF`。
- 空格、控制符、组合符、BOM 等不可见字符用点阵或英文短名显示。
- 码点直接写入光标处，不改变输入框里的其他文本和选区。
- 预览条里的六个空位提示六位上限。

## 构建

需要 JDK 17+ 和 Android SDK（`build-tools` + 任一 `platforms/android-*/android.jar`）。
不需要 Gradle、Android Studio 或网络。

```powershell
pwsh -File tools\build.ps1 `
  -KeystorePath <release.jks> `
  -KeystorePassword <password> `
  -KeyAlias uninput `
  -KeyPassword <password>

pwsh -File tools\test.ps1
```

产物是 `dist/uninput.apk`。生产 keystore 不进入仓库，也不进入 Release 源码包。

## 项目结构

```text
app/src/main/
├─ AndroidManifest.xml
├─ java/dev/oparlth/uninput/
│  ├─ CodepointImeService.java
│  ├─ SettingsActivity.java
│  ├─ CreditsActivity.java
│  ├─ core/                 码点解析与输入状态
│  └─ ui/                   键盘、主题、预览、键帽、音效
├─ assets/fonts/            内置字体
├─ assets/licenses/         第三方许可
└─ res/                     资源
tools/                      离线构建、安装、测试、APK 校验
docs/                       中文实现与验证文档
brand/                      Logo 与字体源文件
prototype/                  原始 HTML 原型快照
```

## 文档

详细文档目前以中文为主：

- [使用手册](docs/usage.md)
- [架构说明](docs/architecture.md)
- [构建与移植](docs/build-and-port.md)
- [设计对照](docs/design-notes.md)
- [验证记录](docs/verification.md)
- [版本记录](docs/changelog.md)

## 安全与隐私

- 仅声明 `android.permission.VIBRATE`，没有网络、存储、剪贴板或输入记录权限。
- 文本只通过 `InputConnection` 写给当前输入框。
- 偏好保存在应用私有 `SharedPreferences`；自定义音频经系统文件选择器复制到应用私有目录。
- 没有反射、动态加载或 WebView。

## 许可

UNiNPUT 以 [MIT License](LICENSE) 发布。

内置的 Abstract Geometric Typeface 是作者自有资产，随 UNiNPUT 分发；其许可说明目前为占位文件：
`app/src/main/assets/licenses/AbstractGeometricTypeface-NOTICE.txt`。
AOSP 音频、Cascadia Mono、Material Icons 各自适用单独条款，详见
[THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md)。
