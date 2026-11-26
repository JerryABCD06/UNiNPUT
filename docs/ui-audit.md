# UNiNPUT UI 自查（v1.2.0 → 1.3.0）

对照对象：新版 `UNiNPUT.html` 的 CSS / JS + 1.2.0 的 1080×2400 实机截图。
原型参考图由 headless Edge 在 390×844 下渲染；仓库里没有 `fonts/`，所以字形走系统 fallback，
排版位置和尺寸可参考，字形本身不作为结论。

![原型与 Android 对比](ui-audit/comparison-411.png)

> 左：原型 390×844；右：Android 411×914dp。右边因为停在设置页，上半部分是设置页，
> 只对比下半部分的预览条 + 键盘。两边不是同一内容，但键区比例、预览条高度可以直接看出。

## 0. 结论

> 这是 1.2.0 的审计基线；1.3.0 已按第 0.1 节的取舍实施（见 0.2）。

1. **交互层的四点已经对齐**：圆点跟随键帽、按下/抬起动画、内侧顶部高光/内阴影、
   hover、设置页按钮复用，这些在 1.2.0 都已实现并验证。
2. 剩下的差异**不是功能 bug**，主要是三类：
   - **键盘被压扁**：原型键是正方形，Android 为了 IME 高度改成了扁平键；
   - **预览条被重新发明**：高度、圆角、badge、空状态都和原型不同；
   - **材质/字体没有全搬**：外层柔和阴影、500 字重、字距、纸张光晕等。
3. 还有两个**状态细节**是明确的不一致，建议优先修：
   - 非法码点时数字用了 `#FFB39A`，原型数字仍是 paper；
   - 不可见字符的点阵尺寸/颜色/边框和原型差别明显。

## 0.1 已确认的取舍（2026-11-20）

- 预览条的 badge 和空状态都保留；2.1 中“去掉 badge / 清空空状态”的建议不再执行。
- 键盘高度以后会做成可调；2.3 的键宽/键高/动作列比例不再当作当前缺陷，等高度设置落地后一起定。
- 因此 2.2 的字号层级只作为“以后想更贴近原型”的可选项，不进入默认修复批次。

## 0.2 1.3.0 已实施

- 预览条 **紧凑 / 忠实** 两套模式已做，badge + 空状态保留（见 `24-preview-faithful.png`）。
- 键区高度 **紧凑 / 标准 / 高** 已做；只改按钮区，预览条高度不变（见 `25-keyboard-tall.png`）。
- 键帽 **预渲染柔和阴影** 已做，设置里可开关；没有运行时 blur，也不需要“系统不支持”判断。
- **Cascadia Mono 500/700** 已打包，所有等宽位置走 `Theme.mono()`/`monoBold()`，许可证入口已加。
- 深色模式未做；新增 `Theme.Palette` / `Theme.Mode` / `Theme.palette()` 结构。
- 1.3.2 补上编码区六格右对齐与前导零显示（仅 `PreviewStripView`，buffer 不变）。
- 1.3.3 为常用不可见字符增加英文短名/自动字号，表外保留点阵。
- 1.3.6 增加系统字体 metrics 适配、窄窗口码点区缩放、键帽/标签宽度约束；未解决极矮窗口总高。
- 1.4.0 增加深色主题（跟随系统/浅色/深色），设置页、键盘、预览条、系统栏统一换色。
- 1.4.1 增加按压动画三档；深色普通键帽顶光变细、变暗、贴边。
- 1.5.0 设置页/键盘使用新 U+ Logo；自适应、legacy 与 Android 13 单色图标更新。
- 2.0.0 增加主题风格：当前（默认）与 Material You；设置页布局保持，键盘/设置换 Material 3 tonal 样式。
- 2.0.1 Material 主题退格/回车改为 Material Icons，当前主题不变。
- 2.1.0 Flat 主题启用：Oparlth 矢量字形、黄绿描边、珊瑚回车；浅/深对调，三档键高均可用。
- 2.2.0 增加 HAPTIC 开关和 TAP SOUND「关/自定义」；自定义下方条件显示「选择音频文件」。
- 2.2.1 修复一次按下多次出声：退格重复不再播音频，并加 40ms 播放合并保护。
- 2.2.2 键盘与设置页应用 Android WindowInsets 安全区；无 OEM 固定兜底。
- 2.3.0 Flat 键盘换成 AGT 字体；非 Current 主题取消按压位移/内部阴影。
- 2.3.1 Flat 动作图标恢复原轮廓，仅按 22dp 绘制对齐 AGT 线宽。
- 2.4.0 新增方形键高：宽度不变，按可见 key body 宽高相等反推行高。
- 2.4.2 Flat AGT 基线整体光学下移；Current footer 缩短；Material/Flat 删除多余底部空白。
- 2.5.0 TAP SOUND 增加「咚咚声」，顺序为关/咚咚声/自定义；咚声不显示文件按钮。

## 1. 量化对照

原型数值按 390×844 的渲染和 CSS 计算；Android 数值来自 `ImePanelView` / `PreviewStripView` /
`KeycapDrawable` 的常量与截图测量。

| 项目 | 原型 | Android 1.2.0 | 备注 |
| --- | --- | --- | --- |
| 预览条 | 358×102，r20，空时全空、无 badge | 391×58，r18，badge + 占位点/幽灵 `U+` | 结构差异最大 |
| 数字键 | ≈63.6×63.6（正方形） | ≈73×45（可见键体 42） | 扁平，比例 1.6:1 |
| 动作列宽 | ≈74.4（1.17× 数字键） | 64（0.88× 数字键） | 方向相反 |
| 键区边距 / 间隙 | 16 / 8、7 | 10 / 8、6 | 更贴边、更紧 |
| 键字 | 25px / 500 / -.01em | 24dp / normal / 0 | 相对键体 57% vs 39% |
| 码点 | 28px / 500 / .025em | 22dp / normal / 0 | 预览反而小于键字 |
| 字形 | 43px serif（约为键字的 1.7×） | 24.4dp（约等于键字） | 预览层级不够 |
| 标签 | 7.5px / 500 / .18em | ≈7dp / normal / .16em | 略小、略紧 |
| 圆点 | 4px，按左上边缘定位，不放大 | 4dp，按中心定位，按下 1.2× | 锚点不同；放大是 1.2.0 的已确认改动 |
| 不可见状态 | 44px 高、7px 点阵、acid 50%、无边框 | 38.5×16.5dp、5.5dp 点阵、acid 25% + 边框 | 明显不同 |
| 无效码点数字 | paper | `#FFB39A`（salmon） | 多了一层错误色 |
| 外层柔和阴影 | 键、预览条都有 | 只有硬阴影；预览用 elevation | 材质变平 |
| 底部注 | 8px / .16em / paper 26%，移动端隐藏 | 7dp / .12em / muted，常驻 | 多了“长按…”提示 |
| 品牌图标 | favicon：`U+` 全 acid | 启动器：`+` 是橙色 | 与 favicon/设置页不一致 |

## 2. P1：结构/比例上的不一致

### 2.1 预览条不是原型那条预览条（已确认保留现状）

原型：`height:102px`（手机）、`border-radius:20px`、内边距 17px、**没有 badge**，
空缓冲时 `replaceChildren()`，整条是纯黑空条。
Android：58dp 高、r18、badge 34dp + 11dp 间距，空缓冲时还画了标签、`U+` 水印和 6 个占位点。
左侧内容的起点从原型的 17px 变成了 66dp。

影响：预览条读起来更像“品牌状态栏”，而不是原型的 suggestion strip；badge 还占掉了
码点区域的宽度。这是目前最显眼的结构差异。

**已确认（2026-11-20）：badge 和空状态都保留，不按“去掉 badge / 清空空状态”改。**
在不改变结构的前提下，只保留这些微调：

- r18 → 20；
- 标签字距 .16 → .18；点与文字间距 4 → 6dp；
- 空状态不要再叠加更多元素（现在 badge + 标签 + 水印 + 6 点已经比较满）。

### 2.2 字号层级倒置（可选）

原型里：`码点 28px > 键字 25px`，`字形 43px ≈ 1.7× 键字`，预览是视觉重点。
Android：`码点 22dp < 键字 24dp`，`字形 24.4dp ≈ 键字`，键字相对键体还更大（57% vs 39%）。
结果就是预览条看起来偏弱、键帽字看起来偏大。

**这是可选项，不进入默认修复批次。** 如果以后想把预览重新做成视觉重点，再考虑：

- 键字 21–22dp；
- 预览条 64–68dp，码点 25–26dp，字形 30–34dp；
- 标签保持 7dp 左右。

### 2.3 键形与动作列比例（延后到高度设置）

原型是 4×4 的正方形键，动作列比数字键更宽（≈1.17×）。
Android 是 73×45 的扁键，动作列反而更窄（64，0.88×）。横屏 8×2 更极端：
键宽约 95–100dp、高 44dp；平板上 4 列键会到 120dp 宽，动作列仍只有 64dp。

影响：键区不像“实体键帽”，退回/回车显得挤；大屏上尤其明显。

**已确认延后**：以下只在高度设置功能里做参考，不是当前修复项。

- 左右边距 14–16dp（原 16）；
- 动作列 72–76dp；
- 行高 47–50dp；
- 平板/横屏给键宽设上限（或限制面板内容宽度），别让键无限变扁。

### 2.4 原型的柔和外层阴影没有移植

这是之前你澄清过“不是重点”的那一层，但从 UI 一致性看确实缺：

- 键常态：`0 5px 8px rgba(75,57,31,.055)`；
- 键 hover：`0 7px 12px rgba(75,57,31,.075)`；
- Enter hover：`0 8px 16px rgba(201,54,21,.2)`；
- 预览条：`0 7px 18px rgba(58,43,24,.13)`。

Android 现在只有 `KeycapDrawable` 的 3dp 硬阴影；预览条用 `elevation=6dp`（中性灰、不是暖棕）。
所以键帽偏平，hover 只有“硬阴影变长”而没有空气感。

### 2.5 底部注是额外元素

原型 `.device-note` 是手机外的 8px 注释，**移动端 media query 直接 `display:none`**。
Android 在键盘里常驻 7dp 的 `U+0000 … / 长按预览切换键盘`，既不是原型的位置，也多了
一条原型没有的提示（设置页的“用法 06”已经写了长按切换）。

建议：删掉“长按…”提示；要么完全隐藏底部注，要么保留纯 `U+0000 — U+10FFFF / 18 KEYS /
6 DIGITS MAX` 并只在足够宽的窗口显示。

## 3. P2：组件细节（3.2 / 3.3 建议先修）

### 3.1 圆点锚点

CSS 的 `left/top` 是圆点的**左上角**：`left:max(9px,14%)`、`top:max(8px,12%)`，直径 4px。
Android 把 `max(9dp,14%)` / `max(8dp,12%)` 当作**圆心**，所以圆点比原型更靠近左上角约 2dp，
相对键体也更大（4dp/42 ≈ 9.5%，原型 4/63.6 ≈ 6.3%）。

修复：圆心 = 边缘偏移 + 半径；紧凑键盘上直径可以降到 3.5dp；按下 1.2× 保留（这是你确认的改动）。
这个改动很小，但会立刻让左上角“安静”下来。

### 3.2 非法码点的数字颜色

原型非法态只把 glyph 变橙、`NO GLYPH`、标签点变橙；`.codepoint` 的数字仍是 paper。
Android 把数字改成了 `#FFB39A`。建议恢复 paper；错误信息已经由橙 × 和 `NO GLYPH` 表达了。

### 3.3 不可见字符的点阵

原型：`min-height:44px`、`background-size:7px 7px`、`rgba(216,255,67,.5)`、圆角 5、无边框，
点阵铺满整个字形区（约 92×44）。
Android：7×3 个 5.5dp 单元（38.5×16.5dp）、acid 25%、外加一圈 14% 边框。

结果是原型是一块“点阵字形”，Android 更像一个小徽章。建议按 7dp 间距、acid 50%、
至少 44dp 高、去掉边框重画。

### 3.4 字重、字距、光学对齐

- 原型所有键字/码点/标签是 `font-weight:500`；Android 的 `Theme.mono()` 是 normal，
  `U+` 又是 bold（`Theme.monoBold()`），所以同一个预览条里出现了 normal + bold 两种字重。
- 键字 `letter-spacing:-.01em`、码点 `.025em`、标签 `.18em`；Android 分别是 0、0、`.16em`。
- 原型 `U+` 是 `.62em` 且 `vertical-align:.11em`；Android 是 `.63em` 但没有上移，跟数字同基线。
- 原型 `.key` 有 `padding-bottom:3px` + `.key-glyph translate(-.5px,1.5px)` 的光学对齐；
  Android 直接用 FontMetrics 居中，垂直位置略有不同。
- Android 没有 `text-overflow:ellipsis`；极宽字形/超长码点没有裁剪（当前 6 位以内不会溢出，
  但这是防御性差异）。

如果不想打包字体，至少把粗体收敛为“正常/统一 bold 二选一”；要更接近原型，可以打包
`Roboto Mono Medium`（约 100–150KB），把键字、码点、标签统一到 500。

### 3.5 预览条圆角、标签间距、码点基线

- r18 → 原型 r20。
- 标签字距 `.16` → `.18`；点与文字间距 4dp → 原型的 6px。
- 码点基线在 58dp 条里是 `h-11dp`（约 81%），原型 group 居中后约 71%；加上键字偏大，
  看起来码点“贴着底边”。
- 预览条阴影用 elevation；原型的 18px 暖棕阴影没有对应。

### 3.6 动作图标

原型的 SVG 是 30×30、`stroke-width:1.9` 的精确 path；Android 用 24 单位 path 的二次曲线近似，
图标实际 22dp，`stroke 1.9 × 22/24 ≈ 1.74dp`。相对图标尺寸更粗，backspace 的圆角和
enter 的转角也和 SVG 有细微差别。建议直接使用原型的 SVG path（`PathParser` 或 VectorDrawable），
stroke 按 `1.9/30` 的比例随图标大小缩放。

### 3.7 纸张渐变/光晕/内阴影

- 原型：`145deg, #f6f1e6 → #f2ecdf 52% → #ece4d5`；Android 是 `#f7f2e7 → #f2ecdf → #ebe3d3`，
  角度近似成左上→右下（约 162deg）。
- 原型光晕：`circle at 82% 22%, rgba(255,255,255,.48), transparent 30%`；
  Android：`82% 18%`、半径 `max(w,h)*0.46`、alpha `.27`。原型更靠下、更集中、更亮。
- 原型还有 `inset 0 0 40px rgba(62,48,25,.045)`；Android 没有，另加了顶部 14% 的分隔线和
  底部 4% 的 grounding 渐变。

这些是“纸张质感”差异，单看小图不明显，和原型并排就能看出 Android 更平。

### 3.8 动效

- 原型的 easing 是 `ease`（cubic-bezier(.25,.1,.25,1)）；Android 用 `DecelerateInterpolator`。
  80/120ms 的时长对齐了，但曲线不同。
- 原型 `suggestion-in`：新码点内容 `opacity 0→1`、`translateY(5px→0)`、`.18s ease-out`；
  Android 预览内容直接出现，没有入场。
- 原型重置闪框：`is-resetting` 保持 140ms + opacity `.12s` 过渡；Android 是 360ms 的
  `flashReset`，偏慢。
- 原型预览条 `box-shadow .18s` 过渡；Android 无。

### 3.9 focus-visible 与读屏文案

原型 `button:focus-visible { outline:2px solid orange; outline-offset:3px; }`。
Android 的 `KeyView` 和 `KeycapButton` 都没有 focus 态绘制；设置页用键盘/DeX 导航时看不到焦点。
IME 窗口本身 `NOT_FOCUSABLE`，但设置页按钮可以用 Tab/D-pad 聚焦，建议给 `KeycapDrawable`
补一个 `state_focused` 的 2dp 橙色内/外描边。

读屏文案也有取舍：原型退格/回车是解释性长句（“退格：输入码点时删除一位，否则删除光标左侧字符”），
Android 只有“退格/回车”。信息更少，但朗读更短；如果在意 TalkBack，可以补上。

## 4. 内部一致性（不涉及原型，也值得统一）

1. **品牌三种画法**：
   - 启动器：ink 底、`U` acid、`+` 橙色（与 favicon 不一致）；
   - 设置页 badge：ink 底、`U+` 全 acid；
   - 预览条 badge：8% paper 底、12% 白边、`U+` acid（为了深色条做的第三种）。
   建议至少把启动器 `+` 改成 acid；预览条 badge 如果保留，明确它是“深色条上的反色版本”。
2. **阴影语言**：预览条用 elevation，键/卡片/按钮只有硬阴影，没有任何地方有原型的柔和层；
   所以深度感不统一。
3. **圆角体系**：试打框 13、键/按钮 16、卡片/预览 18（原型 suggestion 20）。不是错，但要有
   明确层级；如果按原型，预览条应是 20。
4. **字重体系**：键字 normal、预览数字 normal、预览 `U+` bold、标签 normal、badge bold；
   原型是 500 统一、brand 700。建议定义 `mono`（400）/`monoMedium`（500）/`monoBold`（700）
   三档，而不是 normal/bold 混用。
5. **左右边距**：键盘 10dp，设置页内容 22dp；同一应用两个屏幕的“页边距”不一致。可以都收到
   16–22dp 的同一档。
6. **字号单位**：设置页文本用 dp 而不是 sp，系统字体放大不生效；键盘固定尺寸可以理解，
   但设置页作为普通 Activity 应该尊重 fontScale。
7. **响应式宽度**：键盘内容有 620dp 上限，设置页没有最大宽度；平板/折叠屏上设置页会被拉满，
   两个页面的宽度策略不一致。
8. **试打框顶部高光**：`FieldDrawable` 仍是“从圆角内缩后画一条直线”的旧实现，不沿圆角裁剪；
   和 1.2.0 已修的键帽/卡片高光方式不一致。属于设置页内部的旧细节。

## 5. 刻意适配（不算 bug，但要知道）

- 键盘整体高度约 315dp（屏高 34%），原型 suggestion+keyboard 约占 46%；为了 IME 可用性压扁。
- 没有移植原型的状态栏、品牌页头、CJK 字体选择、输出区、光标、home bar；这是 IME 的取舍。
- 横屏 8×2、竖屏 4×4 是移动端适配；原型只有一个 390×844 画布。
- 设置页是新增页面，不是原型的一部分；它复用 token 和键帽效果，但不要求和原型逐像素。
- 长按退格连删、长按预览切换键盘、触感/音效、空状态提示，都是 IME 行为扩展。
- 圆点按下 1.2× 是你明确要求的，保留；它本来不在 CSS 里。
- 预览 badge + 空状态保留；键盘高度将可调，键形比例不按原型强行改。

## 6. 建议的修复批次

### 批次 A（1.2.1，低风险，建议先做）

1. 非法码点数字恢复 paper。
2. 不可见字符点阵：7dp 间距、acid 50%、约 44dp 高、无边框。
3. 圆点锚点改为“边缘偏移 + 半径”，紧凑键盘直径 3.5dp。
4. 预览条 r20；标签 `.18em`；码点 `.025em`；`U+` 上移 `.11em`；键字 `-.01em`。
5. 底部注去掉“长按…”提示，或直接隐藏。
6. 启动器 `+` 改 acid，和 favicon/设置页一致。
7. 键字与预览字重先统一到 normal（或统一 bold），不要 U+ bold、数字 normal 混用。

### 批次 B（1.3.0，需要调布局）

8. **等高度设置落地后再做**：按用户选择的键高重新分配预览条/键字/动作列；当前不预设固定比例。
9. 外层柔和阴影（键、按钮、预览条），用缓存的 9-patch/bitmap，避免每帧 blur。
10. 纸张渐变/光晕/40px 内阴影精确对齐。
11. `ease` 曲线、`suggestion-in`、闪框 140ms + 120ms、预览阴影过渡。
12. focus-visible、文本裁剪、fontScale、平板/横屏键宽上限。

### 批次 C（可选）

14. 打包 Roboto Mono Medium/对应字重，替换系统 monospace；CJK serif 仍是系统字体。
15. 用原型 SVG 精确替换动作图标 path。
16. 品牌方案（预览 badge 已决定保留，只需统一启动器 icon 的 `+` 颜色）。

## 8. 字体打包成本（2026-11-20 实测）

先区分“全套”的三种含义，否则数字会从 0.1MB 跳到 150MB：

| 打包内容 | 原始字体 | APK 增量（deflate 后） | 安装后 |
| --- | ---: | ---: | ---: |
| 等宽：Roboto Mono 400 + 500 | 0.15 MB | ≈0.09 MB | 0.15 MB |
| 等宽：Cascadia Mono（Windows 原型字形） | 0.35 MB | ≈0.15 MB | 0.35 MB |
| Noto Sans + Noto Serif（Latin/Greek/Cyrillic，VF 全字重） | 3.94 MB | ≈2.3 MB | 3.94 MB |
| Noto Sans + Noto Serif SC（简中，VF 全字重） | 40.9 MB | ≈25.5 MB | 40.9 MB |
| Noto Sans + Noto Serif 五地区（SC/TC/HK/JP/KR，VF 全字重） | 150.5 MB | ≈87.4 MB | 150.5 MB |
| 全 Noto 所有文字系统 | 数百 MB–GB 级 | 不适合放进 APK | — |

说明：

- 以上 CJK 字体是 Windows 上现成的 `NotoSansSC-VF.ttf` / `NotoSerifSC-VF.ttf` 等
  **变量字体**，一个文件覆盖全部字重；CJK 字体本身已包含 Latin，不需要再额外打 Noto Sans Latin。
- APK 增量按本项目的 zip deflate 实测比例（CJK 约 58–62%）估算；如果 Android 要求字体
  **不压缩存储**，APK 增量就等于“原始字体”一列。
- 当前 APK 只有约 69KB；最轻的 Roboto Mono 方案只增加到约 0.16MB，五地区全套会变成约 87MB。
- 可变字体在 Android 8.0+（API 26）才能完整取字重；minSdk 21 的旧设备用
  `Typeface.createFromAsset` 通常只会拿到默认 400。要兼容旧设备上的 500 字重，需要静态
  Regular/Medium 两份，体积会再增加。
- 原型 `--serif` 用的是 Noto Serif SC/TC/HK/JP/KR；`--sans` 实际是 Helvetica/Arial/Microsoft YaHei，
  **不是 Noto Sans**；`--mono` 首选 Cascadia Mono，Android 上则回退到系统 monospace。
- 这个键盘要渲染任意 Unicode 码点；只打包子集字体虽然能降到几 MB，但缺字会落到系统 fallback，
  可能出现 tofu，和“全套”目标冲突。

### 8.1 许可证（2026-11-20 核对）

| 字体 | 许可证 | Reserved Font Name | 备注 |
| --- | --- | --- | --- |
| Roboto Mono | SIL OFL 1.1 | 无 | Google Fonts 当前版本；版权归 The Roboto Mono Project Authors |
| Cascadia Mono | SIL OFL 1.1 | “Cascadia Code” | 版权归 Microsoft；Cascadia Code/Mono 同项目 |
| Noto Sans / Noto Serif（含 CJK） | SIL OFL 1.1 | 以各字体 OFL 声明为准 | Noto 项目整体 OFL，打包时同样附版权+许可证 |

两家 Mono 都是 **OFL 1.1**，不是 GPL，也不要求 App 开源：

- 可以随闭源/商业 App 打包、嵌入、再分发，也可以卖 App；不能把字体本身单独售卖。
- 每一份分发包里要保留**版权声明 + OFL 许可证文本**；最好在设置里加一个“开源许可”入口，
  让用户能直接查看，而不是只塞在 APK 里。
- 允许修改/子集化，但修改版必须继续用 OFL；如果字体声明了 Reserved Font Name，
  修改版不能继续用这个名字。
- Cascadia 的 RFN 是 “Cascadia Code”。**原样打包** `CascadiaMono.ttf` 没问题；
  如果以后为了省体积做子集化/改字形，改名为例如 “UNiNPUT Mono”，不要继续叫 Cascadia。
- Roboto Mono 的 OFL 头没有声明 RFN；修改/子集化后仍须保留 OFL 和版权，商业使用没问题。
- OFL 不授权商标：可以说“使用 Roboto Mono / Cascadia Mono”，但不能用 Google/Microsoft
  的名义暗示背书，也不要把字体名做成 App 品牌。

参考：[Roboto Mono OFL](https://raw.githubusercontent.com/google/fonts/main/ofl/robotomono/OFL.txt)、
[Google Fonts METADATA](https://raw.githubusercontent.com/google/fonts/main/ofl/robotomono/METADATA.pb)、
[Cascadia Code LICENSE](https://raw.githubusercontent.com/microsoft/cascadia-code/main/LICENSE)。

### 8.2 系统字体策略

- Android 的 `sans-serif` / `serif` 是**通用家族名**，由系统 `fonts.xml` 解析；常见组合是
  Roboto/Noto Sans + Noto Sans CJK，以及 Noto Serif/Noto Serif CJK，但**不是 CDD 固定保证**。
  Samsung、小米、华为、OPPO、vivo 等会替换成 SamsungOne、MiSans、HarmonyOS Sans、OPPO Sans
  等；用户还可以在主题里换字体。
- 请求 `Typeface.create("serif", NORMAL)` / `"sans-serif"` 是正确做法；**不要写死**
  `"Noto Serif"` / `"Noto Sans"`，OEM 上可能没有这个 family 名。
- `serif` 的 CJK 回退不保证一定是衬线：有的 ROM 缺 Noto Serif CJK 时会把中文回退到 sans，
  同一字符在不同手机上字形可能不同。要跨设备固定预览字形，只能打包（例如 Noto Serif SC）。
- `serif` 没有 `serif-medium` 这样的通用 500 family：`Typeface.create("serif", NORMAL)` 是 400，
  `BOLD` 是 700；要真正 500 需要打包字体，或接受合成粗体。`sans-serif-medium` 是 sans 的例外。
- 所以策略是：**serif/sans 用系统泛型，mono 打包**。键字/码点/标签对等宽字形最敏感，
  Roboto Mono 或 Cascadia Mono 只增加 0.09–0.15MB；CJK 继续走系统，APK 不膨胀。
- 如果以后在真机上发现某 ROM 的 `serif` 中文实际回退成 sans，再单独考虑打包 Noto Serif SC
  （约 24MB 原始 / 15MB APK），而不是一开始就上五地区全套。

**实施记录（2026-11-20）**：已打包 Google Fonts 的 **Cascadia Mono Medium/Bold**
（500/700，OFL 1.1）到 `app/src/main/assets/fonts/`，通过 `Theme.install()` 加载；
IME 内所有 `Theme.mono()` / `Theme.monoBold()` 位置（键字、预览标签/码点/U+、页脚、设置页
微标签/按钮/页脚）都已切到该字体。Cascadia Mono 没有 CJK 字形，`码点`/`字符`/`不可见`
按系统 fallback 渲染（和网页一致）；Latin/数字/码点全部走打包字体。设置页新增
“OPEN SOURCE LICENSES / 开源许可”入口，APK 从 69KB 增至约 357KB。

### 建议

1. **性价比最高**：只加 `Roboto Mono 400/500`（≈0.09MB）或 `Cascadia Mono`（≈0.15MB），
   解决键字/码点/标签的等宽字形；CJK 继续用系统 Noto/宋体。
2. **想固定预览的字形**：只加 `Noto Serif SC VF`（≈24MB 原始 / ≈15MB APK），
   日/韩/港台继续走系统；这样不会一下增加 87MB。
3. **要五地区全部固定**：≈87MB APK / 150MB 安装体积；对一个键盘来说太重，建议做可选字体包，
   不放进基础 APK。
4. **不建议**为了“全套 Noto”把 Sans/Serif 的所有文字系统都打进去；那是 GB 级，且系统字体
   已经覆盖大部分脚本。

## 7. 代码位置

- 布局/边距/动作列/行高：`app/src/main/java/dev/codepoint/ime/ui/ImePanelView.java`
- 预览条高度、badge、码点/字形/标签：`app/src/main/java/dev/codepoint/ime/ui/PreviewStripView.java`
- 键帽/圆点/阴影：`app/src/main/java/dev/codepoint/ime/ui/KeycapDrawable.java`
- 按键尺寸/字重：`app/src/main/java/dev/codepoint/ime/ui/KeyView.java`
- 纸张：`app/src/main/java/dev/codepoint/ime/ui/PaperBackdropDrawable.java`
- 设置页边距/字体：`app/src/main/java/dev/codepoint/ime/SettingsActivity.java`
- 启动器图标：`app/src/main/res/drawable/ic_launcher_foreground.xml`
