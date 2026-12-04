[English](README.md) · [简体中文](README.zh-CN.md)

# UNiNPUT · Android IME

> **Theoretically the strongest IME on Earth™.** Genuine zero-candidate-collision
> input. It types literally any character, and obscure glyphs are exactly as fast
> as the boring, everyday ones.

> **Tired of Big Tech harvesting your keystrokes?** This IME returns to the most
> primitive form of mechanical input: you talk to your phone in a language it
> actually understands, with zero candidate matching and no network connection at
> all. The ultimate solution for privacy addicts.

A real Android input method for Unicode code points: type 1–6 hex digits, see the
character Android will render, and commit it with Enter. No candidates, no
suggestions, no network.

**Current release: 1.0.0** · package `dev.oparlth.uninput` · minSdk 21 · targetSdk 36
· MIT · [GitHub Releases](https://github.com/JerryABCD06/UNiNPUT/releases/latest)

| Settings | U+4F60 → 你 | Solid theme |
| --- | --- | --- |
| ![Settings](docs/screenshots/01-settings.png) | ![Preview](docs/screenshots/03-preview-cjk.png) | ![Solid theme](docs/screenshots/48-current-icons.png) |

| Four themes | Material Monet | Credits |
| --- | --- | --- |
| ![Themes](docs/screenshots/49-theme-styles.png) | ![Material Monet](docs/screenshots/50-material-monet.png) | ![Credits](docs/screenshots/62-credits.png) |

## What it is

- **A real IME** built with `InputMethodService` and `commitText()`, not a web
  wrapper and not a candidate keyboard.
- 16 hex keys, backspace, and enter. The 4×4 pad becomes 8×2 in landscape.
- A dark preview strip shows the code point and the glyph Android actually
  renders, including color emoji. Invalid and invisible characters have
  dedicated states.
- Long-press backspace repeats deletion; optional repeated tap sound follows the
  same cadence.
- Only `android.permission.VIBRATE` is requested. No network, clipboard access,
  or input logging. The APK is about 482 KB with bundled fonts.
- Fully offline build: `aapt2 → javac → d8 → zip → zipalign → apksigner`.

## Features

- **Themes:** Solid, Material You Blue, Material Monet, and Flat.
  - Solid keeps the warm paper/ink keycap look.
  - Material You Blue uses a fixed Material 3 blue baseline.
  - Material Monet reads the system `system_accent*` / `system_neutral*` palette
    on Android 12+.
  - Flat uses the bundled Abstract Geometric Typeface and outlined keycaps.
- **Appearance:** compact or faithful preview, compact / standard / tall / square
  key heights, optional soft shadow, press animation, dark mode, and safe-area
  insets.
- **Input feedback:** haptics, tap sound (off / AOSP “dong” / custom audio), volume
  slider, and optional repeated sound while holding backspace.
- **Navigation:** tap the logo or gear in the preview strip to open Settings;
  optionally show a gear instead of the logo. The desktop icon can be hidden
  without disabling the IME or Settings.
- **Localization:** English and Simplified Chinese UI, following the system or
  per-app language setting on Android 13+.
- **About:** authors, MIT license, and the full third-party notices are available
  from the Credits screen.

## Install

Download the signed APK from [Releases](https://github.com/JerryABCD06/UNiNPUT/releases/latest),
then enable UNiNPUT in Android Settings:

```powershell
adb install -r UNiNPUT-1.0.0.apk
adb shell ime enable dev.oparlth.uninput/.CodepointImeService
adb shell ime set dev.oparlth.uninput/.CodepointImeService
```

You can also open the **UNiNPUT** app and use **01 Enable keyboard → 02 Choose
keyboard**, then type in the test field.

> Android may reset the default input method after an app update. Select UNiNPUT
> again, or run `ime set` after upgrading.

## Usage

| Action | Empty code-point buffer | Non-empty buffer |
| --- | --- | --- |
| `0–9 A–F` | Append a digit (6 max; a 7th clears the buffer with an orange flash) | Same |
| Enter | Newline, or the app's Search / Send / Done action | Validate and commit; invalid code points clear the buffer |
| Backspace | Delete the character before the cursor (long-press repeats) | Delete one digit |
| Tap the logo/gear at the left of the preview | Open Settings | Same |

- Supports `U+0000 — U+10FFFF`; rejects the surrogate range `D800–DFFF`.
- Invisible characters (space, controls, combining marks, BOM, …) are shown as
  dots or a short English name.
- The code point is committed directly at the cursor without changing other
  text or the selection.
- The six empty slots in the preview indicate the six-digit limit.

## Build

Requirements: JDK 17+ and an Android SDK with `build-tools` and a platform
`android.jar`. No Gradle, Android Studio, or network is required.

```powershell
pwsh -File tools\build.ps1 `
  -KeystorePath <release.jks> `
  -KeystorePassword <password> `
  -KeyAlias uninput `
  -KeyPassword <password>

pwsh -File tools\test.ps1
```

The build output is `dist/uninput.apk`. The release keystore is not included in
this repository or in release archives.

## Project layout

```text
app/src/main/
├─ AndroidManifest.xml
├─ java/dev/oparlth/uninput/
│  ├─ CodepointImeService.java
│  ├─ SettingsActivity.java
│  ├─ CreditsActivity.java
│  ├─ core/                 Unicode parsing and input state
│  └─ ui/                   keyboard, themes, preview, keycaps, sound
├─ assets/fonts/            bundled fonts
├─ assets/licenses/         third-party notices
└─ res/                     resources
tools/                      offline build, install, tests, APK checks
docs/                       Chinese implementation and verification docs
brand/                      logo and font sources
prototype/                  original HTML prototype snapshot
```

## Documentation

The detailed documentation is primarily in Chinese:

- [Usage](docs/usage.md)
- [Architecture](docs/architecture.md)
- [Build & porting](docs/build-and-port.md)
- [Design notes](docs/design-notes.md)
- [Verification](docs/verification.md)
- [Changelog](docs/changelog.md)

## Security and privacy

- Only `android.permission.VIBRATE` is declared; the app has no network,
  storage, clipboard, or input-recording permission.
- Text is sent only through `InputConnection` to the focused editor.
- Preferences are stored in app-private `SharedPreferences`; custom audio is
  copied to app-private storage via the system file picker.
- No reflection, dynamic code loading, or WebView.

## License

UNiNPUT is released under the [MIT License](LICENSE).

The bundled Abstract Geometric Typeface is an author-owned asset distributed as
part of UNiNPUT; its license notice is a placeholder in
`app/src/main/assets/licenses/AbstractGeometricTypeface-NOTICE.txt`. AOSP audio,
Cascadia Mono, and Material Icons have their own terms; see
[THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md).
