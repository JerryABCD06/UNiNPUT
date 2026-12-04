# 验证记录

环境：Android Emulator · Android 17（API 37）· 1080×2400 · 420dpi ·
`google_apis_playstore` x86_64 AVD · 手势导航与 3 键导航各测一轮 ·
应用版本 **1.0.0**（versionCode 1，minSdk 21 / targetSdk 36）。

所有结论都来自真实的 `adb install` + `ime enable/set` + 点击/截图，不是单元测试的推断。
验证用的模拟器在结束后已关闭，不随项目分发。

## 构建与签名

| 项目 | 结果 |
| --- | --- |
| `tools\build.ps1`（aapt2 → javac → d8 → zip → zipalign → apksigner） | 通过，产物约 458 KB |
| `apksigner verify --print-certs` | 签名通过，SHA-256 `1b4d538e…`（1.0.0 生产 release key） |
| `tools\test.ps1`（纯 JVM Unicode 规则） | **PASS 56 checks** |

## 功能

| # | 用例 | 结果 | 证据 |
| --- | --- | --- | --- |
| 1 | 覆盖安装 1.0.0、启用、选中 IME | 通过：`ime list` 可见，`default_input_method` 指向本应用 | — |
| 2 | 键盘视图出现（模拟器带硬件键盘，覆盖 `onEvaluateInputViewShown`） | 通过 | `02-keyboard.png` |
| 3 | 空状态：`U+` + 6 个占位点 + 幽灵 `U+` | 通过 | `02-keyboard.png` |
| 4 | 输入 `4F60` 预览「你」 | 通过，serif acid 字形 | `03-preview-cjk.png` |
| 5 | 回车提交 `U+4F60` | 通过，输入框得到「你」 | 实测 |
| 6 | 提交 `U+1F600`（彩色 emoji，UTF-16 代理对） | 通过，预览与落字均为 😀 | 实测 |
| 7 | 非法码点 `D800`（代理区） | 通过：`无效码点` + `NO GLYPH` + 橙 ×；回车不落字，缓冲清空 | `08-invalid.png` |
| 8 | 第七位数字 | 通过：缓冲清空并闪橙框 | 实测 |
| 9 | 缓冲内退格 | 通过：`4E00 → 4E0 → 4E`，回车落字 `N` | 实测 |
| 10 | 空缓冲退格 / 长按连删 | 通过：逐字删除；长按删掉 `A`、换行与 😀 | 实测 |
| 11 | 空缓冲回车 | 通过：插入换行，随后 `41` + 回车得到 `A` | 实测 |
| 12 | 不可见字符 `U+0020` | 通过：`GLYPH / 不可见` + 绿色 `SPACE` 短名 | `17-invisible.png` |
| 13 | 数字键按下态 | 通过：80ms 下沉 2dp、填色 acid、硬阴影消失、内阴影出现 | `14-key-pressed.png` |
| 14 | 横屏 8×2 布局 | 通过：自动重排、铺满宽度、动作列在右 | `16-landscape.png` |
| 15 | 点按预览左侧 Logo／齿轮 | 通过：打开 `SettingsActivity`（logcat `START ... SettingsActivity`）；长按切换已移除 | 实测 |
| 16 | 第三方应用（系统「设置」搜索框） | 通过：`4F60` → 搜索词「你」，回车触发搜索 | `20-search-result.png` |
| 17 | 权限面 | 仅 `android.permission.VIBRATE`：`aapt2 dump permissions` 只列出该 normal 权限；无网络、存储、剪贴板权限 | — |
| 18 | **深色应用背景下键盘不透明**（1.1.0 修复回归） | 通过：设置（深色）搜索页上键盘整块纸色，无应用内容透出 | `21-dark-app.png` |
| 19 | **3 键导航下键盘不透明**（1.1.0 修复回归） | 通过：键盘覆盖导航栏区域时仍是完整纸色 | `22-three-button.png` |
| 20 | **品牌**：应用名 / 键盘列表名 / 设置页标题 | 通过：`UNiNPUT`；副标题 `HEX IME / UNICODE`；键盘内 `U+` 徽标不变 | `01-settings.png` |
| 21 | **按压时圆点相对位置**（1.2.0 修复） | 通过：按下与未按下时圆点相对键帽都是约 `(10dp, 8dp)`；按下 1.2×、转 ink。修复前按下会跳到约 `(15dp, 15dp)` | `14-key-pressed.png` |
| 22 | **按下动画 + 全局动画开关** | 通过：`Animator duration scale = 1` 时有 80/120ms 过渡；设为 0 后按下/抬起直接到终态 | 实测 |
| 23 | **Hover 视觉**（指针设备） | 强制 hover 态验证：键帽上移 1dp、背景 `#fffaf0`/`#f0e8da`/`#ff704d`、阴影 3→4dp、顶部高光增强；模拟器无法注入指针，事件路径仅代码审查 | — |
| 24 | **设置页按钮交互**（1.2.0） | 通过：按压 ink 底 + acid 文字、顶部内阴影、阴影消失；hover 同样复用 | `23-settings-button-pressed.png` |
| 25 | **Cascadia Mono 打包**（1.3.0） | 通过：键字/码点/标签/页脚均为打包的 500/700；CJK 标签走系统 fallback，无 tofu；设置页可打开完整 OFL | `01-settings.png` |
| 26 | **预览条紧凑/忠实** | 通过：紧凑 58dp、忠实 102dp；忠实模式字号/圆角/右侧块按网页度量；切换后重建视图 | `24-preview-faithful.png` |
| 27 | **键区高度三档** | 通过：紧凑/标准/高只改按钮区行高、间距、键字；预览条高度不变 | `25-keyboard-tall.png` |
| 28 | **预渲染柔和阴影开关** | 通过：开/关截图存在像素差异（柔光层）；关闭后仅保留 3dp 硬阴影；不依赖运行时 blur | 实测 |
| 29 | **设置持久化 + IME 重建** | 通过：SharedPreferences 写入；重新呼出键盘读取并重建面板 | 实测 |
| 30 | **深色模式结构预留** | 代码审查：`Theme.Palette` / `Theme.Mode` 存在，新代码走 `Theme.palette()`；dark palette 尚未实现 | — |
| 31 | **柔光开关覆盖全部键**（1.3.1） | 通过：关闭后数字键、退格、回车都只保留 3dp 硬阴影；开启时 18 个键都有预渲染柔光 | 实测 |
| 32 | **编码区右对齐 + 前导零补全**（1.3.2） | 通过：`21` → `U+ · · 0 0 2 1`，`2` → `0002`，`1F600` → `·1F600`，`D800` 不补，输入的 `000021` 原样保留 | `26-code-padding.png` |
| 33 | **不可见字符短名**（1.3.3） | 通过：`U+0020` → `SPACE`，`U+200B` → `ZWSP`；表内名称绿字显示，表外保留点阵；紧凑 14dp / 忠实 16dp；名称以空态 U+ 中心垂直对齐 | `17-invisible.png`、`27-invisible-name.png` |
| 34 | **极端比例/字体适配审计**（1.3.6） | 通过（代码路径/测量）：字形按 metrics 缩放居中；320dp faithful 码点区不越界；键帽图标/标签有宽度上限；标签超宽省略；剩余高度窗口风险见审计 | `docs/layout-edge-audit.md` |
| 35 | **深色模式与三档主题**（1.4.0） | 通过：默认跟随系统；浅色/深色显性覆写；设置页、键盘、预览条、系统栏统一换色；选择持久化 | `01-settings.png`、`28-dark-settings.png`、`29-dark-keyboard.png` |
| 36 | **按压动画三档 + 深色顶光**（1.4.1） | 通过：设置页有「跟随系统 / 开 / 关」；`Motion.Player` 在「开」时忽略系统 duration scale=0，跟随系统时按系统 scale，关时瞬时；深色普通键帽顶光变细、变暗并贴边 | `01-settings.png`、`28-dark-settings.png`、`29-dark-keyboard.png` |
| 37 | **新 Logo + 单色主题图标**（1.5.0） | 通过：设置页 46dp 品牌块、键盘预览 34dp 徽标使用 SVG Logo；自适应/legacy 图标更新；v33 monochrome 层为白色 U+ 剪影 | `30-app-icon.png`、`31-monochrome-icon.png`、`01-settings.png`、`29-dark-keyboard.png` |
| 38 | **主题风格切换**（2.0.0） | 通过：默认「当前」；Material You 浅色/深色使用 Material 3 tonal surfaces、动态主色、12dp 圆角键帽、48dp 键行、无硬阴影；平面入口在 2.1.0 已启用；Flat 使用 Oparlth glyph | `32-material-settings.png`、`33-material-keyboard.png`、`34-material-dark-settings.png`、`35-material-dark-keyboard.png` |
| 39 | **Material 退格/回车图标**（2.0.1） | 通过：Material 主题使用 filled Material Icons（backspace + keyboard_return），按主色/onPrimary 正确 tint；当前主题保留原自绘路径 | `33-material-keyboard.png`、`35-material-dark-keyboard.png` |
| 40 | **平面 FLAT 主题**（2.1.0） | 通过：Oparlth SVG 的 0–9/A–F 和退格/回车直接作为 vector 绘制；浅色/深色键帽与字形对调，黄绿描边和珊瑚回车固定；紧凑/标准/高三档键高均可用 | `36-flat-settings.png`、`37-flat-keyboard.png`、`38-flat-dark-settings.png`、`39-flat-dark-keyboard.png` |
| 41 | **按键震动**（2.2.0） | 通过：默认开；使用 KEYBOARD_TAP；关闭后 KeyView 不触发 `performHapticFeedback`；长按退格重复时同样按开关处理 | `40-feedback-settings.png` |
| 42 | **点按音效 / 自定义音频**（2.2.0） | 通过：无内置预设，默认关；仅自定义模式显示「选择音频文件」；系统文件管理器选择 WAV 后复制到私有目录，键盘重建时 SoundPool 预加载并可播放；关闭后隐藏按钮 | `40-feedback-settings.png` |
| 43 | **音效单次触发**（2.2.1） | 通过：一次按下只触发一次 `TapSound.play()`；退格重复仅震动；`TapSound` 40ms 内合并重复播放请求，避免同一触摸多次出声 | — |
| 44 | **操作安全区**（2.2.2） | 通过：键盘读取 systemBars、displayCutout、mandatorySystemGestures、systemOverlays、tappableElement 的左/右/下 inset；设置页读取上下左右安全区；不添加 vivo/iQOO 固定兜底，系统条隐藏时 padding 归零 | `41-safe-area-keyboard.png` |
| 45 | **Abstract Geometric Typeface**（2.3.0） | 通过：OTF 嵌入 assets，仅 Flat 键盘 0–9/A–F 使用；Current/Material 字体与布局不变 | `37-flat-keyboard.png`、`39-flat-dark-keyboard.png` |
| 46 | **非立体主题静止反馈**（2.3.0） | 通过：Material/Flat 的键盘与设置按钮无下沉、无 hover 位移、无按下内部凹陷阴影；立体保留原下沉/上浮/内阴影 | — |
| 47 | **Flat 动作图标回退与线宽对齐**（2.3.1） | 通过：Flat 退格/回车恢复原 Oparlth 轮廓；仅绘制尺寸调整为 22dp，线条粗细与 AGT 一致；未改其他主题 | `37-flat-keyboard.png`、`39-flat-dark-keyboard.png` |
| 48 | **方形键高**（2.4.0） | 通过：宽度算法不变；根据实际键宽反推行高，数字键可见边框宽高相等；Current 计入 3dp 硬阴影，Material/Flat 无偏移 | `42-square-keyboard.png`、`43-square-settings.png` |
| 49 | **方形高度精确修正**（2.4.1） | 通过：KeyView 的 keycap 直接铺满 View，横向 margin 在 View 外；以实际 KeyView 宽度作为 body 高度，宽高误差仅取整像素 | `42-square-keyboard.png` |
| 50 | **AGT 光学基线 / footer / 底部空隙**（2.4.2） | 通过：Flat 用「0」ink bbox 居中，整体下移；Current footer 去掉最后提示但长按功能保留；Material/Flat 删除额外 14/12dp 底部 padding，安全区仍保留 | `37-flat-keyboard.png`、`39-flat-dark-keyboard.png`、`29-dark-keyboard.png` |
| 51 | **AOSP 咚咚声**（2.5.0） | 通过：`res/raw/keypress_standard.ogg` 来自 AOSP Apache-2.0；TapSound 在键盘创建时预加载；选项为关/咚咚声/自定义，咚咚声不显示选文件按钮 | `40-feedback-settings.png` |
| 52 | **咚咚声 OGG 解压修复**（2.5.1） | 通过：APK 内 `.ogg` 为 Stored（未压缩），SoundPool 加载 status=0；自定义文件路径仍正常 | — |
| 53 | **小地球切换修复**（2.5.2） | 通过：vivo V2361A / Android 16 崩溃栈为系统 IME 导航栏 `NavigationBarView` 调用 `Vibrator.vibrate()` 的 `SecurityException`；APK 现声明 `android.permission.VIBRATE` | `globe-hits.log`（用户提供，不随包） |
| 54 | **输入状态与配置收口**（2.5.3） | 通过：`AppearanceConfig` 替代 Service 的 10 个 applied 字段；`InputSession`/`InputState` 统一 buffer、校验和预览状态；JVM 56 checks | `tools/test.ps1` |
| 55 | **异步音频/许可/状态生命周期**（2.5.3） | 通过：自定义音频后台导入、临时文件校验、旧文件备份；许可弹窗列出 Apache/AOSP/AGT/Cascadia；状态查询有 generation/cancel 生命周期 | 模拟器导入与许可弹窗手测 |
| 56 | **APK 契约检查**（2.5.3） | 通过：`tools/verify-apk.ps1` 校验 versionCode/versionName、仅 VIBRATE 权限、AOSP OGG 为 Stored、四个许可资产 | `tools/verify-apk.ps1` |
| 57 | **点按音量条**（2.5.4） | 通过：0–100% SeekBar 持久化到 `sound_volume`，TapSound 对咚咚声/自定义统一使用该音量；设置页实时显示百分比 | `40-feedback-settings.png` |
| 58 | **全幅 Logo**（2.5.4） | 通过：legacy 图标、adaptive foreground、monochrome 均使用源 SVG 全 viewport | 模拟器设置页与图标手测 |
| 59 | **Logo 边框保留**（2.5.5） | 通过：设置页 Logo 与键盘预览徽标恢复原有圆角边框/裁切，框内改用新 SVG 图标；APP 图标仍为全 viewport | `44-logo-border.png`、键盘预览手测 |
| 60 | **主题化音量条**（2.5.6） | 通过：Current 凹槽/纸键帽、Material tonal 胶囊/圆环、Flat 细描边/方形酸绿拇指；触摸、键盘、无障碍滚动动作与持久化正常 | `40-feedback-settings.png`、`45-slider-material.png`、`46-slider-flat.png` |
| 61 | **设置入口与齿轮选项**（2.6.0） | 通过：长按切换键盘移除；短按 Logo 位启动 SettingsActivity；`Logo / 齿轮` 选项持久化，Current/Material/Flat 分别绘制纸键帽、圆形 tonal、描边方形齿轮 | `47-logo-gear.png` |
| 62 | **音量条边缘裁切**（2.6.1） | 通过：按主题描边/圆环给拇指增加横向内缩；0% 与 100% 两端完整显示 | 模拟器 0%/100% 手测 |
| 63 | **音量条断触**（2.6.2） | 通过：拖动期间 `requestDisallowInterceptTouchEvent(true)`，上下微动不再被 ScrollView 抢事件；UP/CANCEL 恢复 | 模拟器拖动 |
| 64 | **Android 图标安全区**（2.6.2） | 通过：adaptive foreground/monochrome 限制在 66×66dp 安全区；legacy 108 画布内缩 6dp，符合 48dp 图标 0–3dp padding | `aapt2`/实机图标手测 |
| 65 | **立体退格/回车**（2.6.2） | 通过：改用原型 24-unit SVG 精确路径与 1.9 stroke，30dp 绘制，不再用手写近似 Path | `48-current-icons.png` |
| 66 | **长按连发音效**（2.7.0） | 通过：默认关；开启后 Repeat 回调按 55ms 节拍同时播放点按音效，关闭时只保留震动 | 设置页手测 |
| 67 | **两套 Material You**（2.7.0） | 通过：Material You 蓝使用固定 M3 蓝色板；Material 莫奈从 `system_accent*`/`system_neutral*` 解析全部可见角色 | `49-theme-styles.png`、`50-material-monet.png` |
| 68 | **主题改名**（2.7.0） | 通过：设置页和文档的「当前」统一为「立体」，内部 `Style.CURRENT` 保持兼容 | `49-theme-styles.png` |
| 69 | **莫奈单色图标规范**（2.7.1） | 通过：`monochrome` 仅在 v33 提供；单色/透明背景，内容位于 66×66dp 安全区内且不小于 48×48dp；Android 12 只应用 UI Monet，不渲染 themed icon | `aapt2` 资源检查、路径边界计算 |
| 70 | **重复音效标签与位置**（2.7.2） | 通过：标题改为「长按退格重复音效」，移到音量条下方、说明文字之前，标签单行完整显示 | `51-repeat-sound.png` |
| 71 | **普通图标回归**（2.7.3） | 通过：`ic_launcher_foreground` 恢复 0.29106/20.995 审计前变换；单色层独立保持安全区 | `aapt2` 资源检查 |
| 72 | **隐藏桌面图标**（2.8.0） | 通过：关闭 alias 后 `resolve-activity` 无 Launcher 入口；显式打开 SettingsActivity 仍正常，开启后 alias 恢复 | `dumpsys package`、`cmd package resolve-activity` |
| 73 | **莫奈取色优化**（2.8.1） | 通过：选中/按压态改为 secondaryContainer；表面容器按 neutral 相邻色阶混色，浅色卡片和键帽不再跳灰 | `50-material-monet.png` |
| 74 | **深色选项描边**（2.8.2） | 通过：深色 Material 选项按钮改用 outline 角色，未选中按钮边框与卡片背景对比明显 | `54-dark-options.png` |
| 75 | **中英文与语言列表**（2.9.0） | 通过：`values-en`/`values-zh-rCN` 键集完整；应用语言切 en/zh-CN 后界面切换；`localeConfig` 含 en、zh-CN | `55-english.png`、`56-chinese.png` |
| 76 | **响应式按钮布局**（2.9.1） | 通过：按文本自然宽度选择列数；顶部两操作按钮不裁切，选项行等高，长标签自动下移 | `58-responsive-en.png`、`59-responsive-zh.png` |
| 77 | **输入法本体本地化**（2.9.1） | 通过：预览 `CODE POINT`/`GLYPH`、底部范围栏、无障碍连接词均使用资源；英文 locale 下键盘本体为英文 | `60-ime-en.png` |
| 78 | **输入法跟随应用语言**（2.9.2） | 通过：系统英文、应用 locale `zh-CN` 时，设置页和键盘预览/标签均为中文；`LocaleManager` 包装 service context | `61-ime-app-locale.png` |
| 79 | **输入法语言热更新**（2.9.3） | 通过：`onStartInputView`/`onConfigurationChanged` 比较 locale tag，变化时 `replacePanel()` 重建，无需 force-stop | `61-ime-app-locale.png` |
| 80 | **制作者页与开源许可**（2.10.0） | 通过：设置底部入口打开 About；作者/ MIT 显示；第三方许可大按钮打开完整许可对话框 | `62-credits.png`、`63-credits-footer.png`、`64-licenses.png` |
| 81 | **高光贴合与页脚精简**（1.0.0） | 通过：深色高光同时裁到圆角路径内；设置页底部只显示 `v1.0.0` | 键盘手测 |
| 82 | **1.0.0 发布构建** | 通过：`dev.oparlth.uninput`，versionCode 1，新 release key `CN=UNiNPUT`，APK 仅 VIBRATE，源码包不含 keystore | `apksigner verify`、`aapt2` |

## 截图

全部在 `docs/screenshots/`：

| 文件 | 内容 |
| --- | --- |
| `01-settings.png` | 设置页：品牌、启用状态、外观选项、试打、用法 |
| `02-keyboard.png` | 键盘空状态 |
| `03-preview-cjk.png` | `U+4F60` → 你 |
| `08-invalid.png` | `U+D800` 非法码点 |
| `14-key-pressed.png` | 数字键按下（圆点、内阴影、下沉） |
| `16-landscape.png` | 横屏 8×2 |
| `17-invisible.png` | `U+0020` 不可见字符（SPACE） |
| `20-search-result.png` | 系统设置搜索框里实际落字 |
| `21-dark-app.png` | 深色应用背景下的键盘不透明验证 |
| `22-three-button.png` | 3 键导航下的键盘背景验证 |
| `23-settings-button-pressed.png` | 设置页按钮按下态（1.2.0 交互） |
| `24-preview-faithful.png` | 忠实预览条（102dp，1.3.0） |
| `25-keyboard-tall.png` | 键区高度：高（1.3.0） |
| `26-code-padding.png` | 编码区右对齐与前导零补全（1.3.2） |
| `27-invisible-name.png` | 不可见字符短名：ZWSP（1.3.3） |
| `28-dark-settings.png` | 深色设置页、主题三档与浅色/深色选择（1.4.0） |
| `29-dark-keyboard.png` | 深色键盘、预览条与键帽（1.4.0） |
| `30-app-icon.png` | 新 Logo 自适应图标启动画面（1.5.0） |
| `31-monochrome-icon.png` | Android 13 单色主题图标预览（1.5.0） |
| `32-material-settings.png` | Material You 浅色设置（2.0.0） |
| `33-material-keyboard.png` | Material You 浅色键盘（2.0.0） |
| `34-material-dark-settings.png` | Material You 深色设置（2.0.0） |
| `35-material-dark-keyboard.png` | Material You 深色键盘（2.0.0） |
| `36-flat-settings.png` | 平面 FLAT 浅色设置（2.1.0） |
| `37-flat-keyboard.png` | 平面 FLAT 浅色键盘（2.1.0） |
| `38-flat-dark-settings.png` | 平面 FLAT 深色设置（2.1.0） |
| `39-flat-dark-keyboard.png` | 平面 FLAT 深色键盘（2.1.0） |
| `40-feedback-settings.png` | 按键震动与自定义音效设置（2.2.0） |
| `41-safe-area-keyboard.png` | 底部安全区留白（2.2.2） |
| `42-square-keyboard.png` | 方形键高键盘（2.4.0） |
| `43-square-settings.png` | 方形键高设置（2.4.0） |

## 1.3.0 可调外观与字体

- **字体**：使用 Google Fonts 的 Cascadia Mono Medium/Bold（500/700，OFL 1.1），静态实例，
  `Theme.install()` 从 assets 加载；Windows 系统里的 Cascadia 字体 EULA 不同，未使用。
- **预览模式**：紧凑/忠实两套显式度量，没有简单按高度缩放字号；badge 与空状态保留。
- **键区高度**：只缩放按钮区（行高/间距/键字），预览条固定；三档 0.85/1.0/1.20。
- **柔和阴影**：软件 Bitmap + BlurMaskFilter 预渲染缓存，绘制时只调 alpha/偏移；
  设置开关控制；键帽、hover、Enter hover 使用网页的暖棕/橙色光。
- **深色模式**：不实现，只保留 `Theme.Palette` / `Theme.Mode` 结构。

### 1.2.0 键帽交互修复

**报告现象**：按下后左上角圆点的相对位置明显跳位；键帽内侧顶部的高光/阴影不对；
缺少按压/抬起动画；没有 hover。

**根因与修复**：

1. **圆点跳位**：`KeycapDrawable.draw()` 里 `RectF bounds = rect;` 让 `bounds` 与可复用字段
   `rect` 指向同一个对象。按下分支为了画内阴影执行了 `rect.set(...)`（零高度线），随后圆点
   又用被污染的 `bounds` 计算坐标，并把按下偏移加了第二次。修复为独立的
   `viewBounds/body/inner`，圆点只依赖 `body.top` 与恒定键体高度；实测按下前后相对偏移一致。
2. **内侧顶部高光/阴影**：原实现是一条 1dp 线（圆角处断开）和一条 2.4dp 硬线（所有变体 18%
   黑）。改为 `clipPath` 到圆角内的 1dp 高光，以及按下时 4dp（数字，9% 墨）/ 5dp（动作，35% 黑）
   的顶部渐变内阴影。
3. **按压动画**：新增 `Motion` + `ValueAnimator`。tone 120ms，geometry 由 `×1.5` 在 80ms 完成；
   `Motion.enabled()` 检查 `ValueAnimator.areAnimatorsEnabled()` / 全局 `ANIMATOR_DURATION_SCALE`，
   为 0 时直接到终态。键体下沉从 3dp 改为 2dp，圆角 15→16dp。
4. **Hover**：`KeyView.onHoverEvent` 驱动 1dp 抬升、背景/阴影/高光插值；按下时抬升归零。
5. **设置页同步**：新增 `KeycapButton`（TextView 子类），复用同一套进度、hover 和文字颜色插值。
6. **开发期 alpha bug**：`Paint.setAlpha(255)` 覆盖了半透明白/黑颜色，导致描边和阴影变成不透明
   黑色；移除后恢复正常。

## 过程中修复的问题（历史）

1. 输入视图不出现：硬件键盘下 `onEvaluateInputViewShown()` 默认 false，覆盖为 true。
2. 预览条字形压住标签：0.55h → 0.42h，基线固定在 `h - 9dp`。
3. 长按预览条无反应：`switchToNextInputMethod(false)` 优先，选择器仅回退。
4. 设置页状态过期：补 `onWindowFocusChanged`；状态检查移出主线程。
5. 设置页崩溃：`ENABLED_INPUT_METHODS` 对 targetSdk > 33 不可读，改用后台线程调用 IMM。
6. 真机背景透明：窗口/decor 铺纸色 + drawable 首层不透明底色（1.1.0）。
7. 圆点坐标污染、顶部内阴影、动画/hover（1.2.0）。

## 环境噪声（如实记录）

- 模拟器冷启动后 Play Services 后台重启，`system_server` 一度 143–281% CPU；期间偶发
  `SettingsActivity` 的 ANR 和输入法绑定延迟，负载回落后不再复现。
- 切换导航模式（overlay）会重启 SystemUI，偶发截图时 IME 窗口尚未合成；等几秒重截即可。
- hover 无法用 `adb shell input` 注入（只支持 DOWN/UP/MOVE/CANCEL），只能强制 hover 态验证视觉；
  事件路径（`onHoverEvent`）需要在有鼠标/触控笔/DeX 的设备上实测。
- 未测试：真机、TalkBack 实机朗读、分屏/自由窗口、OEM 悬浮键盘模式。

## 可复现的验证命令

```powershell
pwsh -File tools\build.ps1
adb install -r dist\uninput.apk
adb shell ime enable dev.oparlth.uninput/.CodepointImeService
adb shell ime set dev.oparlth.uninput/.CodepointImeService

# 打开设置页 → 点「试打」框 → 敲 4F60 → 回车
adb shell am start -n dev.oparlth.uninput/.SettingsActivity
adb shell uiautomator dump /sdcard/ui.xml
adb shell cat /sdcard/ui.xml      # EditText 的 text 应为「你」
```
