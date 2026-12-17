# Builder's Keep

A small MineColonies addon (NeoForge 1.21.1): tag blocks you place inside a colony building so builders
**leave them alone** on builds and upgrades. Builders don't remove, replace or request materials for kept
positions, just like a blueprint's own Structurize substitution blocks. Useful for AE2 cables, terminals and
machines inside huts that aren't at max level yet. To make a kept block look like the building, camouflage
it with a mod such as FramedBlocks.

## Use
- Craft the **Builder's Keep Wand** (shapeless: stick + gold ingot + paper).
- Right-click a block to keep it; right-click again to release it.
- Hold the wand to see kept blocks within 32 blocks (green outline, visible through walls).
- Breaking a kept block releases it. A kept spot that becomes air is released automatically.

## How it works
One mixin on `com.minecolonies.core.entity.ai.workers.AbstractEntityAIStructure`. Every build phase
consults `DONT_TOUCH_PREDICATE`, `skipClearing` or `skipRemoval`; the mixin makes all three skip kept
positions. Kept positions are saved per dimension in `data/builderkeep.dat`. On server start the mod logs
`Builder's Keep: builder hook active`, or an error if a MineColonies update moved the hook.

## Known limits (0.1.0)
- The build GUI's resource list (client side) still counts kept positions; the builder itself won't request them.
- Any player can toggle any block; there is no colony permission check yet.
- Kept spots are per position: moving a building (Pick Up) doesn't carry them along.

## Build
Put the MineColonies, Structurize, BlockUI and Domum Ornamentum jars you target in `libs/`, then `./gradlew build`.
Built against MineColonies 1.1.1429-1.21.1-snapshot, Structurize 1.0.840, NeoForge 21.1.266.
