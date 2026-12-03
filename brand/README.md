# UNiNPUT brand assets

Source supplied by the project owner:

- `uninput-logo.ai` — original Illustrator document (also at `D:\Me\Desktop\未标题-1 (1).ai`)
- `uninput-logo.svg` — exported SVG (the authoritative geometry for Android)
- `uninput-logo-export.png` — 1816 × 1816 full-bleed raster proof（四角即 #151410 背景，无额外留白）
- `uninput-monochrome-preview.svg` — preview of the Android themed-icon silhouette

## Colors

| Token | Value |
| --- | --- |
| Ink tile | `#151410` |
| U | `#CDDD51` |
| Plus | `#EC6C4D` |

## Android mapping

- `res/drawable/logo_mark.xml` — full-color tile used by the settings header and
  the keyboard preview badge (`LogoView` / `PreviewStripView`). Both keep the
  established rounded frame + border and draw the new artwork at the drawable's
  exact bounds inside that frame; no extra inset is added.
- `res/drawable/ic_launcher_foreground.xml` — adaptive foreground at 108×108dp
  with the logo constrained to the **66×66dp safe zone** (the area guaranteed to
  survive every OEM mask).
- `res/drawable/ic_launcher_monochrome.xml` — white U+ silhouette, also inside
  the 66×66dp safe zone, for Android 13+ themed icons.
- `res/mipmap-anydpi/ic_launcher.xml` — legacy (pre-26) 108dp vector with the
  logo at 96×96dp, leaving 6dp transparent padding (2.67dp at 48dp; within the
  classic 0–3dp launcher-icon padding).
- `res/mipmap-anydpi-v26/ic_launcher.xml` — adaptive background + 66dp foreground.
- `res/mipmap-anydpi-v33/ic_launcher.xml` — adaptive icon + `<monochrome>`.

Android's adaptive icon contract: both layers are 108×108dp, but only the inner
66×66dp is guaranteed to remain visible; placing the full-bleed logo at 108dp
makes it look oversized on launchers that honour the safe zone. The monochrome
layer follows the same geometry, uses only white/alpha (no background), and
keeps the artwork at least 48×48dp inside that safe zone. Themed launcher icons
are an Android 13 (API 33) feature; Android 12 Monet affects app colors only. See
[Adaptive icons](https://developer.android.com/develop/ui/compose/system/icon_design_adaptive)
and the legacy [launcher icon guidance](https://android-developers.googleblog.com/2013/07/making-beautiful-android-app-icons.html).
The app's own header/preview logo is independent of this and keeps its frame.

The monochrome layer is referenced only from `mipmap-anydpi-v33`; on older
versions Android ignores themed icons. The preview at
`docs/screenshots/31-monochrome-icon.png` shows the white silhouette composited
on a dark themed circle, not the launcher's runtime tint.

## 平面主题矢量字形

`oparlth/` 保存了 2.1.0 使用的 Oparlth SVG 字形（历史资料）。2.3.0 起 Flat 键盘改用 `agt/` 的 Abstract Geometric Typeface，旧 `flat_glyph_*` vector 已从 App 资源移除。

## Abstract Geometric Typeface

`agt/` 保存嵌入 Flat 键盘用的 OTF（AbstractGeometricTypeface-Regular.otf）。字体名称表标注 All rights reserved，由项目方授权在本项目中使用；不要单独再分发字体文件。
