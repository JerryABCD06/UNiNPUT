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
- `res/drawable/ic_launcher_foreground.xml` — the logo at full 226.77 viewport;
  no scale/translate padding; the adaptive background is `ic_launcher_background`.
- `res/drawable/ic_launcher_monochrome.xml` — U+ silhouette in one white color
  at full viewport for Android 13+ themed icons.
- `res/mipmap-anydpi/ic_launcher.xml` — legacy (pre-26) full-square tile; no
  secondary rounded mask.
- `res/mipmap-anydpi-v26/ic_launcher.xml` — adaptive background + full-bleed foreground.
- `res/mipmap-anydpi-v33/ic_launcher.xml` — adaptive icon + `<monochrome>`.

The adaptive launcher still applies the system's icon mask on Android 8+; that
mask is applied by the launcher, not by the app resources. The app itself no
longer adds any crop or padding to this logo.

The monochrome layer is referenced only from `mipmap-anydpi-v33`; on older
versions Android ignores themed icons. The preview at
`docs/screenshots/31-monochrome-icon.png` shows the white silhouette composited
on a dark themed circle, not the launcher's runtime tint.

## 平面主题矢量字形

`oparlth/` 保存了 2.1.0 使用的 Oparlth SVG 字形（历史资料）。2.3.0 起 Flat 键盘改用 `agt/` 的 Abstract Geometric Typeface，旧 `flat_glyph_*` vector 已从 App 资源移除。

## Abstract Geometric Typeface

`agt/` 保存嵌入 Flat 键盘用的 OTF（AbstractGeometricTypeface-Regular.otf）。字体名称表标注 All rights reserved，由项目方授权在本项目中使用；不要单独再分发字体文件。
