# Black Halo Coven 1.0.8

Compatibility update for **Starsector 0.98.5a-RC10** (the version identified in the supplied core).

## Install

1. Install Starsector 0.98.5a-RC10.
2. Install compatible releases of Nexerelin, MagicLib and their dependencies, including LazyLib. This build was checked with **Nexerelin 0.12.3d** and **MagicLib 1.6.4**. MagicLib 1.6.4 or newer is required by the updated bounty API.
3. Replace the old Black Halo Coven folder in `mods` with the `Black Halo Coven` folder from the ZIP. Keep a backup of your saves before moving a campaign between game versions.
4. Enable the mod in the launcher.

The game supplies the new crew salary and D-mod repair defaults for the existing ship table. No salary or repair-cost overrides, ship stats, assets, IDs or bounty rewards were changed in this update. The player faction overlay registers the existing 40 male and 30 female portrait choices in the new player_male/player_female creation pools while retaining their standard pools.

## Build

This repository contains the compatibility overlay, compiled JAR, build tools and Java sources recovered from the user-supplied 1.0.7 JAR. The original source project was not present in the repository or release archive. Recovery required local-variable/type cleanup; serialized class names and persistent fields were retained.

Use the original 1.0.7 release ZIP (or its extracted mod folder) as `--content` to supply unchanged assets and data. A fresh repository checkout does not contain those assets. With Python 3 and a JDK 8+:

```sh
python3 tools/build.py /path/to/starsector-core --content /path/to/Black.Halo.Coven.zip --magiclib /path/to/MagicLib.jar --nexerelin /path/to/ExerelinCore.jar
```

Alternatively pass `--ecj /path/to/ecj.jar` to compile with Eclipse JDT (tested with ECJ 3.40.0 on Java 21). The build targets Java 8 bytecode and creates `jars/BlackHaloCoven.jar` plus `dist/Black.Halo.Coven-1.0.8.zip`. Dependency JARs and game files are neither downloaded nor bundled.

Additional binary linkage check:

```sh
python3 tools/check_linkage.py jars/BlackHaloCoven.jar /path/to/starsector-core /path/to/MagicLib.jar /path/to/ExerelinCore.jar
```

## Validation and remaining gameplay checks

- All eight top-level Java sources compile against the supplied core and the dependency releases above.
- JVM verification loads all eleven mod classes and inspects their methods, constructors and fields. The MagicLib bounty acceptance signature is checked explicitly.
- The data validator checks 14 hulls, 47 variants, 11 bounties, weapon slots/types/sizes, OP limits, faction references, Nexerelin starts, ship roles and direct asset paths against the supplied core.
- Some legal variants retain small unused OP budgets. This compatibility update does not rebalance loadouts.

A live campaign/combat test has **not** been run: the supplied core contains Windows native libraries and this build environment runs Linux. Compile, binary linkage and data checks are not a substitute for that test. Before release, check a new fixed-sector campaign, Nexerelin random-sector start, an existing campaign, the audience/contact chain, normal bounties and Raid Iant combat. To exercise the repaired test-bounty path, temporarily enable `bhc_raid_iant_test_spawn` in `data/config/settings.json` in a disposable campaign; leave it false in normal play.
