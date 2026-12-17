# Builder's Keep

An unofficial addon for [MineColonies](https://www.curseforge.com/minecraft/mc-mods/minecolonies) (NeoForge 1.21.1): tag blocks you place inside a colony building so builders
**leave them alone** on builds and upgrades. Builders don't remove, replace or request materials for kept
positions, just like a blueprint's own Structurize substitution blocks. Useful for AE2 cables, terminals and
machines inside huts that aren't at max level yet. To make a kept block look like the building, camouflage
it with a mod such as FramedBlocks.

## Use
- Craft the **Builder's Keep Wand** (shapeless: stick + gold ingot + paper).
- Right-click a block to keep it; right-click again to release it.
- Hold the wand to see kept blocks within 32 blocks (green outline, visible through walls).
- Inside a colony you need that colony's **Manage Huts** permission (officers and the owner by default).
  Outside any colony anyone can use it.
- Breaking a kept block releases it. A kept spot that becomes air is released automatically.

## How it works
One mixin on `com.minecolonies.core.entity.ai.workers.AbstractEntityAIStructure`. Every build phase
consults `DONT_TOUCH_PREDICATE`, `skipClearing` or `skipRemoval`; the mixin makes all three skip kept
positions. Kept positions are saved per dimension in `data/builderkeep.dat`. On server start the mod logs
`Builder's Keep: builder hook active`, or an error if a MineColonies update moved the hook.

## Known limits
- The build window's resource list (client side) still counts kept positions; the builder itself won't
  request them.
- Kept spots are stored by position and don't follow a building that is deconstructed and moved. A
  deconstructing builder also leaves kept blocks standing, so move or release them yourself first.
- It hooks MineColonies internals, so a MineColonies update can break it. Check the server log for the
  `builder hook active` line after updating MineColonies.

## Compatibility
Built against MineColonies 1.1.1429-1.21.1-snapshot, Structurize 1.0.840 and NeoForge 21.1.266. Needed on
both server and client.

## Build
`./gradlew build` (Java 21). MineColonies and its libraries come from ldtteam's maven, at the versions in
`gradle.properties`. Releases: bump `mod_version`, add a `CHANGELOG.md` entry, push a tag `v<mod_version>`;
`.github/workflows/release.yml` makes the GitHub release and uploads to CurseForge.

## License
MIT. Not affiliated with or endorsed by the MineColonies team (ldtteam).
