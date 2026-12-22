# Non-shipping Mineralogy/OreSpawn integration client

Derived from the matching accepted OreSpawn 26.4 client fixture on 22 December
2026. Forge source 0eb50de2, NeoForge source 739435bf. This copy tests Mineralogy
with the published dependency and never changes the OreSpawn checkout.
The ore-list check expects the three Mineralogy provider rules plus eleven
vanilla groups; the standalone OreSpawn fixture expected vanilla alone.
Only the separate clientprobe.jar contains this code. It is not a source set
of the production mod and must stay out of Eclipse production paths and all
Mineralogy release artifacts.
