---
name: multiversion-support
description: Use when writing or porting code or data that differs between Minecraft versions in Chrono Dawn (compat/ package, pack.mcmeta formats, data-pack folder names, IntProvider JSON, entity model setupAnim, biome climate tuning, version-specific resources) or when adding a feature across versioned modules.
---

# Multi-Version Support

**Purpose**: Guide for multi-version Minecraft mod development in a single codebase (the supported list is `supported_mc_versions` in `gradle.properties`; the examples below use 1.20.1 and 1.21.1).

**How it works**: This skill is automatically activated when you mention tasks related to:
- Building for specific Minecraft versions
- Running the client for version testing
- Handling version-specific API differences
- Managing version-specific data packs
- Troubleshooting multi-version compatibility issues

Simply describe what you want to do, and Claude will reference the appropriate guidance from this skill.

---

## Overview

**Documentation**: See `docs/developer_guide.md` for the current module layout and build workflow.

**Supported Versions**: see `supported_mc_versions` and `hotfix_mc_versions` in `gradle.properties`

**Strategy**:
- Custom Gradle scripts + abstraction layer approach (no external preprocessor dependencies)
- All code consolidated in one place (prioritizing AI development efficiency, avoiding Git branch separation)
- **Status**: ✅ Phase 1-6 completed (integration testing complete, 2026-01-11)

---

## Key Components

### 1. Data Pack Version Switching

Version-specific directories (`resources-1.20.1/`, `resources-1.21.1/`) switched via Gradle:

**1.20.1**:
- Plural folders: `advancements/`, `loot_tables/`, `recipes/`
- pack_format: 15

**1.21.1**:
- Singular folders: `advancement/`, `loot_table/`, `recipe/`
- pack_format: 34

### 2. Java Code Compatibility Layer

`compat/` package absorbs API differences:

**ItemStack**:
- 1.20.1: NBT-based data storage
- 1.21.1: DataComponents system

**SavedData**:
- 1.20.1: No `HolderLookup.Provider` parameter
- 1.21.1: Requires `HolderLookup.Provider` parameter

**ArmorMaterial**:
- 1.20.1: Interface implementation
- 1.21.1: Record class

**Tier**:
- 1.20.1: `getLevel()` method available
- 1.21.1: `getLevel()` method removed

---

## Build Commands

### Build for Specific Versions

```bash
# Build for Minecraft 1.20.1
./gradlew build1_20_1

# Build for Minecraft 1.21.1 (default)
./gradlew build1_21_1

# Build all versions sequentially
./gradlew buildAll

# Explicit version build
./gradlew build -Ptarget_mc_version=1.20.1
```

---

## Run Client Commands

Auto-generated from `gradle/subproject-run-tasks.gradle`:

### Fabric

```bash
# Run Fabric client for 1.20.1
./gradlew fabric:runClient1_20_1

# Run Fabric client for 1.21.1
./gradlew fabric:runClient1_21_1
```

### NeoForge/Forge

```bash
# Run NeoForge/Forge client for 1.20.1
./gradlew neoforge:runClient1_20_1

# Run NeoForge client for 1.21.1
./gradlew neoforge:runClient1_21_1
```

### Alternative Method (Explicit Version)

```bash
# Fabric with explicit version
./gradlew :fabric:runClient -Ptarget_mc_version=1.20.1

# NeoForge with explicit version
./gradlew :neoforge:runClient -Ptarget_mc_version=1.21.1
```

### Adding New Versions

Edit `supportedVersions` list in `gradle/subproject-run-tasks.gradle`

After the new version builds and passes GameTest, also run
`./gradlew :fabric:prodSmokeTest -Ptarget_mc_version=<v>` and
`:neoforge:prodSmokeTest -Ptarget_mc_version=<v>` (headless, no display
required) to confirm the mod actually boots and creates a world under a real
production server for that version - GameTest runs in Loom's dev/mapped
environment and can miss production-only failures (Mixin refmap issues,
installer/loader incompatibilities). See the `verification-commands` skill, "Production smoke test".

---

## Output JARs

**Naming Convention**:
- Fabric: `chronodawn-{version}+{mc_version}-fabric.jar`
- NeoForge: `chronodawn-{version}+{mc_version}-neoforge.jar`
- Example: `chronodawn-0.3.0-beta+1.21.1-fabric.jar`

**Important Note**:
- 1.20.1 supports Fabric and Forge. NeoForge starts at 1.21.1.

---

## Version-specific API and data differences

- 1.21.9+ `pack.mcmeta`: do not combine the resource-pack and data-pack versions into one `min_format`/`max_format` range. Minecraft validates the same mod metadata with different legacy cutoffs for client resources and server data. Follow the loader's bundled mod-pack metadata, preserve minor versions such as `[94, 1]`, and verify both resource reload and server data loading.
- Minecraft 1.20.1 encodes a uniform `IntProvider` inside worldgen feature configurations as `{"type":"minecraft:uniform","value":{...}}`. Newer versions place `min_inclusive` and `max_inclusive` directly beside `type`, so keep a 1.20.1 resource override when a configured feature uses one.
- In pre-1.21.2 entity models, reset model-part poses at the start of `setupAnim` before applying additive rotations. The legacy `EntityModel` setup does not reset poses automatically, so `+=` animations otherwise accumulate across rendered frames.
- When tuning biome coverage, adjust neighboring climate ranges as well as the target biome in the shared dimension JSON. Climate intervals do not directly measure world area or cap biome size. Verify the result in newly generated chunks across multiple seeds.
- When adding a feature, inspect the nearest existing implementation across versioned modules and copy only the version-specific differences that are actually required.
- Per-version copies recorded in `gradle/version-sync.lock` must stay identical: see `validateVersionSync` in the `verification-commands` skill.

---

## Development Guidelines

### When Writing Version-Specific Code

1. **Check API Compatibility**: Always verify if the API exists in both versions
2. **Use Compat Layer**: Add version-specific logic to `compat/` package
3. **Avoid Direct Version Checks**: Use abstraction instead of `if (version == "1.20.1")`
4. **Test Both Versions**: Run `./gradlew buildAll` before committing
5. **New Version or Mixin Change**: Also run `prodSmokeTest` (Fabric/NeoForge) - see "Adding New Versions" above

### Common Pitfalls

1. **Hardcoding Data Pack Paths**: Use Gradle-switched directories
2. **Assuming API Availability**: Check Minecraft version before using new APIs
3. **Forgetting Compat Implementations**: Always implement both version variants
4. **Not Testing Both Versions**: Always test both 1.20.1 and 1.21.1 builds

---

## Troubleshooting

### Build Fails for Specific Version

**Symptom**: Build succeeds for one version but fails for another

**Common Causes**:
1. Using API that doesn't exist in older version
2. Missing compat layer implementation
3. Incorrect data pack structure for version

**Solution**: Check error message for missing class/method, add compat layer

### Wrong Data Pack Format

**Symptom**: Resources not loading in-game

**Checklist**:
1. Verify `pack_format` matches Minecraft version (15 for 1.20.1, 34 for 1.21.1)
2. Check folder names (plural vs singular)
3. Confirm Gradle switched correct resource directory

### Compat Layer Not Working

**Symptom**: Version-specific code fails at runtime

**Solution**:
1. Verify compat interface is properly implemented for both versions
2. Check factory method returns correct implementation
3. Confirm build includes correct compat classes

---

**Last Updated**: 2026-01-16
**Maintained by**: Chrono Dawn Development Team
