"""Generuje tekstury, modele i dane. Uruchom z katalogu repozytorium: python3 tools/resources.py"""
import json, pathlib
from PIL import Image

ROOT = pathlib.Path('src/main/resources')
ID = 'feheaters'

def write(path, data):
    p = ROOT / path
    p.parent.mkdir(parents=True, exist_ok=True)
    p.write_text(json.dumps(data, indent=2, ensure_ascii=False) + '\n', encoding='utf-8')

def rgb(h):
    return tuple(int(h[i:i + 2], 16) for i in (0, 2, 4)) + (255,)

# Tekstury: złota ramka 8x8 z rdzeniem 4x4, wokół przezroczyste (pod spodem cegły Tinkers')
def front(core):
    img = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    gold = {'L': 'fff3a0', 'l': 'fbd84b', 'm': 'e9b531', 'd': 'c4871c', 'D': '8f5a12'}
    frame = ['LLLlllmm',
             'Lllmlmmd',
             'Ll    md',
             'lm    md',
             'll    dd',
             'lm    dD',
             'mmmdmddD',
             'mddddDDD']
    for y, row in enumerate(frame):
        for x, c in enumerate(row):
            if c != ' ':
                img.putpixel((x + 4, y + 4), rgb(gold[c]))
    for y, row in enumerate(core):
        for x, c in enumerate(row):
            img.putpixel((x + 6, y + 6), rgb(c))
    return img

def save(img, name):
    p = ROOT / f'assets/{ID}/textures/block/{name}.png'
    p.parent.mkdir(parents=True, exist_ok=True)
    img.save(p)

a, b, c, d = '4a0b0b', '5e1010', '3a0707', '6e1616'
save(front([[d, b, b, a], [b, b, a, a], [b, a, a, c], [a, a, c, c]]), 'heater_front')
a, b, c, d = 'f01a10', 'ff4a22', 'c80d0a', 'ff8a3c'
core = [[b, b, a, a], [b, d, b, a], [a, b, a, c], [a, a, c, c]]
save(front(core), 'heater_front_lit')
# sam rdzeń: rysowany z pełną jasnością
glow = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
for y, row in enumerate(core):
    for x, col in enumerate(row):
        glow.putpixel((x + 6, y + 6), rgb(col))
save(glow, 'heater_glow')
energy = Image.new('RGBA', (16, 16))
for y in range(16):
    for x in range(16):
        energy.putpixel((x, y), rgb(['d8140e', 'c00f0b', '8a0806', 'c00f0b'][y % 4]))
save(energy, 'energy')

# Modele
FACES = ['north', 'east', 'south', 'west', 'up', 'down']
def cube(tex):
    return {'from': [0, 0, 0], 'to': [16, 16, 16], 'faces': {f: {'texture': tex, 'cullface': f} for f in FACES}}
def overlay(tex, **extra):
    return {'from': [0, 0, 0], 'to': [16, 16, 16], 'faces': {'north': {'texture': tex, 'cullface': 'north', **extra}}}
write(f'assets/{ID}/models/block/heater.json', {
    'parent': 'minecraft:block/block', 'render_type': 'minecraft:cutout',
    'textures': {'particle': '#bricks', 'front': f'{ID}:block/heater_front'},
    'elements': [cube('#bricks'), overlay('#front')]})
write(f'assets/{ID}/models/block/heater_lit.json', {
    'parent': 'minecraft:block/block', 'render_type': 'minecraft:cutout',
    'textures': {'particle': '#bricks', 'front': f'{ID}:block/heater_front_lit', 'glow': f'{ID}:block/heater_glow'},
    'elements': [cube('#bricks'), overlay('#front'), overlay('#glow', neoforge_data={'block_light': 15, 'sky_light': 15})]})

HEATERS = {
    'seared': ('tconstruct:block/smeltery/seared/bricks', 'tconstruct:seared_brick', 'smeltery'),
    'scorched': ('tconstruct:block/foundry/scorched/bricks', 'tconstruct:scorched_brick', 'foundry'),
}
ROT = {'north': 0, 'east': 90, 'south': 180, 'west': 270}
for kind, (bricks, brick, structure) in HEATERS.items():
    name = f'{kind}_electric_heater'
    for suffix in ('', '_lit'):
        write(f'assets/{ID}/models/block/{name}{suffix}.json', {'parent': f'{ID}:block/heater{suffix}', 'textures': {'bricks': bricks}})
    write(f'assets/{ID}/models/item/{name}.json', {'parent': f'{ID}:block/{name}'})
    write(f'assets/{ID}/blockstates/{name}.json', {'variants': {
        f'facing={f},lit={str(lit).lower()}': {'model': f'{ID}:block/{name}' + ('_lit' if lit else ''), **({'y': y} if y else {})}
        for f, y in ROT.items() for lit in (False, True)}})
    write(f'data/{ID}/loot_table/blocks/{name}.json', {
        'type': 'minecraft:block', 'pools': [{'rolls': 1, 'conditions': [{'condition': 'minecraft:survives_explosion'}],
        'entries': [{'type': 'minecraft:item', 'name': f'{ID}:{name}'}]}]})
    write(f'data/{ID}/recipe/{name}.json', {
        'type': 'minecraft:crafting_shaped', 'category': 'redstone',
        'pattern': ['BGB', 'GRG', 'BGB'],
        'key': {'B': {'item': brick}, 'G': {'tag': 'c:ingots/gold'}, 'R': {'tag': 'c:storage_blocks/redstone'}},
        'result': {'id': f'{ID}:{name}', 'count': 1}})
    write(f'data/{ID}/advancement/recipes/{name}.json', {
        'parent': 'minecraft:recipes/root',
        'criteria': {'has_brick': {'trigger': 'minecraft:inventory_changed', 'conditions': {'items': [{'items': brick}]}},
                     'has_recipe': {'trigger': 'minecraft:recipe_unlocked', 'conditions': {'recipe': f'{ID}:{name}'}}},
        'requirements': [['has_brick', 'has_recipe']], 'rewards': {'recipes': [f'{ID}:{name}']}})
    # tag zbiorników wystarcza: ściany i podłogi pieca zawierają go w sobie
    write(f'data/tconstruct/tags/block/{structure}/tanks.json', {'values': [f'{ID}:{name}']})
both = [f'{ID}:{k}_electric_heater' for k in HEATERS]
write('data/tconstruct/tags/block/fuel_tanks.json', {'values': both})
write('data/minecraft/tags/block/mineable/pickaxe.json', {'values': both})

# Paliwo: 2000 FE starcza na 10 jednostek ciepła, piec zużywa jedną co 4 ticki
write(f'data/{ID}/recipe/fuel/energy.json', {
    'type': 'tconstruct:melting_fuel', 'fluid': {'fluid': f'{ID}:energy', 'amount': 2000},
    'duration': 10, 'temperature': 1500, 'rate': 15})
write(f'data/{ID}/tags/fluid/energy.json', {'values': [f'{ID}:energy']})
write(f'assets/{ID}/mantle/fluid_tooltips/energy.json', {'tag': f'{ID}:energy', 'units': [{'key': f'gui.{ID}.fluid.fe', 'needed': 1}]})

LANG = {
    'en_us': ['Seared Electric Heater', 'Heats a smeltery or melter with FE', 'Scorched Electric Heater', 'Heats a foundry or alloyer with FE',
              'Electric Heat', 'Energy: %s / %s FE'],
    'pl_pl': ['Suszony kamienny grzejnik elektryczny', 'Ogrzewa piec metalurgiczny lub topniczy energią FE', 'Palony kamienny grzejnik elektryczny', 'Ogrzewa odlewnię lub topiarkę energią FE',
              'Ciepło elektryczne', 'Energia: %s / %s FE'],
}
for lang, (s, st, c, ct, fluid, msg) in LANG.items():
    write(f'assets/{ID}/lang/{lang}.json', {
        f'block.{ID}.seared_electric_heater': s, f'block.{ID}.seared_electric_heater.tooltip': st,
        f'block.{ID}.scorched_electric_heater': c, f'block.{ID}.scorched_electric_heater.tooltip': ct,
        f'fluid_type.{ID}.energy': fluid, f'gui.{ID}.fluid.fe': '%s FE', f'message.{ID}.energy': msg})
