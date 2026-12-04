# 架构与实现

本文说明这个输入法**怎么运转**：系统如何把键盘叫起来、按键如何变成字符、
自定义绘制的分层、线程与 Insets 的处理，以及以后要扩展时应该改哪里。

代码全部在 `app/src/main/java/dev/oparlth/uninput/`，约 1.5k 行 Java，没有 AndroidX / 第三方库。

## 1. 总览

```mermaid
flowchart LR
    subgraph System["system_server"]
        IMMS[InputMethodManagerService]
    end
    subgraph App["目标应用（任意）"]
        EV[EditText / 自定义 View]
    end
    subgraph IME["dev.oparlth.uninput 进程"]
        SVC[CodepointImeService]
        PANEL[ImePanelView]
        PREVIEW[PreviewStripView]
        KEYS[KeyView × 18]
        CAP[KeycapDrawable]
        CORE[Codepoint]
        SET[SettingsActivity]
    end
    IMMS <-->|bind / show / hide| SVC
    EV <-->|InputConnection commitText / key events| SVC
    SVC -->|onDigit / onBackspace / onEnter| PANEL
    PANEL --> PREVIEW
    PANEL --> KEYS
    KEYS --> CAP
    SVC --> CORE
    PREVIEW --> CORE
    SET -.->|同一个 APK，可选| SVC
```

要点：

- **IME 是 Service**，不是 Activity。系统用 `android.permission.BIND_INPUT_METHOD` 绑定它，
  它通过 `InputConnection` 与当前输入框对话。
- 键盘 UI 是一个普通 `View` 树（`ImePanelView`），由 `InputMethodService` 放进
  `TYPE_INPUT_METHOD` 窗口；窗口高度 = view 的测量高度。
- 16 个键与动作列是自绘 `View`；预览条也是自绘。只有试打框和设置页用系统控件。
- 同一个 APK 里还有一个普通 Activity（设置/试打页），它和 IME 运行在**同一个进程**。

## 2. 生命周期时序

```mermaid
sequenceDiagram
    autonumber
    participant App as 目标应用
    participant Sys as system_server (IMMS)
    participant IME as CodepointImeService
    participant View as ImePanelView

    App->>Sys: 点击输入框 / requestShowSoftInput
    Sys->>IME: bind（首次）
    IME->>IME: onCreate() → setCandidatesViewShown(false)
    Sys->>IME: onCreateInputView()
    IME->>View: new ImePanelView(this, callback)
    Sys->>IME: onStartInputView(EditorInfo)
    IME->>IME: digits.clear()；应用导航栏 Insets
    IME->>View: setDigits("") → 预览条重绘
    Note over IME,View: 用户点击键位
    View->>IME: onDigit('4') / onBackspace() / onEnter()
    IME->>IME: 更新 StringBuilder digits
    IME->>View: setDigits("4F60")
    IME->>App: commitText("你", 1)（回车且合法时）
    Sys->>IME: onFinishInputView()
    IME->>IME: 清空缓冲
```

关键方法：

| 方法 | 作用 |
| --- | --- |
| `onCreate` | 关闭候选视图；记录当前方向 |
| `onCreateInputView` | 构造 `ImePanelView`（只在这里 new，保证视图生命周期干净） |
| `onStartInputView` | 每次唤出都重置码点缓冲、重新挂 Insets 监听、重设窗口背景 |
| `onWindowShown` | 窗口显示后再次把 Window/decor 背景设为纸色（防 OEM 窗口尺寸差） |
| `onFinishInputView` | 清空缓冲，避免下次带出旧码点 |
| `onConfigurationChanged` | 竖屏 ↔ 横屏切换时重建面板（4×4 ↔ 8×2） |
| `onEvaluateInputViewShown` | 强制 `true`：即使接了硬件键盘也显示软键盘 |
| `onEvaluateFullscreenMode` | 永远 `false`：6 个键不需要横屏全屏提取视图 |

## 3. 码点状态机

```mermaid
stateDiagram-v2
    [*] --> Empty
    Empty --> Composing: 按 0-9 / A-F
    Composing --> Composing: 再按数字（< 6 位）
    Composing --> Composing: 退格删一位
    Composing --> Empty: 退格删空
    Composing --> Rejected: 第 7 位
    Composing --> Rejected: 回车且非法（代理区 / > U+10FFFF）
    Composing --> Committed: 回车且合法标量
    Committed --> Empty
    Rejected --> Empty
    Empty --> Newline: 回车（换行 / 编辑器动作）
    Newline --> Empty
```

- 缓冲是 `StringBuilder`，最多 6 位（`Codepoint.MAX_DIGITS`）。
- 「非法」是预览层的派生状态：`Codepoint.parse()` 得到整数后由 `isScalar()` 判定；
  非法时仍允许继续输入/退格，只有按回车才拒绝并清空。
- `reject()` 做三件事：清空缓冲、让预览条闪 360ms 橙色内描边、发拒绝触感
  （API 30+ 用 `HapticFeedbackConstants.REJECT`，否则 `LONG_PRESS`）。

## 4. 类职责

```
dev.oparlth.uninput
├─ CodepointImeService        IME 生命周期、输入动作、Insets、设置入口、配置快照比较
├─ AppearanceConfig           Prefs + Theme 的不可变快照，Service/View 的单一配置入口
├─ SettingsActivity           启用/选择/试打/外观设置/用法（纯代码布局）
├─ PreferenceKey              设置行的资源、值、读写与是否 recreate
├─ ImeStatusChecker           后台查询 IME 启用/选中状态（generation/cancel 生命周期）
├─ SoundFileImporter          后台复制/校验/备份替换自定义音频
├─ Prefs                      SharedPreferences：预览模式、键区高度、柔和阴影
├─ core/Codepoint             纯 JVM：解析、标量校验、不可见判定、格式化
├─ core/InputSession          可变 buffer + 单一 append/backspace/clear API
├─ core/InputState            不可变 buffer 快照（digits/scalar/valid/invisible）
└─ ui/
   ├─ ImePanelView            根容器：预览条 + 键区 + 动作列 + 页脚、测量与 Insets 应用
   ├─ PreviewStripView        深色预览条（全部 Canvas 绘制）
   ├─ KeyView                 单个按键：绘制、按压/hover 动画、预渲染柔光、长按连发、触感/音效、无障碍
   ├─ KeycapDrawable          进度驱动的键帽视觉（按压/hover 0..1），键帽与设置页按钮共用
   ├─ KeycapButton            设置页按钮：TextView + KeycapDrawable + 同一套动画
   ├─ PressFeedbackController 共享按键/按钮的 press/hover 动画状态机
   ├─ Motion                  共享时长/缓动/动画开关判断（120ms，几何 80ms）
   ├─ PaperBackdropDrawable   纸面背景 + 高光 + 内描边
   ├─ FieldDrawable           设置页试打框背景
   └─ Theme                   颜色 / dp / sp / Typeface；Palette/Mode 解析跟随系统
```

### 状态与配置边界

- `AppearanceConfig.load()` 是 Service/View 之间唯一的配置快照；`equals()` 决定是否重建。
- `InputSession` 是 buffer 的唯一写入口；`InputState` 是预览、校验和提交共用的只读快照。
- `SoundFileImporter` 在后台复制、用 `MediaMetadataRetriever` 校验，并在旧文件备份成功
  后才替换；失败恢复旧文件。
- `ImeStatusChecker` 用单线程 executor；`cancel()`/`shutdown()` 使旧结果失效。

### CodepointImeService

- 持有唯一的 `InputSession`，所有键事件都汇到这里；`AppearanceConfig` 是视图重建的
  唯一配置签名，不再维护 10 个 `applied*` 字段。
- `onDigit(char)`：`InputSession.append` 成功则更新预览；满 6 位走 `reject()`。
- `onBackspace()` / `onBackspaceRepeat()`：`InputSession.backspace` 成功则更新预览，
  否则 `sendDownUpKeyEvents(KEYCODE_DEL)`。
- `onEnter()`：从 `InputState` 取 scalar/valid，合法且 connection 存在则
  `commitText(text, 1)`；空缓冲 → `performEnterOrAction()`。
- `performEnterOrAction()`：读 `EditorInfo.imeOptions`：
  - 多行输入框或 `IME_FLAG_NO_ENTER_ACTION` → `KEYCODE_ENTER`（换行）
  - 否则有明确 action（搜索/发送/完成）→ `InputConnection.performEditorAction(action)`
  - 都没有 → `KEYCODE_ENTER`
- `onOpenSettings()`：短按预览左侧 Logo／齿轮时用 `FLAG_ACTIVITY_NEW_TASK` 打开
  `SettingsActivity`；长按切换输入法已移除。
- `onConfigurationChanged`：方向变化时重建输入视图并清空缓冲。
- `applyOpaqueWindowBackground()`：把 IME 窗口与 decor 的画布铺成纸色，详见第 6 节。

### ImePanelView

`FrameLayout`，只做布局与测量：

- 内部 `column`（垂直 LinearLayout）承载预览条、键区、页脚；column 被限制最大宽度
  （竖屏 620dp，横屏铺满），在平板上居中，背景仍铺满全屏。
- 键区由 `buildPad()` 生成：`rows × columns`（竖屏 4×4、横屏 8×2），每行 `weight=1`，
  每个键四边 3dp 边距，键高由 `buildPadHeight()` 精确算出，避免 wrap_content 抖动。
- 右侧动作列宽 64dp（横屏 62dp），两键等高。
- `onMeasure()` 用 `MeasureSpec.EXACTLY` 手动测量 column，再把最终高度
  `setMeasuredDimension(width, columnHeight)` 报给系统 —— IME 窗口的高度就由它决定。
- `setNavInset(px)` 把导航栏高度加到 column 底部 padding；不改变其他内容位置。
- 预览条 Logo 区短按 → `callback.onOpenSettings()`；其余区域不拦截触摸。

### PreviewStripView

完全自绘（一个 `View`，没有子控件），绘制顺序：

1. 圆角墨色底 + 120° 白色斜向高光
2. 1px 内描边（`#13FFFFFF`）
3. 左侧 `U+` 徽标（34dp 圆角方块）
4. 标签行：4dp 圆点 + `CODE POINT / 码点`（等宽 0.115×条高，最小 7dp）
5. 码点：橙色 `U+` + 纸色数字 + 未输入槽位的暗点
6. 分隔线 + 右侧字形块（86dp）：标签 + 字形
7. 重置时叠加橙色内描边（`ValueAnimator` 360ms，`DecelerateInterpolator`）

尺寸全部由条高 `h` 推导：码点 `0.38h`、字形 `0.42h`、徽标 34dp、内边距 13dp。
字形基线固定在 `h - 9dp`，保证不会压住顶部标签。

状态：

| 状态 | 条件 | 右侧 |
| --- | --- | --- |
| 空 | `digits` 为空 | 10% 纸色 `U+` 水印 + `GLYPH / 字符` |
| 合法 | `isScalar(cp)` | acid 绿 serif 字形（emoji 为彩色位图） |
| 非法 | 代理区 / 超出范围 | 橙色 `×` + `NO GLYPH`，圆点变橙 |
| 不可见 | 空格 / 控制符 / 组合符 / BOM | acid 点阵 + `GLYPH / 不可见` |

无障碍：`setAccessibilityLiveRegion(POLITE)`，每次更新 `contentDescription`
（"码点 U+4F60，字符 你"），由系统负责朗读；不再手动发 `TYPE_ANNOUNCEMENT`。

### KeyView

自绘按键，不依赖 `TextView` / `Button`：

- `TYPE_DIGIT`：等宽数字；`TYPE_BACKSPACE` / `TYPE_ENTER`：用原型 SVG 的 path 画图标。
- 按下：`performHapticFeedback(KEYBOARD_TAP)` + `playSoundEffect(CLICK)` 立即触发；键帽在 80ms 内
  下沉 2dp（颜色/阴影 120ms），抬手才触发输入。
- Hover：`onHoverEvent` 驱动 1dp 上移 + 高亮；按下时 lift 归零，等价于 CSS `:active` 覆盖 `:hover`。
- 长按退格：380ms 后每 55ms 回调一次 `onRepeat`；移出触摸范围会取消。
- `performClick()` 被重写为回调 `Listener.onKey()`，因此 TalkBack 的"双击激活"也能用。
- `onInitializeAccessibilityNodeInfo` 把类名标成 `android.widget.Button`。

### KeycapDrawable

一个**进度驱动**的 `Drawable`，复刻原型的键帽：

- `VARIANT_DIGIT`（纸色）、`VARIANT_ACTION`（米灰）、`VARIANT_PRIMARY`（橙）、`VARIANT_CARD`（卡片）
- 3dp 硬阴影（hover 4dp，按下归零）；阴影色按变体不同（普通=墨 17%，Enter=橙深）
- 1px 墨线、16dp 圆角；顶部 1px 高光/内阴影用 `clipPath` 沿圆角裁剪，不再画直线
- 键体高度恒定，按下只下沉 2dp；fill/shadow/highlight 均由 `pressTone`、`pressGeometry`、`hoverTone` 插值
- 圆点位置相对键帽固定（随键帽下沉，按下 1.2×、颜色转 ink）；这条在 1.2.0 修掉了一个
  `bounds`/`rect` 别名导致的坐标污染 bug
- `setProgressDriven(true)` 后由宿主每帧推送进度；否则回退到 `state_pressed`/`state_hovered` 的瞬时切换
- 设置页按钮用 `KeycapButton` 驱动同一套进度，文字颜色也按进度插值

### core.Codepoint

纯 Java，无 Android 依赖，被 JVM 测试直接覆盖：

```java
parse("4F60")        // 0x4F60；非法/空/超长返回 -1
isScalar(cp)         // 范围 + 排除 D800–DFFF
isInvisible(cp)      // 空格/控制符/组合符/BOM/双向控制符…
displayCode(cp)      // "4F60"，至少 4 位大写
toText(cp)           // String(Character.toChars(cp))
```

## 5. 线程模型

- **主线程**：IME 生命周期、触摸、绘制、`commitText`、`sendDownUpKeyEvents`。
- **后台线程**：设置页的输入法状态检查（`Thread("ime-status")`，daemon）。
  结果通过 `runOnUiThread` 回到主线程；用 `volatile statusCheckRunning` 去重。

为什么设置页的状态检查必须异步：

1. 这个 APK 同时是 IME 和普通应用，IME 与 Activity 在**同一个主线程**。
2. `InputMethodManager.getEnabledInputMethodList()` 是同步 binder 调用；
   如果此刻 system_server 正在等待本进程完成 IME 绑定，主线程再等 system_server 就形成环。
3. 另外，`Settings.Secure.ENABLED_INPUT_METHODS` 对 `targetSdk > 33` 不可读
   （会抛 `SecurityException`），所以只能用 IMM API，并接受它可能慢的事实。

输入路径上没有磁盘、网络、反射或第三方 SDK；按键音/触感是系统服务调用，
在极端卡顿的模拟器上可能放大卡顿，但不会改变状态机。

## 6. Insets 与高度

- `onStartInputView()` 里给 `ImePanelView` 设置 `OnApplyWindowInsetsListener`，
  同时读一次 `decor.getRootWindowInsets()` 作为兜底，取 `navigationBars().bottom`
  （API < 30 用 `getSystemWindowInsetBottom()`）。
- 导航栏高度通过 `column` 的底部 padding 增加，不遮挡页脚。
- 高度组成（竖屏，实测 1080×2400/420dpi 下 827px ≈ 315dp）：

| 部分 | 值 |
| --- | --- |
| column 顶部 padding | 8dp |
| 预览条 + 下边距 | 58 + 8dp |
| 键区（4 行） | 4×45 + 3×6 + 6 = 204dp |
| column 底部 padding | 8dp |
| 页脚（含边距） | 约 12dp |
| 导航栏 Insets | 实际值（手势导航约 24dp） |

- 横屏（8×2）总高约 190dp：预览 54dp、键高 44dp、无页脚、动作列 62dp。
- 平板：竖屏内容最大 620dp 并水平居中；横屏铺满宽度（键盘只有两行，宽度不敏感）。

### 6.1 窗口不透明背景（1.1.0）

IME 窗口由系统创建成**透明 surface**，只有输入视图负责绘制自己的 bounds。真机上窗口可能比
输入视图高几 dp（导航栏、OEM 键盘 chrome、Insets 晚到、悬浮键盘），这些区域就会露出后面的应用。

`CodepointImeService.applyOpaqueWindowBackground()` 在 `onCreate` / `onCreateInputView` /
`onStartInputView` / `onWindowShown` 四个时机做兜底：

```java
window.setBackgroundDrawable(new ColorDrawable(Theme.PAPER)); // 窗口层
window.getDecorView().setBackgroundColor(Theme.PAPER);        // decor 层
```

另外 `PaperBackdropDrawable.draw()` 的第一行是 `canvas.drawColor(Theme.PAPER)`，
即使某个 GPU 上渐变 shader 初始化失败，也不会出现整块背景被跳过的情况。

## 7. 绘制与性能

- 所有自绘 `View` 都复用 `Paint`，`onDraw` 里不分配大对象（`RectF` 是字段）。
- 没有每帧动画；唯一动画是重置闪烁（360ms）和系统提供的窗口 Insets 动画。
- 阴影是手绘的硬边矩形，不用 `elevation`（预览条除外，它用 6dp elevation 形成柔光）。
- 键盘按下只 `invalidate()` 当前键，不全局重绘；预览条只在缓冲变化时重绘。

### 7.1 键帽状态与动画（1.2.0）

- `Motion` 统一时长：tone 120ms，geometry 由 `tone × 1.5` 推导，在 80ms 完成；
  `ValueAnimator` 天然遵循 `ANIMATOR_DURATION_SCALE`，`Motion.enabled()` 在开关为 0 时直接跳到终态。
- `KeyView` 的 `onTouchEvent` 只负责状态机（pressed/repeat/click），视觉由两个进度值驱动：
  - `pressTone`：填色、内阴影、圆点大小/颜色、硬阴影偏移；
  - `pressGeometry`：键体下沉 2dp；
  - `hoverTone`：背景、顶部高光、阴影偏移；`hoverGeometry` 决定 `translationY(-1dp)`。
- `KeycapButton` 复用同一套进度：`TextView` 的按下状态由系统维护，但背景 Drawable 的
  `progressDriven` 关闭状态映射，改由按钮自己的 `ValueAnimator` 推送，文字颜色同步插值。
- 所有父容器（键区行、按键行、卡片、按钮行）都设置为 `clipChildren=false`，hover 的
  1dp 抬升不会被裁掉；键盘键本身还有 3dp 边距，即便父级裁剪也安全。

### 7.2 可调外观与字体（1.3.0）

- **字体**：`assets/fonts/CascadiaMono-Medium.ttf` / `CascadiaMono-Bold.ttf` 是 Google Fonts
  的静态 500/700 实例（OFL 1.1），通过 `Theme.install()` 在 Service/Activity 启动时加载；
  所有等宽文本都走 `Theme.mono()` / `monoBold()`。CJK 字符由系统 fallback 补足。
  `assets/licenses/CascadiaMono-OFL.txt` 在设置页的“开源许可”里可读。
- **预览模式**：`Prefs.KEY_PREVIEW_MODE` 控制 `PreviewStripView` 的紧凑/忠实度量；
  忠实模式固定 102dp、r20、7.5/28/43 的字号；`ImePanelView` 只改预览高度和边距。
- **键区高度**：`Prefs.KEY_HEIGHT_MODE` 为 0.85/1.0/1.20 三档；只缩放 `rowHeightPx()` /
  `rowGapPx()` / 键字大小，预览条高度不变。面板重建由 Service 的偏好签名检测触发。
- **柔和阴影**：`KeyView` 首次绘制时用软件 Bitmap + `BlurMaskFilter` 生成键帽柔光缓存，
  之后按 hover/press 进度只调 alpha/偏移；开关只跳过绘制，不在每帧做 blur。
- **深色模式**：`Prefs.KEY_THEME_MODE` 为 SYSTEM(0)/LIGHT(1)/DARK(2)，默认 SYSTEM；
  `Theme.resolvedMode()` 读取 `uiMode` 并选择 `Palette.LIGHT/DARK`。所有视图通过
  `Theme.palette(context)` 取色；Service 在 `onConfigurationChanged` / `onStartInputView`
  检测主题变化并重建面板，SettingsActivity 通过 `recreate()` 应用显性选择。
- **主题三档设置**：设置页 `THEME / 主题` 行提供「跟随系统 / 浅色 LIGHT / 深色 DARK」；
  默认跟随系统。系统栏、AlertDialog、输入框、键帽、预览条和设置卡片都参与换色。
- **按压动画**：`Prefs.KEY_PRESS_ANIMATION` 为 SYSTEM/ON/OFF；`Motion.Player` 用主线程
  16ms 帧驱动，SYSTEM 使用系统 duration scale，ON 固定 120ms（系统 scale=0 也生效），
  OFF 直接到终态。KeyView 与 KeycapButton 共用。
- **深色顶光**：`KeycapDrawable.drawTopHighlight()` 在 dark 下用 1px 贴边线、约 18% 的
  原高光 alpha；light 保留原来的 2dp 顶光。
- **品牌资产**：`brand/uninput-logo.svg` 是权威几何；`logo_mark.xml` 用于设置页/键盘，
  自适应图标 foreground 使用 108×108 安全区缩放，`mipmap-anydpi-v33` 额外提供
  `ic_launcher_monochrome.xml` 白色 U+ 剪影供 Android 13 主题图标使用。
- **主题风格**：`Prefs.KEY_THEME_STYLE` 当前支持 CURRENT（默认）/ MATERIAL_YOU；
  FLAT 已预留但未开放。`Theme.palette(context)` 同时解析风格与 light/dark，
  Material 调色板在 API 31+ 用 `system_accent1_*` 动态主色，旧版本回退 Material 3 baseline。
  Palette 还携带 key/card/preview 圆角、阴影、字体选择，供 Canvas 视图统一切换。
- **Material 动作图标**：Material 主题加载 `ic_backspace_material`（backspace）和
  `ic_enter_material`（keyboard_return）两个 filled vector，按当前 contentColor tint；
  当前主题继续用 `KeyView` 内的自绘描边路径。
- **平面主题字体**：Flat 键盘内嵌 `assets/fonts/AbstractGeometricTypeface-Regular.otf`，
  KeyView 在 Flat 下用该 Typeface 绘制 0–9/A–F；只在键盘使用，预览和设置页不换字体。
  退格/回车恢复原 Oparlth SVG 轮廓，只按 AGT 笔画比例缩放到 22dp 绘制；不重绘形状。
  `brand/oparlth/` 保留动作图标源文件；Flat 数字不再使用该目录的旧字形。浅色键帽/深色字形与深色键帽/浅色字形对调，
  描边和回车色保持固定。
- **静止反馈**：`Palette.current()` 只在 CURRENT 为 true；`keyPressSinkDp()` 对
  Material/Flat 返回 0，KeyView/KeycapButton 的 hover translation 只在 CURRENT 生效，
  KeycapDrawable 的按压内部阴影也只在 CURRENT 绘制。
- **方形键高**：`Prefs.HEIGHT_SQUARE`；`ImePanelView.onMeasure()` 用现有宽度权重和
  安全区 padding 算出实际 KeyView 宽；KeyView 的 keycap 铺满自身，横向 margin 在 View
  外，因此直接以 KeyView 宽作为可见 body 高。Current 额外加入 3dp 硬阴影偏移。宽度、
  动作列、间距、预览条都不改。
- **Flat 基线**：AGT 用参考字形 `0` 的 `getTextBounds()` ink center，而不是
  ascent/descent 线框中心；这个整体偏移只用于 Flat。
- **Footer/底部空隙**：Current footer 只保留码点范围和键数说明；Material/Flat
  不再添加 footer 的等高空隙，baseBottomPadding 统一为基础值，安全区另行叠加。
- **触感与音效**：`Prefs.KEY_HAPTIC` 默认 true，KeyView 用
  `HapticFeedbackConstants.KEYBOARD_TAP`；`Prefs.KEY_SOUND_MODE` 为 OFF/DONG/CUSTOM。
  DONG 从 `res/raw/keypress_standard.ogg`（AOSP，Apache-2.0）加载；自定义文件由
  ACTION_OPEN_DOCUMENT 选择并复制到 `filesDir/tap_sound.*`；`ImePanelView` 创建时用
  SoundPool 预加载（USAGE_ASSISTANCE_SONIFICATION），`onDetachedFromWindow` 释放；
  关闭系统 click，避免与内置/自定义音效重复。**该 OGG 必须以 Stored 方式打包**：
  `SoundPool.load(Context, resId, ...)` 需要未压缩资源，压缩后可能返回失败且无声音。
- **权限面**：Manifest 只声明 `android.permission.VIBRATE`。Android 16 的系统 IME
  导航栏（小地球等）在输入法进程内调用 `Vibrator.vibrate()` 做点击反馈；未声明时
  主线程会抛 `SecurityException`，进程被杀。这个调用位于系统 `NavigationBarView`，
  应用代码无法 catch，只能声明 normal 权限。
- **安全区**：`SafeInsets` 统一取 `systemBars`、`displayCutout`、
  `mandatorySystemGestures`、`systemOverlays`、`tappableElement` 的并集；
  键盘只把 cutout 计入顶部，设置页计入状态栏；左右为导航栏/挖孔/overlay 的最大值，
  底部为所有相关 inset 的最大值。没有 vivo/iQOO 固定高度兜底，系统条隐藏后留白自然收起。
- **编码区**：`PreviewStripView` 固定六格右对齐；合法标量按 `4 - digits.length()` 计算
  virtual zeros，写在用户输入左边的槽位，最左边两格保持空位点；virtual zeros 不进入 buffer。
- **不可见名称**：`InvisibleNames` 是 curated 短名表；`PreviewStripView` 在右侧绿字区
  自动缩字号/换行绘制；表外仍走点阵，不影响编码区与 buffer。
- **字体适配**：预览字形按 `Paint.measureText()` + `FontMetrics` 缩放/居中；六格字段和
  键帽图标/标签有宽度上限；标签尾部省略。详见 `layout-edge-audit.md`。

## 8. 扩展点

| 想做什么 | 改哪里 |
| --- | --- |
| 换配色 / 字体 | `ui/Theme.java`（所有色值都在这里） |
| 调整键盘高度 / 键高 / 圆角 | `ImePanelView` 的 `dpi(...)` 常量、`KeycapDrawable.radiusDp` |
| 改预览条排版 | `PreviewStripView.onDraw()`；紧凑/忠实两套显式度量 |
| 加外观设置 | `Prefs` + `SettingsActivity.buildKeyboardCard()`；设置值在 IME 重建时读取 |
| 加一个键（例如"清空"） | `ImePanelView` 的 `labels`/键盘行 + `Callback` 新方法 + service 实现 |
| 改横屏布局 | `ImePanelView` 的 `compact` 分支（columns/rows/尺寸） |
| 改主题配色 | `Theme.Palette.LIGHT/DARK` 与 `Theme.palette(context)` |
| 加设置项 | `SettingsActivity` + `SharedPreferences`，IME 在 `onStartInputView` 读取 |
| 支持硬件键盘敲十六进制 | 覆写 `InputMethodService.onKeyDown()`，映射 0-9/A-F |

## 9. 技术债与边界

- 外观有 SharedPreferences 设置；主题三档、预览、高度、阴影都会在 IME 重建时读取。
- 键位与 Logo 入口都可以点击；Logo 入口暴露为无障碍 `ACTION_CLICK`。
- 平板/折叠屏只做了最大宽度约束，没有分屏/悬浮键盘适配。
- 预览字形依赖系统字体；不同 ROM 下同一个码点的形状可能不同。
- 真机回归仍不完整：1.1.0 的窗口背景修复已在模拟器的深色应用/3 键导航下验证，仍待报告问题的真机确认。
- 没有 R8/资源压缩（APK 已经 414 KB，主要是字体；代码本身仍很小）。
- Hover 只做了强制态的视觉验证，指针事件路径尚未在鼠标/触控笔设备上实测。
- 深色模式已实现，但系统主题切换时 SettingsActivity 会按 Android 默认行为重建，输入焦点/键盘可能短暂收起；IME 侧会在配置变化时重建面板。
