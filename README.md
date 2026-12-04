# UNiNPUT · Android 输入法

把 `Index (2).html`（新版即 `UNiNPUT.html`）里的「16 键 Unicode 码点输入法」移植成了一个**真正的 Android IME**：
安装后可以在任何应用的输入框里唤出，敲 1–6 位十六进制码点，回车落字。

当前版本 **1.0.0**：内置页面同款 Cascadia Mono；预览条可选紧凑/忠实；键区高度支持紧凑 / 标准 / 高 / 方形；编码区右对齐并自动补全前导零；外圈柔和阴影可开关；深色模式可跟随系统 / 浅色 / 深色；按压动画可跟随系统 / 开 / 关；设置页、键盘和图标使用新 U+ Logo；主题风格支持立体 / Material You 蓝 / Material 莫奈 / 平面 FLAT；Flat 使用内嵌 Abstract Geometric Typeface 与四档键高（仅键盘）；Material 主题使用 Material Icons 退格/回车；按键震动可开关，点按音效支持关 / 内置 AOSP 咚咚声 / 自定义音频；键盘和设置页应用下/左/右安全区。

**文档**：[使用手册](docs/usage.md) · [架构说明](docs/architecture.md) ·
[构建与移植](docs/build-and-port.md) · [设计对照](docs/design-notes.md) ·
[验证记录](docs/verification.md) · [变更记录](docs/changelog.md) · [文档索引](docs/README.md) · [交付说明](交付说明.md)

| 设置页 | 键区（U+4F60 → 你） | 横屏 8×2 |
| --- | --- | --- |
| ![设置页](docs/screenshots/01-settings.png) | ![键区](docs/screenshots/03-preview-cjk.png) | ![横屏](docs/screenshots/16-landscape.png) |

| 非法码点（U+D800） | 不可见字符（U+0020） | 按下状态 |
| --- | --- | --- |
| ![非法](docs/screenshots/08-invalid.png) | ![不可见](docs/screenshots/17-invisible.png) | ![按下](docs/screenshots/14-key-pressed.png) |

在系统「设置」的搜索框里实际输入 `4F60`，回车后搜索词是「你」：
![第三方应用](docs/screenshots/20-search-result.png)

| 深色应用背景（1.1.0） | 3 键导航（1.1.0） | 设置页按钮按下（1.2.0） |
| --- | --- | --- |
| ![深色背景](docs/screenshots/21-dark-app.png) | ![三键导航](docs/screenshots/22-three-button.png) | ![按钮按下](docs/screenshots/23-settings-button-pressed.png) |

| 忠实预览条（1.3.0） | 键区高度：高（1.3.0） | 编码补全（1.3.2） |
| --- | --- | --- |
| ![忠实预览](docs/screenshots/24-preview-faithful.png) | ![高键区](docs/screenshots/25-keyboard-tall.png) | ![编码补全](docs/screenshots/26-code-padding.png) |

| 不可见字符：SPACE | 不可见字符：ZWSP（1.3.3） |
| --- | --- |
| ![SPACE](docs/screenshots/17-invisible.png) | ![ZWSP](docs/screenshots/27-invisible-name.png) |

| 深色设置（1.4.0） | 深色键盘（1.4.0） |
| --- | --- |
| ![深色设置](docs/screenshots/28-dark-settings.png) | ![深色键盘](docs/screenshots/29-dark-keyboard.png) |

| Material You 浅色设置 | Material You 浅色键盘 | Material You 深色设置 | Material You 深色键盘 |
| --- | --- | --- | --- |
| ![Material 设置](docs/screenshots/32-material-settings.png) | ![Material 键盘](docs/screenshots/33-material-keyboard.png) | ![Material 深色设置](docs/screenshots/34-material-dark-settings.png) | ![Material 深色键盘](docs/screenshots/35-material-dark-keyboard.png) |

| 平面浅色设置 | 平面浅色键盘 | 平面深色设置 | 平面深色键盘 |
| --- | --- | --- | --- |
| ![平面设置](docs/screenshots/36-flat-settings.png) | ![平面键盘](docs/screenshots/37-flat-keyboard.png) | ![平面深色设置](docs/screenshots/38-flat-dark-settings.png) | ![平面深色键盘](docs/screenshots/39-flat-dark-keyboard.png) |

| 方形键高 | 方形键高设置 | 安全区 / 底部留白 | 按键震动 / 点按音效 |
| --- | --- | --- | --- |
| ![方形键盘](docs/screenshots/42-square-keyboard.png) | ![方形设置](docs/screenshots/43-square-settings.png) | ![安全区](docs/screenshots/41-safe-area-keyboard.png) | ![触感与音效](docs/screenshots/40-feedback-settings.png) |

| Logo 边框 | 齿轮入口 | 立体音量条 | Material 音量条 | Flat 音量条 |
| --- | --- | --- | --- | --- |
| ![Logo 边框](docs/screenshots/44-logo-border.png) | ![齿轮入口](docs/screenshots/47-logo-gear.png) | ![立体音量条](docs/screenshots/40-feedback-settings.png) | ![Material 音量条](docs/screenshots/45-slider-material.png) | ![Flat 音量条](docs/screenshots/46-slider-flat.png) |

| 立体退格 / 回车 |
| --- |
| ![立体动作图标](docs/screenshots/48-current-icons.png) |

| 四套主题 | Material 莫奈 | 长按退格重复音效 | 桌面图标开关 | English | 制作者页 |
| --- | --- | --- | --- | --- | --- |
| ![四套主题](docs/screenshots/49-theme-styles.png) | ![Material 莫奈](docs/screenshots/50-material-monet.png) | ![长按退格重复音效](docs/screenshots/51-repeat-sound.png) | ![桌面图标](docs/screenshots/52-hide-launcher.png) | ![English](docs/screenshots/55-english.png) | ![制作者页](docs/screenshots/62-credits.png) |

| 新应用图标（1.5.0） | 单色主题图标（1.5.0） |
| --- | --- |
| ![应用图标](docs/screenshots/30-app-icon.png) | ![单色图标](docs/screenshots/31-monochrome-icon.png) |

## 它是什么

- **真输入法**：`InputMethodService` + `commitText()`，不是网页套壳，也不是候选词。
- 16 个值、退格、回车 —— 原型 4×4 键区 + 右侧动作列；横屏自动改为 8×2 紧凑布局。
- 深色预览条：`U+1F600` + **Android 实际渲染的字形**（含彩色 emoji），非法码点与不可见字符有独立状态。
- 长按退格连删；空栏回车换行，或触发应用的搜索 / 发送 / 完成。
- 仅 `android.permission.VIBRATE`（系统 IME 导航栏的小地球点击反馈所必需）；零第三方代码库、零网络；APK 约 482 KB（内置字体），可离线构建（不需要 Gradle）。
- **1.3.0 可调外观**：页面同款 Cascadia Mono 500/700（OFL，设置页可看许可证）；预览条紧凑/忠实；键区高度紧凑/标准/高；预渲染柔和阴影可开关。
- **1.3.2 编码补全**：编码区六格右对齐；合法码点补到 4 位（含不可见/控制符），补齐的 0 是暗色虚位；用户输入的 0 原样保留。
- **1.3.3 不可见字符名称**：常用空格/控制符在右侧绿字区显示英文短名（SPACE、TAB、LF、ZWSP、BOM…）；自动字号/换行，表外继续点阵。
- **1.3.4 名称字号**：紧凑 14dp / 忠实 16dp，名称不再过小。
- **1.3.5 名称位置**：以空态大 `U+` 水印的中心为基准垂直居中，不再贴着标签下方。
- **1.3.6 边缘布局审计**：预览字形按系统字体 metrics 缩放居中；窄窗口六格码点区自动缩放；键帽图标/标签有宽度上限；标签超宽省略。
- **1.4.0 深色模式**：跟随系统 / 浅色 / 深色三档显性设置，默认跟随系统；设置页、键盘、预览条、对话框和系统栏统一换色。
- **1.4.1 按压动画与顶光**：按压/悬停动画增加跟随系统 / 开 / 关；开可覆盖系统 0 动画时长；深色键帽顶部高光变细、变暗并贴边。
- **1.5.0 新品牌 Logo**：设置页品牌块、键盘预览徽标和启动器图标统一使用新 U+（酸绿 U + 珊瑚加号 + 暖黑底）；Android 13 增加单色主题图标层。
- **2.0.0 主题系统**：设置页新增「主题风格」；当前主题为默认，Material You 使用 Material 3 色板、动态主色、tonal 键帽和 12dp 曲率；平面主题当时预留入口，2.1.0 已启用。
- **2.0.1 Material 图标**：Material You 的退格/回车改用 Material Icons filled 路径；当前主题保留原自绘图标。
- **2.1.0 平面主题**：启用 Flat；键帽字形使用 Oparlth SVG（0–9、A–F），退格/回车使用同套 SVG；深色/浅色键帽与字形对调，黄绿描边和珊瑚回车固定；三档键高沿用紧凑/标准/高。
- **2.2.0 触感与音效**：按键震动默认开（KEYBOARD_TAP，可关）；点按音效无内置预设，默认关，可选自定义音频。选择自定义后下方出现「选择音频文件」，文件复制到私有目录，键盘创建时用 SoundPool 预加载。
- **2.2.1 音效单次触发**：一次按下只播放一次；退格长按重复只保留震动，不再重复播放音频；40ms 播放合并保护，避免同一触摸重复触发。
- **2.2.2 安全区**：键盘应用 systemBars / displayCutout / mandatorySystemGestures / systemOverlays / tappableElement 的左、右、下安全区；设置页同步左右与上下安全区。纯 WindowInsets 实现，不做 OEM 硬编码，系统条隐藏时留白随之收起。
- **2.3.0 平面字体与静止反馈**：内嵌 Abstract Geometric Typeface（`assets/fonts/AbstractGeometricTypeface-Regular.otf`），Flat 键盘的 0–9/A–F 改用该字体。仅 Flat 键盘使用，预览、设置页和另两套主题不受影响。Material/Flat 取消按键下沉、hover 上浮和按下内部凹陷阴影；Current 保留原交互。
- **2.3.1 恢复 Flat 动作图标**：退格/回车恢复原 Oparlth 轮廓，不重新描形；仅把绘制尺寸调整为 22dp，使线条粗细与 AGT 字体的笔画比例一致。
- **2.4.0 方形键高**：新增 `方形` 选项；宽度算法完全不变，只从当前键宽推导行高，使数字键可见边框的宽高相等。Current 会把 3dp 硬阴影计入高度；Material/Flat 无偏移。
- **2.4.1 方形修正**：可见 keycap 直接铺满 KeyView，左右 margin 在 View 外部；之前多扣了一次横向 margin，导致高比宽少一个间距。现在以实际 KeyView 宽度作为 body 高度，方形真正等宽高。
- **2.4.2 细节修正**：Flat 用 AGT 字形 ink bbox 做整体光学基线偏移；Current footer 去掉「长按预览切换键盘」提示（长按功能保留）；Material/Flat 删除无 footer 时多出的 14/12dp 底部空隙，仅保留安全区和基础呼吸。
- **2.5.0 AOSP 点按音**：内置 AOSP `KeypressStandard_120_48k.ogg` 作为「咚咚声」；音效选项为关 / 咚咚声 / 自定义，默认关。「咚咚声」不显示选文件按钮；Apache-2.0 许可与 NOTICE 随包提供。
- **2.5.1 咚咚声修复**：自定义 APK 重打包时 OGG 被 Deflate 压缩，`SoundPool.load(context, resId)` 无法打开；现在构建阶段 `.ogg` 以 Stored 方式写入 APK，验证加载 status=0。自定义文件路径不受影响。
- **2.5.2 小地球崩溃修复**：Android 16 系统 IME 导航栏点击小地球时会在本进程调用 `Vibrator.vibrate()`；补充 `android.permission.VIBRATE`，避免主线程 `SecurityException` 导致进程被杀、切换失败。
- **2.10.1 高光与页脚**：立体键帽上侧高光同时裁到圆角路径内，深色下不再在圆角处露出；设置页版本页脚只保留版本号。
- **2.10.0 制作者页**：设置底部新增「制作者 / CREDITS」入口，打开独立 About 页；作者 Øparlth Κappa Psi、Wang Yunzheng；MIT；第三方开源许可改为 About 页内的大按钮。
- **2.9.3 输入法语言热更新**：输入法重新显示或配置变化时检查 `LocaleManager`，发现应用 locale 变化就重建面板；不再需要强制停止服务。
- **2.9.2 输入法跟随应用语言**：用 `LocaleManager.getApplicationLocales()` 包装 IME service/context，解决输入法只认系统语言的问题；系统 en、应用 zh-CN 时键盘本体显示中文。
- **2.9.1 响应式设置与输入法本地化**：设置按钮按文本自然宽度自动 4/2/1 列重排，行内等高；输入法预览标签、底部范围栏和无障碍连接词全部走资源，英文下键盘本体也切换。
- **2.9.0 中英文资源**：新增完整 `values-en` 与 `values-zh-rCN`；系统语言自动切换，应用详情页语言列表注册 English / 中文（中国）。中文采用“英文分区标签 + 中文主文案”，选项采用“中文 + 英文标签”；英文资源保持纯英文。
- **2.8.2 深色描边**：Material 深色选项按钮改用 outline 角色，描边与卡片背景拉开对比。
- **2.8.1 莫奈取色优化**：选中态/按压态改用 Material 3 的 secondaryContainer；neutral 表面按 M3 surface container 阶梯混色，减少整屏发蓝和卡片过灰。
- **2.8.0 隐藏桌面图标**：新增 `DESKTOP ICON / 桌面图标` 开关；用 activity-alias 隐藏 Launcher 入口，不关闭 IME 或设置页；隐藏后仍可从键盘 Logo／齿轮进入设置。
- **2.7.3 普通图标回归**：单色审计只调整 `ic_launcher_monochrome`；`ic_launcher_foreground` 已恢复审计前的尺寸与位置。
- **2.7.2 长按退格重复音效**：选项更名为「长按退格重复音效」，并移到音量条下方。
- **2.7.1 莫奈单色图标审计**：确认 Android 13+ `monochrome` 规范；adaptive/monochrome 内容控制在 66dp 安全区且不小于 48dp，修复此前 logo 实际高度偏小的问题。
- **2.7.0 长按连发与双 Material**：新增「REPEAT SOUND / 长按连发」，长按退格时可按震动节拍重复播放音效；Material You 拆成固定的「Material You 蓝」和完整系统 Monet 的「Material 莫奈」；「当前」更名为「立体」。
- **2.6.2 触控/图标/当前图标修正**：音量条拖动时禁止父容器拦截；App 图标按 Android 规范恢复 66dp adaptive 安全区与 legacy 内边距；立体退格/回车改用原型 SVG 的精确路径。
- **2.6.1 音量条边缘**：滑块拇指按主题描边/圆环增加横向安全内缩，0% 与 100% 不再被水平裁切。
- **2.6.0 设置入口与齿轮选项**：移除长按预览条切换输入法；点按预览左侧 Logo／齿轮打开设置页。新增「Logo / 齿轮」选项，齿轮按三套主题绘制。
- **2.5.6 主题化音量条**：Current 使用凹槽 + 纸键帽拇指，Material 使用 tonal 胶囊 + 圆环拇指，Flat 使用细描边 + 方形酸绿拇指；音量仍统一作用于咚咚声和自定义。
- **2.5.5 Logo 边框**：恢复键盘预览徽标与设置页 Logo 的圆角边框，只替换框内图标；APP 图标仍按源 SVG 全 viewport 映射。
- **2.5.4 音量与全幅 Logo**：点按音效新增 0–100% 音量条，咚咚声与自定义共用；Logo 改为源 SVG 全幅映射，设置头图、预览徽标和 APP 图标不再二次裁切/加内边距。
- **2.5.3 结构整理**：引入 `AppearanceConfig`/`InputSession`，拆出 `PreferenceKey`、`ImeStatusChecker`、`SoundFileImporter`、共享按压动画控制器；音频导入改为后台原子替换；许可弹窗列出全部资源；主题改用 Builder，UI 文案资源化；新增 56 项 JVM 检查和 APK 契约检查。
- **1.2.0 键帽交互**：按压/抬起 80ms 几何 + 120ms 颜色，自动遵循系统“移除动画”；hover 抬升 1dp；圆点跟随键帽、按下放大 1.2×；内侧顶部高光/内阴影按圆角裁剪，设置页按钮同步。
- **1.1.0 背景兜底**：窗口与 decor 都铺纸色，深色应用、3 键导航下键盘不再透出下方内容。

## 安装

```powershell
# 构建，安装，启用并选中
pwsh -File tools\install.ps1
```

或者手动：

```powershell
adb install -r dist\uninput.apk
adb shell ime enable dev.oparlth.uninput/.CodepointImeService
adb shell ime set dev.oparlth.uninput/.CodepointImeService
```

普通用户也可以打开「UNiNPUT」应用：**01 启用键盘 → 02 选择键盘 → 在测试框里试打**。

> 注意：Android 在应用更新后会重置默认输入法（安全机制）。用 `adb install -r` 升级后，
> 需要重新执行一次 `ime set`，或从系统键盘列表里重新选中。

## 用法

| 操作 | 码点缓冲为空 | 码点缓冲非空 |
| --- | --- | --- |
| `0–9 A–F` | 追加一位（最多 6 位；第 7 位会清空缓冲并闪橙框） | 同上 |
| 回车 | 换行，或触发应用的搜索 / 发送 / 完成 | 校验并提交字符；非法码点清空并闪橙框 |
| 退格 | 删除光标左侧字符（长按连续删除） | 删掉一位 |
| 点按预览左侧 Logo／齿轮 | 打开设置页 | 同左 |

- 支持 `U+0000 — U+10FFFF`，拒绝代理区间 `D800–DFFF`
- 不可见字符（空格、控制符、组合符、BOM…）在预览条里用点阵标出
- 码点直接写入光标处，不打断输入框里已有的文本和选区
- 预览条里留空的位置是 6 个占位点，提示「六位上限」

## 文档

| 文档 | 内容 |
| --- | --- |
| [docs/README.md](docs/README.md) | 文档索引、项目速览、截图清单 |
| [docs/usage.md](docs/usage.md) | 使用手册：安装、键位、示例、状态含义、FAQ、排查命令 |
| [docs/architecture.md](docs/architecture.md) | 架构：生命周期、状态机、类职责、线程模型、Insets、绘制、扩展点 |
| [docs/build-and-port.md](docs/build-and-port.md) | 构建管线、签名升级、改配色/尺寸/键位、平板移植、故障排查 |
| [docs/design-notes.md](docs/design-notes.md) | HTML 原型的逐项对照与取舍（含为什么删掉 CJK 字体切换） |
| [docs/verification.md](docs/verification.md) | 82 项验证记录与截图索引 |
| [brand/README.md](brand/README.md) | 新 Logo 源文件、色值与 Android 图标映射 |
| [docs/layout-edge-audit.md](docs/layout-edge-audit.md) | 极端比例、系统字体 metrics 的边界审计与剩余风险 |
| [docs/ui-audit.md](docs/ui-audit.md) | 原型 vs Android 的逐项 UI 对照、已知差异与修复批次 |
| [docs/changelog.md](docs/changelog.md) | 版本记录、已修复问题、路线图 |

## 构建（离线）

只需要 JDK 17+ 和 Android SDK（`build-tools` + 任一 `platforms/android-*/android.jar`）。
**不需要 Gradle、Android Studio 或网络。**

```powershell
pwsh -File tools\build.ps1 -KeystorePath <release.jks> -KeystorePassword <pass> -KeyAlias uninput -KeyPassword <pass>
pwsh -File tools\build.ps1 -Install   # 构建后 adb install -r
pwsh -File tools\test.ps1             # 纯 JVM 的 Unicode 规则测试（56 checks）
```

构建管线：`aapt2 compile/link → javac → d8 → zip → zipalign → apksigner`。
APK 必须用项目 release keystore 签名；keystore 不进入源码/Release。公开源码不附带生产密钥。

## 项目结构

```
codepoint-ime/
├─ app/src/main/
│  ├─ AndroidManifest.xml          IME service（BIND_INPUT_METHOD）+ 启动 Activity
│  ├─ java/dev/oparlth/uninput/
│  │  ├─ CodepointImeService.java  生命周期、码点缓冲、commitText / 退格 / 回车、Insets
│  │  ├─ SettingsActivity.java     启用 / 选择 / 试打（无 XML 布局）
│  │  ├─ core/Codepoint.java       纯 JVM 的 Unicode 规则（可离线测试）
│  │  └─ ui/
│  │     ├─ ImePanelView.java      预览条 + 键区 + 动作列（横屏 8×2）
│  │     ├─ PreviewStripView.java  深色预览条，Canvas 绘制
│  │     ├─ KeyView.java           键帽绘制、按下动画、长按连发、点击音
│  │     ├─ KeycapDrawable.java    键帽视觉，可状态化（设置页按钮复用）
│  │     ├─ PaperBackdropDrawable.java  纸面背景
│  │     ├─ FieldDrawable.java     设置页的试打输入框
│  │     └─ Theme.java             设计变量（色值 / 字体 / dp）
│  ├─ res/xml/method.xml           IME 元数据
│  └─ res/values(-v23,-v27)        主题、颜色、字符串
├─ tools/build.ps1                 离线构建脚本
├─ tools/install.ps1               安装 + 启用 + 选中 + 打开设置页
├─ tools/test.ps1                  逻辑测试
├─ tools/test/CodepointTest.java
├─ docs/README.md                  文档索引
├─ docs/usage.md                   使用手册与 FAQ
├─ docs/architecture.md            架构与实现
├─ docs/build-and-port.md          构建、签名、定制与移植
├─ docs/design-notes.md            原型到 Android 的逐项对照
├─ docs/verification.md            模拟器实测记录
├─ docs/changelog.md               版本记录与路线图
└─ dist/uninput.apk          已签名产物
```

## 和 HTML 原型的关系

| 原型 | 移植结果 |
| --- | --- |
| `.screen` 纸面渐变 / 82%·22% 高光 | `PaperBackdropDrawable` |
| `.suggestion` 深色条（#161511 / acid #d8ff43 / orange #ff5b32） | `PreviewStripView`，色值、圆角、分隔线、点状标签一一对应 |
| `U+` 品牌徽标 + `CODE POINT / 码点` 微标签 | 预览条左侧徽标 + 标签 |
| UNiNPUT 品牌（新版网页的 title / brand-copy / u-mark / 水印） | 设置页标题 `UNiNPUT`、副标题 `HEX IME / UNICODE`；键盘内 `U+` 徽标保持不变（新版网页手机界面里也是 `U+`） |
| `.key` 的 `0 3px 0 rgba(22,21,17,.17)` 硬阴影 | `KeycapDrawable` 3dp 硬阴影；按下沉 2dp、填色转 acid |
| 4×4 键区 + `1fr 1fr` 动作列 | `ImePanelView` 同比例网格；横屏改 8×2 以省高度 |
| 六位上限 / 第七位清空 | 保留，并改为 6 个占位点提示 |
| SC/TC/HK/JP/KR 字体切换 | **移除**：真 IME 里字符由目标应用渲染，键盘无法决定字体（见 `docs/design-notes.md`） |
| 输出区、光标、键盘事件、状态栏、机身边框 | **移除**：输出直接进目标应用 |

## 为什么没有直接 fork 成熟键盘

评估过 AnySoftKeyboard、FlorisBoard、HeliBoard、Simple Keyboard 这些成熟开源项目：

- 它们的产品目标是**全键盘 + 词典/联想 + 主题引擎**，仓库动辄几万到几十万行；把这个 16 键单屏塞进去，
  等于先把主题、候选、布局系统拆掉再写一遍，回归风险大于收益。
- FlorisBoard 还带 Rust 核心与 Gradle 插件链；本机没有网络与 Gradle 缓存，构建不可控。
- 这个需求只有一个键盘屏、一种输入状态机，`InputMethodService` + 自绘 `View` 约 1.5k 行即可完成，
  依赖为零、可离线构建、容易审计（对一个键盘来说，「除振动外没有权限、没有网络」本身就是安全属性）。

真正值得从成熟项目借鉴的部分都借鉴了：`BIND_INPUT_METHOD` 权限与 `android.view.im` 元数据、
用 `sendDownUpKeyEvents(KEYCODE_DEL)` 而不是自己删文本、用 `performEditorAction()` 响应搜索/发送、
处理导航栏 Insets、长按连发、`commitText()` 的 `newCursorPosition`。

如果之后想扩展成全键盘（QWERTY + 中文输入），再以 AnySoftKeyboard（Apache-2.0）或
HeliBoard（Apache-2.0，FlorisBoard 的 Java 版分支）为基底更划算。

## 已知限制

- 只输入单个码点：没有候选词、联想、语言布局。
- 预览条里的字形由系统字体渲染；不同 ROM 的字体/emoji 版本不同，显示可能与目标应用最终排版略有差异。
- 不支持硬件键盘直接敲十六进制（键盘内的 16 个键是唯一入口）。
- 竖屏标准高度约 315dp，可在设置里切紧凑/高；横屏 8×2；手机横屏铺满宽度，竖屏平板限制在 620dp 宽并居中。
- 设置项只有预览模式、键区高度、柔和阴影；字号/配色/主题仍按原型固定。深色模式尚未实现，
  `Theme.Palette` / `Theme.Mode` 结构已预留。
- 测试环境是 Android 17 模拟器（API 37）；真机回归仍不完整——1.1.0 的背景修复需要在报告问题的机型上确认；
  也未做 TalkBack 实机测试（键位都带 `contentDescription`，但自定义绘制 View 的无障碍体验还需打磨）。
- Hover 需要鼠标/触控笔/DeX；模拟器无法注入指针，只做了强制 hover 态的视觉检查。

## 安全

- APK **仅声明 `android.permission.VIBRATE`**（normal 权限，安装时授予，用于系统 IME 导航栏小地球的触感反馈），不联网、不读剪贴板、不记录输入（可用 `aapt2 dump permissions` 复核）。
- 代码里没有反射、没有动态加载、没有 WebView。
- 自签名密钥在仓库里，仅用于侧载；分发请重新生成。

## 验证

82 项验证（含 56 项 JVM 检查、APK 契约检查和真机崩溃日志），覆盖 BMP 字符、彩色 emoji、代理区间拒绝、六位上限、长按连删、横屏、
系统「设置」搜索框内的真实输入与搜索动作、深色应用 / 3 键导航背景验证，以及键帽动画、
按压圆点相对位置、系统动画开关和设置页按钮的交互验证。详见 [docs/verification.md](docs/verification.md)，
版本与路线图见 [docs/changelog.md](docs/changelog.md)。
