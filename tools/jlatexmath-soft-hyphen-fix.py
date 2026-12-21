#!/usr/bin/env python3
"""
Make glyphs at code 173 visible in jlatexmath-android.

JLaTeXMath's fonts put some glyphs at code 173 (U+00AD, soft hyphen): \\Omega,
\\varOmega, \\otimes, \\rightleftharpoons, \\nleqslant and a large delimiter piece.
Android's text drawing never draws a soft hyphen, so those symbols are invisible.

This script moves them to code 198, which is free in all of the library's fonts:
- each font that has a glyph at 173 also maps 198 to that glyph,
- every reference to code 173 in those fonts (metrics, NextLarger, SymbolMapping)
  is changed to 198.

The changed files are written under app/src/main/assets/, where they take priority
over the library's own copies.

Usage (needs fontTools: pip install fonttools):
    tools/jlatexmath-soft-hyphen-fix.py path/to/jlatexmath-android-0.2.0.aar
"""

import io
import os
import re
import sys
import zipfile

from fontTools.ttLib import TTFont

OLD = 173
NEW = 198

PREFIX = "assets/org/scilab/forge/jlatexmath/"
OUT_DIR = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "app", "src", "main")


def font_id(path):
    return os.path.splitext(os.path.basename(path))[0]


def rename(font, fid):
    """
    Modified fonts must not carry the original names: the Knuth license asks for a
    different name, and the OFL reserves "msam10" and "msbm10". File paths stay the
    same, since the library loads fonts by path.
    """
    new_name = "orgzly_" + fid.replace("msam10", "amsa").replace("msbm10", "amsb")
    for record in font["name"].names:
        if record.nameID in (1, 3, 4, 6, 16, 18, 21):
            record.string = new_name
        elif record.nameID == 5:
            record.string = record.toUnicode() + "; code 173 also at 198 (Orgzly Revived personal build)"


def main(aar_path):
    with zipfile.ZipFile(aar_path) as aar:
        names = [n for n in aar.namelist() if n.startswith(PREFIX)]
        changed = {}

        # Fonts with a glyph at 173: also map 198 to that glyph
        remapped_fonts = set()
        for name in names:
            if not name.endswith(".ttf"):
                continue
            font = TTFont(io.BytesIO(aar.read(name)))
            cmap = font.getBestCmap()
            if OLD not in cmap:
                continue
            for table in font["cmap"].tables:
                if table.isUnicode() or table.platformID == 3:
                    if OLD in table.cmap:
                        # Subtables can share one dict: 198 may already be added
                        assert table.cmap.get(NEW, table.cmap[OLD]) == table.cmap[OLD], \
                            f"{name}: code {NEW} already used"
                        table.cmap[NEW] = table.cmap[OLD]
            rename(font, font_id(name))
            out = io.BytesIO()
            font.save(out)
            changed[name] = out.getvalue()
            remapped_fonts.add(font_id(name))

        ids = "|".join(sorted(remapped_fonts))

        for name in names:
            if not name.endswith(".xml"):
                continue
            text = aar.read(name).decode("utf-8")
            new = text

            # Metrics of the font itself
            if font_id(name).replace("_unchanged", "") in remapped_fonts:
                new = new.replace(f'<Char code="{OLD}"', f'<Char code="{NEW}"')

            # References to another font's glyph
            new = re.sub(
                rf'(<NextLarger\s+fontId="(?:{ids})"\s+code=")({OLD})(")',
                rf"\g<1>{NEW}\g<3>", new)
            new = re.sub(
                rf'(<SymbolMapping\s+[^>]*?ch=")({OLD})("\s+fontId="(?:{ids})")',
                rf"\g<1>{NEW}\g<3>", new)

            if new != text:
                changed[name] = new.encode("utf-8")

        # The fonts' licenses go with the modified fonts
        for name in names:
            if "/fonts/licences/" in name and not name.endswith("/"):
                changed[name] = aar.read(name)

        for name, data in sorted(changed.items()):
            path = os.path.join(OUT_DIR, name)
            os.makedirs(os.path.dirname(path), exist_ok=True)
            with open(path, "wb") as f:
                f.write(data)
            print(os.path.relpath(path, os.path.join(OUT_DIR, "..", "..", "..")))


if __name__ == "__main__":
    if len(sys.argv) != 2:
        sys.exit(__doc__)
    main(sys.argv[1])
