# Datapack Rules

Vanilla Threats Reimagined uses normal server datapack reloads. Run `/reload` after changing JSON rules.

## Mob Drop Rules

Path:

```text
data/<namespace>/vtr/mob_drop_rules/<rule_name>.json
```

Fields:

- `entity`: Entity type id, such as `minecraft:skeleton` or `alexsmobs:bone_serpent`.
- `replace_vanilla`: When true, clears the entity's normal drops before adding configured drops.
- `drops`: List of item drop entries.

Drop entry fields:

- `item`: Item id.
- `min`: Minimum stack count. Defaults to `1`.
- `max`: Maximum stack count. Defaults to `min`.
- `chance`: Chance from `0.0` to `1.0`. Defaults to `1.0`.
- `requires_player_kill`: Only drops when the damage source or recent-hit state points back to a player.

## Block Source Rules

Path:

```text
data/<namespace>/vtr/block_source_rules/<rule_name>.json
```

Fields:

- `block`: Block id, such as `minecraft:gravel`.
- `drops`: List of item drop entries.

Block source rules run only when `enableThreatReimagining` and `enableReplacementSources` are both true. Mob drop rules run whenever `enableMobDropCustomization` is true.

## Recommended Pack Pattern

Use config for broad policy, then datapacks for pack-specific support:

- Add removed mobs to `disabledEntityIds`.
- Add drop rules for vanilla or modded mobs that remain enabled.
- Add block source rules for replacements like bones from gravel, sulfur from stone-like blocks, or fibers from plants.
- Use vanilla loot table datapacks for chests, archaeology, structure loot, and trader pools when a source is better represented by loot tables than by block breaking.
