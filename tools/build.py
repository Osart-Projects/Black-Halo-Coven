#!/usr/bin/env python3
"""Compile BHC with a local Starsector core, MagicLib and Nexerelin; package install ZIP.
No dependencies are downloaded or bundled. A JDK 8+ or an explicit ECJ JAR is required.
"""
import argparse
import os
from pathlib import Path
import shutil
import subprocess
import zipfile

ROOT = Path(__file__).resolve().parents[1]

def zip_files(destination, entries):
    with zipfile.ZipFile(destination, 'w', compression=zipfile.ZIP_DEFLATED, compresslevel=9) as z:
        for path, name in sorted(entries, key=lambda e: e[1]):
            info = zipfile.ZipInfo(name, date_time=(2026, 12, 27, 0, 0, 0))
            info.compress_type = zipfile.ZIP_DEFLATED
            info.external_attr = 0o100644 << 16
            z.writestr(info, path.read_bytes())

def main():
    ap = argparse.ArgumentParser(description=__doc__)
    ap.add_argument('core', type=Path)
    ap.add_argument('--magiclib', type=Path, required=True)
    ap.add_argument('--nexerelin', type=Path, required=True)
    ap.add_argument('--content', type=Path, help='Original 1.0.7 ZIP or extracted mod folder supplying unchanged assets/data')
    ap.add_argument('--ecj', type=Path, help='Use Eclipse compiler JAR instead of javac')
    args = ap.parse_args()
    jars = sorted(args.core.resolve().glob('*.jar')) + [args.magiclib.resolve(), args.nexerelin.resolve()]
    for p in jars:
        if not p.is_file(): ap.error(f'Missing dependency: {p}')
    if not (args.core / 'starfarer.api.jar').is_file(): ap.error('core must contain starfarer.api.jar')
    classes = ROOT / 'build/classes'
    if classes.exists(): shutil.rmtree(classes)
    classes.mkdir(parents=True)
    cp = os.pathsep.join(map(str, jars))
    source = sorted(map(str, (ROOT / 'src').rglob('*.java')))
    compiler = ['java', '-jar', str(args.ecj.resolve()), '-8', '-nowarn'] if args.ecj else ['javac', '-source', '8', '-target', '8', '-Xlint:-options']
    subprocess.run(compiler + ['-g', '-classpath', cp, '-d', str(classes)] + source, check=True)
    jar = ROOT / 'jars/BlackHaloCoven.jar'
    jar.parent.mkdir(exist_ok=True)
    manifest = ROOT / 'build/MANIFEST.MF'
    manifest.write_text('Manifest-Version: 1.0\nImplementation-Title: Black Halo Coven\nImplementation-Version: 1.0.8\n\n')
    zip_files(jar, [(p, p.relative_to(classes).as_posix()) for p in classes.rglob('*.class')] + [(manifest, 'META-INF/MANIFEST.MF')])
    # Verify the packaged classes against the real dependency JARs, without starting a campaign.
    smoke_dir = ROOT / 'build/smoke'
    smoke_dir.mkdir(exist_ok=True)
    smoke = ROOT / 'tools/CompatibilitySmoke.java'
    subprocess.run(compiler + ['-classpath', cp + os.pathsep + str(jar), '-d', str(smoke_dir), str(smoke)], check=True)
    subprocess.run(['java', '-Xverify:all', '-cp', os.pathsep.join([str(smoke_dir), str(jar), cp]), 'CompatibilitySmoke'], check=True)
    subprocess.run(['python3', str(ROOT / 'tools/check_linkage.py'), str(jar), str(args.core.resolve()), str(args.magiclib.resolve()), str(args.nexerelin.resolve())], check=True)
    content = args.content.resolve() if args.content else ROOT
    stage = ROOT / 'build/content'
    if stage.exists(): shutil.rmtree(stage)
    stage.mkdir(parents=True)
    if content.is_file():
        with zipfile.ZipFile(content) as z:
            for entry in z.infolist():
                destination = (stage / entry.filename).resolve()
                if not destination.is_relative_to(stage.resolve()): raise ValueError('Unsafe archive path')
            z.extractall(stage)
        candidates = list(stage.rglob('mod_info.json'))
        if len(candidates) != 1: raise ValueError('Expected one mod_info.json in content ZIP')
        stage = candidates[0].parent
    else:
        for dirname in ('data','graphics','sounds'):
            shutil.copytree(content / dirname, stage / dirname)
    for name in ('mod_info.json','black_halo_coven.version','changelog.txt','README.md'):
        shutil.copy2(ROOT / name, stage / name)
    shutil.copy2(ROOT / 'data/world/factions/player.faction', stage / 'data/world/factions/player.faction')
    (stage / 'jars').mkdir(exist_ok=True)
    shutil.copy2(jar, stage / 'jars/BlackHaloCoven.jar')
    shutil.copytree(ROOT / 'src', stage / 'src', dirs_exist_ok=True)
    subprocess.run(['python3', str(ROOT / 'tools/validate_data.py'), str(args.core.resolve()), '--mod', str(stage)], check=True)
    dist = ROOT / 'dist/Black.Halo.Coven-1.0.8.zip'
    dist.parent.mkdir(exist_ok=True)
    paths = [stage / f for f in ('mod_info.json','black_halo_coven.version','changelog.txt','README.md')]
    for dirname in ('data','graphics','jars','sounds','src'):
        paths.extend(p for p in (stage / dirname).rglob('*') if p.is_file())
    zip_files(dist, [(p, 'Black Halo Coven/' + p.relative_to(stage).as_posix()) for p in paths])
    print(f'Built {jar}\nPackaged {dist}')

if __name__ == '__main__': main()
