# Mineralogy OreSpawn Provider

Mineralogy packages its OreSpawn declaration at:

```text
assets/mineralogy/orespawn/provider.json
```

The exact bytes from the installed build are exported as
`config/mineralogy-guide/examples/mineralogy-provider.json`.

## Current Contents

- Provider schema 6, mod ID `mineralogy`, and provider revision 5.
- 32 enabled rock rules across the four geological families.
- Sulfur, phosphorous, and nitrate ore rules.
- Minecraft 1.10 heights `0` through `255` and Overworld-only terrain defaults.
- Minecraft stone metadata `1`, `3`, and `5` for granite, diorite, and
  andesite; Mineralogy blocks for basalt and tuff because Minecraft 1.10 does
  not supply them.
- Sky/geome Stable Layers defaults for fresh worlds plus Cyano defaults used
  when OreSpawn migrates an established Mineralogy 3 world.
- The covered `mineralogy:fluid_deposit/crude_oil` rule at Y `0` through `48`,
  frequency `0.08`, Ocean biomes, and sedimentary hosts.

Mineralogy contains no separate terrain or ore generator. OreSpawn compiles
and runs this declaration.

## Standalone balance

Fresh standalone profiles now include reachable inland sedimentary basins and
ancient volcanic provinces. Plains favour basins and birch forests provide a
volcanic-province opportunity; the surface biome is only a game-scale proxy
for the underlying geological history, not a claim of active volcanism.
Common building rocks keep their existing layer sizes and altitude settings.
Salt and gypsum have lower layer weights and explicit weights in all eight
geomes, strongly favouring dry basins and suppressing open-coast/wetland beds.
A productive local bed is still possible; these materials are not removed.

| Mineral ore | Y range | Attempts/chunk before geome weighting | Planned blocks/attempt | Natural hosts and emphasis |
| --- | --- | ---: | ---: | --- |
| Sulfur | 12–64 | 0.85 | 12 | Sedimentary/volcanic; volcanic provinces and dry basins |
| Phosphorous | 16–64 | 1.0 | 12 | Sedimentary/intrusive; shelves and sedimentary basins |
| Nitrate | 40–80 | 1.5 | 12 | Sedimentary; dry basins, with small supplies elsewhere |

All ranges are inclusive. Geome weights change attempt frequency, not vein
size. Caves, height and ineligible hosts reduce actual yield. Exact natural
vanilla stone remains an eligible fallback when strata are disabled; broad
Ore Dictionary stone tags do not bypass the family restrictions. Decorative
forms are not included. Crude oil, vanilla ore policy, construction content,
and the seven specialised formation definitions are unchanged.

These defaults apply to fresh profiles only. Existing global/world profiles
and complete external provider overrides remain authoritative; no saved
terrain is rewritten. Explicit non-default legacy ore settings retain their
old all-natural-stone host/province scope for each migrated ore. Realistic
Deposits still applies its own automatic realism template when installed.

Seven `rock_formations` declarations add local alkaline complexes, granitic
contacts, ultramafic alteration, separate kimberlite and lamproite pipes,
quartz fractures and shallow weathering. They use OreSpawn's shared terrain
and prediction evaluator, not a second Mineralogy generator. Carbonatite is
restricted to a subset of alkaline complexes; skarn requires carbonate at
the contact, and serpentinite requires peridotite. Warm, wet weathering checks
its parent and places saprolitic rock below clay and ferricrete. None promises ore.

Vein quartz, kimberlite and the new materials are not ordinary layer entries.
Mineralogy alone uses conservative formation defaults; Realistic Deposits'
default template increases their expression. New worlds capture definitions
and algorithm revisions. Missing sections in old worlds stay missing, even
in later chunks. No formations are retro-generated. The historical
`mineralogy:saprolite` alias still maps to limestone; the new material is
`mineralogy:saprolitic_rock`.

## Pack Override

To replace the bundled declaration for a pack, provide one complete file at:

```text
config/mineralogy-orespawn.json
```

The external file is authoritative when present. Validate it against
OreSpawn's provider schema before shipping; OreSpawn rejects a malformed
override instead of silently mixing it with packaged defaults. Mineralogy's
legacy ore migration never overwrites an existing override or established
`config/orespawn-worldgen.json`.

Existing worlds use their own profile at
`<world>/serverconfig/orespawn-worldgen.json`. Provider updates do not replace
established world choices. See `config/orespawn-guide/` for the complete schema,
field, template, dimension, API, and performance references.

## Rock Altitude Defaults

Each entry in `rocks` may set a soft altitude preference with `depth_peak` and
`depth_spread`, then constrain it with the inclusive hard bounds `min_y` and
`max_y`. A larger spread keeps more of the rock's weight farther above and
below its peak. These fields combine with the rule's overall `weight`, family,
and per-geome weights; they do not guarantee that one rock occupies every block
at its preferred level.

Pack authors can establish different defaults in a complete
`config/mineralogy-orespawn.json` provider override. Players can use
OreSpawn's **Rocks & Ores...** editor while creating a world. Once a world has
been created, its saved `orespawn-worldgen.json` profile is authoritative and
provider changes do not rewrite it.

## Dimension Membership

Issue #30's dimension configuration is supplied by OreSpawn. Add the target to
`terrain_dimensions` with its eligible `host_blocks` or `host_tags`, then add
that same dimension ID to each desired rock rule's `dimensions` array. A rock
without `dimensions` is Overworld-only. A configured custom dimension is
disabled during baking when no valid rock rules include it.

Minecraft 1.10 maps a custom numeric dimension `N` to
`legacy:dimension_N`; later ports use their target-native dimension registry
IDs. Rock membership makes different stone sets possible per dimension. To use
different altitude settings for the same output block, define unique rock rule
IDs with different `depth_peak`, `depth_spread`, `min_y`, or `max_y` values and
non-overlapping dimension lists. Duplicate output states within one dimension
are rejected.

The 1.10 editor does not expose terrain-dimension or rock-membership fields, so
players edit the stopped world's saved profile and pack authors may provide
global defaults or a complete provider override. Changes affect newly generated
chunks only.

## Terrain Replacement Hosts

Issue #57's replacement blocklist is provided by OreSpawn rather than
`mineralogy.cfg`. The packaged profile enables
`terrain_dimensions.minecraft:overworld` with `minecraft:stone` in
`host_blocks`. Pack authors may add installed natural-terrain registry IDs or
appropriate host tags to that dimension.

Use `config/orespawn-worldgen.json` for installed-pack defaults applied to new
worlds. Once a world exists, its
`<world>/serverconfig/orespawn-worldgen.json` snapshot is authoritative and
must be edited directly while the game or server is stopped. A complete
`config/mineralogy-orespawn.json` override is appropriate only when a pack
intends to replace the whole packaged Mineralogy provider; it is unnecessary
for an ordinary per-world host-list change and does not rewrite established
world profiles.

On Minecraft 1.10, terrain hosts are baked as block identities. Listing a
block therefore opts in all of its metadata states. Changes affect only newly
generated chunks because Mineralogy strata are never retro-generated.
