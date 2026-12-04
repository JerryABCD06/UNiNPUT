# UNiNPUT 1.0.0

First public release.

- Package: `dev.oparlth.uninput`
- Version: `1.0.0` (`versionCode 1`)
- Android: 5.0+ (minSdk 21), targetSdk 36
- Permissions: only `android.permission.VIBRATE`
- License: MIT for the project; see `THIRD_PARTY_NOTICES.md` and
  `app/src/main/assets/licenses/`.
- Signing: `CN=UNiNPUT` release certificate. Verify with `apksigner verify --print-certs`.
- Distribution: signed APK and source ZIP; the release key is not included in
  either artifact.

## Features

- 16-value hex code-point keyboard with live Android glyph preview.
- Solid, Material You Blue, Material Monet, and Flat themes.
- Compact/faithful preview, four key heights, soft shadow, haptics, tap sounds,
  volume, and repeat-backspace sound.
- System and in-app English/Simplified Chinese resources.
- Optional logo/gear settings entry and optional desktop icon hiding.
- Credits/about page with authors and third-party notices.
