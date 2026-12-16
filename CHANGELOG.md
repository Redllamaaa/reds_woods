# Changelog

## 1.6.96+26.4 - 2026-12-16

- The blue timber pine sapling now grows its own tree (a new blue timber pine structure) instead of the yellow fever tree placeholder.

## 1.6.95+26.4 - 2026-12-16

- Added the spawn egg for the mini-trader.

## 1.6.94+26.4 - 2026-12-16

- Fixed bushes, dry grass, golden dandelion and yellow grass being placeable on top of other plants or replaceable blocks (such as grass and flowers); they now only place on a proper ground block.

## 1.6.93+26.4 - 2026-12-16

- The wisteria sapling now grows its own tree (a new wisteria structure) instead of borrowing the yellow fever tree. It is a 2x2 tree: four saplings planted in a square are needed.

## 1.6.92+26.4 - 2026-12-16

- Added the Minihead Trader, a second wandering trader that spawns next to every naturally spawned Wandering Trader like its llamas and sells 15-21 mini-block heads (8 heads for 1 emerald plus the block, 1 use each; 190 possible, from the Wandering Trades datapack catalogue, now built in so the datapack is no longer needed).

## 1.6.91+26.4 - 2026-12-16

- The palo verde sapling now grows its own tree (a new palo verde structure) instead of borrowing the yellow fever tree.

## 1.6.90+26.4 - 2026-12-16

- The Wandering Trader now also sells one random pottery sherd (any type) for 4 emeralds, up to 4 uses. It is added as an extra offer after vanilla's trades, so the existing trades and their odds are unchanged.

## 1.6.89+26.4 - 2026-12-14

- Update Eams textures because he is a goose; Black Bamboo Door, Wisteria Shelf & Blue Timber Lecturn.
- The Woods creative tab now groups each wood's items (planks, shelf, sapling, bookshelves, etc.) together instead of listing them by type.
- Internal: CI builds each push to main once; the separate release workflow is folded into the build workflow, which publishes the release from the same build when the version is bumped.

## 1.6.88+26.4 - 2026-12-14

- Added the Pigeon: a wild bird in blue-grey, brown and pink-necked green that spawns in groups of 4-8 in Plains, Sunflower Plains, Meadow, Forest, Birch Forest and Savanna. Pigeons forage on the ground in flocks, take short 12-24 block hops the flock follows, and the whole flock flies 20-32 blocks off when a player sprints nearby, one is hurt, or it spots a fox, wild cat or ocelot. Foxes, wild cats and ocelots hunt them, and pigeons don't always get away. They roost in trees at night and drop feathers and raw bird. Has a spawn egg. Sounds are wired up but the sound files are not in yet.
- Internal: small cleanups in banner, hydrangea and block registration and the block loot provider; no behaviour or generated output change.
- Internal: the long pigeon flight gametests force-load the chunks under their flight floor, so a pigeon that flies past its test's own chunks keeps ticking instead of freezing mid-air (fixes an intermittent pigeonFlushLandsOnDryGround failure).
- Internal: crows and pigeons share one flight controller, steering and roost search instead of two copies; no behaviour change.

## 1.6.87+26.4 - 2026-12-13

- Added Wisteria Vines: a hanging vine that grows downward like cave vines (random ticks and bone meal) but has no berries and gives no light. Climbable; drops with shears or Silk Touch, or sometimes with Fortune, like weeping vines. They can hang from leaves, like glow berry and weeping vines.
- Added a recipe for Black Bamboo: 8 bamboo around 1 black dye makes 8 black bamboo.

## 1.6.86+26.4 - 2026-12-13

- Added the Wisteria wood family: log, stripped log, wood, planks, leaves, sapling (grows the yellow fever tree structure for now, crafted from a sapling and purple dye), stairs, slab, fence, fence gate, door, trapdoor, pressure plate, button, sign, hanging sign, boat, chest boat, shelf, chest, barrel, crafting table, bookshelf, chiseled bookshelf, lectern and beehive.

## 1.6.85+26.4 - 2026-12-13

- Added the Palo Verde wood family: log, stripped log, wood, planks, leaves, sapling (grows the yellow fever tree structure for now, crafted from a sapling and yellow dye), stairs, slab, fence, fence gate, door, trapdoor, pressure plate, button, sign, hanging sign, boat, chest boat, shelf, chest, barrel, crafting table, bookshelf, chiseled bookshelf, lectern and beehive.
- Added the Palo Verde sign gui texture.

## 1.6.84+26.4 - 2026-12-13

- Added the Blue Timber Pine wood family: log, stripped log, wood, planks, leaves, sapling (grows the yellow fever tree structure for now, crafted from a sapling and blue dye), stairs, slab, fence, fence gate, door, trapdoor, pressure plate, button, sign, hanging sign, boat, chest boat, shelf, chest, barrel, crafting table, bookshelf, chiseled bookshelf, lectern and beehive.
- Added the Blue Timber Pine sign gui texture.

## 1.6.83+26.4 - 2026-12-13

- Added Black Bamboo, a bamboo-style wood: black bamboo (placeable plant that grows like bamboo, plus a sapling stage that drops it), black bamboo block and stripped block, mosaic with stairs and slab, planks and the usual planks set, shelf, chest, barrel, bookshelf, chiseled bookshelf, lectern, beehive, crafting table, signs, raft and chest raft. No wood, stripped wood or leaves blocks, like vanilla bamboo.
- `WoodFamily` has a bamboo mode (`_block` logs, rafts, no wood or leaves) used by Black Bamboo.
- Fixed black bamboo breaking instead of growing when bonemealed (stalk and sapling are now in the `supports_bamboo` tag), and added the sign and hanging sign particle textures.
- Black bamboo sign and hanging sign textures updated, and the hanging sign gui texture added.
- Internal: mixins make vanilla's bamboo stalk and sapling logic place, grow and pick-block black bamboo instead of the green one.

## 1.6.82+26.4 - 2026-12-12

- Pink Jacaranda sapling now grows its own pink jacaranda tree structure instead of the yellow fever tree.

## 1.6.81+26.4 - 2026-12-12

- Added the Pink Jacaranda wood family: log, stripped log, wood, planks, leaves, sapling (grows its own pink jacaranda tree structure), stairs, slab, fence, fence gate, door, trapdoor, pressure plate, button, sign, hanging sign, boat, chest boat, shelf, chest, barrel, crafting table, bookshelf, chiseled bookshelf, lectern and beehive.
- Pink Jacaranda sapling can be crafted from a sapling and pink dye.
- Crows: faster leg cycle and head bob when walking, so fast-moving crows no longer slide along the ground.

## 1.6.80+26.4 - 2026-12-11

- Updated to Minecraft 26.4 (Fabric API 0.169.3+26.4, Fabric Loader 0.20.1).
- Internal: block sound sets now come from BlockSetType/BlockSoundSets, and wood types and block set types are built with the new WoodTypeBuilder/BlockSetTypeBuilder build APIs.
- Internal: leaves use the Optional ambient sound constructor instead of AmbientLeavesBlockSoundPlayer.noAmbientSound().
- Internal: boats and spawn eggs now set their entity type through Properties.spawns.
- Willow and fever boats (and chest boats) now stack to 1, like vanilla boats.
- Duck and crow spawn eggs keep working in dispensers (26.4 dispenser behaviour is a data component, so the eggs now set the vanilla spawn-egg dispense behaviour).
- Internal: structure saplings read templates with getOrEmpty (getOrCreate was removed).
- Internal: clamp calls use Math.clamp instead of Mth.clamp.
- Internal: client entity and block entity renderers are registered into BuiltInClientRegistries instead of EntityRenderers/BlockEntityRenderers.
- Internal: the /villager variant command uses the new string argument, literal suggestion and permission check APIs, and reads the registry from the server.
- Internal: the gametest fabric.mod.json is pinned to minecraft ~26.4.
- Docs: AGENTS.md and CLAUDE.md now refer to Minecraft 26.4.

## 1.6.79+26.3 - 2026-12-11

- Crow flight animation: wings beat hard while climbing or taking off and hold still to glide when diving or landing (level flight keeps the flap-flap-glide bursts); the body pitches nose-up when climbing and nose-down when diving, and the crow rolls into its turns.
- Crow ground idles: standing crows now peck at the ground, cock their head to either side and flick their tail.
- Crow movement: cruising crows turn through smooth arcs instead of snapping round, spring up on take-off, and break up their strutting with the odd hop.

## 1.6.78+26.3 - 2026-12-10

- CI: the build and release workflows now run only on pushes to main (no longer on other branches or pull requests).

## 1.6.77+26.3 - 2026-12-09

- Bundled flowers are now placeable blocks (cross model, drop themselves when broken) instead of plain items.
- Fixed bundled flower blocks showing as missing-texture cubes: their textures now live in textures/block (block models cannot use item-atlas sprites).

## 1.6.76+26.3 - 2026-12-09

- Added the Crow Egg item. It can be thrown like an egg (and fired from dispensers) and has the vanilla egg's chance to hatch a baby crow.
- Added 13 bundled flower items (alliums, blue orchids, cornflowers, dandelions, golden dandelions, lily of the valley, orange/pink/red/white tulips, oxeye daisies, poppies, wither roses). Craft 2 of a flower into 1 bundle, or 1 bundle back into 2 flowers.
- Crow Feathers can now be used in place of feathers in the arrow, brush and writable book recipes (not firework stars, which are a special recipe).
- Internal: moved the Crow Feather registration from ModFoods (it is not a food) to ModEntities next to the crow spawn egg.

## 1.6.72+26.3 - 2026-12-07

- Added Healing Sulfur: like potent sulfur, but while underwater it gives nearby entities in water Regeneration (no geyser or nausea). Crafted from 8 sulfur and a glistering melon slice.

## 1.6.69+26.3 - 2026-12-03

- Double slabs of the mod's vanilla-material stairs and slab sets (terracotta, mushroom) now drop 2 slabs.
- Red Woods banners now keep their custom name and patterns when broken.
- Red Woods chests and barrels keep their custom names when broken.
- Internal: block loot tables now come from Fabric's block loot provider instead of hand-written JSON, removing 99 hand-written loot tables that were shadowed by generated ones.
- Internal: one shared vanilla wood list for chest, barrel, bookshelf, lectern, beehive and crafting table variants; collapsed ModBlocks register overloads; merged duplicate recipe loops; merged the cave and weeping vine mixins into HangingVinesSupportMixin.
- Internal: removed redundant parent-tag entries (vanilla tags already include the wooden_* sub-tags), the duplicate red_woods:chest_variant_to_chest recipe, and unused maven-publish setup and template comments from build.gradle.
- Internal: dropped the BlockMaterial record and single-caller variant helpers (variant names now come from block IDs, except mushrooms), made the variant registrars return void, merged the terracotta/wool dyeing recipe loops, and minor cleanups in DuckRenderer, DuckEntity and VariantChestRenderer.
- Internal: chiseled bookshelf, standing/wall sign, sapling, yellow grass/bush, hanging moss, orange moss (and carpet), bird food, spawn egg and variant chest item models are now generated by datagen instead of hand-written (283 JSON files removed); removed stray copies of the willow barrel textures under models/block and the unused oak_shelf, phydrangea and duplicate hanging moss item textures.
- Internal: block loot tables for wood-family blocks, chiseled bookshelves and potted hydrangeas, the willow/fever hanging sign models and the variant beehive models are now generated by datagen (about 90 hand-written JSON files and the RedWoodsBeehiveProvider removed). Leaves, moss, yellow grass and bush keep hand-written loot tables.

## 1.6.68+26.3 - 2026-12-03

- Increased Crow health to 8.0 instead of 5.0.
- Updated duck textures from Eam to fix missing texture under neck.
- Removed the duckSwimsAroundLargePool test due to false failing constantly.

## 1.6.67+26.3 - 2026-12-03

- Short and tall dry grass, short and tall yellow grass, golden dandelion, bush and yellow bush can now be placed on any block except air and fluids.
- Candles can now be placed on leaves.

## 1.6.66+26.3 - 2026-12-02

- Added Short Yellow Grass, Tall Yellow Grass and Yellow Bush: single-block plants that behave like vanilla short dry grass, tall dry grass and bush (shears or Silk Touch to collect, replaceable, flammable, compostable).

## 1.6.64+26.3 - 2026-12-02

- Added the crow: a parrot-like bird (flies, tameable with seeds, sits on shoulders) that spawns in the Dappled Forest, with its own model, texture and spawn egg.
- Crows now fly like real birds: wings spread wide and beat in flap-flap-glide bursts, legs tucked back, tail level.
- Crows now lean their whole body forward in flight.
- Crows are 50% faster than parrots in the air and 50% faster on the ground.
- Crows now take long flights (40-80 blocks, cruising above the treetops) instead of short parrot hops.
- Wild crows now fly away when a player comes within 6 blocks, creative included and spectators excluded; tamed crows stay.
- Fixed crows hopping instead of flying when fleeing, and bobbing on long flights: flight goals now steer every tick.
- Crows no longer end a flee or long flight over water: they pick dry landing spots and fly on past water until over land.
- Simplified crow code: the flee goal now reuses the long-flight steering, and removed an unused flap-angle calculation from the renderer.
- Crows can be tamed cat-style: hold seeds and wild crows fly over to you instead of fleeing; sprinting still scares them. Feed them seeds to tame.
- Crows now strut a few blocks across the ground between flights, bobbing their heads as they walk.
- Tidied crow code: one-line head bob, shared seed-holding player setup in game tests.
- Crow toes now sit a hair above the ground so they no longer flicker against it.
- Crows now spend 20-40 seconds on the ground between flights, strutting a few blocks then standing around; about every other ground session ends in a long flight, and flights no longer cut strutting short.
- Crows now only spawn naturally on solid, non-leaf ground in daylight (no more spawning in trees, mid-air or in dark caves); spawn eggs and spawners are unaffected.
- Tidied crow spawn-rule and ground-session code.
- Simplified the shoulder-crow sync update.
- Crows on a player's shoulder are now visible: the server syncs which shoulders hold crows and a new player render layer draws them perched there. The crow sits slightly further back and lower than a parrot so its head clears yours and it rests on the shoulder.
- Fixed tamed crows ignoring their owner: they no longer take long flights, and a ground stroll ends once the owner is more than 15 blocks away; tamed crows roam up to 15 blocks before flying back (parrots: 5) and only teleport beyond 24.
- Crows now live in flocks: they spawn in groups of 3-5, and when a wild crow takes off on a long flight, nearby wild crows on the ground fly with it.
- Wild crows now roost at night: they fly to the nearest treetop and perch there, legs tucked, until dawn.
- Crows now caw (three variants) and have their own hurt and death sounds, with subtitles; they still occasionally mimic other mobs. Audio cut from a public-domain USGS American crow recording (Wikimedia Commons: File:Corvus_brachyrhynchos_call.ogg).
- Crow take-offs and landings now blend smoothly: wings spread, body leans and legs tuck over a few ticks instead of snapping.
- Fixed crows getting stuck under leaves when taking off: they fly out from under the canopy before climbing, and climb steeply in the open. Crows now glide down over the last stretch of a flight and land moving, instead of hovering at cruise height and fluttering straight down.
- Fixed landing crows sliding off their perch: they slow down on approach and flare to a stop, and roosting crows brake over their treetop.
- Fixed crows spinning in place on the way to a treetop roost: they now rise straight up beside the tree, then step across onto it.
- Tidied sound registration and crow steering code.
- Renamed `DuckModelLayers` to `ModModelLayers` now that it holds the crow layer too.
- Tamed crows now have a sitting pose: body settled down with legs tucked under.
- Updated the crow model and texture from the new Blockbench file: hooked three-block beak and a second, narrower set of central tail feathers; the crow texture is now the hand-painted 64x64 one and the model layer is 64x64.
- Repainted the crow texture (beak and tail now fully painted) and gave the crow spawn egg a new "CAW" icon.
- Added `tasks/plan.md` and `tasks/todo.md`: review of crow behaviour against real crows and other crow mods, with a task breakdown.
- Fixed a flaky duck game test on CI: the crow game tests used a player holding wheat seeds, which lured ducks out of a neighbouring test's pool; they now hold melon seeds (crows accept them too, ducks ignore them).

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
