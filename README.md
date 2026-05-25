# Vanilla Threats Reimagined

Vanilla Threats Reimagined is a NeoForge 1.21.1 framework for modpacks that want to remove vanilla hostile mobs without breaking progression. It can also be used as a standalone mob drop customization layer for vanilla and modded entities.

## What It Does

- Removes configured entities as they enter the world when the reimagining layer is enabled.
- Keeps mob drop customization separate, so packs can turn off entity removal and only use data-driven drops.
- Loads mob drop rules from datapacks at `data/<namespace>/vtr/mob_drop_rules/*.json`.
- Loads replacement source rules from datapacks at `data/<namespace>/vtr/block_source_rules/*.json`.
- Includes starter rules for skeletons, zombies, creepers, spiders, bats, gravel, sand, tuff, deepslate, netherrack, grass, and ferns.
- Registers simple replacement ingredients: spoiled meat, sulfur, saltpeter, bat guano, plant fiber, and flax fiber.

## Main Config

The server config is generated as `vanilla_threats_reimagined-server.toml`.

```toml
[gameplay]
enableThreatReimagining = true
removeDisabledEntities = true
removeExistingDisabledEntities = true
enableReplacementSources = true

[drops]
enableMobDropCustomization = true

[entities]
disabledEntityIds = [
  "minecraft:skeleton",
  "minecraft:stray",
  "minecraft:zombie",
  "minecraft:husk",
  "minecraft:drowned",
  "minecraft:creeper",
  "minecraft:spider",
  "minecraft:cave_spider"
]
```

Set `enableThreatReimagining = false` if a pack only wants configurable mob drops and does not want the no-vanilla-threats gameplay loop.

## Datapack Examples

Mob drop rule:

```json
{
  "entity": "some_mod:some_mob",
  "replace_vanilla": true,
  "drops": [
    {
      "item": "minecraft:bone",
      "min": 1,
      "max": 3,
      "chance": 0.75,
      "requires_player_kill": false
    }
  ]
}
```

Block source rule:

```json
{
  "block": "minecraft:gravel",
  "drops": [
    {
      "item": "minecraft:bone",
      "min": 1,
      "max": 1,
      "chance": 0.07
    }
  ]
}
```

Unknown modded entity, block, or item ids are skipped during reload instead of crashing the whole pack, which makes rules safe to ship across optional mod lists.

## Build

This project targets Java 21, Minecraft 1.21.1, and NeoForge 21.1.230.

On this machine, builds may need the local Java 21 override:

```powershell
$env:JAVA_HOME='C:\Program Files\Java\jdk-21.0.10'
$env:PATH="$env:JAVA_HOME\bin;$env:PATH"
C:\Users\mason\IdeaProjects\Locate-Fixer\gradlew.bat -p C:\Users\mason\IdeaProjects\Vanilla-Threats-Reimagined build
```

If you later add a project-local Gradle wrapper, the last line can become `.\gradlew.bat build`.
