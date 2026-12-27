#!/usr/bin/env python3
"""Validate BHC data references and loadout budgets against a supplied Starsector core.
Uses only the Python standard library. Does not launch the game.
"""
import argparse
import csv
import json
from pathlib import Path
import re

TOKEN = re.compile(r'"(?:\\.|[^"\\])*"|\'(?:\\.|[^\'\\])*\'|#[^\n]*|//[^\n]*|/\*[\s\S]*?\*/|;|[^\s{}\[\]:,;]+')

def load(path):
    def clean(m):
        s = m.group()
        if s.startswith(('"', "'")):
            return s if s.startswith('"') else json.dumps(s[1:-1])
        if s.startswith(('#', '//', '/*')):
            return ''
        if s == ';':
            return ','
        if s in ('true', 'false', 'null'):
            return s
        if re.fullmatch(r'-?(?:\d+(?:\.\d*)?|\.\d+)(?:[eE][+-]?\d+)?[fF]?', s):
            value = s.rstrip('fF')
            return json.dumps(float(value)) if any(c in value for c in '.eE') else value
        return json.dumps(s)
    text = TOKEN.sub(clean, path.read_text(encoding='utf-8-sig'))
    text = re.sub(r',\s*([}\]])', r'\1', text)
    return json.loads(text)

def rows(path):
    with path.open(encoding='utf-8-sig', newline='') as f:
        return [r for r in csv.DictReader(f) if r.get('id', '').strip() and not r['id'].startswith('#')]

def validate(mod, core):
    errors, warnings = [], []
    def check(ok, text):
        if not ok: errors.append(text)
    def table(rel):
        out = {r['id']: r for r in rows(core / rel)}
        if (mod / rel).exists(): out.update({r['id']: r for r in rows(mod / rel)})
        return out
    ships = table('data/hulls/ship_data.csv')
    weapons = table('data/weapons/weapon_data.csv')
    wings = table('data/hulls/wing_data.csv')
    hullmods = table('data/hullmods/hull_mods.csv')
    hulls, variants, wpns, projectiles = {}, {}, {}, {}
    for root in (core, mod):
        for suffix, store, key in [('.ship', hulls, 'hullId'), ('.variant', variants, 'variantId'), ('.wpn', wpns, 'id'), ('.proj', projectiles, 'id')]:
            for p in (root / 'data').rglob('*' + suffix):
                try:
                    obj = load(p)
                    store[obj[key]] = obj
                except (ValueError, KeyError) as e:
                    # Core contains unused/template files. All BHC files must parse.
                    if root == mod: errors.append(f'{p.relative_to(mod)}: {e}')
    mod_hulls = []
    mod_variants = []
    for p in mod.rglob('*'):
        if p.suffix in ('.json', '.faction', '.version'):
            try: load(p)
            except ValueError as e: errors.append(f'{p.relative_to(mod)}: {e}')
    systems = {p.stem for p in (core / 'data/shipsystems').glob('*.system')}
    for p in (mod / 'data/hulls').glob('*.ship'):
        h = load(p); hid = h['hullId']; mod_hulls.append(hid)
        check(hid in ships, f'{hid}: missing ship_data row')
        check(ships.get(hid, {}).get('system id', '') in systems | {''}, f'{hid}: missing ship system')
        for hm in h.get('builtInMods', []): check(hm in hullmods, f'{hid}: unknown built-in hullmod {hm}')
        for slot, wid in h.get('builtInWeapons', {}).items():
            check(wid in weapons, f'{hid}: unknown built-in weapon {wid}')
            check(slot in {s['id'] for s in h.get('weaponSlots', [])}, f'{hid}: missing built-in slot {slot}')
    cost_col = {'FRIGATE':'cost_frigate', 'DESTROYER':'cost_dest', 'CRUISER':'cost_cruiser', 'CAPITAL_SHIP':'cost_capital'}
    accepts = {'UNIVERSAL': {'ENERGY','BALLISTIC','MISSILE'}, 'HYBRID': {'ENERGY','BALLISTIC'}, 'SYNERGY': {'ENERGY','MISSILE'}, 'COMPOSITE': {'BALLISTIC','MISSILE'}}
    size_order = {'SMALL':0, 'MEDIUM':1, 'LARGE':2}
    budgets = []
    for p in (mod / 'data').rglob('*.variant'):
        v = load(p); vid = v['variantId']; mod_variants.append(vid)
        check(v['hullId'] in hulls, f'{vid}: unknown hull {v["hullId"]}')
        if v['hullId'] not in hulls: continue
        h = hulls[v['hullId']]; hull = ships[v['hullId']]; slots = {s['id']:s for s in h.get('weaponSlots', [])}
        built = set(h.get('builtInMods', [])) | set(v.get('permaMods', [])) | set(v.get('sMods', []))
        for hm in set(v.get('hullMods', [])) | built: check(hm in hullmods, f'{vid}: unknown hullmod {hm}')
        cost = float(v.get('fluxVents', 0)) + float(v.get('fluxCapacitors', 0))
        for hm in set(v.get('hullMods', [])) - built:
            cost += float(hullmods.get(hm, {}).get(cost_col.get(h['hullSize'], ''), 0) or 0)
        fitted = set()
        for group in v.get('weaponGroups', []):
            for sid, wid in group.get('weapons', {}).items():
                check(sid not in fitted, f'{vid}: duplicate slot {sid}'); fitted.add(sid)
                check(sid in slots, f'{vid}: missing slot {sid}')
                check(wid in wpns and wid in weapons, f'{vid}: missing weapon {wid}')
                if sid not in slots or wid not in wpns: continue
                slot, wpn = slots[sid], wpns[wid]
                check(wpn['type'] in accepts.get(slot['type'], {slot['type']}), f'{vid}: {wid} incompatible with {sid} ({slot["type"]})')
                check(size_order.get(wpn['size'], 0) <= size_order.get(slot['size'], 0), f'{vid}: {wid} too large for {sid}')
                if sid not in h.get('builtInWeapons', {}): cost += float(weapons.get(wid, {}).get('OPs', 0) or 0)
        for wing in v.get('wings', []):
            if wing:
                check(wing in wings, f'{vid}: unknown wing {wing}')
                cost += float(wings.get(wing, {}).get('op cost', 0) or 0)
        # Fighter variants do not use ship refit OP budgets.
        if h['hullSize'] != 'FIGHTER':
            budget = float(hull.get('ordnance points', 0) or 0)
            check(cost <= budget, f'{vid}: {cost:g} OP exceeds {budget:g}')
            budgets.append((vid, cost, budget))
    for p in (mod / 'data/weapons').glob('*.wpn'):
        w = load(p); check(w['id'] in weapons, f'{w["id"]}: missing weapon_data row')
        if w.get('projectileSpecId'): check(w['projectileSpecId'] in projectiles, f'{w["id"]}: unknown projectile')
    for r in rows(mod / 'data/hulls/wing_data.csv'):
        check(r['variant'] in variants, f'{r["id"]}: unknown fighter variant')
    for p in (mod / 'data/world/factions').glob('*.faction'):
        f = load(p)
        for key in ('knownShips','priorityShips','shipsWhenImporting','hullFrequency'):
            for hid in f.get(key, {}).get('hulls', []): check(hid in hulls, f'{p.name}/{key}: unknown hull {hid}')
        for key in ('knownWeapons','priorityWeapons','weaponSellFrequency'):
            entries = f.get(key, {})
            for wid in (entries if key == 'weaponSellFrequency' else entries.get('weapons', [])): check(wid in weapons, f'{p.name}/{key}: unknown weapon {wid}')
        for key in ('knownFighters','priorityFighters','fighterSellFrequency'):
            entries = f.get(key, {})
            for wid in (entries if key == 'fighterSellFrequency' else entries.get('fighters', [])): check(wid in wings, f'{p.name}/{key}: unknown wing {wid}')
    player_portraits = load(mod / 'data/world/factions/player.faction').get('portraits', {})
    for gender in ('male', 'female'):
        check(bool(player_portraits.get('player_' + gender)), f'player.faction: missing player_{gender} portraits')
        check(set(player_portraits.get('standard_' + gender, [])) <= set(player_portraits.get('player_' + gender, [])), f'player.faction: player_{gender} omits existing mod portraits')
    roles = load(mod / 'data/world/factions/default_ship_roles.json')
    for entries in roles.values():
        for vid in entries: check(vid in variants, f'ship roles: unknown variant {vid}')
    nex = load(mod / 'data/config/exerelinFactionConfig/black_halo_coven.json')
    for key, fleets in nex.items():
        if key.startswith('startShips'):
            for fleet in fleets:
                for vid in fleet: check(vid in variants, f'Nex {key}: unknown variant {vid}')
    bounties = load(mod / 'data/config/modFiles/magicBounty_data.json')
    for bid, bounty in bounties.items():
        for vid in [bounty.get('fleet_flagship_variant')] + list(bounty.get('fleet_preset_ships', {})):
            if vid: check(vid in variants, f'{bid}: unknown variant {vid}')
    # Validate direct asset paths, including Java texture constants, against merged content.
    asset_paths = set()
    asset_re = re.compile(r'["\']((?:graphics|sounds)/[^"\'\r\n]+)["\']')
    for p in mod.rglob('*'):
        if p.is_file() and p.suffix in ('.json','.faction','.ship','.wpn','.proj','.java'):
            asset_paths.update(asset_re.findall(p.read_text(encoding='utf-8-sig')))
    for asset in sorted(asset_paths): check((mod / asset).exists() or (core / asset).exists(), f'missing asset {asset}')
    print(f'Checked {len(mod_hulls)} hulls, {len(mod_variants)} variants, {len(bounties)} bounties, {len(asset_paths)} asset paths.')
    for vid, cost, budget in budgets:
        if cost != budget: warnings.append(f'{vid}: {cost:g}/{budget:g} OP (legal unused budget)')
    for w in warnings: print('NOTE:', w)
    for e in errors: print('ERROR:', e)
    print(f'{len(errors)} errors; {len(warnings)} notes.')
    return not errors

if __name__ == '__main__':
    ap = argparse.ArgumentParser(description=__doc__)
    ap.add_argument('core', type=Path)
    ap.add_argument('--mod', type=Path, default=Path(__file__).resolve().parents[1])
    args = ap.parse_args()
    raise SystemExit(0 if validate(args.mod, args.core) else 1)
