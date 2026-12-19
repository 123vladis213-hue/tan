# Генератор текстур, моделей, языка, рецептов и квестов. Запуск: python3 generate_assets.py
import zlib, struct, random, json, os
random.seed(42)
M = "ipotekameme"
R = "src/main/resources"
A = f"{R}/assets/{M}"
D = f"{R}/data/{M}"

def write_png(path, w, h, rows):
    raw = b"".join(b"\x00" + bytes(c for px in row for c in px) for row in rows)
    def ch(t, d):
        c = struct.pack(">I", len(d)) + t + d
        return c + struct.pack(">I", zlib.crc32(t + d) & 0xffffffff)
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "wb") as f:
        f.write(b"\x89PNG\r\n\x1a\n" + ch(b"IHDR", struct.pack(">IIBBBBB", w, h, 8, 6, 0, 0, 0))
                + ch(b"IDAT", zlib.compress(raw, 9)) + ch(b"IEND", b""))

class Img:
    def __init__(s, w, h): s.w, s.h = w, h; s.p = [[(0, 0, 0, 0)] * w for _ in range(h)]
    def set(s, x, y, c):
        if 0 <= x < s.w and 0 <= y < s.h: s.p[y][x] = c if len(c) == 4 else tuple(c) + (255,)
    def rect(s, x, y, w, h, c, noise=0):
        for j in range(y, y + h):
            for i in range(x, x + w):
                d = random.randint(-noise, noise) if noise else 0
                s.set(i, j, tuple(max(0, min(255, v + d)) for v in c[:3]))
    def save(s, path): write_png(path, s.w, s.h, s.p)

def item(name, fn):
    im = Img(16, 16); fn(im); im.save(f"{A}/textures/item/{name}.png")

STEEL = (150, 155, 165); DARK = (60, 62, 70); RUST = (140, 80, 40)

def steel_sheet(im):
    im.rect(1, 4, 14, 9, DARK); im.rect(2, 5, 12, 7, STEEL, 8); im.rect(2, 5, 12, 1, (200, 205, 215))
    for x, y in ((3, 6), (12, 6), (3, 10), (12, 10)): im.set(x, y, (50, 50, 60))
def scrap(im):
    for _ in range(9):
        x, y = random.randint(2, 11), random.randint(3, 11)
        im.rect(x, y, random.randint(2, 4), random.randint(2, 3), random.choice([STEEL, RUST, DARK, (110, 110, 120)]), 10)
def armor_chunk(im):
    im.rect(3, 5, 10, 7, (80, 95, 60), 8); im.rect(5, 3, 6, 3, (70, 85, 55), 8); im.rect(2, 9, 3, 4, DARK); im.rect(11, 4, 3, 3, DARK)
    im.set(7, 7, (20, 20, 20)); im.set(8, 8, (20, 20, 20))
def torch(im):
    im.rect(7, 7, 3, 8, (40, 40, 45)); im.rect(7, 9, 3, 2, (200, 40, 40)); im.rect(6, 5, 5, 3, (110, 115, 125))
    im.rect(5, 3, 2, 2, (120, 190, 255)); im.set(4, 2, (230, 250, 255)); im.set(5, 1, (80, 140, 255))
def contract(im):
    im.rect(3, 1, 10, 14, (60, 50, 40)); im.rect(4, 2, 8, 12, (240, 235, 215))
    for y in (3, 5, 7): im.rect(5, y, 6, 1, (120, 120, 120))
    im.rect(8, 9, 4, 4, (200, 30, 30)); im.rect(9, 10, 2, 2, (240, 235, 215)); im.rect(5, 12, 2, 1, (30, 30, 120))
def helmet(im):
    for r, (x, w) in enumerate([(5, 6), (4, 8), (3, 10), (3, 10), (3, 10)]): im.rect(x, 4 + r, w, 1, (60, 90, 60), 8)
    im.rect(3, 9, 10, 3, (50, 75, 50)); im.rect(4, 7, 3, 2, (210, 210, 80)); im.rect(9, 7, 3, 2, (210, 210, 80)); im.rect(3, 12, 2, 2, (50, 75, 50)); im.rect(11, 12, 2, 2, (50, 75, 50))
def glove(im):
    im.rect(5, 6, 6, 7, (130, 90, 50), 8); im.rect(11, 8, 3, 3, (130, 90, 50)); im.rect(5, 3, 1, 3, (130, 90, 50)); im.rect(7, 2, 1, 4, (130, 90, 50)); im.rect(9, 3, 1, 3, (130, 90, 50)); im.rect(5, 12, 6, 2, (80, 60, 40))
def sandwich(im):
    im.rect(2, 4, 12, 3, (210, 160, 90), 6); im.rect(2, 7, 12, 1, (80, 170, 60)); im.rect(2, 8, 12, 2, (220, 110, 120)); im.rect(2, 10, 12, 3, (210, 160, 90), 6); im.set(5, 5, (240, 220, 160)); im.set(9, 5, (240, 220, 160))
def shell_f(w, h, tip):
    def f(im):
        x = 8 - w // 2
        im.rect(x, 14 - h, w, h, (205, 165, 55), 6); im.rect(x, 13, w, 1, (90, 70, 30))
        for k in range(3): im.rect(x + k, 14 - h - 1 - k, max(1, w - 2 * k), 1, tip)
    return f
def cannon_f(t, L):
    def f(im):
        y = 8 - t // 2
        im.rect(1, y, L, t, (95, 100, 110), 6); im.rect(1, y - 1, 2, t + 2, (130, 135, 145)); im.rect(L + 1, y - 2, 4, t + 4, (70, 72, 80), 5); im.rect(L + 2, y, 2, t, (200, 120, 40))
    return f

item("steel_sheet", steel_sheet); item("scrap_metal", scrap); item("armor_chunk", armor_chunk)
item("welding_torch", torch); item("mortgage_contract", contract); item("crew_helmet", helmet)
item("crew_glove", glove); item("crew_sandwich", sandwich)
CAL = [45, 76, 122, 152]
for c, (w, h, col) in zip(CAL, [(2, 6, (180, 180, 180)), (3, 8, (200, 60, 60)), (4, 9, (60, 90, 200)), (5, 11, (230, 200, 40))]):
    item(f"shell_{c}", shell_f(w, h, col))
for c, (t, L) in zip(CAL, [(2, 9), (3, 10), (4, 11), (5, 11)]):
    item(f"cannon_{c}", cannon_f(t, L))

# Блок: сварочный стенд
b = Img(16, 16); b.rect(0, 0, 16, 16, (70, 75, 85), 10)
for i in range(16):
    c = (240, 200, 30) if (i // 2) % 2 == 0 else (25, 25, 25)
    b.set(i, 0, c); b.set(i, 15, c); b.set(0, i, c); b.set(15, i, c)
b.rect(3, 3, 10, 10, (45, 48, 55), 6); b.rect(5, 5, 6, 6, (230, 120, 30), 12); b.rect(6, 6, 4, 4, (255, 220, 120))
for x, y in ((2, 2), (13, 2), (2, 13), (13, 13)): b.set(x, y, (20, 20, 25))
b.save(f"{A}/textures/block/tank_factory.png")

# Сущности
def noise_fill(im, x, y, w, h, base, amt): im.rect(x, y, w, h, base, amt)
t = Img(256, 256)
noise_fill(t, 0, 0, 256, 256, (85, 100, 60), 8)
for _ in range(60): t.rect(random.randint(0, 200), random.randint(0, 70), random.randint(6, 22), random.randint(4, 12), random.choice([(60, 75, 45), (110, 100, 60), (70, 60, 40)]), 4)
noise_fill(t, 0, 80, 150, 76, (35, 35, 38), 6)
for x in range(0, 150, 6): t.rect(x, 80, 2, 76, (20, 20, 22))
noise_fill(t, 0, 160, 115, 40, (70, 85, 50), 8)
noise_fill(t, 120, 160, 80, 40, (50, 52, 58), 6)
t.rect(5, 5, 10, 6, (200, 30, 30)); t.rect(8, 6, 4, 4, (240, 220, 40))   # звезда-мем на корпусе
t.save(f"{A}/textures/entity/tank.png")

e = Img(256, 256)
noise_fill(e, 0, 0, 256, 256, (240, 190, 20), 10)
for i in range(0, 256, 16): e.rect(i, 0, 8, 256, (25, 25, 25)) if i > 200 else None
noise_fill(e, 0, 128, 110, 50, (35, 35, 38), 6)
noise_fill(e, 0, 190, 120, 60, (90, 95, 100), 6)
e.save(f"{A}/textures/entity/excavator.png")

w = Img(64, 64)
w.rect(0, 0, 32, 16, (230, 180, 140), 4)
w.rect(8, 0, 8, 8, (255, 130, 0)); w.rect(0, 8, 32, 3, (255, 130, 0)); w.rect(8, 8, 8, 1, (255, 150, 20))
w.rect(10, 12, 1, 1, (30, 30, 30)); w.rect(13, 12, 1, 1, (30, 30, 30)); w.rect(10, 14, 4, 1, (90, 55, 30))
w.rect(0, 16, 64, 16, (30, 40, 80), 3)
w.rect(16, 16, 24, 16, (255, 140, 0), 3); w.rect(16, 24, 24, 2, (220, 220, 220))
w.rect(40, 16, 16, 16, (40, 70, 150), 3)
w.rect(16, 48, 32, 16, (30, 40, 80), 3); w.rect(32, 48, 32, 16, (40, 70, 150), 3)
w.save(f"{A}/textures/entity/utility_worker.png")

# Модели
def jw(path, obj):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "w", encoding="utf-8") as f: json.dump(obj, f, ensure_ascii=False, indent=2)

items = ["steel_sheet", "scrap_metal", "armor_chunk", "mortgage_contract", "crew_helmet", "crew_glove", "crew_sandwich"] + [f"shell_{c}" for c in CAL] + [f"cannon_{c}" for c in CAL]
for n in items: jw(f"{A}/models/item/{n}.json", {"parent": "minecraft:item/generated", "textures": {"layer0": f"{M}:item/{n}"}})
jw(f"{A}/models/item/welding_torch.json", {"parent": "minecraft:item/handheld", "textures": {"layer0": f"{M}:item/welding_torch"}})
jw(f"{A}/models/block/tank_factory.json", {"parent": "minecraft:block/cube_all", "textures": {"all": f"{M}:block/tank_factory"}})
jw(f"{A}/models/item/tank_factory.json", {"parent": f"{M}:block/tank_factory"})
jw(f"{A}/blockstates/tank_factory.json", {"variants": {"": {"model": f"{M}:block/tank_factory"}}})

# Язык
names = {
 "item.mortgage_contract": "Ипотечный договор (30 лет, 17%)", "item.steel_sheet": "Стальной лист",
 "item.welding_torch": "Сварочный аппарат «Сам вари»", "item.scrap_metal": "Металлолом",
 "item.armor_chunk": "Обломок брони", "item.crew_helmet": "Шлемофон (чей-то)",
 "item.crew_glove": "Рукавица танкиста", "item.crew_sandwich": "Бутерброд экипажа",
 "block.tank_factory": "Сварочный стенд танка",
 "entity.tank": "Танк «Ипотечник»", "entity.utility_worker": "Коммунальщик Геннадий",
 "entity.excavator": "Экскаватор ЖКХ", "entity.shell": "Снаряд",
}
for c in CAL: names[f"item.shell_{c}"] = f"Снаряд {c} мм"; names[f"item.cannon_{c}"] = f"Пушка {c} мм"
lang = {}
for k, v in names.items():
    p, rest = k.split(".", 1); lang[f"{p}.{M}.{rest}"] = v
for l in ("ru_ru", "en_us"): jw(f"{A}/lang/{l}.json", lang)

# Рецепты
def I(i): return {"item": i}
def recipe(n, obj): jw(f"{D}/recipe/{n}.json", obj)
def shapeless(n, ings, out, cnt=1):
    recipe(n, {"type": "minecraft:crafting_shapeless", "ingredients": [I(i) for i in ings], "result": {"id": out, "count": cnt}})
shapeless("mortgage_contract", ["minecraft:paper", "minecraft:ink_sac", "minecraft:gold_nugget"], f"{M}:mortgage_contract")
shapeless("steel_sheet", ["minecraft:iron_ingot"] * 3 + ["minecraft:coal"], f"{M}:steel_sheet", 2)
shapeless("welding_torch", ["minecraft:flint_and_steel", "minecraft:iron_ingot", "minecraft:redstone"], f"{M}:welding_torch")
recipe("tank_factory", {"type": "minecraft:crafting_shaped", "pattern": ["III", "BAB", "III"],
  "key": {"I": I("minecraft:iron_block"), "B": I("minecraft:blast_furnace"), "A": I("minecraft:anvil")}, "result": {"id": f"{M}:tank_factory", "count": 1}})
shapeless("cannon_45", ["minecraft:iron_ingot"] * 4 + ["minecraft:gunpowder"] * 2, f"{M}:cannon_45")
shapeless("cannon_76", ["minecraft:iron_block"] * 2 + ["minecraft:iron_ingot"] * 2 + ["minecraft:gunpowder"] * 4, f"{M}:cannon_76")
shapeless("cannon_122", ["minecraft:iron_block"] * 4 + ["minecraft:tnt"] * 2, f"{M}:cannon_122")
shapeless("cannon_152", ["minecraft:iron_block"] * 6 + ["minecraft:tnt"] * 2 + ["minecraft:diamond"], f"{M}:cannon_152")
shapeless("shell_45", ["minecraft:iron_ingot", "minecraft:gunpowder"], f"{M}:shell_45", 4)
shapeless("shell_76", ["minecraft:iron_ingot", "minecraft:gunpowder", "minecraft:gunpowder"], f"{M}:shell_76", 4)
shapeless("shell_122", ["minecraft:iron_ingot"] * 2 + ["minecraft:gunpowder"] * 3, f"{M}:shell_122", 2)
shapeless("shell_152", ["minecraft:iron_ingot"] * 3 + ["minecraft:tnt"], f"{M}:shell_152", 2)
jw(f"{D}/loot_table/blocks/tank_factory.json", {"type": "minecraft:block", "pools": [{"rolls": 1, "entries": [{"type": "minecraft:item", "name": f"{M}:tank_factory"}], "conditions": [{"condition": "minecraft:survives_explosion"}]}]})

# Квесты
def inv(i): return {"c": {"trigger": "minecraft:inventory_changed", "conditions": {"items": [{"items": f"{M}:{i}"}]}}}
IMP = {"c": {"trigger": "minecraft:impossible"}}
Q = [
 ("root", None, "mortgage_contract", "Добро пожаловать в ипотеку", "Квартирный вопрос испортил не только москвичей", {"c": {"trigger": "minecraft:tick"}}, "task"),
 ("contract", "root", "mortgage_contract", "Бумага всё стерпит", "Скрафти ипотечный договор: бумага + чернила + золотой самородок", inv("mortgage_contract"), "task"),
 ("signed", "contract", "gold_ingot", "Подпись под кабалой", "Подпиши договор (ПКМ). Пути назад нет.", IMP, "task"),
 ("paid", "signed", "emerald", "Добросовестный должник", "Заплати коммунальщику. Скучно, но безопасно.", IMP, "task"),
 ("refused", "signed", "tnt", "Я не буду платить!", "Откажи коммунальщику в лицо", IMP, "goal"),
 ("evicted", "refused", "iron_pickaxe", "Снос по закону", "Пусть экскаватор снесёт дом и поставит хрущёвку", IMP, "goal"),
 ("steel", "evicted", f"{M}:steel_sheet", "Закалённый характер", "Получи стальной лист", inv("steel_sheet"), "task"),
 ("torch", "steel", f"{M}:welding_torch", "Сам себе сварщик", "Получи сварочный аппарат", inv("welding_torch"), "task"),
 ("factory", "torch", f"{M}:tank_factory", "Заводчанин", "Получи сварочный стенд или построй завод: /ipoteka zavod", inv("tank_factory"), "task"),
 ("cannon152", "factory", f"{M}:cannon_152", "Калибр имеет значение", "Получи пушку 152 мм", inv("cannon_152"), "goal"),
 ("tank", "cannon152", "iron_block", "Танк на ипотеке", "Собери танк: 8 листов, пушка, и всё приварено собственноручно", IMP, "challenge"),
 ("destroyed", "tank", "firework_rocket", "Мирные переговоры", "Уничтожь чужой танк", IMP, "challenge"),
 ("boom", "tank", "tnt_minecart", "Он взорвался", "Твой танк разлетелся на обломки", IMP, "challenge"),
 ("sandwich", "boom", f"{M}:crew_sandwich", "Обед из обломков", "Найди бутерброд экипажа в обломках", inv("crew_sandwich"), "goal"),
]
for id_, parent, icon, title, desc, crit, frame in Q:
    adv = {"display": {"icon": {"id": icon if ":" in icon else f"minecraft:{icon}"}, "title": title, "description": desc, "frame": frame, "announce_to_chat": id_ != "root", "show_toast": id_ != "root"}, "criteria": crit}
    if parent: adv["parent"] = f"{M}:{parent}"
    else: adv["display"]["background"] = "minecraft:textures/gui/advancements/backgrounds/stone.png"
    jw(f"{D}/advancement/{id_}.json", adv)
print("assets ok")
