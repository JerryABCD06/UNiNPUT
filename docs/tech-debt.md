# 技术债与代码审查记录

> 最近审查：2026-11-29 · UNiNPUT 2.5.2
> 2026-11-30 已按本表处理并发布 2.5.3；处理结果见文末，`P1` 是曾经可能直接影响行为/数据的项。

## 结论

`Codepoint` 纯逻辑层健康，`SafeInsets` 集中得也不错；主要问题集中在 UI/状态层：
View 直接读 `Prefs`/`Theme`、Service 手工镜像配置、SettingsActivity 是 887 行的
“UI 上帝类”，以及 `ImePanelView` 用两套常量分别布局和计算方形高度。

## P1：行为/数据风险

### 1. `TapSound` 在 detach 时释放，但 panel 会被 Service 复用

- `ImePanelView.onDetachedFromWindow()` 调用 `tapSound.release()`
  （[ImePanelView.java](../app/src/main/java/dev/codepoint/ime/ui/ImePanelView.java#L240-L243)）。
- `CodepointImeService` 会缓存 `panel`，只在偏好变化或 panel 为空时重建
  （[CodepointImeService.java](../app/src/main/java/dev/codepoint/ime/CodepointImeService.java#L101-L116)）。
- 如果隐藏/显示键盘时复用了同一个 InputView，`TapSound` 已释放，回来后会静音。
- 方向：声音生命周期跟 Service/会话走，或 attach 时重建；不要在 View detach 时永久销毁。

### 2. 自定义音频导入在主线程 I/O、先删旧文件再 rename

- `SettingsActivity.importSound()` 从 `onActivityResult` 进入，主线程读文件、
  `MediaMetadataRetriever` 解码、删除旧文件、`renameTo`
  （[SettingsActivity.java](../app/src/main/java/dev/codepoint/ime/SettingsActivity.java#L437-L523)）。
- 大文件可能 ANR；`L501-L509` 先删旧文件，rename 失败会永久丢失旧音频。
- 方向：后台线程 + 临时文件校验 + 原子替换，失败保留旧文件。

### 3. 开源许可弹窗只显示 Cascadia Mono

- `showLicenses()` 只读 `licenses/CascadiaMono-OFL.txt`
  （[SettingsActivity.java](../app/src/main/java/dev/codepoint/ime/SettingsActivity.java#L657-L689)）。
- 现有 AOSP Keypress（Apache-2.0）、Apache-2.0 全文、AGT NOTICE 都没有入口。
- 方向：许可列表数据化，至少列出 OFL / Apache-2.0 / AOSP / AGT 四项。

### 4. 设置页状态检查线程和延迟任务没有生命周期清理

- `onResume()` 里 `root.postDelayed(this::refreshStatus, 350L)` 未移除；
- `refreshStatus()` 每次新建 daemon Thread，结束后 `runOnUiThread`
  （[SettingsActivity.java](../app/src/main/java/dev/codepoint/ime/SettingsActivity.java#L765-L832)）；
- Activity 销毁后仍可能回调，线程/匿名 Runnable 持有 Activity。
- 方向：`onPause` 移除 delayed、用可取消的 Executor/Future，回调前检查 `isFinishing()`。

### 5. `ImePanelView` 手动 measure + 方形公式重复布局常量

- `onMeasure()` 只取 `MeasureSpec.getSize()`，自行 `column.measure(... EXACTLY ...)`，
  并直接改子 View 的 `LayoutParams.height`
  （[ImePanelView.java](../app/src/main/java/dev/codepoint/ime/ui/ImePanelView.java#L338-L353)）。
- `squarePadHeight()` 又手写 action/spacer/gap 常量
  （[ImePanelView.java](../app/src/main/java/dev/codepoint/ime/ui/ImePanelView.java#L360-L380)）。
- 之前“方形不够方”就是这套重复常量的直接后果；改动作列/间距会再次错。
- 方向：从实际测量结果反推 body 高度，不再复刻 `buildPad()` 的常量。

### 6. `PreviewStripView` 的闪烁动画未在 detach 取消

- `flashReset()` 创建 `ValueAnimator`
  （[PreviewStripView.java](../app/src/main/java/dev/codepoint/ime/ui/PreviewStripView.java#L155-L170)），
  View 没有 `onDetachedFromWindow()` 取消它。
- 方向：detach 时 cancel，或把闪烁动画交给外部动画控制器。

## P2：过耦合

### 7. View 直接读 `Prefs`/`Theme`

- `ImePanelView` 构造时读取 preview/height/shadow、创建 `TapSound`
  （[ImePanelView.java](../app/src/main/java/dev/codepoint/ime/ui/ImePanelView.java#L69-L73)）。
- `KeyView` 直接读 haptic、palette
  （[KeyView.java](../app/src/main/java/dev/codepoint/ime/ui/KeyView.java#L105-L124)）。
- `PreviewStripView` 直接读 mode/palette
  （[PreviewStripView.java](../app/src/main/java/dev/codepoint/ime/ui/PreviewStripView.java#L60-L73)）。
- 方向：`AppearanceConfig` 不可变快照，Prefs 只负责持久化；View 只消费配置。

### 8. Service 手工镜像 10 个偏好字段

- `CodepointImeService` 维护 `appliedPreviewMode` 等 10 个字段，
  `rememberPreferences()` 和 `preferencesChanged()` 各维护一遍
  （[CodepointImeService.java](../app/src/main/java/dev/codepoint/ime/CodepointImeService.java#L41-L99)）。
- 新增一个设置要改 `Prefs`、Service 字段、remember、compare、View、Settings 六处。
- 方向：用带 `equals()` 的 `AppearanceConfig` 替换。

### 9. `SettingsActivity` 的整数 type 总线和 887 行结构

- `addChoiceRow()`/`applyChoice()`/`refreshChoices()` 用 `int type` 0..7 串联
  （[SettingsActivity.java](../app/src/main/java/dev/codepoint/ime/SettingsActivity.java#L312-L398)）。
- `styleChoices` 同时是字段名和方法名（[L73](../app/src/main/java/dev/codepoint/ime/SettingsActivity.java#L73)、
  [L525](../app/src/main/java/dev/codepoint/ime/SettingsActivity.java#L525)）。
- 方向：`PreferenceKey` 枚举 + 数据驱动 ChoiceRow，拆 Status/AudioPicker/License 组件。

### 10. `Theme.Palette` 是 22 参数“数据 + 策略 + 字体”混合体

- 位置参数构造函数
  （[Theme.java](../app/src/main/java/dev/codepoint/ime/ui/Theme.java#L79-L107)）。
- 除颜色外还带 `keyRadiusDp`、`previewRadiusDp`、`keyShadowDp`、typeface 等方法。
- 方向：拆 `ThemeTokens` 数据 + style resolver；至少用 builder/命名字段。

### 11. `PreviewStripView` 是第二个上帝类

- 575 行，包含解析/有效性、排版、换行、不可见字符、无障碍、动画
  （[PreviewStripView.java](../app/src/main/java/dev/codepoint/ime/ui/PreviewStripView.java)）。
- 与 Service 的 `digits` 形成两份 buffer 状态和两套验证。
- 方向：抽 `InputSession`/`BufferState`，View 只画。

### 12. `KeyView` 与 `KeycapButton` 重复按压/悬停动画

- 两套 `animatePress`/`animateHover`/cancel/Player 逻辑几乎逐行重复
  （[KeyView.java](../app/src/main/java/dev/codepoint/ime/ui/KeyView.java#L395-L437)、
  [KeycapButton.java](../app/src/main/java/dev/codepoint/ime/ui/KeycapButton.java#L64-L102)）。
- 方向：抽共享 `PressFeedbackController`。

## P3：一致性与可维护性

- **硬编码颜色/token**：`PaperBackdropDrawable`、`PreviewStripView`、`KeycapDrawable`
  里仍有不经过 Palette 的颜色。
- **预览圆角两套值**：`ImePanelView` 写 `20/18dp`，`PreviewStripView` 用
  `palette.previewRadiusDp()`（Material 24 / Flat 14），Material/Flat 的 outline 不一致。
- **`KeyView` 每帧重读 Palette**：`drawSoftShadow()` 里调用 `Theme.palette(getContext())`，
  而不是已有的 `palette` 字段；每帧读 SharedPreferences/配置。
- **软阴影 Bitmap 不 recycle**：尺寸变化时直接覆盖；旋转/重建会造成 GC 压力。
- **Material You 静态缓存不失效**：`materialLight/materialDark` 无 invalidation，
  壁纸换色后可能继续用旧 Palette。
- **`Theme.install()` 先置 `fontsInstalled=true` 再加载字体**，失败不重试、不记录日志。
- **`onMeasure` 忽略 MeasureSpec mode**，分屏/自由窗口下可能报告错误高度。
- **硬编码 UI 字符串**：设置页、footer、无障碍文案都在 Java 中，`strings.xml` 只有标题。
- **UI 无自动化测试**：`tools/test.ps1` 只测 `Codepoint`；方形、主题、生命周期、
  音频导入、权限契约都没有回归测试。

## 做得好的部分

- `core/Codepoint.java` 无 Android 依赖，可 JVM 测试。
- `ui/SafeInsets.java` 集中 inset 计算，API 分支清晰。
- 自定义绘制不依赖第三方 UI 库，依赖面小。
- 键位/预览有基础 contentDescription 和 live region。

## 建议处理顺序

1. `AppearanceConfig`，去掉 Service 的 10 个 `applied*` 字段和两份偏好清单。
2. 修 `TapSound` 生命周期、音频导入 I/O/原子替换、许可入口。
3. 拆 `SettingsActivity` 的 `PreferenceKey`/ChoiceRow，清掉整数 type。
4. 从实际测量反推方形高度，删掉 `squarePadHeight()` 的手写布局常量。
5. 抽 `InputSession`，让 `PreviewStripView` 只负责渲染。
6. 收敛 Theme token/硬编码颜色，补 UI、截图、权限契约测试。


## 2026-11-30 处理结果

- **P1 全部处理**：TapSound 生命周期由 Service 管理；音频导入改为后台 + 临时文件校验 + 备份替换；许可弹窗列出 Apache/AOSP/AGT/Cascadia；状态查询有 generation/cancel；方形高度复用同一布局 metrics；预览闪烁动画 detach 取消。
- **P2 主要处理**：新增 `AppearanceConfig`、`InputSession`/`InputState`、`PreferenceKey`、`ImeStatusChecker`、`SoundFileImporter`、`PressFeedbackController`；`Theme.Palette` 改 Builder；Settings 的整数 type 总线移除。
- **P3 处理**：主要硬编码颜色收进 Palette；设置/键盘/预览文案资源化；KeyView 复用 Palette、回收软阴影 Bitmap；Material 缓存可失效；`onMeasure` 处理 mode；新增 56 项 JVM 检查和 APK 契约检查。
- **仍保留**：SettingsActivity/PreviewStripView 仍偏大；尚未加入 Android instrumentation/截图回归（依赖零第三方库的构建约束），目前以 JVM + APK 契约 + 模拟器手测覆盖。
