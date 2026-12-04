#!/usr/bin/env python3
"""Tests for the family launcher-icon generator."""

import math
import sys
import unittest
import xml.etree.ElementTree as ET
from pathlib import Path

HERE = Path(__file__).resolve().parent
if str(HERE) not in sys.path:
    sys.path.insert(0, str(HERE))

import generate_icons as icons

ANDROID = "{http://schemas.android.com/apk/res/android}"
AAPT = "{http://schemas.android.com/aapt}"


class IconKitTests(unittest.TestCase):
    def test_sprite_contains_every_app_foreground_and_monochrome_glyph(self):
        symbols = icons.load_symbols()
        expected = set()
        for app in icons.APPS:
            expected.add(app["glyph"])
            expected.add(f"{app['glyph']}-mono")
        self.assertEqual(expected, set(symbols))
        for symbol_id, symbol in symbols.items():
            self.assertEqual("0 0 108 108", symbol.get("viewBox"), symbol_id)

    def test_background_xml_emits_aapt_linear_gradient(self):
        root = ET.fromstring(icons.background_xml("#ffeadf", "#fad0bc"))
        self.assertEqual("108", root.get(f"{ANDROID}viewportWidth"))
        self.assertEqual("108", root.get(f"{ANDROID}viewportHeight"))

        path = root.find("path")
        self.assertIsNotNone(path)
        self.assertEqual("M0,0H108V108H0Z", path.get(f"{ANDROID}pathData"))

        attr = path.find(f"{AAPT}attr")
        self.assertIsNotNone(attr)
        self.assertEqual("android:fillColor", attr.get("name"))

        gradient = attr.find("gradient")
        self.assertIsNotNone(gradient)
        self.assertEqual("linear", gradient.get(f"{ANDROID}type"))
        self.assertEqual("54", gradient.get(f"{ANDROID}startX"))
        self.assertEqual("0", gradient.get(f"{ANDROID}startY"))
        self.assertEqual("54", gradient.get(f"{ANDROID}endX"))
        self.assertEqual("108", gradient.get(f"{ANDROID}endY"))
        self.assertEqual("#FFEADF", gradient.get(f"{ANDROID}startColor"))
        self.assertEqual("#FAD0BC", gradient.get(f"{ANDROID}endColor"))

    def test_foreground_xml_preserves_multitone_opacity_strokes_and_polygons(self):
        clock_root = ET.fromstring(icons.foreground_xml("clock"))
        clock_paths = clock_root.findall("path")
        fills = {p.get(f"{ANDROID}fillColor") for p in clock_paths}
        alphas = {p.get(f"{ANDROID}fillAlpha") for p in clock_paths}
        strokes = {
            (p.get(f"{ANDROID}strokeColor"), p.get(f"{ANDROID}strokeWidth"), p.get(f"{ANDROID}strokeLineCap"))
            for p in clock_paths
            if p.get(f"{ANDROID}strokeColor")
        }
        self.assertIn("#D94F18", fills)
        self.assertIn("#FFFFFF", fills)
        self.assertIn("0.22", alphas)
        self.assertIn(("#FFFFFF", "4.2", "round"), strokes)
        self.assertIn(("#FFD6C2", "3.6", "round"), strokes)

        browser_root = ET.fromstring(icons.foreground_xml("browser"))
        browser_paths = browser_root.findall("path")
        needle_paths = [
            p for p in browser_paths
            if p.get(f"{ANDROID}fillColor") in ("#FFFFFF", "#8AB8FF")
        ]
        self.assertEqual(2, len(needle_paths))
        for p in needle_paths:
            d = p.get(f"{ANDROID}pathData")
            self.assertTrue(d.startswith("M") and "L" in d and d.endswith("Z"), d)

        contacts_root = ET.fromstring(icons.foreground_xml("contacts"))
        contacts_alphas = {p.get(f"{ANDROID}fillAlpha") for p in contacts_root.findall("path")}
        self.assertIn("0.14", contacts_alphas)

    def test_foreground_xml_translates_gallery_clip_path(self):
        root = ET.fromstring(icons.foreground_xml("gallery"))
        group = root.find("group")
        self.assertIsNotNone(group)
        children = list(group)
        self.assertGreaterEqual(len(children), 4)
        self.assertEqual("clip-path", children[0].tag)
        self.assertTrue(children[0].get(f"{ANDROID}pathData"))
        self.assertEqual(["path", "path", "path"], [c.tag for c in children[1:]])

    def test_omitted_fill_defaults_to_svg_black(self):
        symbol = ET.fromstring(
            '<symbol xmlns="http://www.w3.org/2000/svg">'
            '<rect x="10" y="10" width="20" height="20" />'
            '<path d="M10,10 L30,30" fill="none" stroke="#112233" stroke-width="2" />'
            "</symbol>"
        )
        nodes = icons._emit_vector_nodes(symbol, {}, mono=False)
        wrapper = ET.fromstring(
            '<vector xmlns:android="http://schemas.android.com/apk/res/android">'
            + "\n".join(nodes)
            + "</vector>"
        )
        paths = wrapper.findall("path")
        self.assertEqual(2, len(paths))
        self.assertEqual("#000000", paths[0].get(f"{ANDROID}fillColor"))
        self.assertEqual("#00000000", paths[1].get(f"{ANDROID}fillColor"))

    def test_polygon_path_rejects_fewer_than_three_vertices(self):
        with self.assertRaises(ValueError):
            icons._polygon_path("0,0 10,10")
        with self.assertRaises(ValueError):
            icons._polygon_path("0,0")
        self.assertEqual("M0,0L10,0L5,10Z", icons._polygon_path("0,0 10,0 5,10"))

    def test_monochrome_xml_uses_single_colour_and_evenodd(self):
        evenodd_glyphs = {
            "browser",
            "calendar",
            "clock",
            "email",
            "files",
            "gallery",
            "launcher",
            "notes",
            "podcasts",
            "settings",
            "games",
        }
        for app in icons.APPS:
            glyph = app["glyph"]
            root = ET.fromstring(icons.monochrome_xml(glyph))
            paths = list(root.iter("path"))
            self.assertTrue(paths, glyph)
            fill_types = set()
            for p in paths:
                fill = p.get(f"{ANDROID}fillColor")
                stroke = p.get(f"{ANDROID}strokeColor")
                if fill is not None:
                    self.assertIn(fill, ("#000000", "#00000000"), glyph)
                if stroke is not None:
                    self.assertEqual("#000000", stroke, glyph)
                self.assertIsNone(p.get(f"{ANDROID}fillAlpha"), glyph)
                self.assertIsNone(p.get(f"{ANDROID}strokeAlpha"), glyph)
                if p.get(f"{ANDROID}fillType"):
                    fill_types.add(p.get(f"{ANDROID}fillType"))
            if glyph in evenodd_glyphs:
                self.assertIn("evenOdd", fill_types, glyph)

    def test_weather_mono_sun_clears_cloud_top_lobe(self):
        root = ET.fromstring(icons.monochrome_xml("weather"))
        paths = list(root.iter("path"))
        self.assertEqual(2, len(paths))
        sun_d = paths[0].get(f"{ANDROID}pathData")
        start_token = sun_d.split()[0].lstrip("M")
        sx, sy = (float(v) for v in start_token.split(","))
        dist = math.hypot(sx - 55.04, sy - 51.12)
        self.assertGreaterEqual(
            dist,
            16.5,
            f"weather-mono sun tip ({sx},{sy}) too close to cloud top lobe (dist={dist:.2f}, need >=16.5)",
        )

    def test_weather_and_clock_mono_arcs_have_non_undersized_radii(self):
        weather_fg = icons.foreground_xml("weather")
        weather_mono = icons.monochrome_xml("weather")
        clock_mono = icons.monochrome_xml("clock")
        self.assertIn("A11.3,11.3", weather_fg)
        self.assertIn("A7.9,7.9", weather_fg)
        self.assertIn("A11.3,11.3", weather_mono)
        self.assertNotIn("A2.2,2.2 0 0,1 46.3,45.7", clock_mono)
        self.assertIn("A2.3,2.3 0 0,1 46.3,45.7", clock_mono)

    def test_adaptive_icon_xml_wires_dedicated_monochrome_layer(self):
        root = ET.fromstring(icons.adaptive_icon_xml())
        self.assertEqual("adaptive-icon", root.tag)
        self.assertEqual(
            "@drawable/ic_launcher_background",
            root.find("background").get(f"{ANDROID}drawable"),
        )
        self.assertEqual(
            "@drawable/ic_launcher_foreground",
            root.find("foreground").get(f"{ANDROID}drawable"),
        )
        self.assertEqual(
            "@drawable/ic_launcher_monochrome",
            root.find("monochrome").get(f"{ANDROID}drawable"),
        )

    def test_legacy_svg_shapes_gradients_and_safe_scale(self):
        roundrect = icons.legacy_svg("browser", "#e4efff", "#c0d9ff", shape="roundrect", size=512)
        self.assertIn('width="512"', roundrect)
        self.assertIn('rx="24"', roundrect)
        self.assertIn("#E4EFFF", roundrect)
        self.assertIn("#C0D9FF", roundrect)
        self.assertIn("translate(-18.9 -18.9) scale(1.35)", roundrect)

        square = icons.legacy_svg("gallery", "#ffe5f0", "#fac2da", shape="square", size=512)
        self.assertIn('<rect width="108" height="108" fill="url(#tile-bg)" />', square)
        self.assertNotIn('rx="24"', square)
        self.assertIn('id="gallery-frame-clip"', square)

        circle = icons.legacy_svg("calendar", "#ffe7e7", "#fac2c2", shape="circle", size=512)
        self.assertIn('<circle cx="54" cy="54" r="54" fill="url(#tile-bg)" />', circle)

        for app in icons.APPS:
            for shape in ("roundrect", "circle", "square"):
                svg = icons.legacy_svg(app["glyph"], app["bg_top"], app["bg_bottom"], shape=shape)
                ET.fromstring(svg)

        for x, y in ((31.0, 31.0), (77.0, 77.0), (41.5, 28.0), (73.0, 78.5)):
            sx = icons.LEGACY_FG_SCALE * x + icons.LEGACY_FG_TRANSLATE
            sy = icons.LEGACY_FG_SCALE * y + icons.LEGACY_FG_TRANSLATE
            dist = math.hypot(sx - 54.0, sy - 54.0)
            self.assertLess(dist, 50.0, f"({x},{y}) scaled to ({sx:.1f},{sy:.1f}) dist={dist:.1f}")

    def test_launcher_uses_cool_graphite_palette(self):
        launcher = next(app for app in icons.APPS if app["dir"] == "Launcher")
        self.assertEqual("#EBEEF3", launcher["bg_top"].upper())
        self.assertEqual("#CFD7E1", launcher["bg_bottom"].upper())
        self.assertEqual("#4F5966", launcher["accent"].upper())

    def test_all_family_apps_have_the_new_icons(self):
        if not any((icons.ROOT / app["dir"]).is_dir() for app in icons.APPS):
            self.skipTest(f"sibling app repos not present under {icons.ROOT}")
        failures = []
        expected_adaptive = icons.adaptive_icon_xml()
        for app in icons.APPS:
            res = icons.ROOT / app["dir"] / "app/src/main/res"
            expected_files = {
                res / "drawable/ic_launcher_background.xml": icons.background_xml(
                    app["bg_top"], app["bg_bottom"]
                ),
                res / "drawable/ic_launcher_foreground.xml": icons.foreground_xml(app["glyph"]),
                res / "drawable/ic_launcher_monochrome.xml": icons.monochrome_xml(app["glyph"]),
                res / "mipmap-anydpi/ic_launcher.xml": expected_adaptive,
                res / "mipmap-anydpi/ic_launcher_round.xml": expected_adaptive,
            }
            for path, expected_content in expected_files.items():
                if not path.exists():
                    failures.append(f"{app['dir']}: missing {path}")
                elif path.read_text(encoding="utf-8") != expected_content:
                    failures.append(f"{app['dir']}: {path.name} is out of sync with generator")

            for density in icons.DENSITIES:
                for name in ("ic_launcher", "ic_launcher_round"):
                    webp = res / f"mipmap-{density}/{name}.webp"
                    if not webp.exists() or webp.stat().st_size < 100:
                        failures.append(f"{app['dir']}: missing or empty {webp}")

        self.assertEqual([], failures, "\n".join(failures))


if __name__ == "__main__":
    unittest.main()
