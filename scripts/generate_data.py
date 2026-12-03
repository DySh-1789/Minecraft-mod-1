#!/usr/bin/env python3
"""
Генератор всех JSON-ресурсов (assets и data) для мода «Зимняя Сказка» (wintertale)
и автоматический валидатор перекрёстных ссылок (модели -> текстуры, blockstates -> модели, переводы -> ru_ru.json).
"""

import json
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
RES = ROOT / "src" / "main" / "resources"
ASSETS = RES / "assets" / "wintertale"
DATA = RES / "data" / "wintertale"
MC_DATA = RES / "data" / "minecraft"


def write_json(path: Path, payload: dict) -> None:
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(payload, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")


def generate_blockstates_and_models() -> None:
    # Обычные кубы
    simple_cubes = [
        ("frost_crystal_ore", None),
        ("deepslate_frost_crystal_ore", None),
        ("frost_crystal_block", None),
        ("festive_spruce_leaves", "cutout"),
    ]
    for name, render_type in simple_cubes:
        write_json(
            ASSETS / f"blockstates/{name}.json",
            {"variants": {"": {"model": f"wintertale:block/{name}"}}},
        )
        model = {
            "parent": "minecraft:block/cube_all",
            "textures": {"all": f"wintertale:block/{name}"},
        }
        if render_type:
            model["render_type"] = render_type
        write_json(ASSETS / f"models/block/{name}.json", model)
        write_json(
            ASSETS / f"models/item/{name}.json",
            {"parent": f"wintertale:block/{name}"},
        )

    # Саженец праздничной ёлки (cross)
    write_json(
        ASSETS / "blockstates/festive_spruce_sapling.json",
        {"variants": {"": {"model": "wintertale:block/festive_spruce_sapling"}}},
    )
    write_json(
        ASSETS / "models/block/festive_spruce_sapling.json",
        {
            "parent": "minecraft:block/cross",
            "render_type": "cutout",
            "textures": {"cross": "wintertale:block/festive_spruce_sapling"},
        },
    )
    write_json(
        ASSETS / "models/item/festive_spruce_sapling.json",
        {
            "parent": "minecraft:item/generated",
            "textures": {"layer0": "wintertale:block/festive_spruce_sapling"},
        },
    )

    # Новогодняя звезда (cross, светящаяся)
    write_json(
        ASSETS / "blockstates/festive_star.json",
        {"variants": {"": {"model": "wintertale:block/festive_star"}}},
    )
    write_json(
        ASSETS / "models/block/festive_star.json",
        {
            "parent": "minecraft:block/cross",
            "render_type": "cutout",
            "textures": {"cross": "wintertale:block/festive_star"},
        },
    )
    write_json(
        ASSETS / "models/item/festive_star.json",
        {
            "parent": "minecraft:item/generated",
            "textures": {"layer0": "wintertale:block/festive_star"},
        },
    )

    # Новогодняя гирлянда (настенная плоскость с поворотом по facing)
    write_json(
        ASSETS / "blockstates/festive_garland.json",
        {
            "variants": {
                "facing=north": {"model": "wintertale:block/festive_garland", "y": 0},
                "facing=east": {"model": "wintertale:block/festive_garland", "y": 90},
                "facing=south": {"model": "wintertale:block/festive_garland", "y": 180},
                "facing=west": {"model": "wintertale:block/festive_garland", "y": 270},
            }
        },
    )
    write_json(
        ASSETS / "models/block/festive_garland.json",
        {
            "render_type": "cutout",
            "ambientocclusion": False,
            "textures": {
                "garland": "wintertale:block/festive_garland",
                "particle": "wintertale:block/festive_garland",
            },
            "elements": [
                {
                    "from": [0, 2, 15.2],
                    "to": [16, 14, 15.2],
                    "shade": False,
                    "faces": {
                        "north": {"uv": [0, 0, 16, 16], "texture": "#garland"},
                        "south": {"uv": [16, 0, 0, 16], "texture": "#garland"},
                    },
                }
            ],
        },
    )
    write_json(
        ASSETS / "models/item/festive_garland.json",
        {
            "parent": "minecraft:item/generated",
            "textures": {"layer0": "wintertale:block/festive_garland"},
        },
    )

    # Подарочные коробки (компактный куб 12x12x12)
    for color in ("red", "blue", "gold"):
        name = f"gift_box_{color}"
        write_json(
            ASSETS / f"blockstates/{name}.json",
            {"variants": {"": {"model": f"wintertale:block/{name}"}}},
        )
        write_json(
            ASSETS / f"models/block/{name}.json",
            {
                "parent": "minecraft:block/block",
                "textures": {
                    "side": f"wintertale:block/{name}_side",
                    "top": f"wintertale:block/{name}_top",
                    "particle": f"wintertale:block/{name}_side",
                },
                "elements": [
                    {
                        "from": [2, 0, 2],
                        "to": [14, 12, 14],
                        "faces": {
                            "down": {"texture": "#side", "cullface": "down"},
                            "up": {"texture": "#top"},
                            "north": {"texture": "#side"},
                            "south": {"texture": "#side"},
                            "west": {"texture": "#side"},
                            "east": {"texture": "#side"},
                        },
                    }
                ],
            },
        )
        write_json(
            ASSETS / f"models/item/{name}.json",
            {"parent": f"wintertale:block/{name}"},
        )

    # Модели обычных предметов (generated)
    generated_items = [
        "frost_crystal",
        "winter_heart",
        "frost_bolt",
        "tangerine",
        "gingerbread_cookie",
        "olivier_salad",
        "festive_mug",
        "hot_cocoa",
        "spiced_berry_punch",
        "winter_hat",
        "winter_coat",
        "winter_leggings",
        "winter_boots",
    ]
    for item in generated_items:
        write_json(
            ASSETS / f"models/item/{item}.json",
            {
                "parent": "minecraft:item/generated",
                "textures": {"layer0": f"wintertale:item/{item}"},
            },
        )

    # Модели оружия, инструментов и посоха (handheld)
    handheld_items = [
        "frost_sword",
        "frost_pickaxe",
        "frost_axe",
        "frost_shovel",
        "frost_staff",
    ]
    for item in handheld_items:
        write_json(
            ASSETS / f"models/item/{item}.json",
            {
                "parent": "minecraft:item/handheld",
                "textures": {"layer0": f"wintertale:item/{item}"},
            },
        )

    # Яйцо призыва Ледяного стража
    write_json(
        ASSETS / "models/item/frost_spirit_spawn_egg.json",
        {"parent": "minecraft:item/template_spawn_egg"},
    )


def generate_recipes() -> None:
    def shaped(name: str, pattern: list[str], key: dict, result: str, count: int = 1) -> None:
        write_json(
            DATA / f"recipes/{name}.json",
            {
                "type": "minecraft:crafting_shaped",
                "pattern": pattern,
                "key": key,
                "result": {"item": result, "count": count},
            },
        )

    def shapeless(name: str, ingredients: list[dict], result: str, count: int = 1) -> None:
        write_json(
            DATA / f"recipes/{name}.json",
            {
                "type": "minecraft:crafting_shapeless",
                "ingredients": ingredients,
                "result": {"item": result, "count": count},
            },
        )

    # Блок морозного кристалла <-> кристаллы
    shaped(
        "frost_crystal_block",
        ["CCC", "CCC", "CCC"],
        {"C": {"item": "wintertale:frost_crystal"}},
        "wintertale:frost_crystal_block",
    )
    shapeless(
        "frost_crystal_from_block",
        [{"item": "wintertale:frost_crystal_block"}],
        "wintertale:frost_crystal",
        9,
    )

    # Плавка руд
    for ore in ("frost_crystal_ore", "deepslate_frost_crystal_ore"):
        write_json(
            DATA / f"recipes/{ore}_smelting.json",
            {
                "type": "minecraft:smelting",
                "ingredient": {"item": f"wintertale:{ore}"},
                "result": "wintertale:frost_crystal",
                "experience": 0.7,
                "cookingtime": 200,
            },
        )
        write_json(
            DATA / f"recipes/{ore}_blasting.json",
            {
                "type": "minecraft:blasting",
                "ingredient": {"item": f"wintertale:{ore}"},
                "result": "wintertale:frost_crystal",
                "experience": 0.7,
                "cookingtime": 100,
            },
        )

    # Еда и напитки
    shaped(
        "gingerbread_cookie",
        [" W ", "SCS", " W "],
        {
            "W": {"item": "minecraft:wheat"},
            "S": {"item": "minecraft:sugar"},
            "C": {"item": "minecraft:cocoa_beans"},
        },
        "wintertale:gingerbread_cookie",
        4,
    )
    shapeless(
        "olivier_salad",
        [
            {"item": "minecraft:bowl"},
            {"item": "minecraft:baked_potato"},
            {"item": "minecraft:carrot"},
            {"item": "minecraft:egg"},
            {"item": "minecraft:cooked_chicken"},
        ],
        "wintertale:olivier_salad",
        1,
    )
    shaped(
        "festive_mug",
        ["B B", "BRB", "BBB"],
        {"B": {"item": "minecraft:brick"}, "R": {"item": "minecraft:red_dye"}},
        "wintertale:festive_mug",
        2,
    )
    shapeless(
        "hot_cocoa",
        [
            {"item": "wintertale:festive_mug"},
            {"item": "minecraft:cocoa_beans"},
            {"item": "minecraft:sugar"},
            {"item": "minecraft:milk_bucket"},
        ],
        "wintertale:hot_cocoa",
        1,
    )
    shapeless(
        "spiced_berry_punch",
        [
            {"item": "wintertale:festive_mug"},
            {"item": "minecraft:sweet_berries"},
            {"item": "wintertale:tangerine"},
            {"item": "minecraft:sugar"},
        ],
        "wintertale:spiced_berry_punch",
        1,
    )

    # Декор и подарки
    shaped(
        "festive_garland",
        ["SGS", "RBY"],
        {
            "S": {"item": "minecraft:string"},
            "G": {"item": "minecraft:glowstone_dust"},
            "R": {"item": "minecraft:red_dye"},
            "B": {"item": "minecraft:light_blue_dye"},
            "Y": {"item": "minecraft:yellow_dye"},
        },
        "wintertale:festive_garland",
        4,
    )
    shaped(
        "festive_star",
        [" G ", "GCG", " G "],
        {"G": {"item": "minecraft:gold_ingot"}, "C": {"item": "minecraft:glowstone_dust"}},
        "wintertale:festive_star",
        1,
    )
    shapeless(
        "festive_spruce_sapling",
        [
            {"item": "minecraft:spruce_sapling"},
            {"item": "wintertale:festive_garland"},
        ],
        "wintertale:festive_spruce_sapling",
        1,
    )
    for color, wool in (
        ("red", "minecraft:red_wool"),
        ("blue", "minecraft:blue_wool"),
    ):
        shaped(
            f"gift_box_{color}",
            ["PPP", "WCW", "WWW"],
            {
                "P": {"item": "minecraft:paper"},
                "W": {"item": wool},
                "C": {"item": "minecraft:chest"},
            },
            f"wintertale:gift_box_{color}",
            1,
        )
    shaped(
        "gift_box_gold",
        ["GPG", "PBP", "GPG"],
        {
            "G": {"item": "minecraft:gold_ingot"},
            "P": {"item": "minecraft:paper"},
            "B": {"item": "wintertale:frost_crystal_block"},
        },
        "wintertale:gift_box_gold",
        1,
    )

    # Тёплая зимняя одежда
    shaped(
        "winter_hat",
        ["RRR", "W W"],
        {"R": {"item": "minecraft:red_wool"}, "W": {"item": "minecraft:white_wool"}},
        "wintertale:winter_hat",
    )
    shaped(
        "winter_coat",
        ["W W", "RLR", "RRR"],
        {
            "R": {"item": "minecraft:red_wool"},
            "W": {"item": "minecraft:white_wool"},
            "L": {"item": "minecraft:leather"},
        },
        "wintertale:winter_coat",
    )
    shaped(
        "winter_leggings",
        ["RLR", "R R", "W W"],
        {
            "R": {"item": "minecraft:red_wool"},
            "W": {"item": "minecraft:white_wool"},
            "L": {"item": "minecraft:leather"},
        },
        "wintertale:winter_leggings",
    )
    shaped(
        "winter_boots",
        ["W W", "L L"],
        {"W": {"item": "minecraft:white_wool"}, "L": {"item": "minecraft:leather"}},
        "wintertale:winter_boots",
    )

    # Ледяное снаряжение и Посох Мороза
    shaped(
        "frost_sword",
        ["C", "C", "S"],
        {"C": {"item": "wintertale:frost_crystal"}, "S": {"item": "minecraft:stick"}},
        "wintertale:frost_sword",
    )
    shaped(
        "frost_pickaxe",
        ["CCC", " S ", " S "],
        {"C": {"item": "wintertale:frost_crystal"}, "S": {"item": "minecraft:stick"}},
        "wintertale:frost_pickaxe",
    )
    shaped(
        "frost_axe",
        ["CC", "CS", " S"],
        {"C": {"item": "wintertale:frost_crystal"}, "S": {"item": "minecraft:stick"}},
        "wintertale:frost_axe",
    )
    shaped(
        "frost_shovel",
        ["C", "S", "S"],
        {"C": {"item": "wintertale:frost_crystal"}, "S": {"item": "minecraft:stick"}},
        "wintertale:frost_shovel",
    )
    shaped(
        "frost_staff",
        [" CH", " SC", "S  "],
        {
            "C": {"item": "wintertale:frost_crystal"},
            "H": {"item": "wintertale:winter_heart"},
            "S": {"item": "minecraft:stick"},
        },
        "wintertale:frost_staff",
    )


def generate_loot_tables() -> None:
    # Простой дроп блоков
    self_drop_blocks = [
        "frost_crystal_block",
        "festive_spruce_sapling",
        "festive_garland",
        "festive_star",
        "gift_box_red",
        "gift_box_blue",
        "gift_box_gold",
    ]
    for block in self_drop_blocks:
        write_json(
            DATA / f"loot_tables/blocks/{block}.json",
            {
                "type": "minecraft:block",
                "pools": [
                    {
                        "rolls": 1.0,
                        "entries": [{"type": "minecraft:item", "name": f"wintertale:{block}"}],
                        "conditions": [{"condition": "minecraft:survives_explosion"}],
                    }
                ],
            },
        )

    # Руды морозного кристалла (с поддержкой Silk Touch и Fortune)
    for ore in ("frost_crystal_ore", "deepslate_frost_crystal_ore"):
        write_json(
            DATA / f"loot_tables/blocks/{ore}.json",
            {
                "type": "minecraft:block",
                "pools": [
                    {
                        "rolls": 1.0,
                        "entries": [
                            {
                                "type": "minecraft:alternatives",
                                "children": [
                                    {
                                        "type": "minecraft:item",
                                        "name": f"wintertale:{ore}",
                                        "conditions": [
                                            {
                                                "condition": "minecraft:match_tool",
                                                "predicate": {
                                                    "enchantments": [
                                                        {"enchantment": "minecraft:silk_touch", "levels": {"min": 1}}
                                                    ]
                                                },
                                            }
                                        ],
                                    },
                                    {
                                        "type": "minecraft:item",
                                        "name": "wintertale:frost_crystal",
                                        "functions": [
                                            {
                                                "function": "minecraft:set_count",
                                                "count": {"min": 1.0, "max": 3.0, "type": "minecraft:uniform"},
                                            },
                                            {
                                                "function": "minecraft:apply_bonus",
                                                "enchantment": "minecraft:fortune",
                                                "formula": "minecraft:ore_drops",
                                            },
                                            {"function": "minecraft:explosion_decay"},
                                        ],
                                    },
                                ],
                            }
                        ],
                    }
                ],
            },
        )

    # Праздничная листва: саженец + шанс на мандарин!
    write_json(
        DATA / "loot_tables/blocks/festive_spruce_leaves.json",
        {
            "type": "minecraft:block",
            "pools": [
                {
                    "rolls": 1.0,
                    "entries": [
                        {
                            "type": "minecraft:alternatives",
                            "children": [
                                {
                                    "type": "minecraft:item",
                                    "name": "wintertale:festive_spruce_leaves",
                                    "conditions": [
                                        {
                                            "condition": "minecraft:any_of",
                                            "terms": [
                                                {
                                                    "condition": "minecraft:match_tool",
                                                    "predicate": {"items": ["minecraft:shears"]},
                                                },
                                                {
                                                    "condition": "minecraft:match_tool",
                                                    "predicate": {
                                                        "enchantments": [
                                                            {"enchantment": "minecraft:silk_touch", "levels": {"min": 1}}
                                                        ]
                                                    },
                                                },
                                            ],
                                        }
                                    ],
                                },
                                {
                                    "type": "minecraft:item",
                                    "name": "wintertale:festive_spruce_sapling",
                                    "conditions": [
                                        {"condition": "minecraft:survives_explosion"},
                                        {"condition": "minecraft:random_chance", "chance": 0.12},
                                    ],
                                },
                            ],
                        }
                    ],
                },
                {
                    "rolls": 1.0,
                    "entries": [
                        {
                            "type": "minecraft:item",
                            "name": "wintertale:tangerine",
                            "conditions": [{"condition": "minecraft:random_chance", "chance": 0.18}],
                        }
                    ],
                },
            ],
        },
    )

    # Подарки (обычные — праздничные угощения и декор; золотой — ценные награды без дюпа кристаллов)
    write_json(
        DATA / "loot_tables/gameplay/gift_loot.json",
        {
            "type": "minecraft:gift",
            "pools": [
                {
                    "rolls": {"min": 2.0, "max": 3.0, "type": "minecraft:uniform"},
                    "entries": [
                        {"type": "minecraft:item", "name": "wintertale:tangerine", "weight": 24, "functions": [{"function": "minecraft:set_count", "count": {"min": 2, "max": 4}}]},
                        {"type": "minecraft:item", "name": "wintertale:gingerbread_cookie", "weight": 22, "functions": [{"function": "minecraft:set_count", "count": {"min": 2, "max": 4}}]},
                        {"type": "minecraft:item", "name": "wintertale:hot_cocoa", "weight": 12},
                        {"type": "minecraft:item", "name": "wintertale:olivier_salad", "weight": 8},
                        {"type": "minecraft:item", "name": "wintertale:festive_garland", "weight": 12, "functions": [{"function": "minecraft:set_count", "count": {"min": 2, "max": 4}}]},
                        {"type": "minecraft:item", "name": "minecraft:firework_rocket", "weight": 14, "functions": [{"function": "minecraft:set_count", "count": {"min": 2, "max": 5}}]},
                        {"type": "minecraft:item", "name": "minecraft:snowball", "weight": 10, "functions": [{"function": "minecraft:set_count", "count": {"min": 4, "max": 8}}]},
                    ],
                }
            ],
        },
    )
    write_json(
        DATA / "loot_tables/gameplay/gold_gift_loot.json",
        {
            "type": "minecraft:gift",
            "pools": [
                {
                    "rolls": {"min": 2.0, "max": 3.0, "type": "minecraft:uniform"},
                    "entries": [
                        {"type": "minecraft:item", "name": "wintertale:frost_crystal", "weight": 18, "functions": [{"function": "minecraft:set_count", "count": {"min": 2, "max": 3}}]},
                        {"type": "minecraft:item", "name": "wintertale:spiced_berry_punch", "weight": 16},
                        {"type": "minecraft:item", "name": "wintertale:olivier_salad", "weight": 14},
                        {"type": "minecraft:item", "name": "wintertale:frost_sword", "weight": 6},
                        {"type": "minecraft:item", "name": "wintertale:frost_pickaxe", "weight": 6},
                        {"type": "minecraft:item", "name": "wintertale:winter_coat", "weight": 6},
                        {"type": "minecraft:item", "name": "wintertale:winter_hat", "weight": 6},
                        {"type": "minecraft:item", "name": "wintertale:winter_heart", "weight": 4},
                        {"type": "minecraft:item", "name": "minecraft:emerald", "weight": 12, "functions": [{"function": "minecraft:set_count", "count": {"min": 1, "max": 3}}]},
                    ],
                }
            ],
        },
    )

    # Сундуки структур
    write_json(
        DATA / "loot_tables/chests/santa_cabin.json",
        {
            "type": "minecraft:chest",
            "pools": [
                {
                    "rolls": {"min": 4.0, "max": 7.0, "type": "minecraft:uniform"},
                    "entries": [
                        {"type": "minecraft:item", "name": "wintertale:tangerine", "weight": 22, "functions": [{"function": "minecraft:set_count", "count": {"min": 3, "max": 7}}]},
                        {"type": "minecraft:item", "name": "wintertale:gingerbread_cookie", "weight": 20, "functions": [{"function": "minecraft:set_count", "count": {"min": 2, "max": 6}}]},
                        {"type": "minecraft:item", "name": "wintertale:olivier_salad", "weight": 14},
                        {"type": "minecraft:item", "name": "wintertale:hot_cocoa", "weight": 16},
                        {"type": "minecraft:item", "name": "wintertale:spiced_berry_punch", "weight": 12},
                        {"type": "minecraft:item", "name": "wintertale:winter_hat", "weight": 8},
                        {"type": "minecraft:item", "name": "wintertale:winter_boots", "weight": 8},
                        {"type": "minecraft:item", "name": "wintertale:festive_spruce_sapling", "weight": 12, "functions": [{"function": "minecraft:set_count", "count": {"min": 1, "max": 3}}]},
                        {"type": "minecraft:item", "name": "wintertale:frost_crystal", "weight": 14, "functions": [{"function": "minecraft:set_count", "count": {"min": 2, "max": 5}}]},
                    ],
                }
            ],
        },
    )
    write_json(
        DATA / "loot_tables/chests/frost_shrine.json",
        {
            "type": "minecraft:chest",
            "pools": [
                {
                    "rolls": {"min": 4.0, "max": 6.0, "type": "minecraft:uniform"},
                    "entries": [
                        {"type": "minecraft:item", "name": "wintertale:frost_crystal", "weight": 24, "functions": [{"function": "minecraft:set_count", "count": {"min": 3, "max": 8}}]},
                        {"type": "minecraft:item", "name": "wintertale:winter_heart", "weight": 10},
                        {"type": "minecraft:item", "name": "wintertale:frost_sword", "weight": 8},
                        {"type": "minecraft:item", "name": "wintertale:frost_pickaxe", "weight": 8},
                        {"type": "minecraft:item", "name": "wintertale:frost_axe", "weight": 6},
                        {"type": "minecraft:item", "name": "wintertale:spiced_berry_punch", "weight": 12},
                        {"type": "minecraft:item", "name": "minecraft:diamond", "weight": 8, "functions": [{"function": "minecraft:set_count", "count": {"min": 1, "max": 3}}]},
                        {"type": "minecraft:item", "name": "minecraft:blue_ice", "weight": 14, "functions": [{"function": "minecraft:set_count", "count": {"min": 4, "max": 10}}]},
                    ],
                }
            ],
        },
    )

    # Лут Ледяного стража
    write_json(
        DATA / "loot_tables/entities/frost_spirit.json",
        {
            "type": "minecraft:entity",
            "pools": [
                {
                    "rolls": 1.0,
                    "entries": [
                        {
                            "type": "minecraft:item",
                            "name": "wintertale:frost_crystal",
                            "functions": [
                                {"function": "minecraft:set_count", "count": {"min": 1.0, "max": 3.0, "type": "minecraft:uniform"}},
                                {"function": "minecraft:looting_enchant", "count": {"min": 0.0, "max": 1.0}},
                            ],
                        }
                    ],
                },
                {
                    "rolls": 1.0,
                    "entries": [
                        {
                            "type": "minecraft:item",
                            "name": "minecraft:snowball",
                            "functions": [
                                {"function": "minecraft:set_count", "count": {"min": 2.0, "max": 4.0, "type": "minecraft:uniform"}}
                            ],
                        }
                    ],
                },
                {
                    "rolls": 1.0,
                    "entries": [
                        {
                            "type": "minecraft:item",
                            "name": "wintertale:winter_heart",
                            "conditions": [
                                {"condition": "minecraft:killed_by_player"},
                                {
                                    "condition": "minecraft:random_chance_with_looting",
                                    "chance": 0.35,
                                    "looting_multiplier": 0.1,
                                },
                            ],
                        }
                    ],
                },
            ],
        },
    )


def generate_tags() -> None:
    write_json(
        DATA / "tags/worldgen/biome/cold_biomes.json",
        {
            "replace": False,
            "values": [
                "minecraft:snowy_plains",
                "minecraft:snowy_taiga",
                "minecraft:grove",
                "minecraft:ice_spikes",
                "minecraft:snowy_slopes",
                "minecraft:frozen_peaks",
                {"id": "wintertale:festive_winter_forest", "required": False},
            ],
        },
    )
    write_json(
        MC_DATA / "tags/blocks/mineable/pickaxe.json",
        {
            "replace": False,
            "values": [
                "wintertale:frost_crystal_ore",
                "wintertale:deepslate_frost_crystal_ore",
                "wintertale:frost_crystal_block",
            ],
        },
    )
    write_json(
        MC_DATA / "tags/blocks/needs_iron_tool.json",
        {
            "replace": False,
            "values": [
                "wintertale:frost_crystal_ore",
                "wintertale:deepslate_frost_crystal_ore",
                "wintertale:frost_crystal_block",
            ],
        },
    )
    write_json(
        MC_DATA / "tags/blocks/leaves.json",
        {"replace": False, "values": ["wintertale:festive_spruce_leaves"]},
    )
    write_json(
        MC_DATA / "tags/blocks/mineable/hoe.json",
        {"replace": False, "values": ["wintertale:festive_spruce_leaves"]},
    )
    write_json(
        MC_DATA / "tags/blocks/saplings.json",
        {"replace": False, "values": ["wintertale:festive_spruce_sapling"]},
    )
    write_json(
        MC_DATA / "tags/items/freeze_immune_wearables.json",
        {
            "replace": False,
            "values": [
                "wintertale:winter_hat",
                "wintertale:winter_coat",
                "wintertale:winter_leggings",
                "wintertale:winter_boots",
            ],
        },
    )
    write_json(
        MC_DATA / "tags/entity_types/freeze_immune_entity_types.json",
        {"replace": False, "values": ["wintertale:frost_spirit"]},
    )


def generate_worldgen() -> None:
    # ConfiguredFeature: руда морозного кристалла
    write_json(
        DATA / "worldgen/configured_feature/frost_crystal_ore.json",
        {
            "type": "minecraft:ore",
            "config": {
                "size": 7,
                "discard_chance_on_air_exposure": 0.0,
                "targets": [
                    {
                        "target": {"predicate_type": "minecraft:tag_match", "tag": "minecraft:stone_ore_replaceables"},
                        "state": {"Name": "wintertale:frost_crystal_ore"},
                    },
                    {
                        "target": {"predicate_type": "minecraft:tag_match", "tag": "minecraft:deepslate_ore_replaceables"},
                        "state": {"Name": "wintertale:deepslate_frost_crystal_ore"},
                    },
                ],
            },
        },
    )
    write_json(
        DATA / "worldgen/placed_feature/frost_crystal_ore.json",
        {
            "feature": "wintertale:frost_crystal_ore",
            "placement": [
                {"type": "minecraft:count", "count": 9},
                {"type": "minecraft:in_square"},
                {
                    "type": "minecraft:height_range",
                    "height": {
                        "type": "minecraft:trapezoid",
                        "min_inclusive": {"absolute": -32},
                        "max_inclusive": {"absolute": 64},
                    },
                },
                {"type": "minecraft:biome"},
            ],
        },
    )

    # ConfiguredFeature: праздничная ёлка
    write_json(
        DATA / "worldgen/configured_feature/festive_spruce_tree.json",
        {
            "type": "minecraft:tree",
            "config": {
                "ignore_vines": True,
                "force_dirt": False,
                "minimum_size": {"type": "minecraft:two_layers_feature_size", "limit": 2, "lower_size": 0, "upper_size": 2},
                "dirt_provider": {"type": "minecraft:simple_state_provider", "state": {"Name": "minecraft:dirt"}},
                "trunk_provider": {
                    "type": "minecraft:simple_state_provider",
                    "state": {"Name": "minecraft:spruce_log", "Properties": {"axis": "y"}},
                },
                "foliage_provider": {
                    "type": "minecraft:weighted_state_provider",
                    "entries": [
                        {
                            "weight": 3,
                            "data": {
                                "Name": "minecraft:spruce_leaves",
                                "Properties": {"distance": "7", "persistent": "false", "waterlogged": "false"},
                            },
                        },
                        {
                            "weight": 2,
                            "data": {
                                "Name": "wintertale:festive_spruce_leaves",
                                "Properties": {"distance": "7", "persistent": "false", "waterlogged": "false"},
                            },
                        },
                    ],
                },
                "trunk_placer": {
                    "type": "minecraft:straight_trunk_placer",
                    "base_height": 6,
                    "height_rand_a": 2,
                    "height_rand_b": 1,
                },
                "foliage_placer": {
                    "type": "minecraft:spruce_foliage_placer",
                    "radius": {"type": "minecraft:uniform", "value": {"min_inclusive": 2, "max_inclusive": 3}},
                    "offset": {"type": "minecraft:uniform", "value": {"min_inclusive": 0, "max_inclusive": 2}},
                    "trunk_height": {"type": "minecraft:uniform", "value": {"min_inclusive": 1, "max_inclusive": 2}},
                },
                "decorators": [],
            },
        },
    )
    write_json(
        DATA / "worldgen/placed_feature/festive_spruce_tree.json",
        {
            "feature": "wintertale:festive_spruce_tree",
            "placement": [
                {"type": "minecraft:rarity_filter", "chance": 3},
                {"type": "minecraft:in_square"},
                {"type": "minecraft:surface_water_depth_filter", "max_water_depth": 0},
                {"type": "minecraft:heightmap", "heightmap": "OCEAN_FLOOR"},
                {
                    "type": "minecraft:block_predicate_filter",
                    "predicate": {
                        "type": "minecraft:would_survive",
                        "state": {"Name": "wintertale:festive_spruce_sapling", "Properties": {"stage": "0"}},
                    },
                },
                {"type": "minecraft:biome"},
            ],
        },
    )

    # Биом «Праздничный зимний лес» (доступен в датапаке / режиме «Один биом» / /fillbiome без внешних модов)
    write_json(
        DATA / "worldgen/biome/festive_winter_forest.json",
        {
            "has_precipitation": True,
            "temperature": -0.5,
            "downfall": 0.8,
            "effects": {
                "sky_color": 8568319,
                "fog_color": 13493759,
                "water_color": 3900630,
                "water_fog_color": 329011,
                "grass_color": 8435362,
                "foliage_color": 6328965,
                "mood_sound": {
                    "sound": "minecraft:ambient.cave",
                    "tick_delay": 6000,
                    "block_search_extent": 8,
                    "offset": 2.0,
                },
            },
            "carvers": {
                "air": ["minecraft:cave", "minecraft:cave_extra_underground", "minecraft:canyon"]
            },
            "features": [
                [],
                ["minecraft:lake_lava_underground"],
                ["minecraft:amethyst_geode"],
                ["minecraft:monster_room"],
                [],
                [],
                [
                    "minecraft:ore_dirt",
                    "minecraft:ore_gravel",
                    "minecraft:ore_coal_upper",
                    "minecraft:ore_iron_upper",
                    "minecraft:ore_iron_middle",
                    "minecraft:ore_gold",
                    "minecraft:ore_diamond",
                ],
                [],
                ["minecraft:spring_water"],
                ["minecraft:trees_snowy", "minecraft:patch_berry_common"],
                ["minecraft:freeze_top_layer"],
            ],
            "spawners": {
                "monster": [
                    {"type": "minecraft:stray", "weight": 60, "minCount": 2, "maxCount": 4},
                    {"type": "minecraft:zombie", "weight": 50, "minCount": 2, "maxCount": 4},
                ],
                "creature": [
                    {"type": "minecraft:fox", "weight": 12, "minCount": 2, "maxCount": 4},
                    {"type": "minecraft:rabbit", "weight": 10, "minCount": 2, "maxCount": 3},
                    {"type": "minecraft:wolf", "weight": 6, "minCount": 2, "maxCount": 4},
                ],
                "ambient": [{"type": "minecraft:bat", "weight": 10, "minCount": 4, "maxCount": 4}],
                "underground_water_creature": [{"type": "minecraft:glow_squid", "weight": 10, "minCount": 2, "maxCount": 4}],
                "water_creature": [],
                "water_ambient": [],
                "axolotls": [],
                "misc": [],
            },
            "spawn_costs": {},
        },
    )

    # Структуры и наборы структур
    write_json(
        DATA / "worldgen/structure/santa_cabin.json",
        {
            "type": "wintertale:santa_cabin",
            "biomes": "#wintertale:cold_biomes",
            "step": "surface_structures",
            "terrain_adaptation": "beard_thin",
            "spawn_overrides": {},
        },
    )
    write_json(
        DATA / "worldgen/structure_set/santa_cabin.json",
        {
            "structures": [{"structure": "wintertale:santa_cabin", "weight": 1}],
            "placement": {
                "type": "minecraft:random_spread",
                "spacing": 24,
                "separation": 10,
                "salt": 20261231,
            },
        },
    )

    write_json(
        DATA / "worldgen/structure/frost_shrine.json",
        {
            "type": "wintertale:frost_shrine",
            "biomes": "#wintertale:cold_biomes",
            "step": "surface_structures",
            "terrain_adaptation": "beard_thin",
            "spawn_overrides": {},
        },
    )
    write_json(
        DATA / "worldgen/structure_set/frost_shrine.json",
        {
            "structures": [{"structure": "wintertale:frost_shrine", "weight": 1}],
            "placement": {
                "type": "minecraft:random_spread",
                "spacing": 28,
                "separation": 12,
                "salt": 20260101,
            },
        },
    )

    # Forge Biome Modifiers для холодных биомов Верхнего мира
    write_json(
        DATA / "forge/biome_modifier/add_frost_crystal_ore.json",
        {
            "type": "forge:add_features",
            "biomes": "#wintertale:cold_biomes",
            "features": "wintertale:frost_crystal_ore",
            "step": "underground_ores",
        },
    )
    write_json(
        DATA / "forge/biome_modifier/add_festive_trees.json",
        {
            "type": "forge:add_features",
            "biomes": "#wintertale:cold_biomes",
            "features": "wintertale:festive_spruce_tree",
            "step": "vegetal_decoration",
        },
    )
    write_json(
        DATA / "forge/biome_modifier/add_frost_spirit_spawns.json",
        {
            "type": "forge:add_spawns",
            "biomes": "#wintertale:cold_biomes",
            "spawners": {
                "type": "wintertale:frost_spirit",
                "weight": 20,
                "minCount": 1,
                "maxCount": 2,
            },
        },
    )


def generate_advancements() -> None:
    write_json(
        DATA / "advancements/wintertale/root.json",
        {
            "display": {
                "icon": {"item": "wintertale:frost_crystal"},
                "title": {"translate": "advancements.wintertale.root.title"},
                "description": {"translate": "advancements.wintertale.root.description"},
                "background": "wintertale:textures/block/frost_crystal_block.png",
                "frame": "task",
                "show_toast": True,
                "announce_to_chat": True,
                "hidden": False,
            },
            "criteria": {
                "has_crystal": {
                    "trigger": "minecraft:inventory_changed",
                    "conditions": {"items": [{"items": ["wintertale:frost_crystal"]}]},
                }
            },
        },
    )
    write_json(
        DATA / "advancements/wintertale/festive_feast.json",
        {
            "parent": "wintertale:wintertale/root",
            "display": {
                "icon": {"item": "wintertale:olivier_salad"},
                "title": {"translate": "advancements.wintertale.festive_feast.title"},
                "description": {"translate": "advancements.wintertale.festive_feast.description"},
                "frame": "task",
                "show_toast": True,
                "announce_to_chat": True,
                "hidden": False,
            },
            "criteria": {
                "eat_olivier": {
                    "trigger": "minecraft:consume_item",
                    "conditions": {"item": {"items": ["wintertale:olivier_salad"]}},
                }
            },
        },
    )
    write_json(
        DATA / "advancements/wintertale/warm_and_cozy.json",
        {
            "parent": "wintertale:wintertale/root",
            "display": {
                "icon": {"item": "wintertale:hot_cocoa"},
                "title": {"translate": "advancements.wintertale.warm_and_cozy.title"},
                "description": {"translate": "advancements.wintertale.warm_and_cozy.description"},
                "frame": "task",
                "show_toast": True,
                "announce_to_chat": True,
                "hidden": False,
            },
            "criteria": {
                "drink_warm_drink": {
                    "trigger": "minecraft:consume_item",
                    "conditions": {
                        "item": {"items": ["wintertale:hot_cocoa", "wintertale:spiced_berry_punch"]}
                    },
                }
            },
        },
    )
    write_json(
        DATA / "advancements/wintertale/winter_wardrobe.json",
        {
            "parent": "wintertale:wintertale/root",
            "display": {
                "icon": {"item": "wintertale:winter_coat"},
                "title": {"translate": "advancements.wintertale.winter_wardrobe.title"},
                "description": {"translate": "advancements.wintertale.winter_wardrobe.description"},
                "frame": "goal",
                "show_toast": True,
                "announce_to_chat": True,
                "hidden": False,
            },
            "criteria": {
                "full_set": {
                    "trigger": "minecraft:inventory_changed",
                    "conditions": {
                        "items": [
                            {"items": ["wintertale:winter_hat"]},
                            {"items": ["wintertale:winter_coat"]},
                            {"items": ["wintertale:winter_leggings"]},
                            {"items": ["wintertale:winter_boots"]},
                        ]
                    },
                }
            },
        },
    )
    write_json(
        DATA / "advancements/wintertale/frost_master.json",
        {
            "parent": "wintertale:wintertale/root",
            "display": {
                "icon": {"item": "wintertale:frost_staff"},
                "title": {"translate": "advancements.wintertale.frost_master.title"},
                "description": {"translate": "advancements.wintertale.frost_master.description"},
                "frame": "challenge",
                "show_toast": True,
                "announce_to_chat": True,
                "hidden": False,
            },
            "criteria": {
                "has_staff": {
                    "trigger": "minecraft:inventory_changed",
                    "conditions": {"items": [{"items": ["wintertale:frost_staff"]}]},
                }
            },
        },
    )


def validate_all() -> None:
    import struct

    errors: list[str] = []

    # 1. Проверяем синтаксис всех JSON
    json_files = sorted(RES.rglob("*.json"))
    for jf in json_files:
        try:
            json.loads(jf.read_text(encoding="utf-8"))
        except Exception as exc:
            errors.append(f"Невалидный JSON {jf}: {exc}")

    # 2. Проверяем ссылки моделей на текстуры wintertale
    for model_file in sorted((ASSETS / "models").rglob("*.json")):
        data = json.loads(model_file.read_text(encoding="utf-8"))
        for tex_val in data.get("textures", {}).values():
            if isinstance(tex_val, str) and tex_val.startswith("wintertale:"):
                rel = tex_val.split(":", 1)[1]
                png = ASSETS / "textures" / f"{rel}.png"
                if not png.exists():
                    errors.append(f"Модель {model_file.name} ссылается на отсутствующую текстуру {png}")

    # 3. Проверяем ссылки blockstates на модели wintertale
    for bs_file in sorted((ASSETS / "blockstates").glob("*.json")):
        data = json.loads(bs_file.read_text(encoding="utf-8"))
        for variant in data.get("variants", {}).values():
            model_ref = variant.get("model", "")
            if model_ref.startswith("wintertale:"):
                rel = model_ref.split(":", 1)[1]
                mf = ASSETS / "models" / f"{rel}.json"
                if not mf.exists():
                    errors.append(f"Blockstate {bs_file.name} ссылается на отсутствующую модель {mf}")

    # 4. Проверяем наличие переводов в ru_ru.json
    lang = json.loads((ASSETS / "lang/ru_ru.json").read_text(encoding="utf-8"))
    required_keys = [
        "itemGroup.wintertale",
        "effect.wintertale.warmth",
        "entity.wintertale.frost_spirit",
        "entity.wintertale.frost_bolt",
        "biome.wintertale.festive_winter_forest",
    ]
    for key in required_keys:
        if key not in lang:
            errors.append(f"Отсутствует перевод ключа {key} в ru_ru.json")

    # 5. Проверяем отсутствие дубликатов фич между биомом и biome_modifier
    biome_data = json.loads((DATA / "worldgen/biome/festive_winter_forest.json").read_text(encoding="utf-8"))
    biome_features = {f for step in biome_data.get("features", []) for f in step}
    for mod_file in sorted((DATA / "forge/biome_modifier").glob("*.json")):
        mod_data = json.loads(mod_file.read_text(encoding="utf-8"))
        feat = mod_data.get("features")
        if isinstance(feat, str) and feat in biome_features:
            errors.append(f"Дубликат фичи {feat} в festive_winter_forest.json и {mod_file.name}")

    # 6. Проверяем размеры текстуры моба (64x64)
    spirit_png = ASSETS / "textures/entity/frost_spirit.png"
    header = spirit_png.read_bytes()[:24]
    w, h = struct.unpack(">II", header[16:24])
    if (w, h) != (64, 64):
        errors.append(f"Неверный размер frost_spirit.png: {w}x{h}, ожидалось 64x64")

    if errors:
        raise SystemExit("Ошибки валидации ресурсов:\n- " + "\n- ".join(errors))

    print(f"Успешно сгенерировано и проверено {len(json_files)} JSON-файлов ресурсов без ошибок.")


def main() -> None:
    generate_blockstates_and_models()
    generate_recipes()
    generate_loot_tables()
    generate_tags()
    generate_worldgen()
    generate_advancements()
    validate_all()


if __name__ == "__main__":
    main()
