# 极端比例与字体适配审计（1.3.6）

审计对象：预览条、键帽、面板测量。目标不是覆盖所有厂商字体，而是保证**符合 Android
字体规范**（正常 ascent/descent、1em 左右字宽）的系统 serif/sans 字体在常见窗口比例下
不被裁切、不越界。

## 1. 结论

已修复 4 类边缘行为：

1. **预览字形按固定基线绘制**：原来只按 `0.42 × 高度` 估算，不检查系统字体实际
   ascent/descent；某些 serif/CJK fallback 的 ascent 接近 1.16em，紧凑模式下字顶会贴到
   标签，底部也可能越过安全区。现在按右块可用宽高测量、必要时缩放，并在盒内垂直居中。
2. **faithful 模式的六格码点区在 320dp 宽窗口溢出**：`U+` + 6×16.8dp + 间距约
   123dp，而左块只有约 114dp，会压到分隔线。现在按左块宽度整体缩放 `U+` 和六格字号。
3. **键帽图标在极窄键上溢出**：图标原先最小 22dp，窄分屏键宽可能只有十几 dp。现在
   图标尺寸上限同时受键宽和键身高度约束；数字标签也按可用宽度缩小。
4. **左/右标签不设上限**：`CODE POINT / 无效码点` 等在窄窗口可能越界；现在通过
   `fitLabel()` 做尾部省略。

## 2. 关键测量

### 2.1 预览条

- 紧凑：高 58dp，右块 86dp，左块在 411dp 窗口约 190dp。
- 忠实：高 102dp，右块 92dp，左块在 411dp 窗口约 220dp。
- 320dp 窗口、faithful：内容宽 300dp，`leftX≈62dp`，`dividerX≈182dp`，
  `leftWidth≈114dp`；原字段约 123.6dp → 溢出约 9.6dp。缩放后约 25.8dp 字号，字段约
  114dp。
- 字形盒：`top = labelBaseline + 3dp`，`bottom = h - 4dp`；紧凑可用高约 30dp，
  原 24.4dp 字形在 ascent 1.16em 时字顶约 20.7dp，正好贴标签；现在按 metrics 缩放/居中。
- 名称：14/16dp，自动缩到 9/10dp；当前短名均能单行，表外仍点阵。

### 2.2 键帽

- 竖屏 4 列在 320dp 窗口键宽约 55dp；横屏 8 列约 29dp。
- 横屏 240dp 分屏时键宽约 19dp；图标旧最小 22dp 会溢出，数字标签也可能超宽。
- 修复后图标上限 `min(width-4dp, bodyHeight-4dp)`，数字标签按 `width-8dp` 缩字号。

### 2.3 面板

- `ImePanelView.onMeasure()` 仍按内容高度 `setMeasuredDimension`，没有按窗口可用高度
  截断或滚动；极矮窗口（例如高度小于约 360dp 且同时 faithful + 高键区）仍可能被系统
  窗口裁切。这是窗口级限制，不是字体 metrics 问题，本次未改。

## 3. 仍存在的边界

| 风险 | 状态 | 说明 |
| --- | --- | --- |
| 极矮窗口 + faithful + 高键区 | 记录 | 面板总高可能超过窗口；没有滚动容器 |
| 宽度 < 约 280dp 的 freeform/分屏 | 部分缓解 | 标签省略、码点缩放；设置页按钮仍可能拥挤 |
| 名称表加入超长名称 | 记录 | 名称会在最小字号/可用行数处省略；当前短名不受影响 |
| Android font_scale | 记录 | IME 全部用 dp/sp 固定；系统字体缩放不会改变键盘字号，也不会造成裁切 |
| 厂商 serif 的极端 metrics | 缓解 | 预览字形按实际 metrics 缩放；标签仍使用固定基线，但 Android 规范字体均在安全区 |

## 4. 验证

- `tools/test.ps1`：35 项逻辑检查通过。
- `tools/build.ps1`：aarch64 构建/签名通过，versionCode 10 / versionName 1.3.6。
- 代码路径使用 `Paint.measureText()`、`getFontMetrics()`、`breakText()` 做适配；未做
  多厂商真机矩阵，结论限于 Android 规范字体和常见手机/分屏比例。

## 5. 相关代码

- `PreviewStripView.java`：`drawFittedGlyph()`、码点字段缩放、`fitLabel()`。
- `KeyView.java`：数字标签宽度约束、`drawIcon()` 上限。
- `ImePanelView.java`：未改的 `onMeasure()` 高度策略。
