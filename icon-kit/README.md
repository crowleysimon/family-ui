# Family launcher icons

One Expressive Tonal icon family for the personal Android apps in this workspace.
The source artwork, generator, and tests live here; the generated files live in
each app's `app/src/main/res` directory.

## Design rules

- **Tile:** each app gets a soft vertical pastel gradient (`bg_top → bg_bottom`)
  derived from its `family-ui` Material 3 Expressive `lightPrimaryContainer` hue,
  emitted as an Android `<aapt:attr>` linear gradient on the `108 × 108` dp
  background layer.
- **Foreground:** chunky, two-tone geometric artwork drawn directly on the
  `108 × 108` dp adaptive canvas, keeping all shapes inside the central
  `66–72` dp visible safe zone (`~28..80` coordinates). Primary silhouettes use
  each app's `lightPrimary` accent synced with `Theme.kt`.
- **Monochrome:** every app defines a paired `<symbol id="<glyph>-mono">`
  silhouette using `currentColor` and `fill-rule="evenodd"` cutouts. The
  generator emits a dedicated `ic_launcher_monochrome.xml` and wires both
  `mipmap-anydpi/ic_launcher.xml` and `ic_launcher_round.xml` to it so Android
  themed icons stay crisp.
- **Legacy fallback:** the full `108 × 108` tile is exported with the foreground
  scaled by `1.35` around `(54, 54)` (`translate(-18.9 -18.9) scale(1.35)`),
  preserving optical weight while keeping all corners inside the circular mask.
  Legacy square icons use a rounded rectangle (`rx=24`); round icons use a
  circle. Store exports are full-bleed `512 × 512` squares.

## Apps and palettes

| App | Directory | Glyph | Tile gradient (`top → bottom`) | Primary accent |
| --- | --- | --- | --- | --- |
| Browser | `Browser` | compass dial | `#E4EFFF → #C0D9FF` | `#1D63D5` |
| Calendar | `Calendar` | calendar page | `#FFE7E7 → #FAC2C2` | `#C63434` |
| Clock | `Clock` | clock dial | `#FFEADF → #FAD0BC` | `#D94F18` |
| Contacts | `Contacts` | person & halo | `#D9F6EF → #B0E8DC` | `#007567` |
| Email | `Email` | layered envelope | `#EFE7FF → #D5C2FF` | `#6B46C1` |
| Files | `Files` | folder & sheet | `#E5EEF5 → #C5D5E3` | `#455A6B` |
| Gallery | `Gallery` | framed mountains | `#FFE5F0 → #FAC2DA` | `#BF2C6B` |
| Launcher | `Launcher` | 3 × 3 keypad grid (Cool Graphite) | `#EBEEF3 → #CFD7E1` | `#4F5966` |
| Notes | `notes` | folded note sheet | `#FEF3D2 → #F7DF9C` | `#945E00` |
| Podcasts | `podcasts` | studio microphone | `#F5E6FF → #E3C4FA` | `#8B3BC4` |
| RSS | `rss` | broadcast arcs | `#DBF6E9 → #B1E9CE` | `#1E7A56` |
| Panel | `Settings` | pill sliders | `#EBEEF3 → #CFD7E1` | `#4F5966` |
| Games | `Sudoku` | 2 × 2 puzzle tiles | `#E6E9FF → #C5CEFF` | `#4958D6` |
| Weather | `Weather` | sun & cloud | `#E0F4FF → #B8E3FA` | `#0273B5` |

## Regenerating

Requirements:

- Python 3.10+
- `rsvg-convert` from librsvg
- ImageMagick 7 (`magick`) with WebP support

Run from this directory:

```sh
python3 generate_icons.py
```

The generator overwrites the adaptive drawables (`background`, `foreground`,
`monochrome`), `mipmap-anydpi/ic_launcher*.xml`, and legacy WebPs in every app,
then writes `512 px` store icons and a contact sheet under `exports/`. Useful
flags:

```sh
python3 generate_icons.py --skip-legacy   # adaptive & monochrome XML only
python3 generate_icons.py --skip-exports  # no 512 px exports or contact sheet
python3 generate_icons.py --root /path/to/workspace
```

Run the checks with:

```sh
python3 -m unittest -v test_generate_icons.py
```

## Changing the family

- To change a tile gradient or accent, edit the `APPS` table in `generate_icons.py`
  and the matching symbol colours in `family-icons.svg`.
- To change a shape, edit both `<symbol id="<glyph>">` and `<symbol id="<glyph>-mono">`
  in `family-icons.svg`. The generator supports `<path>`, `<circle>`, `<rect>`,
  `<polygon>`, `<g clip-path="url(#...)">` (referencing `<clipPath>` in `<defs>`),
  `fill`/`fill-opacity`/`fill-rule="evenodd"`, and `stroke`/`stroke-opacity`/`stroke-width`/
  `stroke-linecap`/`stroke-linejoin`.
- Keep the `0 0 108 108` viewBox and keep artwork inside `~28..80` so it never
  clips under circular or squircle launcher masks.

The app repos hold the actual resources. Only `exports/contact-sheet.png` is
checked in here (individual `*-512.png` store exports are gitignored); run the
generator whenever the source artwork changes.
