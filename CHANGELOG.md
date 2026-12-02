# Changelog

## 1.6.63+26.3 - 2026-12-02

- Fixed ducks sitting still once in water; they now paddle around the pond.
- Added a gametest that checks a duck swims at least 3 blocks across a large pool.

## 1.6.62+26.3 - 2026-12-02

- Ducks seek water more eagerly (before wandering, about 5% of checks instead of 1%) and, once swimming, mostly wander to other water instead of strolling back onto land (it occasionally wanders out of small pools).
- Added gametests: a duck walks to a pool a few blocks away, and a duck in a pool stays in it.

## 1.6.61+26.3 - 2026-12-02

- Ducks now swim at full speed in water (water movement efficiency 1.0 instead of the default reduction).
- Added a gametest that checks ducks float back up when pushed underwater, and a plan for duck swimming and water-preference work in `tasks/`.

## 1.6.60+26.3 - 2026-12-02

- Fixed ducks sinking when pushed into water: the float correction had its sign inverted, so deeper meant pushed further down. They now bob back up to the surface.

- Simplified registration code: flammability goes straight to Fabric's registry instead of a deferred list, the mushroom materials are listed once, and template comments are removed.

## 1.6.59+26.3 - 2026-12-02

- Ducks now drop 0-2 feathers and 1 Raw Bird (Cooked Bird if killed on fire; Looting adds more), like chickens.
- Added Raw Bird (30% chance of Hunger, like raw chicken) and Cooked Bird (chicken-equivalent food). Cooked Bird is made by smelting, smoking (half time) or campfire cooking Raw Bird. Both are in the `meat` item tag, plus `c:foods/raw_meat` and `c:foods/cooked_meat`.

## 1.6.57+26.3 - 2026-12-02

- Fixed Red Shrubs generating on water, on top of plants and on leaves: they now need a block with a solid top face (stone, dirt, planks, ice and so on).

## 1.6.56+26.3 - 2026-12-02

- Simplified datagen providers: beehive loot table now comes from a JSON template, shared facing rotation helper, removed single-use helpers.

## 1.6.55+26.3 - 2026-12-02

- Bumped Fabric API from 0.165.0+26.3 to 0.166.0+26.3.
- Tidied duck swimming code: restored goal order and imports, removed redundant baby swing branch and comments.
- Simplified registration code: removed redundant variant validation, unused helpers and duplicate boat registration, and merged the stair, fence, wall, button and pressure plate variant records into one.

## 1.6.54+26.3 - 2026-12-02
- Ducks will now swim on water.
- Ducks now match health with the chicken, instead of default health.

## 1.6.53+26.3 - 2026-12-01
- Fixed missing registry with the Dwarves.

## 1.6.52+26.3 - 2026-12-01
- Added Tuff & Deepslate buttons.
- Added Tuff & Deepslate pressure plates.
- Added Dwarves Village type in secret.

## 1.6.51+26.3 - 2026-12-01

- Fixed the duck wing UVs to match their Blockbench face layout.

## 1.6.50+26.3 - 2026-12-01

- Added randomly assigned green and teal duck texture variants.
- Fixed adult duck wings folding inward instead of angling outward.

## 1.6.49+26.3 - 2026-12-01

- Allowed weeping vines to attach to leaves, matching cave vines.
- Allowed crimson roots to be placed on top of leaves.
- Allowed Red Shrub to be placed on any block.
- Added the duck spawn egg to Minecraft's Spawn Eggs creative tab.

## 1.6.48+26.3 - 2026-11-30

- Added occasional duck quacks from my amazing sound.

## 1.6.47+26.3 - 2026-11-30

- Replaced the deprecated hydrangea placement solidity check with a sturdy-face check.

## 1.6.46+26.3 - 2026-11-30

- Added a separate model and texture for baby ducks.
- Fixed baby duck body and wings separating from the legs during rendering.
- Corrected baby duck box UV offsets and restored the flat wings and legs from the Blockbench model.

## 1.6.45+26.3 - 2026-11-30

- Added a duck spawn egg using the supplied texture.
- Added natural duck spawning in Dappled Forests, using the chicken spawn weight and group size.

## 1.6.44+26.3 - 2026-11-30

- Added a summonable duck animal with its supplied model and texture, thanks Eam for the texture!
- Registered the duck's default attributes so it can be created and summoned.

## 1.6.43+26.3 - 2026-11-29

- Added the `/villager variant <targets> <type>` command for assigning vanilla villager types used by the external EMF/ETF resource pack.
- Added the `red_woods:fantasy` custom villager type for EMF/ETF resource-pack models and textures.

## 1.6.42+26.3 - 2026-11-28

- Added hanging moss and hanging peat moss blocks using the textures by Eam.
- Added game tests ensuring custom saplings do not overwrite solid blocks when growing.
- Switched hanging moss variants to flat item textures when held.
- Added a game test for hanging moss bonemeal growth.
- Updated texture of Orange Peat Moss block, thanks Eam.

## 1.6.41+26.3 - 2026-11-28

- Added display names for shared item tags.

## 1.6.40+26.3 - 2026-11-28

- Fixed smooth sandstone walls to use their matching sandstone top textures.

## 1.6.39+26.3 - 2026-11-28

- Added the missing requested stone and sandstone stairs, red cut sandstone wall, and red nether brick fence.

## 1.6.38+26.3 - 2026-11-28

- Added one-off fence and stair registration with generated models, recipes, tags, and loot tables.

## 1.6.37+26.3 - 2026-11-28

- Added walls for smooth stone, stone, polished granite, polished diorite, polished andesite, sandstone variants, prismarine variants, and mushroom blocks.
- Fixed wall model data generation for materials without a vanilla wall texture mapping.
- Added English names for all new wall items.
- Corrected the startup log spelling.
- Documented branch creation and version-matched changelog entries in `AGENTS.md`.

## 1.6.36+26.3 - 2026-11-28

- Removed moss, orange peat moss, and pale moss stairs and slabs.

## 1.6.35+26.3 - 2026-11-27

- Consolidated Willow and Fever sapling structure growth into one shared implementation.

## 1.6.33+26.3 - 2026-11-27

- Added moss, orange peat moss, and pale moss stairs and slabs, including recipes and tags.
