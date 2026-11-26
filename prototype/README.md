# UNiNPUT · dark mode web prototype

This is a **copy** of `D:\Me\Desktop\UNiNPUT.html`; the original file was not touched.

Open [UNiNPUT-dark.html](UNiNPUT-dark.html) in a browser.

- **Default is dark** (warm charcoal screen, cream type, acid/orange accents).
- The pill at the top right of the phone toggles **DARK / LIGHT**.
  The choice is stored in `localStorage` under `hexIme.theme`.
- `UNiNPUT-dark.html?theme=light` opens directly in light mode; `?theme=dark` forces dark.
- Light mode is the original design except for the added theme pill.

## Design notes

The original is warm ink on cream paper, framed by a near-black page. The dark
prototype keeps that material language instead of switching to neutral gray:

- Screen: warm near-black `#151611`, with low-contrast acid/orange ambient glows.
- Type: cream `#f2ecdf`, mono labels, same serif CJK stack.
- Keycaps: dark stone `#22231d`, cream legends, black hard shadow; pressed keys
  still turn acid with ink text.
- Enter stays orange; in dark mode its arrow is ink for contrast.
- The CJK segment glider inverts from ink to cream, with ink selected text.
- The brand mark becomes acid with ink `U+`.
- The suggestion panel lifts to `#1e1f19`, keeping the orange/acid state accents.
- The theme switch is a small mono pill beside `SCALAR`, so it reads as part of
  the existing chrome rather than a separate settings panel.

## Preview

Empty:

![dark empty](preview/dark-empty.png)

Filled (`4F60` → `你`):

![dark filled](preview/dark-filled.png)

Light mode:

![light empty](preview/light-empty.png)

![light filled](preview/light-filled.png)

## Scope

This is only the web prototype. No Android files were changed for this step.
