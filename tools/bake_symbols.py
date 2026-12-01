#!/usr/bin/env python3
"""Bake miuix 0.9.5-rc03 VariableSymbol outlines into static Compose ImageVector sources.

Why: some Compose APIs (GlassNavigationItem.icon, AnimatedMorphIcon) accept only
ImageVector, while VariableSymbol is drawn via a Painter and has no public
toImageVector(). This tool decodes the TrueType outline embedded in each symbol
(base91 + varints, same algorithm as miuix internal SymbolOutline.kt) and emits
a plain ImageVector.Builder Kotlin file so those call sites keep working with a
native-looking rc03 glyph.

Input:  tools/symbol_data.json  {name: {enc, adv}}
Output: gkd-app/src/main/kotlin/li/gkd/app/ui/icon/Symbol<Name>.kt

Regenerate:  python tools/bake_symbols.py
Refresh data: edit symbol_data.json from upstream miuix-icons-symbol sources.
"""
import json
import os

BASE91 = "!#%&'()*+,-./0123456789:;<=>?@ABCDEFGHIJKLMNOPQRSTUVWXYZ[]^_`abcdefghijklmnopqrstuvwxyz{|}~"
TBL = {ord(c): i for i, c in enumerate(BASE91)}

ASCENT = 1040
DESCENT = -290
EM = ASCENT - DESCENT  # 1330


def decode_base91(s):
    out = bytearray()
    v = -1
    b = 0
    n = 0
    for ch in s:
        code = ord(ch)
        if code >= 128 or code not in TBL:
            continue
        d = TBL[code]
        if v < 0:
            v = d
        else:
            v += d * 91
            b |= v << n
            n += 13 if (v & 8191) > 88 else 14
            while n > 7:
                out.append(b & 0xFF)
                b >>= 8
                n -= 8
            v = -1
    if v != -1:
        out.append((b | (v << n)) & 0xFF)
    return bytes(out)


def decode_outline(enc):
    """Return (contour_ends, on_curve_bits, coords[[x,y]...]) at default weight."""
    data = decode_base91(enc)
    pos = [0]

    def uv():
        r = 0
        sh = 0
        while True:
            byte = data[pos[0]]
            pos[0] += 1
            r |= (byte & 0x7F) << sh
            if (byte & 0x80) == 0:
                break
            sh += 7
        return r

    def sv():
        u = uv()
        return (u >> 1) ^ -(u & 1)

    contour_count = uv()
    point_count = uv()
    ends = []
    running = -1
    for _ in range(contour_count):
        running += uv()
        ends.append(running)
    on_len = (point_count + 7) >> 3
    on_bits = data[pos[0]:pos[0] + on_len]
    pos[0] += on_len

    def is_on(i):
        return ((on_bits[i >> 3] >> (i & 7)) & 1) != 0

    coords = []
    cx = cy = 0
    for _ in range(point_count):
        cx += sv()
        cy += sv()
        coords.append([cx, cy])
    # Skip min/max weight deltas; base coords are what we bake.
    return ends, is_on, coords


def fmt(v):
    s = f"{v:.2f}"
    if s.endswith(".00"):
        s = s[:-3]
    elif s.endswith("0"):
        s = s[:-1]
    return s + "f"


def quad(p0x, p0y, cx, cy, x, y):
    """Elevate quadratic Q(P0, C, P1) to cubic: C1=P0+2/3(C-P0), C2=P1+2/3(C-P1)."""
    c1x = p0x + (2.0 / 3.0) * (cx - p0x)
    c1y = p0y + (2.0 / 3.0) * (cy - p0y)
    c2x = x + (2.0 / 3.0) * (cx - x)
    c2y = y + (2.0 / 3.0) * (cy - y)
    return f"curveTo({fmt(c1x)}, {fmt(c1y)}, {fmt(c2x)}, {fmt(c2y)}, {fmt(x)}, {fmt(y)})"


def build_nodes(enc):
    """Emit Compose PathBuilder calls, centered in a 24x24 viewport."""
    ends, is_on, coords = decode_outline(enc)
    scale = min(24.0 / 1330.0, 24.0 / EM)
    off_x = (24.0 - 1330.0 * scale) * 0.5
    off_y = (24.0 - EM * scale) * 0.5

    def px(i):
        return off_x + coords[i][0] * scale

    def py(i):
        return off_y + (ASCENT - coords[i][1]) * scale

    lines = []
    start = 0
    for end in ends:
        ln = end - start + 1
        if ln < 2:
            start = end + 1
            continue
        s_on, e_on = is_on(start), is_on(end)
        if s_on:
            sx, sy = px(start), py(start)
            first, last = start + 1, end
        elif e_on:
            sx, sy = px(end), py(end)
            first, last = start, end - 1
        else:
            sx, sy = (px(end) + px(start)) * 0.5, (py(end) + py(start)) * 0.5
            first, last = start, end
        lines.append(f"                moveTo({fmt(sx)}, {fmt(sy)})")
        cur_x, cur_y = sx, sy
        pending = False
        ctrlx = ctrly = 0.0
        idx = first
        while idx <= last:
            x, y = px(idx), py(idx)
            if is_on(idx):
                if pending:
                    lines.append("                " + quad(cur_x, cur_y, ctrlx, ctrly, x, y))
                    pending = False
                else:
                    lines.append(f"                lineTo({fmt(x)}, {fmt(y)})")
                cur_x, cur_y = x, y
            else:
                if pending:
                    mx, my = (ctrlx + x) * 0.5, (ctrly + y) * 0.5
                    lines.append("                " + quad(cur_x, cur_y, ctrlx, ctrly, mx, my))
                    cur_x, cur_y = mx, my
                ctrlx, ctrly = x, y
                pending = True
            idx += 1
        if pending:
            lines.append("                " + quad(cur_x, cur_y, ctrlx, ctrly, sx, sy))
            cur_x, cur_y = sx, sy
        lines.append("                close()")
        start = end + 1
    return "\n".join(lines)


def emit(name, enc):
    clazz = "Symbol" + name
    var = "_" + clazz[0].lower() + clazz[1:]
    nodes = build_nodes(enc)
    return f'''package li.gkd.app.ui.icon

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/** Baked from miuix-icons-symbol {name} (default weight). Generated by tools/bake_symbols.py. */
val {clazz}: ImageVector
    get() {{
        if ({var} != null) {{
            return {var}!!
        }}
        {var} = ImageVector.Builder(
            name = "{clazz}", defaultWidth = 24.dp, defaultHeight = 24.dp,
            viewportWidth = 24f, viewportHeight = 24f,
        ).apply {{
            path(fill = SolidColor(Color.Black)) {{
{nodes}
            }}
        }}.build()
        return {var}!!
    }}

private var {var}: ImageVector? = null
'''


def main():
    root = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
    data = json.load(open(os.path.join(root, "tools", "symbol_data.json"), encoding="utf-8"))
    out_dir = os.path.join(root, "gkd-app", "src", "main", "kotlin", "li", "gkd", "app", "ui", "icon")
    for name, meta in data.items():
        path = os.path.join(out_dir, "Symbol" + name + ".kt")
        with open(path, "w", encoding="utf-8") as f:
            f.write(emit(name, meta["enc"]))
        print("wrote", os.path.relpath(path, root))


if __name__ == "__main__":
    main()
