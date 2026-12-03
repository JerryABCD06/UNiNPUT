# 文档索引

「UNiNPUT」（原 U+ 码点输入）是一个把 HTML 原型移植成的 Android 输入法（IME）：16 个十六进制键 + 退格 + 回车，
输入 1–6 位 Unicode 码点，回车落字。本目录是它的完整文档。

## 从哪里开始

| 你是 | 先看 | 再看 |
| --- | --- | --- |
| 想装来用 | [使用手册](usage.md) | [常见问题](usage.md#6-常见问题) |
| 想改代码 / 加功能 | [构建与移植](build-and-port.md) | [架构说明](architecture.md) |
| 想知道怎么实现的 | [架构说明](architecture.md) | [设计移植笔记](design-notes.md) |
| 想知道测过什么 | [验证记录](verification.md) | [变更记录](changelog.md) |
| 想对比原网页 | [设计移植笔记](design-notes.md) | [UI 自查](ui-audit.md) |

## 文档清单

- [usage.md](usage.md) —— 安装、启用、键位、输入示例、状态含义、FAQ、排查命令。
- [architecture.md](architecture.md) —— IME 生命周期、状态机、类职责、线程模型、Insets、绘制管线、扩展点、技术债。
- [build-and-port.md](build-and-port.md) —— 离线构建管线（aapt2/javac/d8/zipalign/apksigner）、签名与升级、改配色/尺寸/布局/键位的具体位置、移植到平板/折叠屏、构建故障排查、发布清单。
- [design-notes.md](design-notes.md) —— 原 HTML 到 Android 的逐项对照、尺寸换算、为什么删掉 SC/TC/HK/JP/KR、与原型的取舍。
- [verification.md](verification.md) —— 在 Android 17（API 37）环境下的 72 项验证（含代码路径测量）、截图索引、开发过程中修复的问题、环境噪声说明。
- [layout-edge-audit.md](layout-edge-audit.md) —— 极端比例、系统字体 metrics 的边界审计、已修复项与剩余风险。
- [../brand/README.md](../brand/README.md) —— 新 Logo 源文件、色值和 Android 图标层映射。
- [ui-audit.md](ui-audit.md) —— 原型与 1.2.0/1.3.0 的 UI 逐项对照：量化差异、内部一致性、刻意适配与实施记录。
- [changelog.md](changelog.md) —— 版本记录、已知限制、路线图。

## 项目速览

| 项目 | 值 |
| --- | --- |
| 包名 | `dev.codepoint.ime` |
| IME 组件 | `dev.codepoint.ime/.CodepointImeService` |
| 版本 | 2.8.0（versionCode 39）· 2026-11-30 当前 / Material You / 平面 FLAT 主题、AGT 字体键盘、方形键高、AOSP 咚咚声/自定义点按音效、音量条、全幅 Logo、安全区适配、小地球修复 |
| minSdk / targetSdk / compileSdk | 21 / 36 / 37（本机平台） |
| 语言 / 依赖 | Java 8 风格，无 AndroidX、无第三方库、无网络 |
| APK | `dist/codepoint-ime.apk`，约 462 KB（含字体），仅 `android.permission.VIBRATE` |
| 构建 | `tools/build.ps1`（离线，不需要 Gradle） |
| 逻辑测试 | `tools/test.ps1`（35 checks，纯 JVM） |

> 验证用的模拟器在完成后已关闭并清理；仓库不包含模拟器、AVD 或构建缓存。

## 截图

全部在 `docs/screenshots/`；README 顶部有缩略图，`verification.md` 里有每张图的用途。

- `01-settings.png` 设置页
- `02-keyboard.png` 键盘空状态
- `03-preview-cjk.png` `U+4F60 → 你`
- `08-invalid.png` `U+D800` 非法码点
- `14-key-pressed.png` 数字键按下
- `16-landscape.png` 横屏 8×2
- `17-invisible.png` `U+0020` 不可见字符
- `20-search-result.png` 在系统「设置」搜索框里实际落字
- `21-dark-app.png` 深色应用背景下的不透明验证
- `22-three-button.png` 3 键导航下的不透明验证
- `23-settings-button-pressed.png` 设置页按钮的按下态（1.2.0）
- `24-preview-faithful.png` 忠实预览条（1.3.0）
- `25-keyboard-tall.png` 键区高度：高（1.3.0）
- `26-code-padding.png` 编码补全与前导零（1.3.2）
- `27-invisible-name.png` 不可见字符短名（ZWSP，1.3.3）
- `28-dark-settings.png` 深色设置与主题三档（1.4.0）
- `29-dark-keyboard.png` 深色键盘与预览条（1.4.0）
- `30-app-icon.png` 新自适应图标启动画面（1.5.0）
- `31-monochrome-icon.png` Android 13 单色主题图标预览（1.5.0）
- `32-material-settings.png` Material You 浅色设置（2.0.0）
- `33-material-keyboard.png` Material You 浅色键盘（2.0.0）
- `34-material-dark-settings.png` Material You 深色设置（2.0.0）
- `35-material-dark-keyboard.png` Material You 深色键盘（2.0.0）
- `36-flat-settings.png` 平面 FLAT 浅色设置（2.1.0）
- `37-flat-keyboard.png` 平面 FLAT 浅色键盘（2.1.0）
- `38-flat-dark-settings.png` 平面 FLAT 深色设置（2.1.0）
- `39-flat-dark-keyboard.png` 平面 FLAT 深色键盘（2.1.0）
- `40-feedback-settings.png` 按键震动与 AOSP 咚咚声/自定义音效设置（2.5.0）
- `41-safe-area-keyboard.png` 底部安全区留白（2.2.2，图为 2.3.0 Flat）
- `42-square-keyboard.png` 方形键高键盘（2.4.0）
- `43-square-settings.png` 方形键高设置（2.4.0）

## 约定

- 文档用中文，代码标识符与命令保持英文。
- 相对路径以项目根目录（`codepoint-ime/`）为基准。
- 截图由模拟器 `screencap` 生成，设备为 1080×2400 / 420dpi，未做二次美化。
