# 构建、签名与移植

这个项目刻意**不使用 Gradle**：构建只需要 JDK 和 Android SDK 的命令行工具，
全程离线，适合没有 Gradle 缓存 / 没有网络的机器，也便于审计「APK 到底由什么组成」。

## 1. 环境要求

| 依赖 | 要求 | 本机实测 |
| --- | --- | --- |
| JDK | 11+（推荐 17+） | JDK 25 |
| Android SDK build-tools | 含 `aapt2` / `d8` / `zipalign` / `apksigner` | 36.0.0 |
| Android platform | 任意带 `android.jar` 的平台 | android-37.0 |
| PowerShell | 7+（脚本用了 `??` 风格的新语法前请确认） | pwsh 7 |
| 网络 | 不需要 | 离线 |
| Gradle / Android Studio | 不需要 | 未使用 |

SDK 根目录按以下顺序探测：`-SdkRoot` 参数 → `ANDROID_SDK_ROOT` → `ANDROID_HOME` →
`%LOCALAPPDATA%\Android\Sdk`。build-tools 取版本号最大的一个，platform 取版本最大的一个。

## 2. 一键构建

```powershell
cd codepoint-ime

pwsh -File tools\build.ps1                 # 构建 -> dist\codepoint-ime.apk
pwsh -File tools\build.ps1 -Install        # 构建后 adb install -r
pwsh -File tools\build.ps1 -SkipClean      # 不清空 build/（调试脚本时更快）
pwsh -File tools\build.ps1 -SdkRoot "D:\Android\Sdk"

pwsh -File tools\test.ps1                  # 纯 JVM 逻辑测试（35 checks）
pwsh -File tools\install.ps1               # 安装 + 启用 + 选中 + 打开设置页
```

产物：

| 文件 | 说明 |
| --- | --- |
| `dist/codepoint-ime.apk` | 最终签名 APK（约 426 KB，含字体） |
| `build/` | 中间产物（res.zip、base.apk、classes.dex、aligned.apk、stage 目录），可随时删除 |
| `keystore/codepoint-ime.jks` | 本地自签名密钥（首次构建自动生成） |

## 3. 管线拆解

`tools/build.ps1` 做的事，和 Gradle 内部大致一一对应：

| 阶段 | 命令 | 作用 |
| --- | --- | --- |
| 资源编译 | `aapt2 compile --dir res -o build/res.zip` | 把 `res/` 编成 `.flat` 资源 |
| 资源链接 | `aapt2 link -I android.jar --manifest ... --java build/gen -o build/base.apk` | 生成二进制 manifest、`resources.arsc`、`res/`，并产出 `R.java` |
| 编译 | `javac --release 11 -classpath android.jar -d build/classes ...` | 编译源码 + `R.java` |
| 打包 class | `jar --create --file build/classes.jar -C build/classes .` | 聚合成一个输入给 d8 |
| 脱糖/Dex | `d8 --min-api 21 --lib android.jar --output build/dex classes.jar` | 生成 `classes.dex` |
| 组装 | 解包 `base.apk` + 塞入 `classes.dex`，再按条目重新 zip | 见下面的压缩与对齐说明 |
| 对齐 | `zipalign -f -p 4 unsigned.apk aligned.apk` | 4 字节对齐；`resources.arsc` 等未压缩条目必须对齐 |
| 签名 | `apksigner sign --ks ... --out dist/codepoint-ime.apk aligned.apk` | v1/v2/v3 签名 |
| 校验 | `apksigner verify --print-certs` | 打印证书指纹 |

### 为什么重新 zip 而不是往 APK 里追加

`resources.arsc` 和 `classes.dex` 必须**不压缩**（否则部分系统版本装不上或加载失败），
且 `resources.arsc` 需要 4 字节对齐。用 zip 库「更新」已有 APK 会重新压缩/重写条目，
破坏 aapt2 已经做好的对齐。因此脚本：

1. 解包 aapt2 产出的 `base.apk`；
2. 放入 `classes.dex`；
3. **新建** zip：`resources.arsc`、`classes.dex` 使用 `NoCompression`，其余用 `Optimal`；
4. `zipalign` 再做最终对齐。

条目时间戳被固定为 2026-01-01，保证构建可复现（同样输入 → 同样 APK 字节）。

### targetSdk / minSdk 在哪

`build.ps1` 顶部：

```powershell
$VersionCode = 27
$VersionName = "2.5.2"
$MinSdk = 21
$TargetSdk = 36
```

同时 `AndroidManifest.xml` 里也有 `<uses-sdk>`；改版本时两处保持一致（aapt2 参数会覆盖 manifest 里的值）。

## 4. 签名、升级与密钥

- 首次构建会用 `keytool` 生成 `keystore/codepoint-ime.jks`：
  PKCS12，别名 `codepoint`，store/key 口令都是 `codepoint`，RSA 2048，有效期 30 年。
- **这个密钥只适合侧载/自用**，不要用于公开分发；要上架请换自己的密钥并妥善保管。
- 覆盖安装（`adb install -r`）要求签名一致。如果删掉 keystore，下一次构建会重新生成，
  签名变化 → 必须先卸载旧版（会丢失应用数据，本项目没有数据）。
- Android 在**输入法应用更新后会重置默认输入法**（安全机制）。升级后重新执行：

```powershell
adb shell ime enable dev.codepoint.ime/.CodepointImeService
adb shell ime set dev.codepoint.ime/.CodepointImeService
```

- 修改包名/签名后，旧的 IME 组件会留在系统里，记得先 `ime disable` 再卸载。

## 5. 改设计：去哪里改

### 配色与字体

全部在 `ui/Theme.java`：

```java
INK, INK_SOFT, PAPER, PAPER_DEEP, PAPER_KEY, MUTED,
ORANGE, ORANGE_DEEP, ACID,
KEY_STROKE, KEY_SHADOW, ON_INK_LABEL, ON_INK_DIVIDER, ON_INK_INSET
```

`mono()` / `serif()` / `sansBold()` 分别映射到系统的等宽、衬线、粗体无衬线字体。
改这里就能整体换肤；预览条和纸面背景没有硬编码颜色（除了少量半透明白/黑叠加）。

### 尺寸

- 键盘高度、键高、间距、动作列宽、预览条高度 → `ui/ImePanelView` 的构造与 `buildPad()` 里
  的 `dpi(...)` 常量（竖屏/横屏各一套）。
- 键帽圆角、阴影、描边 → `ui/KeycapDrawable` 的 `radiusDp` / `shadowDp`。
- 预览条内部比例 → `ui/PreviewStripView.onDraw()`：码点 `0.38h`、字形 `0.42h`、
  标签 `0.115h`（下限 7dp）、内边距 13dp、字形基线 `h - 9dp`。

改完运行 `pwsh -File tools\build.ps1 -Install`，再手动看一眼竖屏/横屏、空/合法/非法/不可见四种状态。

### 加一个键

1. `ImePanelView`：`labels` 数组加一项；如果布局是 4×4 常量，键数会从 16 变 17，需要调整
   `columns/rows` 或把新键放进动作列。
2. `ImePanelView.Callback` 加方法（如 `onClear()`）。
3. `CodepointImeService` 实现该方法。
4. `KeyView` 的 `keyListener` 分发逻辑里加一个分支（或在 panel 里直接挂点击）。
5. `PreviewStripView` 若需要新状态，扩展 `setDigits()` 的状态推导。

### 加设置项

目前没有 `SharedPreferences`。推荐做法：

- 在 `SettingsActivity` 里加开关，写入 `getSharedPreferences("settings", MODE_PRIVATE)`；
- IME 在 `onCreate` / `onStartInputView` 读取；
- 主题色/字号做成 `Theme` 的实例字段，由设置值构造，而不是 static 常量。

### 改布局（例如做 5 行、加数字行）

`ImePanelView` 的 `buildPad()` 用 `rows/columns` 循环生成，`buildPadHeight()` 必须同步改。
由于窗口高度 = column 高度，改动后确认总高度仍小于屏幕可用高度（横屏尤其注意）。

## 6. 移植到平板 / 折叠屏 / 新 ROM

- 竖屏内容最大宽度受 `ImePanelView.MAX_PANEL_WIDTH_DP = 620` 限制，超宽设备会居中；
  横屏刻意铺满（只有两行键，不怕宽）。
- 折叠屏展开时通常走横屏逻辑（`Configuration.ORIENTATION_LANDSCAPE`）；
  若设备把折叠态报告为竖屏但宽度很大，建议把最大宽度策略改成
  「宽度 > 700dp 时使用横屏布局」而不只看 orientation。
- 导航栏 Insets 用 `navigationBars().bottom`；部分 ROM 会把 IME 窗口放在导航栏之上，
  这时 Insets 为 0，不会重复留白。若发现底部多出一条空白，检查该 ROM 的 Insets 行为。
- 输入法在 `targetSdk 36` 下运行；如果移植到更低 targetSdk，注意
  `Settings.Secure.ENABLED_INPUT_METHODS` 的读取限制会变化（本项目已经不用它做状态判断）。

## 7. 手动测试清单（模拟器 / 真机）

```powershell
adb install -r dist\codepoint-ime.apk
adb shell ime enable dev.codepoint.ime/.CodepointImeService
adb shell ime set dev.codepoint.ime/.CodepointImeService
adb shell am start -n dev.codepoint.ime/.SettingsActivity
```

逐项确认：

1. 设置页两行状态为「键盘已启用」「当前键盘：UNiNPUT」。
2. 点试打框，键盘出现；空态显示 `U+` + 6 个暗点。
3. 输入 `4F60`，预览出现「你」；回车后输入框为「你」，预览清空。
4. 输入 `1F600`，预览为彩色 😀；回车后落字。
5. 输入 `D800`，预览为 `NO GLYPH ×`；回车不落字、闪橙框、缓冲清空。
6. 连按 7 位数字，第 7 位清空缓冲。
7. 缓冲有数字时按退格，删一位；缓冲为空时按退格，删输入框里的字符。
8. 长按退格 1.5 秒，连续删除。
9. 空缓冲回车：多行输入框换行；系统设置搜索框触发搜索。
10. 输入 `20`，预览为不可见点阵；回车插入空格。
11. 按住数字键，键帽下沉变 acid，松手恢复。
12. 横屏，键盘变 8×2；旋转回竖屏恢复 4×4。
13. 长按预览条，切换到下一个键盘（或打开选择器）。
14. 在第三方应用（系统设置搜索、短信、浏览器地址栏）各试一次。
15. `aapt2 dump permissions` 只有包名一行。
16. 切到深色应用（系统设置搜索），键盘背景整块纸色、不透明。
17. 切到 3 键导航，键盘覆盖导航栏区域时仍是不透明纸色。
18. 按住数字键：键帽 80ms 下沉 2dp，圆点跟随键帽、按下放大 1.2×。
19. 开发者选项 Animator duration scale 设 0：按下/抬起瞬时到终态，无中间帧。
20. 鼠标/触控笔悬停：键帽上移 1dp、背景变亮、阴影加深；设置页按钮同样。
21. 按住设置页按钮：ink 底 + acid 文字，内侧顶部阴影正常。
22. 设置页切「忠实 FAITHFUL」：预览条变 102dp，码点/字形按网页字号；切回紧凑恢复。
23. 设置页切「高」：只有键区行高/间距/键字变大，预览条高度不变；切「紧凑」反之。
24. 设置页关「柔和阴影」：键帽只剩 3dp 硬阴影；再打开恢复暖色柔光。
25. 开关外观选项后重新呼出键盘：设置生效（SharedPreferences + 面板重建）。
26. 断网安装：字体与 OFL 都在 APK 内，设置页「开源许可」可离线打开。
27. 编码区右对齐：输入 `21` 显示 `U+ · · 0 0 2 1`；输入 `000021` 保留六位；`D800` 不补零。
28. 输入 `20` 显示 `SPACE`，输入 `200B` 显示 `ZWSP`；表外组合符保留点阵。
29. 320dp 宽、faithful 模式：`U+` + 六格不越过分隔线；系统 serif 字形不贴标签/不被裁切。
30. 设置页主题切「深色」：设置页和键盘同步换色；切「跟随系统」后 `cmd uimode night yes/no` 跟随；默认是跟随系统。
31. 按压动画切「关」无过渡、切「开」在系统动画时长为 0 时仍有 120ms 过渡；深色键帽顶光不刺眼。
32. 设置页/键盘预览使用新 Logo；桌面图标与 Android 13 单色主题图标均为 U+ 剪影。
33. 设置页「主题风格」在「当前 / Material You」间切换；Material You 的键帽为 tonal、12dp 圆角，平面入口已在 2.1.0 启用。
34. Material 主题下退格是 Material backspace、回车是 keyboard_return；当前主题保留自绘图标。
35. Flat 2.1.0 曾直接绘制 Oparlth SVG；2.3.0 起键盘改用 AGT 字体与等线宽描边动作图标；浅色/深色键帽与字形对调，三档键高沿用现有设置。
36. 按键震动默认开，可关；点按音效默认关，仅自定义模式显示「选择音频文件」，音频复制到私有目录并由 SoundPool 预加载。
37. 一次按下只播放一次音效；退格重复仅保留震动；40ms 播放合并保护。
38. 键盘/设置页使用 WindowInsets 安全区；不写 OEM 固定底部高度。
39. Flat 键盘内嵌 Abstract Geometric Typeface（OTF），数字/字母使用该字体；退格/回车保留原 Oparlth 轮廓，按 22dp 绘制以对齐笔画粗细。
40. Material/Flat 禁用按下/ hover 位移与内部凹陷阴影；Current 保留。
41. 键高增加「方形」：不修改宽度权重，按实际 KeyView 宽度反推行高，使数字键可见边框为正方形；横向 margin 不再重复扣减。
42. Flat 用 AGT ink bbox 校准基线；Current footer 去掉长按提示；Material/Flat 收掉多余底部空隙。
43. 内置 AOSP KeypressStandard 为「咚咚声」，Apache-2.0 NOTICE 随 assets 提供；自定义音效仍走文件选择器。
44. 打包时 `.ogg` 必须 Stored（不压缩），否则 `SoundPool.load(context, resId)` 无法打开；当前 build.ps1 的 repack 已对 .ogg 使用 NoCompression。
45. Manifest 必须声明 `android.permission.VIBRATE`：Android 16 系统 IME 导航栏的小地球点击会在本进程调用 `Vibrator.vibrate()`，未声明会抛 `SecurityException` 并杀进程。

自动化读取输入框文本：

```powershell
adb shell uiautomator dump /sdcard/ui.xml
adb shell cat /sdcard/ui.xml
# 找 class="android.widget.EditText" 的 text 属性
```

## 8. 构建故障排查

| 现象 | 原因 / 处理 |
| --- | --- |
| `Android SDK not found` | 传 `-SdkRoot`，或设 `ANDROID_SDK_ROOT` |
| `No build-tools found` | SDK 里至少装一个 build-tools（Studio 的 SDK Manager） |
| `aapt2 compile failed` | 资源 XML 语法/编码问题；确认 `res/` 下没有 `%` 等非法字符 |
| `javac: cannot find symbol android.inputmethodservice.InputMethodService` | 确认 import 是 `android.inputmethodservice`，不是 `android.view.inputmethod` |
| `javac: --release 11 中不支持 ...` | JDK 太旧或源码用了更高版本语法；本项目源码是 Java 8 风格 |
| `d8: Unsupported class file major version` | `--release` 版本高于 d8 支持；降回 11 |
| `apksigner` 打印 `restricted method ... native access` | JDK 25 的提示，无害；可用 `--enable-native-access=ALL-UNNAMED` 消除 |
| `INSTALL_FAILED_UPDATE_INCOMPATIBLE` | 签名不一致：卸载旧版，或换回原 keystore |
| `ime set` 报 `Unknown input method` | 安装后系统扫描有延迟；等 1–2 秒重试，或先启用一次 |
| 装上后点应用闪退 | 看 `adb logcat -b crash`；`targetSdk` 限制类异常已在 1.0.0 修复，若自己改过代码重点查 Settings 读取 |
| 键盘显示白色/透明或高度为 0 | 检查 `ImePanelView.onMeasure` 是否返回了 0；用 `dumpsys window` 看 InputMethod 窗口尺寸 |

## 9. 发布清单

- [ ] 修改 `build.ps1` 的 `VersionCode` / `VersionName`，同步 `AndroidManifest.xml` 的 `versionName`（如需要）。
- [ ] 换成自己的签名密钥；确认 `dist/*.apk` 的证书指纹。
- [ ] 真机回归（至少一台手势导航 + 一台三键导航；一台 API 30 以下）。
- [ ] `aapt2 dump permissions` 仍然为空；`aapt2 badging` 的 `provides-component:'ime'` 存在。
- [ ] 更新 `docs/changelog.md` 与 `docs/verification.md`。
- [ ] 重新生成截图（如果 UI 变了）。
- [ ] 不要提交 `build/`；`dist/` 与 `keystore/` 是否提交按分发方式决定。

## 10. 背景透出问题（1.1.0）

如果用户报告「键盘背景透明、看到下面应用」，先确认现象与窗口尺寸：

```powershell
adb shell dumpsys window windows | Select-String -Pattern "InputMethod" -Context 0,25
```

关注 `Frames: frame=[x,y][x,y]` 的高度是否明显大于键盘内容（正常应与输入视图高度一致）。
1.1.0 起 `applyOpaqueWindowBackground()` 会把 Window/decor 铺成纸色，作为窗口尺寸差的兜底；
若 OEM 采用「悬浮键盘」把键盘缩成浮动窗口，窗口背景仍会覆盖键盘自身区域，但浮动窗口外围
属于系统合成层，应用侧无法控制，需要在系统设置里关闭悬浮键盘。
