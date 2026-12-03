#!/usr/bin/env python3
"""
Процедурный генератор пиксель-арт текстур для мода «Зимняя Сказка» (wintertale).
Использует только стандартную библиотеку Python (zlib + struct) и создаёт
корректные RGBA PNG-файлы 16x16, 18x18 и 64x32.
"""

from pathlib import Path
import struct
import zlib

ROOT = Path(__file__).resolve().parent.parent
TEX_ROOT = ROOT / "src" / "main" / "resources" / "assets" / "wintertale" / "textures"

TRANSPARENT = (0, 0, 0, 0)


def write_png(path: Path, width: int, height: int, pixels: list[list[tuple[int, int, int, int]]]) -> None:
    path.parent.mkdir(parents=True, exist_ok=True)
    raw = bytearray()
    for y in range(height):
        raw.append(0)  # Filter type 0 (None)
        for x in range(width):
            r, g, b, a = pixels[y][x]
            raw.extend((r & 0xFF, g & 0xFF, b & 0xFF, a & 0xFF))

    def chunk(tag: bytes, data: bytes) -> bytes:
        crc = zlib.crc32(tag + data) & 0xFFFFFFFF
        return struct.pack(">I", len(data)) + tag + data + struct.pack(">I", crc)

    ihdr = struct.pack(">IIBBBBB", width, height, 8, 6, 0, 0, 0)
    png = (
        b"\x89PNG\r\n\x1a\n"
        + chunk(b"IHDR", ihdr)
        + chunk(b"IDAT", zlib.compress(bytes(raw), 9))
        + chunk(b"IEND", b"")
    )
    path.write_bytes(png)


def from_grid(grid: list[str], palette: dict[str, tuple[int, int, int, int]]) -> tuple[int, int, list[list[tuple[int, int, int, int]]]]:
    height = len(grid)
    width = len(grid[0])
    pixels = []
    for row in grid:
        assert len(row) == width, f"Несовпадение ширины строки: {len(row)} != {width}"
        pixels.append([palette[ch] for ch in row])
    return width, height, pixels


def save_grid(rel_path: str, grid: list[str], palette: dict[str, tuple[int, int, int, int]]) -> None:
    w, h, px = from_grid(grid, palette)
    write_png(TEX_ROOT / rel_path, w, h, px)


def blank(w: int, h: int, color: tuple[int, int, int, int] = TRANSPARENT) -> list[list[tuple[int, int, int, int]]]:
    return [[color for _ in range(w)] for _ in range(h)]


def fill_rect(px, x0: int, y0: int, x1: int, y1: int, color: tuple[int, int, int, int]) -> None:
    for y in range(y0, y1):
        for x in range(x0, x1):
            if 0 <= y < len(px) and 0 <= x < len(px[0]):
                px[y][x] = color


def generate_items() -> None:
    # 1. Мандарин
    save_grid(
        "item/tangerine.png",
        [
            "................",
            "........gg......",
            ".......gGGg.....",
            "......ggss......",
            ".....ooOOOO.....",
            "....oOOHHOOO....",
            "...oOOHHHOOOO...",
            "...oOOOOOOOOd...",
            "...oOOOOOOOOd...",
            "...oOOOOOOOOd...",
            "...oOOOOOOddd...",
            "....dOOOOddd....",
            ".....dddddd.....",
            "................",
            "................",
            "................",
        ],
        {
            ".": TRANSPARENT,
            "g": (46, 118, 42, 255),
            "G": (82, 168, 62, 255),
            "s": (102, 74, 38, 255),
            "o": (222, 108, 18, 255),
            "O": (248, 138, 24, 255),
            "H": (255, 190, 78, 255),
            "d": (184, 78, 12, 255),
        },
    )

    # 2. Имбирный пряник
    save_grid(
        "item/gingerbread_cookie.png",
        [
            "................",
            "......bbbb......",
            ".....bBBBBb.....",
            ".....bBwwBb.....",
            ".....bBBBBb.....",
            "..bbbBBBBBBbbb..",
            ".bBBwBBBBBBwBBb.",
            "..bbbBBrBBbBbb..",
            ".....bBBBBb.....",
            ".....bBgBBb.....",
            ".....bBBBBb.....",
            "....bBBbbBBb....",
            "....bBw..wBb....",
            "....bbb..bbb....",
            "................",
            "................",
        ],
        {
            ".": TRANSPARENT,
            "b": (122, 68, 30, 255),
            "B": (182, 112, 56, 255),
            "w": (248, 246, 240, 255),
            "r": (220, 42, 42, 255),
            "g": (54, 174, 68, 255),
        },
    )

    # 3. Салат «Оливье»
    save_grid(
        "item/olivier_salad.png",
        [
            "................",
            "................",
            ".....gg..gg.....",
            "....ccgcoccc....",
            "...cccocccgcc...",
            "..cgcccpccoccc..",
            ".bbbbbbbbbbbbbb.",
            ".bBBBbBBBBbBBBb.",
            "..bBBBBBBBBBBb..",
            "..bBBBBBBBBBBb..",
            "...bBBBBBBBBb...",
            "....bBBBBBBb....",
            ".....bbbbbb.....",
            "................",
            "................",
            "................",
        ],
        {
            ".": TRANSPARENT,
            "c": (242, 236, 206, 255),
            "g": (74, 166, 60, 255),
            "o": (236, 128, 36, 255),
            "p": (232, 164, 164, 255),
            "b": (108, 66, 36, 255),
            "B": (152, 98, 56, 255),
        },
    )

    # 4. Новогодняя кружка
    save_grid(
        "item/festive_mug.png",
        [
            "................",
            "................",
            "................",
            "...rrrrrrrrrr...",
            "..rRRRRRRRRRRr..",
            "..rRRRRRRRRRRrrr",
            "..rRRwRwwRwRRr.r",
            "..rRRRwwwwRRRr.r",
            "..rRRwRwwRwRRr.r",
            "..rRRRRRRRRRRrrr",
            "..rRRRRRRRRRRr..",
            "..rdddddddddd...",
            "...rrrrrrrrrr...",
            "................",
            "................",
            "................",
        ],
        {
            ".": TRANSPARENT,
            "r": (146, 24, 30, 255),
            "R": (204, 42, 48, 255),
            "d": (166, 28, 34, 255),
            "w": (245, 248, 255, 255),
        },
    )

    # 5. Горячее какао
    save_grid(
        "item/hot_cocoa.png",
        [
            ".....s....s.....",
            "......s..s......",
            ".....s....s.....",
            "...rrrrrrrrrr...",
            "..rCCmCCCCmCCr..",
            "..rCCCCCCCCCCrrr",
            "..rRRRRRRRRRRr.r",
            "..rRRwRwwRwRRr.r",
            "..rRRRwwwwRRRr.r",
            "..rRRwRwwRwRRrrr",
            "..rRRRRRRRRRRr..",
            "..rdddddddddd...",
            "...rrrrrrrrrr...",
            "................",
            "................",
            "................",
        ],
        {
            ".": TRANSPARENT,
            "s": (236, 242, 248, 175),
            "C": (110, 62, 34, 255),
            "m": (252, 248, 242, 255),
            "r": (146, 24, 30, 255),
            "R": (204, 42, 48, 255),
            "d": (166, 28, 34, 255),
            "w": (245, 248, 255, 255),
        },
    )

    # 6. Пряный ягодный пунш
    save_grid(
        "item/spiced_berry_punch.png",
        [
            "....s.....k.....",
            ".....s...k......",
            "....s...k.......",
            "...rrrrrrrrrr...",
            "..rPPoPPPkPPPr..",
            "..rPPPPPPPPPPrrr",
            "..rGGGGGGGGGGrr.",
            "..rGGyGyyGyGGr.r",
            "..rGGyyyyyyGGr.r",
            "..rGGGGGGGGGGrrr",
            "..rGGGGGGGGGGr..",
            "..rdddddddddd...",
            "...rrrrrrrrrr...",
            "................",
            "................",
            "................",
        ],
        {
            ".": TRANSPARENT,
            "s": (245, 232, 236, 175),
            "k": (144, 86, 42, 255),
            "P": (176, 24, 62, 255),
            "o": (248, 146, 30, 255),
            "r": (40, 92, 48, 255),
            "G": (56, 134, 66, 255),
            "d": (34, 82, 42, 255),
            "y": (248, 212, 74, 255),
        },
    )

    # 7. Морозный кристалл
    save_grid(
        "item/frost_crystal.png",
        [
            ".......cc.......",
            "......cWWc......",
            ".....cWCCc......",
            "....cWCCCcc.....",
            "...cWCCCCCCc....",
            "...cWCCCCHCc....",
            "..cWCCCCCHCCc...",
            "..cCCCCCCBCCc...",
            "..cCCCCBBCCCc...",
            "...cCCBBBBcc....",
            "...cCBBBBBc.....",
            "....cBBBBc......",
            ".....cBBc.......",
            "......cc........",
            "................",
            "................",
        ],
        {
            ".": TRANSPARENT,
            "c": (52, 146, 206, 255),
            "B": (82, 184, 236, 255),
            "C": (142, 224, 252, 255),
            "H": (200, 244, 255, 255),
            "W": (244, 252, 255, 255),
        },
    )

    # 8. Сердце зимы
    save_grid(
        "item/winter_heart.png",
        [
            "................",
            "...ccc....ccc...",
            "..cCCWc..cWCCc..",
            ".cCWCCCccCCCWCc.",
            ".cCCCCWWWWCCCCc.",
            ".cCCCWWWWWWCCCc.",
            ".cCCCWWCCWWCCCc.",
            "..cCCWWWWWWCCc..",
            "...cCCWWWWCCc...",
            "....cCCCCCCc....",
            ".....cBBBBc.....",
            "......cBBc......",
            ".......cc.......",
            "................",
            "................",
            "................",
        ],
        {
            ".": TRANSPARENT,
            "c": (36, 118, 188, 255),
            "B": (76, 178, 236, 255),
            "C": (132, 224, 255, 255),
            "W": (240, 252, 255, 255),
        },
    )

    # 9. Ледяной заряд (снаряд)
    save_grid(
        "item/frost_bolt.png",
        [
            "................",
            ".......W........",
            ".......C........",
            "....C..W..C.....",
            ".....C.W.C......",
            "...C..CWC..C....",
            "....CCWWWCC.....",
            "..WCWWWWWWWCW...",
            "....CCWWWCC.....",
            "...C..CWC..C....",
            ".....C.W.C......",
            "....C..W..C.....",
            ".......C........",
            ".......W........",
            "................",
            "................",
        ],
        {
            ".": TRANSPARENT,
            "C": (106, 208, 252, 235),
            "W": (240, 252, 255, 255),
        },
    )

    # 10. Новогодний колпак
    save_grid(
        "item/winter_hat.png",
        [
            "................",
            "................",
            "......rrrr......",
            ".....rRRRRr.....",
            "....rRRRRRRr..ww",
            "...rRRRRRRRRrwww",
            "...rRRRRRRRRr.ww",
            "..rRRRRRRRRRr...",
            "..rRRRRRRRRRr...",
            ".wwwwwwwwwwwww..",
            ".wWWWWWWWWWWWw..",
            ".wwwwwwwwwwwww..",
            "................",
            "................",
            "................",
            "................",
        ],
        {
            ".": TRANSPARENT,
            "r": (146, 22, 30, 255),
            "R": (208, 38, 46, 255),
            "w": (212, 222, 232, 255),
            "W": (250, 252, 255, 255),
        },
    )

    # 11. Тёплая шуба
    save_grid(
        "item/winter_coat.png",
        [
            "................",
            "..rrr......rrr..",
            ".rRRRw....wRRRr.",
            ".rRRRRwwwwRRRRr.",
            ".rRRRRRwwRRRRRr.",
            ".rRRrRRwwRRrRRr.",
            ".rwwrRRwwRRrwwr.",
            "....rRRwwRRr....",
            "....rRRyyRRr....",
            "....rbbYYbbr....",
            "....rRRwwRRr....",
            "....rRRwwRRr....",
            "....wWWWWWWw....",
            "....wwwwwwww....",
            "................",
            "................",
        ],
        {
            ".": TRANSPARENT,
            "r": (142, 22, 28, 255),
            "R": (202, 38, 46, 255),
            "w": (216, 224, 234, 255),
            "W": (250, 252, 255, 255),
            "b": (58, 40, 30, 255),
            "y": (212, 166, 36, 255),
            "Y": (248, 212, 78, 255),
        },
    )

    # 12. Утеплённые штаны
    save_grid(
        "item/winter_leggings.png",
        [
            "................",
            "................",
            "...bbbbbbbbbb...",
            "...rRRRRRRRRr...",
            "...rRRRRRRRRr...",
            "...rRRrrrrRRr...",
            "...rRRr..rRRr...",
            "...rRRr..rRRr...",
            "...rRRr..rRRr...",
            "...rRRr..rRRr...",
            "...rRRr..rRRr...",
            "...wWWw..wWWw...",
            "...wwww..wwww...",
            "................",
            "................",
            "................",
        ],
        {
            ".": TRANSPARENT,
            "b": (66, 44, 32, 255),
            "r": (118, 22, 30, 255),
            "R": (166, 36, 44, 255),
            "w": (214, 224, 234, 255),
            "W": (248, 250, 255, 255),
        },
    )

    # 13. Валенки
    save_grid(
        "item/winter_boots.png",
        [
            "................",
            "................",
            "................",
            "................",
            "..wwww....wwww..",
            "..wWWw....wWWw..",
            "..gGGg....gGGg..",
            "..gGGg....gGGg..",
            "..gGGg....gGGg..",
            ".ggGGg....gGGgg.",
            ".gGGGg....gGGGg.",
            ".ddddg....gdddd.",
            ".ddddd....ddddd.",
            "................",
            "................",
            "................",
        ],
        {
            ".": TRANSPARENT,
            "w": (214, 224, 234, 255),
            "W": (248, 252, 255, 255),
            "g": (118, 108, 100, 255),
            "G": (162, 148, 138, 255),
            "d": (82, 72, 66, 255),
        },
    )

    # 14. Ледяной меч
    save_grid(
        "item/frost_sword.png",
        [
            ".............cc.",
            "............cWWc",
            "...........cWCCc",
            "..........cWCCc.",
            ".........cWCCc..",
            "........cWCCc...",
            ".......cWCCc....",
            "......cWCCc.....",
            "...cc.cCCc......",
            "....cccCc.......",
            ".....sccc.......",
            "....sSs.cc......",
            "...sSs..........",
            "..cSc...........",
            "..cc............",
            "................",
        ],
        {
            ".": TRANSPARENT,
            "c": (46, 136, 198, 255),
            "C": (122, 214, 250, 255),
            "W": (236, 252, 255, 255),
            "s": (88, 56, 32, 255),
            "S": (132, 86, 48, 255),
        },
    )

    # 15. Ледяная кирка
    save_grid(
        "item/frost_pickaxe.png",
        [
            "................",
            ".....cccccc.....",
            "....cWWCCCCcc...",
            "...cWCCccccCCc..",
            "...ccc....cWCCc.",
            ".........cWCCc..",
            "........sSccc...",
            ".......sSs.cc...",
            "......sSs.......",
            ".....sSs........",
            "....sSs.........",
            "...sSs..........",
            "..sSs...........",
            "..ss............",
            "................",
            "................",
        ],
        {
            ".": TRANSPARENT,
            "c": (46, 136, 198, 255),
            "C": (122, 214, 250, 255),
            "W": (236, 252, 255, 255),
            "s": (88, 56, 32, 255),
            "S": (132, 86, 48, 255),
        },
    )

    # 16. Ледяной топор
    save_grid(
        "item/frost_axe.png",
        [
            "................",
            ".......cccc.....",
            "......cWWCCc....",
            ".....cWCCCCc....",
            ".....cWCCCCc....",
            "......cCCSCc....",
            ".......csSs.....",
            ".......sSs......",
            "......sSs.......",
            ".....sSs........",
            "....sSs.........",
            "...sSs..........",
            "..sSs...........",
            "..ss............",
            "................",
            "................",
        ],
        {
            ".": TRANSPARENT,
            "c": (46, 136, 198, 255),
            "C": (122, 214, 250, 255),
            "W": (236, 252, 255, 255),
            "s": (88, 56, 32, 255),
            "S": (132, 86, 48, 255),
        },
    )

    # 17. Снежная лопата
    save_grid(
        "item/frost_shovel.png",
        [
            "................",
            "...........ccc..",
            "..........cWWCc.",
            ".........cWCCCc.",
            ".........cCCCCc.",
            "..........cCCc..",
            ".........sScc...",
            "........sSs.....",
            ".......sSs......",
            "......sSs.......",
            ".....sSs........",
            "....sSs.........",
            "...sSs..........",
            "..ss............",
            "................",
            "................",
        ],
        {
            ".": TRANSPARENT,
            "c": (46, 136, 198, 255),
            "C": (122, 214, 250, 255),
            "W": (236, 252, 255, 255),
            "s": (88, 56, 32, 255),
            "S": (132, 86, 48, 255),
        },
    )

    # 18. Посох Мороза
    save_grid(
        "item/frost_staff.png",
        [
            "...........cc...",
            "..........cWWc..",
            "........ccWCCWc.",
            ".......cCWWWWCc.",
            "........cCCCCc..",
            "........yccCcy..",
            ".......yYs.cc...",
            "......sSs.......",
            ".....sSs........",
            "....sSs.........",
            "...sSs..........",
            "..sSs...........",
            ".yYs............",
            ".yy.............",
            "................",
            "................",
        ],
        {
            ".": TRANSPARENT,
            "c": (42, 130, 198, 255),
            "C": (118, 216, 255, 255),
            "W": (240, 252, 255, 255),
            "y": (188, 148, 36, 255),
            "Y": (248, 216, 84, 255),
            "s": (74, 46, 28, 255),
            "S": (114, 72, 42, 255),
        },
    )


def generate_blocks() -> None:
    # Руда морозного кристалла (камень)
    ore_grid = [
        "ssSssssSssSsssss",
        "sSsSSssSsSSsSsss",
        "ssscCWcsssssSsss",
        "sSscWWCcsSSsssss",
        "sssccCCcssssSsSs",
        "sSssssssSssccCss",
        "sssSssssSScWCCcs",
        "ssssSSsssssCCccs",
        "sSsssssSsssssSss",
        "ssscCcsssSssSSss",
        "sscWCCcSssssSsss",
        "sssccCcsssSsssss",
        "sSsssssSSsssssSs",
        "sssSsssssSscCWcs",
        "sSSssSssssscCCcs",
        "sssssSssSSssssss",
    ]
    save_grid(
        "block/frost_crystal_ore.png",
        ore_grid,
        {
            "s": (124, 124, 128, 255),
            "S": (104, 106, 112, 255),
            "c": (48, 142, 206, 255),
            "C": (126, 222, 252, 255),
            "W": (236, 252, 255, 255),
        },
    )

    # Руда морозного кристалла (глубинный сланец)
    save_grid(
        "block/deepslate_frost_crystal_ore.png",
        ore_grid,
        {
            "s": (74, 76, 84, 255),
            "S": (56, 58, 66, 255),
            "c": (48, 142, 206, 255),
            "C": (126, 222, 252, 255),
            "W": (236, 252, 255, 255),
        },
    )

    # Блок морозного кристалла
    save_grid(
        "block/frost_crystal_block.png",
        [
            "cccccccccccccccc",
            "cWWCCCCCCCCCCCcc",
            "cWCCCCCCCCCCCBCc",
            "cCCWWCCCCCCCBBBc",
            "cCCWCCCCCCCBBBBc",
            "cCCCCCWWCCBBBBBc",
            "cCCCCCWCCBBCCBBc",
            "cCCCCCCCBBCCWCBc",
            "cCCCCCCBBCCWWCBc",
            "cCCBCCBBCCCCCCCc",
            "cCBBBCCBBBBCCCCc",
            "cCBBBBBBBBCCCCCc",
            "cCBBBBBBCCCCCCCc",
            "cCBBBBCCCCCCCCBc",
            "ccBBBBBBBBBBBBcc",
            "cccccccccccccccc",
        ],
        {
            "c": (64, 162, 222, 255),
            "B": (96, 194, 242, 255),
            "C": (146, 228, 255, 255),
            "W": (238, 252, 255, 255),
        },
    )

    # Праздничная еловая листва со светящимися огоньками
    save_grid(
        "block/festive_spruce_leaves.png",
        [
            "gGGg.gGgGgg.gGGg",
            "GGgGGgRGGgGGgGGg",
            "gGg.gGGggGGg.gGg",
            "GGggGGggYGGgGGgG",
            ".gGGgGGgGGggGGg.",
            "gGGbBGGggGGgGGgg",
            "GGgBBgGGgGGgRGGg",
            "gGGggGGg.gGGggGg",
            "gGgGGggGGggGGgGG",
            "GGgYGGgGGgGGg.gG",
            "gGGgGGg.gGGbBGGg",
            ".gGGgGGgGGgBBgG.",
            "gGGgRGGgGGggGGgG",
            "GGggGGggGGgYGGgg",
            "gGg.gGGgGGg.gGGg",
            "GGgGGg.gGGgGGgGg",
        ],
        {
            ".": TRANSPARENT,
            "g": (34, 78, 46, 255),
            "G": (48, 108, 62, 255),
            "R": (244, 54, 54, 255),
            "Y": (255, 222, 74, 255),
            "b": (62, 164, 248, 255),
            "B": (146, 224, 255, 255),
        },
    )

    # Саженец праздничной ёлки
    save_grid(
        "block/festive_spruce_sapling.png",
        [
            "................",
            ".......YY.......",
            ".......YY.......",
            "......gGGg......",
            ".....gGRGGg.....",
            "......gGGg......",
            "....gGGYGGBg....",
            ".....gGGGGg.....",
            "...gGGBGGRGGg...",
            "....gGGGGGGg....",
            "..gGGRGGYGGBGg..",
            "...gGGGGGGGGg...",
            ".......ss.......",
            ".......ss.......",
            "......ssss......",
            "................",
        ],
        {
            ".": TRANSPARENT,
            "Y": (255, 224, 72, 255),
            "R": (240, 52, 52, 255),
            "B": (82, 186, 255, 255),
            "g": (34, 80, 44, 255),
            "G": (52, 118, 66, 255),
            "s": (106, 70, 38, 255),
        },
    )

    # Новогодняя гирлянда
    save_grid(
        "block/festive_garland.png",
        [
            "................",
            "................",
            "gg............gg",
            "gGGg........gGGg",
            ".gRGg......gBGg.",
            "..gGGg....gGGg..",
            "...gGGg..gGGg...",
            "....gYGggRGg....",
            ".....gGGGGg.....",
            "....R..YY..B....",
            "................",
            "...gg......gg...",
            "..gGGg....gGGg..",
            "...gBGggggYGg...",
            "....B..RR..Y....",
            "................",
        ],
        {
            ".": TRANSPARENT,
            "g": (34, 82, 44, 255),
            "G": (56, 124, 66, 255),
            "R": (250, 58, 58, 255),
            "Y": (255, 224, 78, 255),
            "B": (86, 198, 255, 255),
        },
    )

    # Новогодняя звезда
    save_grid(
        "block/festive_star.png",
        [
            ".......yy.......",
            ".......YY.......",
            "......yYYy......",
            "......YWWY......",
            "..yyyYWWWWYyyy..",
            ".yYYYYWWWWYYYYy.",
            "..yYYWWWWWWYYy..",
            "...yYWWWWWWYy...",
            "....YWWWWWWY....",
            "...yYYWWWWYYy...",
            "...YWWY..YWWY...",
            "..yYYy....yYYy..",
            "..yy........yy..",
            ".......yy.......",
            "......yYYy......",
            "......yyyy......",
        ],
        {
            ".": TRANSPARENT,
            "y": (206, 152, 24, 255),
            "Y": (252, 212, 60, 255),
            "W": (255, 248, 192, 255),
        },
    )

    # Подарочные коробки (красная, синяя, золотая)
    gift_variants = [
        ("red", (152, 24, 30, 255), (206, 38, 46, 255), (218, 174, 36, 255), (252, 218, 86, 255)),
        ("blue", (26, 68, 152, 255), (46, 106, 206, 255), (196, 216, 236, 255), (244, 250, 255, 255)),
        ("gold", (184, 134, 24, 255), (236, 186, 46, 255), (168, 24, 34, 255), (228, 46, 56, 255)),
    ]
    side_grid = [
        "bbbbbbbRRbbbbbbb",
        "bBBBBBbRRbBBBBBb",
        "bBBBBBbRRbBBBBBb",
        "bbbbbbbRRbbbbbbb",
        "bBBBBBbRRbBBBBBb",
        "bBBBBBbRRbBBBBBb",
        "bBBBBBbRRbBBBBBb",
        "RRRRRRRrrRRRRRRR",
        "RRRRRRRrrRRRRRRR",
        "bBBBBBbRRbBBBBBb",
        "bBBBBBbRRbBBBBBb",
        "bBBBBBbRRbBBBBBb",
        "bBBBBBbRRbBBBBBb",
        "bBBBBBbRRbBBBBBb",
        "bBBBBBbRRbBBBBBb",
        "bbbbbbbRRbbbbbbb",
    ]
    top_grid = [
        "bbbbbbbRRbbbbbbb",
        "bBBBBBbRRbBBBBBb",
        "bBBBBBbRRbBBBBBb",
        "bBBBBBbRRbBBBBBb",
        "bBBBBrrRRrrBBBBb",
        "bBBBrRRRRRRrBBBb",
        "bBBBrRrrrrRrBBBb",
        "RRRRRRrRRrRRRRRR",
        "RRRRRRrRRrRRRRRR",
        "bBBBrRrrrrRrBBBb",
        "bBBBrRRRRRRrBBBb",
        "bBBBBrrRRrrBBBBb",
        "bBBBBBbRRbBBBBBb",
        "bBBBBBbRRbBBBBBb",
        "bBBBBBbRRbBBBBBb",
        "bbbbbbbRRbbbbbbb",
    ]
    for name, dark, main, rib_dark, rib_main in gift_variants:
        pal = {"b": dark, "B": main, "r": rib_dark, "R": rib_main}
        save_grid(f"block/gift_box_{name}_side.png", side_grid, pal)
        save_grid(f"block/gift_box_{name}_top.png", top_grid, pal)


def generate_effect_icon() -> None:
    save_grid(
        "mob_effect/warmth.png",
        [
            "..................",
            "........oo........",
            ".......oOOo.......",
            "......oOYYOo......",
            ".....oOYYYYOo.....",
            "....oOYYWWYYOo....",
            "...oOYYWWWWYYOo...",
            "...oOYYWWWWYYOo...",
            "..oOYYWWWWWWYYOo..",
            "..oOYYWWooWWYYOo..",
            "..oOYYWWWWWWYYOo..",
            "...oOYYWWWWYYOo...",
            "...oOYYYYYYYYOo...",
            "....oOYYYYYYOo....",
            ".....oOOOOOOo.....",
            "......oooooo......",
            "..................",
            "..................",
        ],
        {
            ".": TRANSPARENT,
            "o": (196, 62, 18, 255),
            "O": (242, 118, 26, 255),
            "Y": (255, 198, 56, 255),
            "W": (255, 246, 186, 255),
        },
    )


def generate_armor_textures() -> None:
    red = (196, 38, 46, 255)
    red_dark = (146, 22, 30, 255)
    fur = (244, 248, 254, 255)
    fur_shadow = (208, 218, 232, 255)
    belt = (62, 42, 30, 255)
    gold = (244, 206, 68, 255)
    felt = (154, 140, 130, 255)
    felt_dark = (104, 92, 84, 255)

    # Layer 1 (64x32): Шлем, нагрудник (туловище + рукава), валенки — строго по UV HumanoidModel
    l1 = blank(64, 32)

    # 1) Шлем / Новогодний колпак: верх (8..16, 0..8), бока выше глаз (0..32, 8..12), лицо (8..16, 12..16) ПРОЗРАЧНО
    fill_rect(l1, 8, 0, 16, 8, red)
    fill_rect(l1, 10, 2, 14, 6, red_dark)
    fill_rect(l1, 0, 8, 32, 10, red)
    fill_rect(l1, 0, 10, 32, 11, fur_shadow)
    fill_rect(l1, 0, 11, 32, 12, fur)
    # Задняя часть колпака спускается чуть ниже
    fill_rect(l1, 24, 10, 32, 13, red_dark)
    fill_rect(l1, 24, 12, 32, 13, fur)

    # 2) Валенки (нижняя часть ноги y=25..32 + подошва 8..12, 16..20; верх ноги y=20..25 ПРОЗРАЧЕН, чтобы не скрывать штаны)
    fill_rect(l1, 8, 16, 12, 20, felt_dark)   # подошва
    fill_rect(l1, 0, 25, 16, 27, fur)         # меховая опушка валенок
    fill_rect(l1, 0, 26, 16, 27, fur_shadow)
    fill_rect(l1, 0, 27, 16, 30, felt)        # голенище
    fill_rect(l1, 0, 30, 16, 32, felt_dark)   # низ валенок

    # 3) Тёплая шуба: туловище (верх 20..28,16..20; стенки 16..40,20..32) + рукава (верх 44..48,16..20; стенки 40..56,20..29)
    fill_rect(l1, 20, 16, 28, 20, fur)        # меховой ворот сверху
    fill_rect(l1, 16, 20, 40, 32, red)        # туловище шубы
    fill_rect(l1, 16, 30, 40, 32, fur)        # нижняя меховая кайма
    fill_rect(l1, 16, 29, 40, 30, fur_shadow)
    fill_rect(l1, 23, 20, 25, 32, fur)        # вертикальная меховая планка спереди
    fill_rect(l1, 16, 26, 40, 28, belt)       # пояс
    fill_rect(l1, 23, 26, 25, 28, gold)       # золотая пряжка

    fill_rect(l1, 44, 16, 48, 20, red_dark)   # плечи рукавов
    fill_rect(l1, 40, 20, 56, 29, red)        # рукава (кисти y=29..32 остаются открытыми)
    fill_rect(l1, 40, 27, 56, 29, fur)        # меховые манжеты
    fill_rect(l1, 40, 27, 56, 28, fur_shadow)

    mc_armor = ROOT / "src" / "main" / "resources" / "assets" / "minecraft" / "textures" / "models" / "armor"
    write_png(mc_armor / "wintertale_warm_fur_layer_1.png", 64, 32, l1)

    # Layer 2 (64x32): Утеплённые штаны — только пояс (y=27..32 на туловище) и штанины (y=20..29)
    l2 = blank(64, 32)
    # Пояс и таз (верх туловища y=16..27 полностью прозрачен)
    fill_rect(l2, 16, 27, 40, 29, belt)
    fill_rect(l2, 23, 27, 25, 29, gold)
    fill_rect(l2, 16, 29, 40, 32, red_dark)
    # Штанины (верх 4..8,16..20; стенки 0..16,20..29; ступни y=29..32 прозрачны для валенок)
    fill_rect(l2, 4, 16, 8, 20, red_dark)
    fill_rect(l2, 0, 20, 16, 29, red_dark)
    fill_rect(l2, 0, 27, 16, 29, fur_shadow)
    write_png(mc_armor / "wintertale_warm_fur_layer_2.png", 64, 32, l2)


def generate_entity_texture() -> None:
    px = blank(64, 64)
    ice_base = (158, 228, 252, 255)
    ice_mid = (106, 194, 240, 255)
    ice_deep = (58, 138, 204, 255)
    snow_white = (240, 250, 255, 255)
    eye_glow = (255, 255, 255, 255)
    eye_rim = (32, 92, 166, 255)

    # Head UV (0..32, 0..16): верхняя грань (8..16, 0..8) покрыта снежным инеем
    fill_rect(px, 0, 0, 32, 16, ice_base)
    fill_rect(px, 8, 0, 16, 8, snow_white)
    # Лицо (8..16, 8..16)
    fill_rect(px, 9, 10, 11, 12, eye_rim)
    fill_rect(px, 13, 10, 15, 12, eye_rim)
    px[10][10] = eye_glow
    px[10][14] = eye_glow

    # Arms UV (36..48, 0..14)
    fill_rect(px, 36, 0, 48, 14, ice_base)
    fill_rect(px, 36, 10, 48, 14, snow_white)

    # Crown UV (0..36, 16..28)
    fill_rect(px, 0, 16, 36, 28, ice_deep)
    for x in range(0, 36, 2):
        fill_rect(px, x, 16, x + 1, 22, snow_white)
        fill_rect(px, x, 22, x + 1, 28, ice_base)

    # Torso UV (0..30, 28..47): верхняя грань v=28..34, передняя/боковые стенки v=34..47
    fill_rect(px, 0, 28, 30, 47, ice_mid)
    fill_rect(px, 0, 34, 30, 37, snow_white)  # снежный воротник на груди и плечах
    fill_rect(px, 0, 44, 30, 47, ice_deep)

    # Floating crystal tail UV (32..52, 28..37)
    fill_rect(px, 32, 28, 52, 37, ice_deep)
    fill_rect(px, 32, 33, 52, 37, ice_base)

    write_png(TEX_ROOT / "entity/frost_spirit.png", 64, 64, px)


def main() -> None:
    generate_items()
    generate_blocks()
    generate_effect_icon()
    generate_armor_textures()
    generate_entity_texture()
    armor_dir = ROOT / "src" / "main" / "resources" / "assets" / "minecraft" / "textures" / "models" / "armor"
    generated = sorted(TEX_ROOT.rglob("*.png"))
    armor_generated = sorted(armor_dir.glob("wintertale_*.png")) if armor_dir.exists() else []
    total = len(generated) + len(armor_generated)
    print(f"Сгенерировано {total} PNG-текстур ({len(generated)} в {TEX_ROOT} + {len(armor_generated)} слоёв брони в {armor_dir})")


if __name__ == "__main__":
    main()
