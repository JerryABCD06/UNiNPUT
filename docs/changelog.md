## 2.10.1 — 2026-12-04

- 立体键帽顶部高光额外裁到圆角路径，深色下不再从圆角处露出。
- 设置页页脚只保留版本号。
- `versionCode 47` / `versionName 2.10.1`；APK 约 478 KB。

## 2.10.0 — 2026-12-04

- 设置底部新增「制作者 / CREDITS」入口，打开独立 About 页。
- 显示作者 Øparlth Κappa Psi、Wang Yunzheng 与 MIT 许可。
- 第三方开源许可移入 About 页的大按钮，设置页移除弱许可链接。
- `versionCode 46` / `versionName 2.10.0`；APK 约 478 KB。

## 2.9.3 — 2026-12-04

- 输入法在 `onStartInputView`/`onConfigurationChanged` 检测应用 locale 变化并重建面板。
- 解决应用语言已切换、但键盘仍保持旧语言直到 force-stop 的问题。
- `versionCode 45` / `versionName 2.9.3`；APK 约 470 KB。

## 2.9.2 — 2026-12-04

- 修复输入法本体只跟随系统语言、不跟随应用级 locale 的问题。
- 新增 `LocaleSupport`，用 `LocaleManager.getApplicationLocales()` 包装 IME service 与面板 context。
- `versionCode 44` / `versionName 2.9.2`；APK 约 470 KB。

## 2.9.1 — 2026-12-04

- 设置按钮改为自然宽度布局：4/2/1 列自动重排，行内统一高度，长标签不再截断或单独下探。
- 输入法本体的预览标签、footer 和无障碍连接词改用本地化资源；英文键盘界面生效。
- `versionCode 43` / `versionName 2.9.1`；APK 约 470 KB。

## 2.9.0 — 2026-12-04

- 统一中英文文案规则：分区标题英文/中文、选项中文+英文标签、说明文字中文。
- 新增完整 `values-en` 与 `values-zh-rCN`；系统语言自动切换。
- 新增 `localeConfig`（zh-CN、en），应用详情页可切换语言。
- `versionCode 42` / `versionName 2.9.0`；APK 约 466 KB。

## 2.8.2 — 2026-12-04

- 修复深色 Material 设置页选项按钮描边过淡的问题。
- 深色 keyStroke 改用 outline 角色；Material You 蓝与莫奈同时生效。
- `versionCode 41` / `versionName 2.8.2`；APK 约 462 KB。

## 2.8.1 — 2026-12-04

- 优化 Material 莫奈取色：选中/按压态使用 secondaryContainer，减少整屏单一蓝色倾向。
- 按 M3 surface container 阶梯混合 neutral 系统色，改善浅色卡片过灰与纯白跳跃。
- `versionCode 40` / `versionName 2.8.1`；APK 约 462 KB。

## 2.8.0 — 2026-12-04

- 新增 `DESKTOP ICON / 桌面图标` 开关，可隐藏 Launcher 图标。
- 使用独立 `LauncherAlias` activity-alias，不关闭 IME、不禁用设置页。
- 隐藏后可从键盘左侧 Logo／齿轮重新进入设置并恢复图标。
- `versionCode 39` / `versionName 2.8.0`；APK 约 462 KB。

## 2.7.3 — 2026-12-04

- 修复单色图标审计误改普通 adaptive foreground 的问题。
- `ic_launcher_foreground` 恢复审计前尺寸；monochrome 保持自己的安全区缩放。
- `versionCode 38` / `versionName 2.7.3`；APK 约 458 KB。

## 2.7.2 — 2026-12-04

- 「长按连发」更名为「长按退格重复音效」。
- 选项移到音量条下方，与音量设置放在一起。
- `versionCode 37` / `versionName 2.7.2`；APK 约 458 KB。

## 2.7.1 — 2026-12-03

- 审计 Android 13+ themed icon 的 `monochrome` 层：108dp、66dp 安全区、单色透明、≥48dp。
- 修复单色/adaptive 图形实际高度偏小：按实际图形 66×66 安全区重新缩放并居中。
- 明确 Android 12 只支持 UI Monet，themed launcher icon 从 Android 13 才有。
- `versionCode 36` / `versionName 2.7.1`；APK 约 458 KB。

## 2.7.0 — 2026-12-03

- 新增「REPEAT SOUND / 长按连发」开关：开启后长按退格的重复节拍同时播放音效。
- Material You 拆分为固定的「Material You 蓝」与系统 Monet 的「Material 莫奈」。
- Monet 从 `system_accent1/2/3`、`system_neutral1/2` 解析主色、容器、表面、文字、描边等全部可见角色。
- 「当前」主题更名为「立体」，`Style.CURRENT` 保持兼容。
- `versionCode 35` / `versionName 2.7.0`；APK 约 458 KB。

## 2.6.2 — 2026-12-03

- 音量条拖动期间禁止父容器拦截，上下微动不再断触。
- App 图标恢复 Android 规范：adaptive/monochrome 66×66dp 安全区，legacy 108 画布内缩 6dp。
- Current 退格/回车改用原型 SVG 精确路径与 1.9 stroke，30dp 绘制。
- `versionCode 34` / `versionName 2.6.2`；APK 约 458 KB。

## 2.6.1 — 2026-12-03

- 修正音量条 0%/100% 时拇指描边/圆环被水平边缘裁切。
- 绘制和触摸映射共用按主题计算的 edge inset。
- `versionCode 33` / `versionName 2.6.1`；APK 约 454 KB。

## 2.6.0 — 2026-12-03

- 移除长按预览条切换输入法；点按左侧 Logo／齿轮打开设置页。
- 新增「Logo / 齿轮」选项，齿轮按 Current / Material You / Flat 主题分别绘制。
- 预览条只在 Logo 区域响应点击。
- `versionCode 32` / `versionName 2.6.0`；APK 约 454 KB。

## 2.5.6 — 2026-12-03

- 音量条改为自绘 `VolumeSlider`，按 Current / Material You / Flat 三套主题绘制。
- Current 凹槽+纸键帽拇指；Material tonal 胶囊+圆环拇指；Flat 细描边+方形酸绿拇指。
- 保留 0–100 持久化、实时百分比、键盘/无障碍操作，统一作用于咚咚声和自定义。
- `versionCode 31` / `versionName 2.5.6`；APK 约 450 KB。

## 2.5.5 — 2026-12-03

- 保留设置页 Logo 与键盘预览徽标的圆角边框/描边，只替换框内图标。
- APP 图标继续使用源 SVG 全 viewport；adaptive 系统 mask 除外。
- `versionCode 30` / `versionName 2.5.5`；APK 约 450 KB。

## 2.5.4 — 2026-11-30

- 点按音效新增 0–100% 音量条；咚咚声与自定义统一走 `sound_volume`。
- Logo 全幅替换：设置页 Logo、预览徽标、legacy/adaptive/monochrome 图标都使用源 SVG
  完整 viewport，不额外加圆角裁切/内边距；adaptive 的系统 launcher mask 除外。
- `versionCode 29` / `versionName 2.5.4`；APK 约 446 KB。

## 2.5.3 — 2026-11-30

- 结构整理：`AppearanceConfig`、`InputSession`/`InputState`、`PreferenceKey`、
  `ImeStatusChecker`、`SoundFileImporter`、`PressFeedbackController`。
- 自定义音频改为后台导入、临时文件校验、旧文件备份；许可弹窗列出全部资产。
- `Theme.Palette` 改用 Builder，补齐缓存失效、字体安装重试、字符串资源化、
  APK 契约检查；JVM 测试从 35 增至 56。
- `versionCode 28` / `versionName 2.5.3`；APK 约 446 KB。

## 2.5.2 — 2026-11-26

- **修复小地球切换导致输入法崩溃**：Android 16 系统 IME 导航栏点击小地球时，会在
  输入法进程内调用 `Vibrator.vibrate()`；未声明 `VIBRATE` 会抛 `SecurityException`，
  主线程崩溃、进程被杀，表现为键盘消失/切换失败/设置回退。
- 新增 `android.permission.VIBRATE`（normal 权限，安装时授予，无运行时弹窗）。
- 权限面从“零权限”调整为“仅振动权限”；仍无网络、存储、剪贴板权限。
- `versionCode 27` / `versionName 2.5.2`；APK 约 426 KB。

## 2.5.1 — 2026-11-26

- 修复「咚咚声」没有声音：AOSP OGG 在 APK 重打包时被 Deflate 压缩，SoundPool 无法
  直接打开资源。
- 构建阶段将 `.ogg` 以 Stored 方式写入 APK；实测 SoundPool load status=0。
- 自定义音频路径不受影响。
- `versionCode 26` / `versionName 2.5.1`；APK 约 426 KB。

## 2.5.0 — 2026-11-26

- **AOSP 咚咚声**：内置 `KeypressStandard_120_48k.ogg`，作为「咚咚声」选项，
  顺序为关 / 咚咚声 / 自定义；默认仍为关。
- 咚咚声由 SoundPool 从 res/raw 预加载；Apache-2.0 NOTICE 随 APK 提供。
- 自定义选项仍仅在选中后显示「选择音频文件」，不受影响。
- `versionCode 25` / `versionName 2.5.0`；APK 约 422 KB。

## 2.4.2 — 2026-11-25

- Flat 使用 AGT 参考字形 ink bbox 做整体光学基线偏移，文字不再略高。
- Current footer 去掉「长按预览切换键盘」提示，长按切换功能保留。
- Material/Flat 删除无 footer 时额外保留的 14/12dp 底部空隙；安全区不受影响。
- `versionCode 24` / `versionName 2.4.2`；APK 约 414 KB。

## 2.4.1 — 2026-11-25

- 修正「方形」键高比宽度少一个间距的问题。
- KeyView 的 keycap 铺满 View，横向 margin 在 View 外；直接用实际 KeyView 宽度作为
  body 高度，Current 再加 3dp 硬阴影。
- 宽度算法、动作列、间距和预览条不变。
- `versionCode 23` / `versionName 2.4.1`；APK 约 414 KB。

## 2.4.0 — 2026-11-25

- 新增「方形」键区高度：宽度算法不变，按当前键宽反推行高，使数字键可见边框宽高相等。
- Current 计入 3dp 硬阴影；Material/Flat 直接按可见 body 计算。
- 设置页高度行新增「方形」；预览条、字体和宽度均不变。
- `versionCode 22` / `versionName 2.4.0`；APK 约 414 KB。

## 2.3.1 — 2026-11-25

- 回退 2.3.0 的 Flat 自定义描边动作图标，恢复原 Oparlth 退格/回车轮廓。
- 只按 AGT 笔画比例把图标绘制尺寸调整为 22dp，使线条粗细一致；不改形状/颜色。
- 仅影响 Flat 主题；Current/Material 不变。
- `versionCode 21` / `versionName 2.3.1`；APK 约 414 KB。

## 2.3.0 — 2026-11-25

- **AGT 字体**：嵌入 `AbstractGeometricTypeface-Regular.otf`，Flat 键盘的 0–9/A–F 使用；
  只影响 Flat 键盘，预览条/设置页/Current/Material 不变。
- **动作图标**：Flat 退格/回车改为描边 Path，线宽按 AGT 笔画比例计算，和字体粗细一致。
- **静止反馈**：Material/Flat 不再下沉、hover 上浮或绘制按下内部凹陷阴影；Current 保留。
- `versionCode 20` / `versionName 2.3.0`；APK 约 414 KB。

## 2.2.2 — 2026-11-21

- **安全区适配**：键盘读取 systemBars、displayCutout、mandatorySystemGestures、
  systemOverlays、tappableElement，应用左/右/下 padding；设置页同步四边安全区。
- 不添加 vivo/iQOO 固定底部兜底；系统输入法栏隐藏时 inset 消失，留白自动收起。
- `versionCode 19` / `versionName 2.2.2`；APK 约 419 KB。

## 2.2.1 — 2026-11-21

- 修复自定义点按音效在单次按下时可能重复播放的问题。
- 退格长按重复只保留触感，不重复播放音频；一次物理按下最多一次音效。
- `TapSound` 增加 40ms 播放合并窗口，抑制同一触摸事件链的重复请求。
- `versionCode 18` / `versionName 2.2.1`。

## 2.2.0 — 2026-11-21

- **按键震动**：默认开，使用 KEYBOARD_TAP；设置可关，长按退格重复也遵守开关。
- **点按音效**：无内置预置音效，默认关；提供关/自定义。
- **自定义音频**：仅自定义模式显示「选择音频文件」；通过系统文件管理器选择
  audio/*，复制到私有目录；键盘创建时 SoundPool 预加载，按键即时播放，
  关闭系统 click 以避免叠加。
- `versionCode 17` / `versionName 2.2.0`；APK 约 415 KB。

## 2.1.0 — 2026-11-21

- **平面 FLAT 主题**：启用第三套主题；设置页、键盘、预览条和控件全部使用 Flat 配色。
- **Oparlth 矢量字形**：0–9、A–F 和退格/回车直接转换为 Android vector，
  键盘不再依赖系统字体绘制键帽文字。
- 浅色版为浅键帽/深字形，深色版为深键帽/浅字形；黄绿描边和珊瑚回车固定。
- 三档键高沿用「紧凑 / 标准 / 高」，字形与图标大小固定。
- `versionCode 16` / `versionName 2.1.0`；APK 约 411 KB。

## 2.0.1 — 2026-11-21

- **Material 动作图标**：Material You 主题的退格改为 Material `backspace` filled，
  回车改为 `keyboard_return` filled，24dp，按内容色 tint。
- `contrastOn()` 改为 WCAG 对比度选择黑/白，保证动态 Material 主色上的图标/文字可读。
- 当前主题继续使用原型自绘描边图标；平面主题保留后续分支。
- `versionCode 15` / `versionName 2.0.1`；APK 约 393 KB。

## 2.0.0 — 2026-11-21

- **主题风格系统**：设置页新增「主题风格」，默认「当前」；Material You 使用 Material 3
  tonal surfaces、动态主色（API 31+）、sans 字体、12dp 圆角键帽、48dp 键行、无硬阴影和
  tonal 设置卡片。设置页保留原有元素布局，只替换视觉样式。
- **平面主题预留**：`FLAT` 作为第三项显示但禁用，等待后续设计。
- 主题风格与 light/dark 独立；Material You 同样支持跟随系统/浅色/深色。
- `versionCode 14` / `versionName 2.0.0`；APK 约 389 KB。

## 1.5.0 — 2026-11-21

- **新品牌 Logo**：设置页品牌块、键盘预览徽标和启动器图标统一换成用户提供的
  U+（酸绿 U + 珊瑚加号 + 暖黑底）。
- **Android 13 单色图标**：新增 `ic_launcher_monochrome.xml` 白色 U+ 剪影，并在
  `mipmap-anydpi-v33` 的 adaptive icon 中声明 `<monochrome>`。
- 图标同时更新 legacy 圆角、adaptive foreground（安全区内缩放）和背景色。
- 源文件与色值见 `brand/`；`versionCode 13` / `versionName 1.5.0`；APK 约 385 KB。

## 1.4.1 — 2026-11-20

- **按压动画开关**：新增 `跟随系统 / 开 ON / 关 OFF`，默认跟随系统。
  用 `Motion.Player` 替代直接依赖 `ValueAnimator`：跟随系统读 duration scale，开固定
  120ms（系统动画时长为 0 仍生效），关直接到终态；键帽和设置页按钮共用。
- **深色顶光修正**：普通键帽顶部高光从 2dp/高亮改为 1px 贴边、约 18% 原 alpha，
  解决深色下高光偏亮、圆角处不贴合。
- `versionCode 12` / `versionName 1.4.1`；APK 约 381 KB。

## 1.4.0 — 2026-11-20

- **深色模式**：Web 原型方向落到 Android；暖黑屏幕、奶油文字、深石键帽、acid/orange 强调，
  预览条抬升为 `#1D1E18`，设置页/键盘/输入框/对话框/系统栏统一换色。
- **显性主题设置**：`跟随系统 / 浅色 LIGHT / 深色 DARK` 三档，默认跟随系统；
  `Prefs.theme_mode` 持久化；Service 在配置变化/重新呼出时重建，设置页即时 recreate。
- 新增 `Theme.Palette.DARK`、`Theme.resolvedMode()`、`Theme.palette(context)`；
  Keycap/KeyView/Preview/Backdrop/Field/Settings 全部改为 palette 取色。
- `versionCode 11` / `versionName 1.4.0`；APK 约 377 KB。

## 1.3.6 — 2026-11-20

- **边缘布局审计与加固**：预览字形按系统字体 metrics 缩放/居中；faithful 六格码点区在
  320dp 宽窗口自动缩放；键帽图标/数字标签受键宽约束；标签超宽尾部省略。
- 输入、编码、提交、退格行为不变。
- 新增 [layout-edge-audit.md](layout-edge-audit.md)，记录已修复项与剩余窗口级风险。
- `versionCode 10` / `versionName 1.3.6`；APK 约 373 KB。

## 1.3.5 — 2026-11-20

- **名称垂直位置**：以空态大 `U+` 水印的可视中心为基准，名称不再贴着标签下方。
- 只改 `PreviewStripView` 的名称垂直对齐；其他流程不变。
- `versionCode 9` / `versionName 1.3.5`；APK 约 373 KB。

## 1.3.4 — 2026-11-20

- **名称字号调整**：紧凑模式名称从 10dp 提到 14dp，忠实模式从 12dp 提到 16dp；
  最小字号同步提到 9/10dp，长名称继续自动缩字号/换行。
- 只改 `PreviewStripView` 的名称排版；其他流程不变。
- `versionCode 8` / `versionName 1.3.4`；APK 约 373 KB。

# 变更记录

## 1.3.3 — 2026-11-20

- **不可见字符短名**：右侧 GLYPH 绿字区为常用空格/控制符显示英文短名（SPACE、TAB、LF、
  ZWSP、BOM、NBSP 等），表外字符继续使用点阵；带自动字号/换行。
- 只改 `PreviewStripView` / 新增 `InvisibleNames` 表；buffer、提交、编码区显示不变。
- `versionCode 7` / `versionName 1.3.3`；APK 约 373 KB。



- **编码区右对齐 + 前导零补全**：固定六格，输入的数字整体右对齐（`21` 仍显示 `21`）；
  合法码点（含不可见/控制符）补到最少 4 位，补的 `0` 是暗色虚位，不进入 buffer；
  用户自己输入的 `0` 原样保留；非法码点不补；最左边两个空位保留。
- 只改 `PreviewStripView` 显示，`Codepoint`、buffer、提交、退格行为不变。
- `versionCode 6` / `versionName 1.3.2`；APK 约 369 KB。

## 1.3.1 — 2026-11-20

- **修复**：柔和阴影开关此前只传给数字键；退格/回车仍默认绘制柔光。现在 18 个键都读取
  `Prefs.softShadow`，关闭时全部只保留 3dp 硬阴影。
- `versionCode 5` / `versionName 1.3.1`；APK 约 369 KB。

## 1.3.0 — 2026-11-20

**内置页面同款等宽字体，并补齐可调外观。**

### 新增

- **Cascadia Mono 500/700**（Google Fonts，OFL 1.1）打进 APK：键字、预览标签/码点/U+、页脚、
  设置页微标签/按钮/页脚全部走 `Theme.mono()` / `monoBold()`。CJK 标签按系统 fallback
  （Cascadia 没有 CJK 字形），Latin/数字/码点完全由打包字体绘制。
- 设置页新增 **“OPEN SOURCE LICENSES / 开源许可”**，可查看完整 OFL 与版权。
- **预览条模式**：紧凑（58dp，现状）/ 忠实（102dp、r20、标签 7.5、码点 28、字形 43）。
  badge 和空状态都保留。
- **键区高度**：紧凑 0.85× / 标准 1.0× / 高 1.20×，只重算按钮区域的行高、间距和标签字号；
  预览条高度始终不变。
- **预渲染柔和阴影**：键帽、hover、Enter hover 的暖色柔光，开关放在设置里；不依赖运行时
  blur，所有 API 都能用。
- `Theme.Palette` / `Theme.Mode` 结构预留，深色模式尚未启用；新代码通过 `Theme.palette()` 取色。

### 修复/调整

- 键帽软阴影、预览条模式和高度偏好写入 `SharedPreferences`；IME 重新显示时自动重建面板。
- 设置页新增“KEYBOARD / 键盘”卡片，三种选择即点即存。

### 版本与验证

- `versionCode 4` / `versionName 1.3.0`，同一密钥；APK 约 369 KB。
- 模拟器 31 项验证通过（预览/高度/阴影/字体/许可证）。详见 [verification.md](verification.md)。

## 1.2.0 — 2026-11-20

**键帽交互重做：按压/抬起动画、hover、内侧顶部高光/阴影，并修掉圆点按下跳位的真 bug。**

### 修复

- **圆点相对位置**：`KeycapDrawable.draw()` 里 `bounds` 曾是 `rect` 的别名；按下分支把
  `rect.set(...)` 成一条零高的内阴影线后，圆点用被污染的 bounds 计算坐标，导致按下时向右下
  跳约 5–6dp。改为独立的 `viewBounds/body/inner`，圆点只依赖键体顶部和恒定高度；按下时
  随键帽下沉、半径 1.2×、颜色插值到 ink。
- **内侧顶部高光/阴影**：不再画直线。顶部 1px 高光用 `clipPath` 沿圆角裁剪；按下内阴影改为
  4dp（数字，9% 墨）/ 5dp（动作，35% 黑）的顶部渐变。
- **Paint alpha**：去掉把半透明描边/阴影覆盖成不透明的 `setAlpha(255)`。
- 圆角 15→16dp，按下行程 3→2dp。

### 新增

- 按压/抬起动画：tone 120ms，几何 80ms；`ValueAnimator` + 全局 `ANIMATOR_DURATION_SCALE`
  （开发者选项/无障碍“移除动画”为 0 时直接到终态）。
- Hover：`onHoverEvent` 驱动 1dp 抬升、背景 `#fffaf0`/`#f0e8da`/`#ff704d`、阴影 3→4dp、
  顶部高光增强；按下时抬升归零（`:active` 优先于 `:hover`）。
- 设置页按钮改用 `KeycapButton`，复用同一套进度、hover、内侧阴影与文字颜色插值。
- `Motion` 共享时长/缓动/动画开关判断。

### 版本与验证

- `versionCode 3` / `versionName 1.2.0`，同一密钥签名，可覆盖升级；APK 约 69 KB。
- 模拟器 24 项验证通过，含圆点相对位置、动画开关 0/1、设置页按钮按下态；
  hover 用强制态做视觉验证（模拟器无法注入指针）。详见 [verification.md](verification.md)。

## 1.1.0 — 2026-11-20

**品牌改为 UNiNPUT，并修复真机上 IME 背景透明的问题。**

### 品牌同步（对应新版网页 `UNiNPUT.html`）

- 应用名 / 键盘列表名：`UNiNPUT`（IME 组件 id 仍为 `dev.codepoint.ime/.CodepointImeService`）。
- 设置页标题 `UNiNPUT`，副标题改为 `HEX IME / UNICODE`（与网页手机头部一致）。
- 无障碍空态文案改为「UNiNPUT 码点预览，尚未输入」。
- 网页里的 `UNiNPUT` 品牌改动还有：`<title>UNiNPUT - Code Point Keypad`、
  `brand-copy`、右侧竖排 `u-mark`、`stage::before` 水印、`output-watermark` 字距。
  其中 `u-mark` / `stage::before` / `output-watermark` 属于展示页装饰，键盘里没有对应元素，故未移植。
- 键盘左上角的 `U+` 徽标**保持原样**：新版网页的手机界面里它仍是 `U+`。
- 已核对：新版网页的 JS token 流与旧版完全一致，没有任何功能/布局/交互改动，因此本次只同步视觉与命名。

### 修复

- **真机键盘背景透明、透出下方应用**：IME 窗口是透明 surface，若窗口比输入视图大几 dp
  （导航栏、OEM chrome、Insets 迟到），未覆盖区域会露出应用。现在在
  `onCreate` / `onCreateInputView` / `onStartInputView` / `onWindowShown` 把窗口与 decor
  背景设为纸色，并让 `PaperBackdropDrawable` 先铺一层不透明底色。
- 版本号 `versionCode 2` / `versionName 1.1.0`，同一密钥签名，可覆盖升级。

### 验证

- 模拟器（API 37）新增深色应用背景、3 键导航两项背景不透明验证；共 20 项通过。
- 深色与浅色、手势与 3 键导航下，键盘均为完整纸色，无应用内容透出。
- 详见 [verification.md](verification.md)。真机仍需用户回归确认。

## 1.0.0 — 2026-11-13

首个可安装版本：把 `Index (2).html` 的 16 键码点输入法移植成真正的 Android IME。

### 功能

- `InputMethodService` 实现，`commitText()` 落字，不经过候选词。
- 16 个十六进制键 + 退格 + 回车；竖屏 4×4、横屏 8×2。
- 深色实时预览条：码点 + Android 实际渲染字形（含彩色 emoji）。
- 状态：空 / 合法 / 非法（代理区、> U+10FFFF）/ 不可见字符（点阵）。
- 六位上限；第 7 位清空缓冲并闪橙框。
- 缓冲内退格删位，空缓冲退格删字符；长按连续删除。
- 空缓冲回车：多行输入框换行，搜索/发送框触发编辑器动作。
- 长按预览条切换键盘；点击音与触感；导航栏 Insets 适配；平板最大 620dp 宽居中。
- 设置页：启用/选择键盘、IME 状态、试打框、用法说明。
- 零权限、零第三方依赖、离线构建（aapt2 + javac + d8 + apksigner）。

### 开发过程中修复的问题

1. **软键盘不出现**：模拟器带硬件键盘时，平台默认 `onEvaluateInputViewShown()` 返回 false。覆盖为始终 true。
2. **预览条字形压住标签**：字形原为条高 0.55 倍，改为 0.42 倍并把基线固定在 `h - 9dp`。
3. **长按预览条无反应**：IME 窗口里 `showInputMethodPicker()` 不保证生效；
   改为先 `switchToNextInputMethod(false)`，选择器仅作回退。
4. **设置页状态过期**：只在 `onResume` 刷新，补 `onWindowFocusChanged`；主按钮文案随状态变化。
5. **设置页启动崩溃**：读取 `Settings.Secure.ENABLED_INPUT_METHODS` 在 targetSdk 36 下抛
   `SecurityException`，改为后台线程调用 `InputMethodManager` API。
6. **空态水印过淡**、**页脚与导航栏过挤**：提高水印透明度、调整底部 padding 与页脚字号。

### 验证

- Android 17（API 37）模拟器，1080×2400 / 420dpi，17 项用例全部通过；
  含系统「设置」搜索框中的真实落字与搜索动作。
- `tools/test.ps1`：35 checks 通过。
- APK 签名校验通过，`aapt2 dump permissions` 无任何权限。

## 已知问题

- 真机回归仍不完整；1.1.0 的背景修复需要在报告问题的机型上确认。
- 未做 TalkBack 实机测试。
- 预览字形由系统字体决定，不同 ROM 形状可能不同。
- 平板/折叠屏仅做了最大宽度约束，没有分屏/悬浮键盘适配。
- 设置项目前只有预览条、键区高度、柔和阴影；字号、深色主题、按键音开关与候选/历史功能仍待做。

## 路线图

1. **真机回归 + TalkBack 专项**：无障碍动作、朗读顺序、长按切换键盘的替代入口。
2. **设置页下一批**：深色主题（已有 Palette 结构位）、字号、按键音开关、是否显示页脚；预览/高度/阴影已完成。
3. **码点历史/收藏**：最近用过的码点、常用符号，点击复用。
4. **硬件键盘十六进制输入**：`onKeyDown` 映射 0-9/A-F、Backspace、Enter。
5. **可配置键盘切换手势**：长按预览条之外，增加显式键盘切换键。
6. **平板/折叠屏布局**：按可用宽度而非 orientation 选择 4×4 / 8×2；分屏与自由窗口。
7. **主题化图标/动态取色**：跟随 Material You（当前已提供 monochrome 图层）。
