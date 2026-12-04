# 设计移植笔记：从 HTML 界面到 Android IME

原型是 `Index (2).html`；1.1.0 起对应它的新版 `UNiNPUT.html`（只改了品牌，见文末）。
它原本是一个模拟手机屏的网页：纸面底、深色预览条、4×4 十六进制键区、
右侧退格/回车动作列，以及一个演示用的输出区和光标。

Android 输入法和网页有一个根本区别：**IME 只负责产生文本，不拥有输入框**。
因此这次移植不是把整页 HTML 塞进 WebView，而是拆成三件事：

1. 视觉上把「纸面 + 深色预览条 + 键帽」搬进键盘面板；
2. 行为上把原型的「16 键 → 码点缓冲 → 建议条 → 落字」改成「16 键 → 缓冲 → commitText」；
3. 把只属于演示页面的部分（输出区、光标、状态栏、机身边框、键盘事件）删掉。

## 逐项对照

| 原型 | Android 实现 | 说明 |
| --- | --- | --- |
| `body` 深色网格背景 | 无 | 那是展示页的舞台，不属于键盘 |
| `.phone` 机身 / `.status-bar` / `.home-bar` | 无 | 系统已有状态栏与手势条 |
| `.screen` 纸面渐变（145°、82%/22% 白光） | `PaperBackdropDrawable` | 同样用 `LinearGradient` + `RadialGradient` 复刻 |
| `.app-header` 品牌区 | 设置页页头 | 键盘里压缩成预览条的 `U+` 徽标 |
| `.type-row` SC/TC/HK/JP/KR 切换 | **删除** | 见下文「关于 CJK 字体切换」 |
| `.output` 输出区 / 光标 / 点击移动 | **删除** | 真 IME 的输出进目标应用，键盘不持有文本 |
| `.suggestion` 深色建议条（108px 高） | `PreviewStripView`（58dp 高） | 保留标签、码点、字形、橙色边框闪烁 |
| `.keyboard` 4fr : 1.08fr 网格 | `ImePanelView` 键区 + 动作列 | 竖屏 4×4，横屏 8×2 |
| `.key` 键帽 | `KeycapDrawable` + `KeyView` | 硬阴影、1px 墨线、按下转 acid、左上墨点 |
| `.action.backspace` / `.action.enter` | 同两个位置 | 素材直接用原型 SVG 的 path 数据 |
| 六位上限 | 保留 | 预览条画出 6 个占位点 |
| 第七位清空 + 橙闪 | `reject()` + `PreviewStripView.flashReset()` | 加拒绝触感 |
| 空栏退格删字 | `sendDownUpKeyEvents(KEYCODE_DEL)` | 比手写删除更兼容选区/组合输入 |
| 空栏回车换行 | `performEditorAction()` / `KEYCODE_ENTER` | 搜索框里回车 = 搜索，而不是换行 |

## 尺寸换算

原型按 CSS px 设计（手机屏 390×844，接近 dp）。移植时以 dp 为单位重排：

| 元素 | 原型 | Android |
| --- | --- | --- |
| 预览条 | 108px | 58dp（竖屏）/ 54dp（横屏） |
| 码点文字 | 28px | 22dp（`h * 0.38`） |
| 字形 | 43px | 24dp（`h * 0.42`） |
| 键高 | 88px | 45dp |
| 键圆角 | 16px | 15dp |
| 键间距 | 7px | 6dp |
| 动作列宽 | 1.08fr | 64dp（竖屏）/ 62dp（横屏） |

整个键盘竖屏高度约 315dp（含导航栏 Insets），接近 Gboard 带工具栏的高度；
横屏 8×2 布局约 190dp，给应用留出足够空间。

## 关于 CJK 字体切换（为什么删掉）

原型里的 SC / TC / HK / JP / KR 是**网页控制的字体**：页面渲染字形，所以能随时换 Noto Serif 的
地区变体，演示 Han 统一表意文字的异体差异。

真 Android 输入法没有这个权力：`commitText()` 只是把码点交给目标应用，字形由**那个应用的字体和
系统字体回退**决定。键盘能改的只有自己预览条里的字体 —— 那会变成一个纯装饰、且会误导用户的开关
（「我明明选了日本字形，微信里为什么还是中国字形？」）。所以这里删掉该控件，预览条直接用
`Typeface.SERIF` 渲染系统实际会给的字形。

如果以后想把它作为「仅预览字体」的偏好设置加回来，`PreviewStripView` 里加一个 `Typeface`
参数即可，不应把它放进主键盘面板。

## 交互细节

- **按下**：`KeyView` 自己处理 touch，按下瞬间 `performHapticFeedback(KEYBOARD_TAP)` +
  `playSoundEffect(CLICK)`；键帽在 80ms 内下沉 2dp、填色 acid，颜色/阴影 120ms；抬起才触发输入（长按退格则交给连发）。
- **长按退格**：380ms 后每 55ms 发一次；缓冲里还有数字时先删数字，删空后连续删字符。
- **回车**：缓冲为空时才看 `EditorInfo`：多行输入框或 `IME_FLAG_NO_ENTER_ACTION` → 发
  `KEYCODE_ENTER`；否则 `performEditorAction(action)`，这样搜索框回车是搜索、发送框回车是发送。
- **非法码点**：`D800–DFFF`、`> U+10FFFF`、空缓冲按回车且无编辑器动作时，清空缓冲 +
  橙色边框闪烁 + 拒绝触感，不写任何文本。
- **Logo／齿轮入口**：短按预览左侧打开设置页；可切换显示 Logo 或齿轮；长按切换已移除。

## 与原型不同的取舍

1. **没有输出区**：这是 IME，文本落在别人的输入框里；设置页的「试打」框承担了演示功能。
2. **没有 SC/TC 切换**：理由同上。
3. **预览条多了 6 个占位点**：原型用图例写「6 digit limit」，键盘里没有图例位置，
   改成占位点更直观。
4. **键区高度变小**：原型是 390×844 的展示机，4×4 键区接近正方形；
   真机键盘必须给应用让位，所以键变扁、横屏改 8×2。
5. **新增长按连删、点击音、键盘切换**：网页不需要，真键盘需要。

## 1.1.0：UNiNPUT 品牌同步

新版网页 `UNiNPUT.html` 与旧版的差异经逐行核对，**JS token 流完全一致**（3914 / 3914），
没有任何功能、布局或交互改动；变化只有品牌：

| 网页位置 | 旧版 | 新版 | 是否移植 |
| --- | --- | --- | --- |
| `<title>` | U+ 码点输入法 | UNiNPUT - Code Point Keypad | 是（应用/设置页名） |
| meta description | U+ 码点输入法… | UNiNPUT：… | 仅文档 |
| `.screen` aria-label | Unicode 十六进制码点输入法 | UNiNPUT 码点键盘 | 参考（预览条读屏文案加 UNiNPUT） |
| `.brand-copy strong` | 码点输入 | UNiNPUT | 是（设置页标题） |
| `.u-mark` | 大号 `U+`（serif） | 竖排 `UNiNPUT`（mono，30–50px） | 否：这是桌面展示墙的装饰，键盘没有对应元素 |
| `.stage::before` | `U+` 水印（38vw） | `UNiNPUT` 水印（15vw） | 否：同上 |
| `.output-watermark` | 字距 -.16em | 字距 -.06em | 否：演示输出区不移植 |
| `brand-mark`（手机左上角徽标） | `U+` | `U+`（未变） | 保留为预览条 `U+` 徽标 |

因此 Android 端只改了应用名、IME 名、设置页标题/副标题与空态读屏文案，
键盘布局、预览条、配色、键位、状态机全部不动。设置页副标题用网页手机头部的
`HEX IME / UNICODE`，比原来的 `CODE POINT IME / UNICODE` 更贴近新版品牌。


## 2.10.1：高光贴合与页脚

- 深色 Current 键帽高光在矩形 clip 下会从圆角上缘露出；现在先裁到 inner 圆角路径，再裁顶部条带。
- 设置页版本页脚只保留版本号，移除品牌/原型/无第三方库说明。

## 2.10.0：制作者页

- 设置底部新增制作者入口，打开独立 About 页；作者 Øparlth Κappa Psi、Wang Yunzheng，MIT。
- 第三方开源许可从设置底部的弱链接移入 About 页的 54dp 大按钮，继续使用完整许可对话框。
- 中英文/zh-CN 三套资源同步。

## 2.9.3：输入法语言热更新

- 记录 `panelLocaleTag`；`onStartInputView`/`onConfigurationChanged` 发现应用 locale 变化时重建面板。
- 不再依赖强制停止输入法服务才应用新语言。

## 2.9.2：输入法跟随应用语言

- `InputMethodService` 的 base resources 默认可能沿用系统 locale，不自动继承应用级 locale。
- 新增 `LocaleSupport`：API 33+ 读取 `LocaleManager.getApplicationLocales()`，用 `createConfigurationContext` 包装 service/panel context。
- 系统 en + 应用 zh-CN 时，设置页和输入法本体均显示中文。

## 2.9.1：响应式设置与输入法本地化

- `ChoiceLayout` 按文本自然宽度决定 4/2/1 列，行内按钮统一到最高高度；顶部两按钮过长时自动堆叠。
- 输入法预览标签、footer、无障碍连接词全部使用字符串资源；服务 context 跟随应用 locale。

## 2.9.0：中英文资源

- 中文基资源：分区标题 `ENGLISH / 中文`，选项值 `中文 ENGLISH`，说明文字中文，品牌名保留。
- English：`values-en` 纯英文；中文（中国）：`values-zh-rCN`。
- `res/xml/locales_config.xml` 注册 `zh-CN`、`en`，Manifest 增加 `android:localeConfig`。

## 2.8.2：深色选项描边

- 深色 Material 的 keyStroke 从 outlineVariant 提升为 outline；选项按钮、卡片和输入框边框在深色背景上可见。
- Material You 蓝与 Material 莫奈共用，不改变浅色。

## 2.8.1：莫奈取色优化

- 选中态/按压态从 primaryContainer 改为 Material 3 的 secondaryContainer/onSecondaryContainer。
- 系统 neutral 只有 0/50/100 等档位；在 98/96/92 的 surface container 缺失处，用相邻 neutral 混色补齐。
- 仍全部来自 `system_accent*` / `system_neutral*`；Material You 蓝不受影响。

## 2.8.0：隐藏桌面图标

- 新增 `LauncherAlias` activity-alias，所有 MAIN/LAUNCHER 只放在 alias 上。
- 设置页 `DESKTOP ICON / 桌面图标` 用 `PackageManager` 开关 alias；不杀 IME、不禁用 SettingsActivity。
- 隐藏后仍可从键盘左侧 Logo／齿轮进入设置，再恢复图标。

## 2.7.3：普通图标回归

- 2.7.1 的单色审计误改了 `ic_launcher_foreground`，导致普通图标变大。
- 恢复 foreground 的 0.29106/20.995 变换；monochrome 仍保持 66dp 安全区缩放。

## 2.7.2：重复音效标签与位置

- 标题从「长按连发」改为「长按退格重复音效」。
- 从 HAPTIC 下方移到音量条下方，选项与音量操作连在一起。

## 2.7.1：莫奈单色图标审计

- Android 13（API 33）才支持 themed app icon；Android 12 只有 UI Monet，不渲染 launcher monochrome。
- `monochrome` 为 108dp 单色透明层，实际图形按 66×66dp 安全区缩放并保持 ≥48dp。
- v33 `adaptive-icon` 才声明 `<monochrome>`，v26 不声明。

## 2.7.0：长按连发、双 Material、立体改名

- 长按退格新增「REPEAT SOUND / 长按连发」；开启后每次 Repeat 同时播放音效，节拍与震动一致。
- Material You 拆分：Material You 蓝固定 M3 蓝色板；Material 莫奈读取系统 accent1/2/3 与 neutral1/2 全角色。
- 「当前」主题更名为「立体」，内部 `Style.CURRENT` 保持兼容。

## 2.6.2：触控、图标安全区、立体动作图标

- 音量拖动禁用父容器拦截，消除上下微动导致的断触。
- App 图标回到 Android 规范：adaptive/monochrome 66×66dp 安全区，legacy 108 画布 6dp 内缩。
- Current 退格/回车改用原型 SVG 精确路径与 1.9 stroke，不再用手写近似 Path。

## 2.6.1：音量条边缘修正

- 拇指在 0%/100% 时会因描边/圆环超出 View 边界而被横向裁切。
- 给绘制和触摸映射同时加入按主题计算的 edge inset；Current/Material/Flat 两端完整。

## 2.6.0：设置入口与齿轮

- 移除长按预览条切换输入法；短按左侧 Logo 打开设置页。
- 新增 `Logo / 齿轮` 偏好；齿轮按 Current/Material/Flat 分别用纸键帽、圆形 tonal、描边方形。
- 预览条只在 Logo 区域拦截触摸，其他区域不响应。

## 2.5.6：主题化音量条

- 用自绘 `VolumeSlider` 替代原生 SeekBar：Current 凹槽+纸键帽拇指，Material tonal
  胶囊+圆环拇指，Flat 细描边+方形酸绿拇指。
- 保留 0–100 持久化、实时百分比、键盘/无障碍操作；音量同时作用于咚咚声与自定义。

## 2.5.5：保留 Logo 边框

- 设置页 Logo 与键盘预览徽标恢复原有圆角框/描边；只替换框内的新 SVG 图标。
- APP 图标资源仍是源 SVG 全 viewport，不添加内边距；adaptive 的系统 mask 除外。

## 2.5.4：音量与全幅 Logo

- 点按音效新增 `sound_volume`（0–100），咚声和自定义都通过同一 `TapSound` 音量播放。
- Logo 源 SVG 是 226.77 全幅方图：APP 图标 legacy/adaptive/monochrome 按完整 viewport
  映射；设置页与预览徽标保留圆形边框，只替换框内图标。
- 音量条用原生 SeekBar，颜色取自当前 Palette，并实时显示百分比。

## 2.5.3：状态与生命周期整理

- `AppearanceConfig` 成为 Service 与 View 之间的不可变配置快照；`InputSession`/`InputState`
  统一 buffer、校验和预览状态。
- `PreferenceKey`、`ImeStatusChecker`、`SoundFileImporter`、`PressFeedbackController` 拆出；
  音频导入后台化、临时文件校验、旧文件备份；许可列出全部第三方资产。
- `Theme.Palette` 改用 Builder；UI 文案资源化；补 56 项 JVM 检查和 APK 契约检查。

## 2.5.2：小地球崩溃修复

- vivo V2361A / Android 16 上，系统 IME 导航栏的小地球点击会在输入法进程内调用
  `Vibrator.vibrate()`；应用未声明 `VIBRATE`，主线程抛 `SecurityException`，进程被杀。
- 这个调用在系统 `NavigationBarView` 内，应用代码无法 catch；必须声明 normal 权限
  `android.permission.VIBRATE`。
- 崩溃造成的键盘消失、切不过去、设置看似回退，都是同一次进程终止的连锁现象。

## 2.5.1：咚咚声加载修复

- AOSP OGG 原本在 APK 重打包时被 Deflate 压缩；`SoundPool.load(context, resId)`
  无法直接打开，导致无声音。
- `build.ps1` 的 repack 对 `.ogg` 使用 `NoCompression`，APK 内为 Stored；实测 load status=0。
- 自定义音频走文件路径，不受影响。

## 2.5.0：AOSP 咚咚声

- 内置 AOSP KeypressStandard OGG，作为「咚咚声」，放在关和自定义之间。
- 默认仍为关；Apache-2.0 NOTICE 随 APK 提供。
- SoundPool 预加载资源；自定义选项仍只有选择时才出现文件按钮。

## 2.4.2：光学基线、footer、底部空隙

- AGT 的 cap-height 视觉中心高于字体线框中心；用参考字形 `0` 的 ink bbox 计算整体 offset，
  只改 Flat。
- Current footer 去掉「长按预览切换键盘」文案；入口改为点按 Logo／齿轮。
- Material/Flat 之前为无 footer 的视觉平衡多留了 14/12dp；现在统一收掉，避免出现一段空白。

## 2.4.1：方形精确修正

- 2.4.0 把横向 margin 又从 KeyView 宽度里扣了一次；但 keycap 实际铺满 KeyView，margin 在 View 外部。
- 2.4.1 直接用 KeyView 宽度作为可见 body 高；Current 再加 3dp 硬阴影，其余不变。
- 方形现在宽高误差只剩整数像素取整。

## 2.4.0：方形键高

- 只增加高度选项，不触碰任何宽度逻辑；排版仍由现有 weight 决定。
- 在 `onMeasure` 里读取当前内容宽、左右安全区、动作列和 spacer，反推出实际 key view
  宽度，再减去左右 margin 得到可见 body 宽度；行高等于该 body 宽度。
- Current 的 keycap body 还会被 3dp 硬阴影占去高度，因此行高额外加 3dp；Material/Flat
  不加。
- 预览条高度固定；方形只让键区变高，不改变宽度。

## 2.3.1：恢复 Flat 动作图标

- 2.3.0 自定义描边 Path 的图标形状与原型不完全一致；2.3.1 恢复原 Oparlth SVG 轮廓。
- 只把绘制尺寸从 26dp 调到 22dp，使填充轮廓的线宽与 AGT 的约 0.07em 笔画比例一致；未改形状、颜色和触发逻辑。
- 仅 Flat 受影响；Material/Current 不变。

## 2.3.0：AGT 字体与静止反馈

- 直接嵌入 Abstract Geometric Typeface Regular OTF，只在 Flat 键盘的 0–9/A–F 使用；
  预览条、设置页、Current、Material 都不换字体。
- 移除旧 Oparlth 数字/动作矢量在 App 内的使用；动作图标改成描边 Path，线宽按 AGT 的
  字形笔画比例（约 0.07 × 字号）计算，避免图标比字体更粗。
- Material/Flat：取消按键下沉、hover 上浮和按压内部凹陷阴影；Current 原样保留。
- 标题栏/安全区/其他主题不受影响。

## 2.2.2：安全区

- 不针对具体 OEM 写固定底部高度；统一读取 WindowInsets 的五个相关类型并取并集。
- IME 顶部只计 display cutout，避免把状态栏高度误加进键盘；设置页才计状态栏。
- 底部同时考虑手势区与系统覆盖层；系统条隐藏时 inset 变为 0，键盘留白自动回收。

## 2.2.1：音效单次触发

- 长按退格的重复计时器只触发震动，不再重复播放点击音效；一次物理按下对应一次声音。
- `TapSound` 增加 40ms 合并窗口，防止同一触摸事件链重复调用 `play()`。
- 自定义音频的预加载与私有目录复制逻辑不变。

## 2.2.0：触感与音效

- Haptic 默认开，使用 KEYBOARD_TAP；off 时不触发。音效没有内置资源，因此只有关/自定义。
- 自定义音效通过系统文件选择器复制进私有目录；设置里只有选中「自定义」后出现选择按钮。
- SoundPool 在键盘视图创建时预加载，保证首键低延迟；视图销毁时释放。
- 关闭 View 的系统 click，避免系统音效和自定义音效叠加。

## 2.1.0：平面主题

- 使用 Oparlth 自绘矢量字形，键帽不再走系统字体；退格/回车也用同套 SVG。
- 扁平语言：无阴影、无渐变，深/浅键帽 + 1.5dp 黄绿描边 + 珊瑚回车。
- 浅色与深色是键帽/字形对调；黄绿 #BFD065、珊瑚 #E26E5B、深键 #21221E、
  浅字/浅键 #F1EBDE 固定。页面底色选用近黑绿/暖米白。
- 三档键高沿用现有紧凑/标准/高，字形与图标不随高度缩放。
- 顶部预览条保留现有 Logo/码点/字符内容，不做空条占位。

## 2.0.1：Material 动作图标

- Material You 使用 Material Icons backspace / keyboard_return 的 filled 24dp 路径，
  不再复用原型的描边图标；tint 跟随 onSurface / onPrimary。
- 当前主题保持原型自绘图标；平面主题后续可复用材质图标分支。
- `contrastOn()` 改为 WCAG 对比度选择黑/白，确保动态 Material 主色上的回车图标可读。

## 2.0.0：主题风格系统

- 当前主题保持原版纸/墨设计，作为默认。
- Material You 采用 Material 3 的角色色：surface / surfaceContainerHigh /
  primary / primaryContainer / onSurfaceVariant；API31+ 动态主色，旧版本回退 baseline。
- 键盘：48dp 键行、12dp 圆角、tonal 填充、无硬阴影/描边、无键帽圆点；预览条抬成
  surfaceContainerHigh，字体改为 sans，hex 代码保留 mono。
- 设置页只替换样式：布局、卡片顺序、控件数量不变；新增顶部主题风格行。
- 平面 FLAT 作为第三项保留；2.1.0 已启用。

## 1.5.0：新 Logo 与单色图标

- 用户提供的 `uninput-logo.svg` 作为权威几何；Android 端生成 `logo_mark`、自适应
  foreground、legacy 图标和 v33 monochrome 层。
- 设置页 46dp LogoView、键盘预览 34dp 徽标都使用同一矢量；深色下用细边把暖黑
  图标块从深色条上分开。
- 自适应图标把 U+ 缩到圆/方遮罩内；单色层只保留 U+ 剪影，供 Android 13 主题图标着色。

## 1.4.1：按压动画开关与深色顶光

- 原动画依赖 `ValueAnimator` 的全局 duration scale，无法表达「开」覆盖系统关闭动画。
  改用 `Motion.Player`：SYSTEM 读系统 scale，ON 固定 120ms，OFF 瞬时。
- 设置页增加「按压动画」三档；KeyView 和 KeycapButton 共用。
- 深色键帽顶光从 2dp/高亮改为 1px 贴边、约 18% 原 alpha；浅色完全保留旧观感。

## 1.4.0：深色模式

- Web 原型先做暖黑屏幕、奶油文字、深石键帽、反相 glider、acid 品牌块；Android 沿用同一材料语言。
- `Theme.Palette.LIGHT/DARK` 保存完整 token；`Prefs.theme_mode` 默认 `SYSTEM`。
- `Theme.resolvedMode()` 在 SYSTEM 时读取 `uiMode`；Service 监听配置变化重建面板，设置页通过 recreate 应用显性选择。
- 预览条在深色下用 `#1D1E18` 从键盘背景 `#151611` 抬起，避免整块死黑。
- 键帽/设置按钮保留硬阴影和按下酸绿；action/primary 按下反相为奶油底 + ink 图形。
- 设置页主题行为显性三档，默认跟随系统。

## 1.3.6：字体与极端比例加固

- 预览字形不再用固定 baseline 直接画：按右块可用宽高测量，必要时缩放并居中。
- 六格码点字段按左块宽度缩放，320dp faithful 不再压到分隔线。
- 键帽图标上限受键宽/键身约束；数字标签按宽度缩；标签超宽尾部省略。
- 未解决的是面板总高超过极矮窗口时的窗口级裁切，见 `layout-edge-audit.md`。

## 1.3.3：不可见字符短名

- 右侧绿字区在图元/点阵之外，新增常用空格/控制/格式字符的英文短名（SPACE、TAB、LF、
  ZWSP、BOM 等）。名称表是 curated，不依赖 `Character.getName()` 的平台差异。
- 名称在紧凑/忠实两种预览中都位于标签下方；按可用宽高自动缩字号（紧凑 14→9dp，
  忠实 16→10dp）并换行，表外字符保留点阵。
- 只改显示；码点 buffer、提交、退格、编码区补零规则都不变。

## 1.3.2：编码区可视补全

- 输入 buffer 仍是原始 1–6 位；UI 用**六格右对齐**显示，数字顺序不变（`21` 不是 `12`）。
- 合法标量（含不可见/控制符）把显示补到 4 位；补的 `0` 是 virtual，暗色，不进入 buffer。
- 最左边两个空位保留：`U+ · · 0 0 2 1`；`1F600` 只补到 5 位，显示 `U+ · 1 F 6 0 0`。
- 用户输入的前导 `0` 原样保留，不做归一化；非法码点不补。
- 仅显示层变化，提交/退格/六位上限完全不变。

## 1.3.0：可调外观与字体

- **等宽字体**：网页 `--mono` 在 Windows 上首选 Cascadia Mono，因此打包 Google Fonts 的
  Cascadia Mono 500/700（OFL 1.1）。不使用 Windows 系统字体文件（其 EULA 不同）。
  CJK 标签仍由系统 fallback 补字形，和网页一致。
- **预览条**：保留 badge 与空状态；提供紧凑（58dp，现状）与忠实（102dp、r20、7.5/28/43）
  两套显式度量，不把高度简单乘到字号上。
- **键区高度**：只重算下方按钮区（行高、间距、键字），预览条高度固定；三档 0.85/1.0/1.20。
  以后可把档位换成连续滑杆。
- **柔和阴影**：用软件 Bitmap + BlurMaskFilter **预渲染**，避免每帧 blur；颜色/偏移按网页的
  `0 5px 8px` / hover `0 7px 12px` / Enter hover 橙色光近似。开关只控制绘制。
- **深色模式**：本次不做，只新增 `Theme.Palette` / `Theme.Mode` 结构与 `Theme.palette()`，
  新代码通过 palette 取色；现有 light token 等做 dark 时再迁移。

## 1.2.0：键帽交互对齐

1.2.0 把原型里靠 CSS `transition` / `:hover` / `:active` 表达的细节搬到了 Android：

| 原型 | Android |
| --- | --- |
| `transition: transform .08s, background-color .12s, box-shadow .12s` | `ValueAnimator` tone 120ms；geometry 在 80ms 完成；受系统动画开关控制 |
| `.key:active { transform: translateY(2px) }` | 键体下沉 2dp，阴影偏移 3→0dp |
| `.key:hover { transform: translateY(-1px) }` + 背景/阴影变化 | `onHoverEvent` 驱动 1dp 抬升、背景/阴影插值，按下时抬升归零 |
| `inset 0 1px 0 rgba(255,255,255,.8)` | `clipPath` 到圆角内的 1dp 高光（hover .9；Enter .2） |
| 按下 `inset 0 2px 4px rgba(22,21,17,.09)` / `inset 0 2px 5px rgba(0,0,0,.35)` | 顶部 4dp/5dp 渐变内阴影，alpha 9%/35% |
| `::after` 4px 墨点，`:active` 变 ink | 位置相对键帽固定，按下 1.2×、颜色插值到 ink |
| 16px 圆角 | 16dp 圆角 |

修复的根因：`KeycapDrawable.draw()` 曾把 `bounds` 写成 `rect` 的别名，按下分支为了画内阴影把
`rect.set(...)` 成一条零高度线，随后圆点用被污染的 `bounds` 计算位置，导致按下时圆点向右下
跳了约 5–6dp。现在 `draw()` 使用独立的 `viewBounds/body/inner`，圆点只依赖 `body.top` 和
恒定的键体高度。另一个开发期 bug 是 `Paint.setAlpha(255)` 覆盖了半透明描边/阴影的 alpha，
已移除。

设置页按钮不再是“TextView + 静态背景”，而是 `KeycapButton`，复用同一套进度、hover、
顶部高光/内阴影与文字颜色插值。
