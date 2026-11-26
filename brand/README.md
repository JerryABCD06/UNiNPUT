# UNiNPUT brand assets

Source supplied by the project owner:

- `uninput-logo.ai` — original Illustrator document (also at `D:\Me\Desktop\未标题-1 (1).ai`)
- `uninput-logo.svg` — exported SVG (the authoritative geometry for Android)
- `uninput-logo-export.png` — 1816 × 1816 raster proof
- `uninput-monochrome-preview.svg` — preview of the Android themed-icon silhouette

## Colors

| Token | Value |
| --- | --- |
| Ink tile | `#151410` |
| U | `#CDDD51` |
| Plus | `#EC6C4D` |

## Android mapping

- `res/drawable/logo_mark.xml` — full-color tile used by the settings header and
  the keyboard preview badge (`LogoView` / `PreviewStripView`).
- `res/drawable/ic_launcher_foreground.xml` — U+ only, scaled into the adaptive
  icon safe zone; the background is `ic_launcher_background`.
- `res/drawable/ic_launcher_monochrome.xml` — U+ silhouette in one white color
  for Android 13+ themed icons.
- `res/mipmap-anydpi/ic_launcher.xml` — legacy (pre-26) rounded tile.
- `res/mipmap-anydpi-v26/ic_launcher.xml` — adaptive background + foreground.
- `res/mipmap-anydpi-v33/ic_launcher.xml` — adaptive icon + `<monochrome>`.

The monochrome layer is referenced only from `mipmap-anydpi-v33`; on older
versions Android ignores themed icons. The preview at
`docs/screenshots/31-monochrome-icon.png` shows the white silhouette composited
on a dark themed circle, not the launcher's runtime tint.

## 平面主题矢量字形

`oparlth/` 保存了 2.1.0 使用的 Oparlth SVG 字形（历史资料）。2.3.0 起 Flat 键盘改用 `agt/` 的 Abstract Geometric Typeface，旧 `flat_glyph_*` vector 已从 App 资源移除。

## Abstract Geometric Typeface

`agt/` 保存嵌入 Flat 键盘用的 OTF（AbstractGeometricTypeface-Regular.otf）。字体名称表标注 All rights reserved，由项目方授权在本项目中使用；不要单独再分发字体文件。
