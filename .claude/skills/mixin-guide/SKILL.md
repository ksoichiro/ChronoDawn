---
name: mixin-guide
description: Use when adding, changing or debugging a Mixin in Chrono Dawn (loader mixins.json files, refmap, InvalidInjectionException, a Mixin that does not apply), or when a Mixin config change needs production verification. Loader-specific Mixin configs, the no-refmap rule, validateMixinConfigs and prodSmokeTest.
---

# Mixin Configuration Guide

Fabric, Forge and NeoForge use separate loader-specific Mixin configs. Each version module keeps its own configs under `<loader>/<version>/src/main/resources/` (for example `chronodawn-neoforge.mixins.json`, `chronodawn-fabric.mixins.json`). Shared loader code lives in `<loader>/base/`.

## Rules

- Loader-specific Mixin configs must not include a `refmap` property. Loom remaps Mixin targets directly in the production JAR, and its legacy Mixin annotation processor is disabled. `validateMixinConfigs` (part of `validateAll` and the pre-commit hook) fails on a `refmap` property and on a listed mixin that has no Java source in the module's compile roots.
- Do not add `loom.mixin.defaultRefmapName`. It creates a reference to a refmap that current Loom does not generate unless the legacy annotation processor is explicitly re-enabled.
- `chronodawn.mixins.json` under `common/` is a reference config and is excluded from builds. Do not edit it to add a Mixin.
- When adding or changing Mixins, update every affected loader-specific config and every version module that needs the Mixin class.
- After changing a Mixin or its config, run the affected loader's `prodSmokeTest` (`./gradlew :fabric:prodSmokeTest -Ptarget_mc_version=<v>`, `:neoforge:prodSmokeTest`; headless, no display required). `runGameTest` and `runGameTestServer` run in Loom's dev environment and can hide production remapping failures. See the `verification-commands` skill, "Production smoke test".

## Adding a Mixin

1. Create the Mixin class in the package the loader config's `package` property names, in the module that compiles for that version (`common/<version>`, `common/shared*` or the loader module).
2. Add it to the `mixins`, `client` or `server` list of each affected loader config.
3. Run `./gradlew validateMixinConfigs`, then the `prodSmokeTest` above.

## Troubleshooting

- `InvalidInjectionException` for a target that exists: check the target's name and descriptor for the version's mappings. A `refmap` property in the config is a bug, remove it.
- A Mixin class that does not apply: check that it is listed in the loader config, that the config is referenced from `fabric.mod.json` or the NeoForge/Forge mods metadata, and that the class exists in that version's source roots.
- A Mixin that caches server-synced values on the client misbehaves in multiplayer: do not cache them.
