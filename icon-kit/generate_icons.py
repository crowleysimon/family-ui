#!/usr/bin/env python3
"""Generate the family's adaptive, monochrome, and legacy Android launcher icons.

The source of truth is family-icons.svg plus the APPS table below. Run:

    python3 generate_icons.py

from this directory. The script writes the adaptive-icon drawables (background,
foreground, monochrome) and mipmap-anydpi pointers into every sibling app,
regenerates the legacy mipmap WebPs, and produces 512 px store exports plus a
contact sheet under exports/.
"""

from __future__ import annotations

import argparse
import re
import subprocess
import sys
import tempfile
import xml.etree.ElementTree as ET
from pathlib import Path

HERE = Path(__file__).resolve().parent
ROOT = HERE.parents[1]  # the directory holding the sibling app repos
SPRITE = HERE / "family-icons.svg"
EXPORTS = HERE / "exports"

SVG_NS = "{http://www.w3.org/2000/svg}"
MONO_COLOUR = "#000000"
CONTACT_SHEET_BG = "#1E242B"
CONTACT_SHEET_LABEL = "#DCE2E8"

LEGACY_FG_SCALE = 1.35
LEGACY_FG_TRANSLATE = -18.9  # 54 - 54 * 1.35, centres 108x108 safe zone on full tile

DENSITIES = {
    "mdpi": 48,
    "hdpi": 72,
    "xhdpi": 96,
    "xxhdpi": 144,
    "xxxhdpi": 192,
}

APPS = [
    {"dir": "Browser", "glyph": "browser", "accent": "#1D63D5", "bg_top": "#E4EFFF", "bg_bottom": "#C0D9FF"},
    {"dir": "Calendar", "glyph": "calendar", "accent": "#C63434", "bg_top": "#FFE7E7", "bg_bottom": "#FAC2C2"},
    {"dir": "Clock", "glyph": "clock", "accent": "#D94F18", "bg_top": "#FFEADF", "bg_bottom": "#FAD0BC"},
    {"dir": "Contacts", "glyph": "contacts", "accent": "#007567", "bg_top": "#D9F6EF", "bg_bottom": "#B0E8DC"},
    {"dir": "Email", "glyph": "email", "accent": "#6B46C1", "bg_top": "#EFE7FF", "bg_bottom": "#D5C2FF"},
    {"dir": "Files", "glyph": "files", "accent": "#455A6B", "bg_top": "#E5EEF5", "bg_bottom": "#C5D5E3"},
    {"dir": "Gallery", "glyph": "gallery", "accent": "#BF2C6B", "bg_top": "#FFE5F0", "bg_bottom": "#FAC2DA"},
    {"dir": "Launcher", "glyph": "launcher", "accent": "#4F5966", "bg_top": "#EBEEF3", "bg_bottom": "#CFD7E1"},
    {"dir": "notes", "glyph": "notes", "accent": "#945E00", "bg_top": "#FEF3D2", "bg_bottom": "#F7DF9C"},
    {"dir": "podcasts", "glyph": "podcasts", "accent": "#8B3BC4", "bg_top": "#F5E6FF", "bg_bottom": "#E3C4FA"},
    {"dir": "rss", "glyph": "rss", "accent": "#1E7A56", "bg_top": "#DBF6E9", "bg_bottom": "#B1E9CE"},
    {"dir": "Settings", "glyph": "settings", "accent": "#4F5966", "bg_top": "#EBEEF3", "bg_bottom": "#CFD7E1"},
    {"dir": "Sudoku", "glyph": "games", "accent": "#4958D6", "bg_top": "#E6E9FF", "bg_bottom": "#C5CEFF"},
    {"dir": "Weather", "glyph": "weather", "accent": "#0273B5", "bg_top": "#E0F4FF", "bg_bottom": "#B8E3FA"},
]

_CLIP_REF_RE = re.compile(r"url\(#([^)]+)\)")


def _fmt(value: float | int) -> str:
    """Format a number without a trailing .0."""
    if isinstance(value, int) or float(value).is_integer():
        return str(int(value))
    return f"{float(value):g}"


def _num(element: ET.Element, name: str, default: float = 0.0) -> float:
    value = element.get(name)
    return float(value) if value is not None else default


def _tag(element: ET.Element) -> str:
    return element.tag.rsplit("}", 1)[-1]


def _circle_path(cx: float, cy: float, r: float) -> str:
    return (
        f"M{_fmt(cx - r)},{_fmt(cy)}"
        f"A{_fmt(r)},{_fmt(r)} 0 1,0 {_fmt(cx + r)},{_fmt(cy)}"
        f"A{_fmt(r)},{_fmt(r)} 0 1,0 {_fmt(cx - r)},{_fmt(cy)}Z"
    )


def _rect_path(x: float, y: float, w: float, h: float, rx: float, ry: float) -> str:
    if rx <= 0 and ry <= 0:
        return f"M{_fmt(x)},{_fmt(y)}H{_fmt(x + w)}V{_fmt(y + h)}H{_fmt(x)}Z"

    rx = min(rx if rx > 0 else ry, w / 2)
    ry = min(ry if ry > 0 else rx, h / 2)
    return (
        f"M{_fmt(x + rx)},{_fmt(y)}"
        f"H{_fmt(x + w - rx)}"
        f"A{_fmt(rx)},{_fmt(ry)} 0 0,1 {_fmt(x + w)},{_fmt(y + ry)}"
        f"V{_fmt(y + h - ry)}"
        f"A{_fmt(rx)},{_fmt(ry)} 0 0,1 {_fmt(x + w - rx)},{_fmt(y + h)}"
        f"H{_fmt(x + rx)}"
        f"A{_fmt(rx)},{_fmt(ry)} 0 0,1 {_fmt(x)},{_fmt(y + h - ry)}"
        f"V{_fmt(y + ry)}"
        f"A{_fmt(rx)},{_fmt(ry)} 0 0,1 {_fmt(x + rx)},{_fmt(y)}Z"
    )


def _polygon_path(points: str) -> str:
    coords = [token for token in re.split(r"[\s,]+", points.strip()) if token]
    if len(coords) < 6 or len(coords) % 2 != 0:
        raise ValueError(f"Invalid polygon points: {points!r}")
    pairs = [f"{coords[i]},{coords[i + 1]}" for i in range(0, len(coords), 2)]
    return f"M{pairs[0]}" + "".join(f"L{pair}" for pair in pairs[1:]) + "Z"


def _element_path_data(element: ET.Element) -> str | None:
    tag = _tag(element)
    if tag == "path":
        return element.get("d")
    if tag == "circle":
        return _circle_path(
            _num(element, "cx"),
            _num(element, "cy"),
            _num(element, "r"),
        )
    if tag == "rect":
        rx = _num(element, "rx")
        ry = _num(element, "ry", rx)
        return _rect_path(
            _num(element, "x"),
            _num(element, "y"),
            _num(element, "width"),
            _num(element, "height"),
            rx,
            ry,
        )
    if tag == "polygon":
        points = element.get("points")
        return _polygon_path(points) if points else None
    return None


def load_symbols(path: Path = SPRITE) -> dict[str, ET.Element]:
    """Return the SVG symbols keyed by their id."""
    tree = ET.parse(path)
    return {
        symbol.get("id"): symbol
        for symbol in tree.getroot().iter(f"{SVG_NS}symbol")
    }


def load_clip_paths(path: Path = SPRITE) -> dict[str, str]:
    """Return <clipPath> definitions keyed by id, flattened to Android pathData."""
    tree = ET.parse(path)
    clips: dict[str, str] = {}
    for clip in tree.getroot().iter(f"{SVG_NS}clipPath"):
        clip_id = clip.get("id")
        if not clip_id:
            continue
        parts = [
            data
            for child in clip
            if (data := _element_path_data(child))
        ]
        if parts:
            clips[clip_id] = " ".join(parts)
    return clips


def _load_clip_elements(path: Path = SPRITE) -> dict[str, ET.Element]:
    tree = ET.parse(path)
    return {
        clip.get("id"): clip
        for clip in tree.getroot().iter(f"{SVG_NS}clipPath")
        if clip.get("id")
    }


def _resolve_colour(colour: str | None, *, mono: bool) -> str | None:
    if colour is None or colour in ("none", "transparent"):
        return None
    if colour == "currentColor":
        return MONO_COLOUR
    return MONO_COLOUR if mono else colour.upper()


def _emit_vector_nodes(
    parent: ET.Element,
    clip_paths: dict[str, str],
    *,
    mono: bool = False,
    indent: str = "    ",
) -> list[str]:
    lines: list[str] = []
    for element in parent:
        tag = _tag(element)
        if tag == "g":
            clip_attr = element.get("clip-path", "")
            match = _CLIP_REF_RE.search(clip_attr)
            lines.append(f"{indent}<group>")
            if match:
                clip_id = match.group(1)
                if clip_id not in clip_paths:
                    raise KeyError(f"Unknown clipPath #{clip_id}")
                lines.append(
                    f'{indent}    <clip-path android:pathData="{clip_paths[clip_id]}" />'
                )
            lines.extend(
                _emit_vector_nodes(
                    element,
                    clip_paths,
                    mono=mono,
                    indent=indent + "    ",
                )
            )
            lines.append(f"{indent}</group>")
            continue

        path_data = _element_path_data(element)
        if not path_data:
            continue

        raw_fill = element.get("fill")
        if raw_fill is None:
            fill_colour = MONO_COLOUR
        else:
            fill_colour = _resolve_colour(raw_fill, mono=mono)
        raw_stroke = element.get("stroke")
        stroke_colour = _resolve_colour(raw_stroke, mono=mono)

        attrs: list[str] = []
        if fill_colour is not None:
            attrs.append(f'android:fillColor="{fill_colour}"')
        else:
            attrs.append('android:fillColor="#00000000"')

        fill_opacity = element.get("fill-opacity")
        if fill_opacity is not None:
            attrs.append(f'android:fillAlpha="{fill_opacity}"')

        fill_rule = element.get("fill-rule")
        if fill_rule == "evenodd":
            attrs.append('android:fillType="evenOdd"')

        if stroke_colour is not None:
            attrs.append(f'android:strokeColor="{stroke_colour}"')
            stroke_width = element.get("stroke-width", "1")
            attrs.append(f'android:strokeWidth="{stroke_width}"')
            stroke_opacity = element.get("stroke-opacity")
            if stroke_opacity is not None:
                attrs.append(f'android:strokeAlpha="{stroke_opacity}"')
            line_cap = element.get("stroke-linecap")
            if line_cap:
                attrs.append(f'android:strokeLineCap="{line_cap}"')
            line_join = element.get("stroke-linejoin")
            if line_join:
                attrs.append(f'android:strokeLineJoin="{line_join}"')

        attrs.append(f'android:pathData="{path_data}"')
        attr_block = f"\n{indent}    ".join(attrs)
        lines.append(f"{indent}<path\n{indent}    {attr_block} />")
    return lines


def background_xml(bg_top: str, bg_bottom: str) -> str:
    top = bg_top.upper()
    bottom = bg_bottom.upper()
    return f"""<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:aapt="http://schemas.android.com/aapt"
    android:width="108dp"
    android:height="108dp"
    android:viewportWidth="108"
    android:viewportHeight="108">
    <path android:pathData="M0,0H108V108H0Z">
        <aapt:attr name="android:fillColor">
            <gradient
                android:type="linear"
                android:startX="54"
                android:startY="0"
                android:endX="54"
                android:endY="108"
                android:startColor="{top}"
                android:endColor="{bottom}" />
        </aapt:attr>
    </path>
</vector>
"""


def foreground_xml(glyph: str) -> str:
    symbols = load_symbols()
    clip_paths = load_clip_paths()
    body = "\n".join(_emit_vector_nodes(symbols[glyph], clip_paths, mono=False))
    return f"""<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="108dp"
    android:height="108dp"
    android:viewportWidth="108"
    android:viewportHeight="108">
{body}
</vector>
"""


def monochrome_xml(glyph: str) -> str:
    symbols = load_symbols()
    clip_paths = load_clip_paths()
    body = "\n".join(_emit_vector_nodes(symbols[f"{glyph}-mono"], clip_paths, mono=True))
    return f"""<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="108dp"
    android:height="108dp"
    android:viewportWidth="108"
    android:viewportHeight="108">
{body}
</vector>
"""


def adaptive_icon_xml() -> str:
    return """<?xml version="1.0" encoding="utf-8"?>
<adaptive-icon xmlns:android="http://schemas.android.com/apk/res/android">
    <background android:drawable="@drawable/ic_launcher_background" />
    <foreground android:drawable="@drawable/ic_launcher_foreground" />
    <monochrome android:drawable="@drawable/ic_launcher_monochrome" />
</adaptive-icon>
"""


def _serialize_svg_element(element: ET.Element, indent: str = "    ") -> str:
    tag = _tag(element)
    attrs = "".join(f' {k}="{v}"' for k, v in element.attrib.items())
    children = list(element)
    if not children:
        return f"{indent}<{tag}{attrs} />"
    inner = "\n".join(_serialize_svg_element(child, indent + "  ") for child in children)
    return f"{indent}<{tag}{attrs}>\n{inner}\n{indent}</{tag}>"


def _referenced_clip_ids(symbol: ET.Element) -> list[str]:
    found: list[str] = []
    for element in symbol.iter():
        clip_attr = element.get("clip-path", "")
        match = _CLIP_REF_RE.search(clip_attr)
        if match and match.group(1) not in found:
            found.append(match.group(1))
    return found


def legacy_svg(
    glyph: str,
    bg_top: str,
    bg_bottom: str,
    *,
    shape: str = "roundrect",
    size: int = 512,
) -> str:
    top = bg_top.upper()
    bottom = bg_bottom.upper()
    symbol = load_symbols()[glyph]
    clip_defs = _load_clip_elements()

    extra_defs = "\n".join(
        _serialize_svg_element(clip_defs[cid], indent="    ")
        for cid in _referenced_clip_ids(symbol)
        if cid in clip_defs
    )
    defs_body = (
        f'    <linearGradient id="tile-bg" x1="0" y1="0" x2="0" y2="1">\n'
        f'      <stop offset="0%" stop-color="{top}" />\n'
        f'      <stop offset="100%" stop-color="{bottom}" />\n'
        f'    </linearGradient>'
    )
    if extra_defs:
        defs_body = f"{defs_body}\n{extra_defs}"

    if shape == "square":
        background = '  <rect width="108" height="108" fill="url(#tile-bg)" />'
    elif shape == "circle":
        background = '  <circle cx="54" cy="54" r="54" fill="url(#tile-bg)" />'
    else:
        background = '  <rect width="108" height="108" rx="24" fill="url(#tile-bg)" />'

    fg_body = "\n".join(_serialize_svg_element(child, indent="    ") for child in symbol)
    return f"""<svg xmlns="http://www.w3.org/2000/svg" width="{size}" height="{size}" viewBox="0 0 108 108">
  <defs>
{defs_body}
  </defs>
{background}
  <g transform="translate({_fmt(LEGACY_FG_TRANSLATE)} {_fmt(LEGACY_FG_TRANSLATE)}) scale({_fmt(LEGACY_FG_SCALE)})">
{fg_body}
  </g>
</svg>
"""


def _run(command: list[str]) -> None:
    try:
        subprocess.run(command, check=True, capture_output=True, text=True)
    except subprocess.CalledProcessError as error:
        if error.stderr:
            print(error.stderr, file=sys.stderr)
        raise


def _render_png(svg: str, output: Path, size: int) -> None:
    output.parent.mkdir(parents=True, exist_ok=True)
    with tempfile.NamedTemporaryFile("w", suffix=".svg", delete=False) as handle:
        handle.write(svg)
        source = Path(handle.name)
    try:
        _run(
            [
                "rsvg-convert",
                "--width",
                str(size),
                "--height",
                str(size),
                "--output",
                str(output),
                str(source),
            ]
        )
    finally:
        source.unlink(missing_ok=True)


def _render_webp(png: Path, output: Path, size: int) -> None:
    output.parent.mkdir(parents=True, exist_ok=True)
    _run(
        [
            "magick",
            str(png),
            "-resize",
            f"{size}x{size}",
            "-define",
            "webp:lossless=true",
            str(output),
        ]
    )


def write_adaptive(root: Path = ROOT) -> None:
    adaptive_xml = adaptive_icon_xml()
    for app in APPS:
        res = root / app["dir"] / "app/src/main/res"
        drawable = res / "drawable"
        anydpi = res / "mipmap-anydpi"
        drawable.mkdir(parents=True, exist_ok=True)
        anydpi.mkdir(parents=True, exist_ok=True)
        (drawable / "ic_launcher_background.xml").write_text(
            background_xml(app["bg_top"], app["bg_bottom"]), encoding="utf-8"
        )
        (drawable / "ic_launcher_foreground.xml").write_text(
            foreground_xml(app["glyph"]), encoding="utf-8"
        )
        (drawable / "ic_launcher_monochrome.xml").write_text(
            monochrome_xml(app["glyph"]), encoding="utf-8"
        )
        (anydpi / "ic_launcher.xml").write_text(adaptive_xml, encoding="utf-8")
        (anydpi / "ic_launcher_round.xml").write_text(adaptive_xml, encoding="utf-8")


def write_legacy(root: Path = ROOT) -> None:
    with tempfile.TemporaryDirectory() as temp:
        temp_dir = Path(temp)
        for app in APPS:
            for shape, name in (("roundrect", "ic_launcher"), ("circle", "ic_launcher_round")):
                png = temp_dir / f"{app['dir']}-{name}.png"
                _render_png(
                    legacy_svg(app["glyph"], app["bg_top"], app["bg_bottom"], shape=shape),
                    png,
                    512,
                )
                for density, size in DENSITIES.items():
                    _render_webp(
                        png,
                        root
                        / app["dir"]
                        / "app/src/main/res"
                        / f"mipmap-{density}"
                        / f"{name}.webp",
                        size,
                    )


def write_exports() -> None:
    EXPORTS.mkdir(parents=True, exist_ok=True)
    pngs = []
    for app in APPS:
        png = EXPORTS / f"{app['dir'].lower()}-512.png"
        _render_png(
            legacy_svg(app["glyph"], app["bg_top"], app["bg_bottom"], shape="square", size=512),
            png,
            512,
        )
        pngs.append(png)

    _run(
        [
            "magick",
            "montage",
            "-label",
            "%t",
            *[str(png) for png in pngs],
            "-tile",
            "4x4",
            "-geometry",
            "180x180+16+16",
            "-background",
            CONTACT_SHEET_BG,
            "-fill",
            CONTACT_SHEET_LABEL,
            "-pointsize",
            "14",
            str(EXPORTS / "contact-sheet.png"),
        ]
    )


def main() -> None:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument(
        "--root",
        type=Path,
        default=ROOT,
        help="directory containing the sibling app repos (default: %(default)s)",
    )
    parser.add_argument(
        "--skip-legacy",
        action="store_true",
        help="do not regenerate the mipmap WebP files",
    )
    parser.add_argument(
        "--skip-exports",
        action="store_true",
        help="do not write the 512 px exports or contact sheet",
    )
    args = parser.parse_args()

    write_adaptive(args.root)
    print(f"adaptive icons: {len(APPS)} apps")
    if not args.skip_legacy:
        write_legacy(args.root)
        print(f"legacy mipmaps: {len(APPS) * len(DENSITIES) * 2} WebP files")
    if not args.skip_exports:
        write_exports()
        print(f"exports: {EXPORTS}")


if __name__ == "__main__":
    main()
