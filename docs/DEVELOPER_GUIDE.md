# Mineralogy Developer Guide

## Responsibility Split

| Mineralogy owns | OreSpawn owns |
| --- | --- |
| Blocks, items, fluids, and tile entities | Terrain replacement and formations |
| Models, textures, language, recipes, and drops | Geomes and biome influences |
| Ore Dictionary identities and old-save compatibility | Ore and fluid-deposit placement |
| Mineralogy's provider declaration and migration | Profiles, UI, retrogen, and templates |

This local candidate requires OreSpawn `[4.1.7.110021,5.0.0)`. Reusable worldgen integrations
belong in `zone.moddev.mc.orespawn.api` or an OreSpawn provider rather than
Mineralogy internals.

## Packaged Provider

The schema-6, revision-5 provider is at:

```text
src/main/resources/assets/mineralogy/orespawn/provider.json
```

It declares 32 rock rules, sulfur, phosphorous, and nitrate ores, and the
provider-owned `mineralogy:fluid_deposit/crude_oil` rule. OreSpawn owns optional
vanilla-ore management and must not be duplicated in Mineralogy.

Keep provider-owned IDs stable. Existing worlds contain self-contained
profiles; provider updates must not overwrite established world choices. A pack
may supply an authoritative full override at
`config/mineralogy-orespawn.json`.

## Ore Dictionary Integration

All raw rocks use `stone` and their material-specific `stone<Name>` identity.
When the historical `COBBLESTONE_EQUIVILENT` option is enabled, all 38 raw
families additionally use `cobblestone`; chert and pumice always retain that
identity. Gypsum, chalk, rock salt, and both rock salt lamps retain their
specialty aliases.

The formation batch adds 219 block IDs at the normal building-piece defaults.
Its eleven rock families are building-only: old global relief/furnace switches
cannot register reliefs or furnaces for them. Lateritic clay is raw-only.
Natural formation declarations are separate from the ordinary layer catalogue.
Use the same OreSpawn compiler for prediction and early placement; do not add a
late second geology generator. Existing saves without the section receive none.

During local development, ignored `local.properties` selects
`orespawnCandidateRepository`, `orespawnCandidateVersion` and the complete
`orespawnCandidateSha256`. The candidate is remapped for development and the
original runtime jar is checksum-audited. Publishing is blocked in this mode.

Use broad `stone` or `cobblestone` inputs only when any matching material is
valid. Recipes returning a Mineralogy construction form must use the exact
material and finish so basalt cannot produce a different rock's slab or wall.

## Backward Compatibility

Keep the `mineralogy` mod ID, every registry name, tile ID, NBT field, asset
path, recipe identity, patch alias, Ore Dictionary identity, and provider rule
stable. Production Java packages use `zone.moddev.mc.mineralogy`; implementation
package names are not saved-world identities.

The legacy `GENERATE_*` flags can remove registrations on the next start. The
new issue-121 switches only change creative visibility and Mineralogy-owned
recipes, so existing content remains loadable.

## Building

Use a JDK 21 Gradle runtime with the checked-in Gradle 9.6.1 wrapper and
ForgeGradle `7.0.34`. The project itself still compiles and packages Java 8
bytecode through its Java 8 toolchain:

```powershell
$env:JAVA_HOME='C:\path\to\jdk-21'
$env:GRADLE_USER_HOME='D:\MinecraftMineralogy\.gradle-verify-cache'
.\gradlew.bat test compileJava processResources --no-daemon
.\gradlew.bat clean build javadoc --no-daemon
.\gradlew.bat genEclipseRuns isolateEclipseProductionRuns verifyEclipseProductionClasspath --no-daemon
.\gradlew.bat assemble --no-daemon
```

Import the nested checkout into Eclipse as an existing Gradle project. Do not
run the legacy `setupDecompWorkspace` task. Regenerate the Forge run
configurations after changing the checkout path or Gradle cache; Mineralogy's
normalization task keeps the ordinary client/server launches production-only
and safely quotes Slime Launcher paths containing spaces. It also copies the
Gradle-processed resources into Eclipse's merged `bin/main`, so expanded
metadata and the bundled guide are identical to a Gradle development run.

OreSpawn's released jar owns the production access transformer. ForgeGradle 7
does not remap a dependency transform for Minecraft's mapped development
classes, so this project mirrors OreSpawn's two rules with mapped field names
in `gradle/orespawn-development-access-transformer.cfg`. The dependency audit
keeps those rules aligned with the released jar, and the development-only file
must never be packaged by Mineralogy.

For a disposable Gradle runtime, pass
`-PmineralogyRunDirectory=build/<temporary-name>`; Eclipse continues to use the
normal `run` directory unless that Gradle property is deliberately supplied.

Inspect complete client/server logs and test the reobfuscated jar with released
OreSpawn in a launcher-like Forge installation. The normal jar packages this
guide under `META-INF/mineralogy/docs/`.

The complete release version is `Major.Minor.Bug.Target`; see
[Mineralogy Versioning](VERSIONS.md). This branch validates target `110021`
for Minecraft 1.10.2 Forge and does not append CI build numbers.
