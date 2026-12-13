# Pigeon mob: design

Date: 2026-12-13. Status: approved 2026-12-13 (with predator hunting added by the user).

## Intent

Add a Pigeon: an everyday wild bird that makes common biomes feel alive. It should act like a real pigeon:
mostly on the ground pecking, short flights, and strongly social (moves and flushes as a flock). Two colour
variants now (blue-grey, brown), with more planned, so adding a colour must be cheap and must not recolour
existing pigeons.

## Goals

- Wild pigeons spawn in groups in common biomes and read as "pigeon" at a glance (head-bob walk, pecking, cooing).
- Flock behaviour: they stay near each other, follow each other's flights, and take off together when startled.
- Per-pigeon colour, saved and synced, chosen at spawn; adding a colour = one texture + one enum entry.

## Non-goals

- No taming, shoulder riding, sitting, sound mimicry or jukebox dancing (it is not a parrot).
- No breeding and no baby pigeons (no baby model/texture).
- No new items beyond the spawn egg.
- No village-specific spawning.

## Anti-goals (failure even if it "works")

- Pigeons that behave like crows (long cross-map flights, bolting at 6 blocks): they must feel tamer and more grounded.
- Adding a colour later changes the colour of pigeons already in a world.
- Any change to crow or duck behaviour.
- Pigeons that always escape predators (no tension) or never do (wiped out).

## Constraints

- Minecraft 26.4, Mojang names, Fabric, no-remap Loom, Java 25 (see `AGENTS.md`).
- Common code must not reference client classes; renderer/model live in `src/client`.
- Generated resources (spawn egg item model) come from datagen and are checked in.
- Version bump + `CHANGELOG.md` entry per `AGENTS.md`.

## Approaches considered

- **A. Standalone `PigeonEntity extends Animal`, borrowing crow pieces (chosen).** Plain animal plus a
  flying/walking move control and the leaf-avoiding steering adapted from `CrowEntity`, with pigeon-specific
  goals. Crow untouched; ~60 lines of movement logic duplicated. Chosen because the pigeon is wildlife and gains
  nothing from the parrot base.
- **B. Subclass the crow / parrot and disable features.** Fastest start, but every parrot feature (taming via
  seeds, shoulder, sit, dance, mimicry) must be blocked individually, and future parrot features leak in.
- **C. Extract a shared bird base from the crow first.** Removes duplication but reworks the crow, which took
  several fix rounds to fly well. Revisit if a third bird is added.

## Design

### Entity: `entity/PigeonEntity`

- `extends Animal`, `implements FlyingAnimal` (for `isFlying()`); `FlyingPathNavigation` so it can path in air.
- Attributes: max health 4, movement speed ~0.25, flying speed ~0.5 (calibration constants, marked as such).
- No fall damage (`causeFallDamage` returns false), like the parrot.
- Move control: same idea as `CrowEntity.CrowMoveControl`: flying controller, with a per-tick `walkTo` that
  switches to ground walking. Copied, not shared.
- `isFood` returns false; `getBreedOffspring` returns null; no `BreedGoal` / `TemptGoal`.
- Natural spawn rule: reuse the crow's rule (solid non-leaf block below, daylight) for `NATURAL` and
  `CHUNK_GENERATION`; spawn eggs/spawners unaffected.

### Behaviour (goals, highest priority first)

1. `FloatGoal`.
2. **Flush (startle) goal:** triggers when hurt (and survived), when a non-spectator player within ~4 blocks
   is sprinting, when a pigeon *notices* a fox, cat or ocelot within ~5 blocks (see Predators), or on a nearby
   explosion if that's cheap to detect (builder's call; the first three are required). The startled pigeon
   picks a direction away from the threat and flies 10-20 blocks to dry land, and alerts every pigeon within
   ~12 blocks to flush in roughly the same direction (spread a couple of blocks). Walking players do **not**
   scare them.
3. **Roost goal (my call):** at night, fly to the nearest treetop (reuse/copy `CrowEntity.findRoost` logic, same
   12-block radius) and sit until dawn. With no tree in range (common in plains/meadow/savanna) it settles where it
   is and sits on the ground; it never searches further, so no long night flights.
4. **Short flight goal:** occasionally (rarer than foraging) fly 6-16 blocks to a dry spot, low over terrain.
   When one pigeon starts, nearby grounded pigeons follow (crow's `callFlock` pattern, smaller radius/distance).
5. **Forage goal:** most of the time: walk a few blocks, stop, peck, repeat. While choosing a target, bias it
   toward the flock: if the pigeon is more than ~6 blocks from the flock's centre (pigeons within 16), walk
   back toward it.
6. `LookAtPlayerGoal`, `RandomLookAroundGoal`.

Expected feel: ~80% of the time on the ground in a loose cluster, short hops between spots, whole flock lifting
off together when a player runs at it or one is hit.

### Predators (user decision)

Foxes, wild (untamed) cats and ocelots hunt pigeons the way they hunt chickens, and pigeons sometimes escape and
sometimes don't:

- **Hunting:** when one of those mobs loads (`ServerEntityEvents.ENTITY_LOAD`), add a
  `NearestAttackableTargetGoal<PigeonEntity>` to its target selector. Use the same priority as its existing prey
  goal so the mob's normal stalk/pounce/melee goals do the attack. Tamed cats don't hunt. `Mob.targetSelector`
  is protected, so a tiny accessor mixin (`MobAccessor`) is needed. The predator classes themselves are not
  changed.
- **Escape is not guaranteed:** each check, a pigeon notices a predator within ~5 blocks only with a set
  probability (`NOTICE_CHANCE`, calibration, start ~0.5 per second). A fox that creeps in unnoticed can land its
  pounce.
- **Hit but alive → flies away:** any damage that doesn't kill triggers a flush (and alerts the flock). With 4
  health, a fox bite (~2) usually leaves it able to flee, while a cat/ocelot hit (~3) or a second bite kills it.
  The calibration knobs are `NOTICE_CHANCE` and pigeon max health.
- Pigeons drop their normal loot when a predator kills them (vanilla behaviour).

### Colour variants

- `PigeonEntity.Variant` enum: `BLUE_GREY("blue_grey")`, `BROWN("brown")`. Each entry names its texture.
- Stored in synced entity data (`EntityDataAccessor<Integer>`), saved/loaded by the enum's **name** (not
  ordinal) so reordering or adding entries never changes existing pigeons. Unknown/missing name on load picks a
  random variant.
- Chosen uniformly at random in `finalizeSpawn` (natural spawns, spawn egg, spawner alike). Flocks are mixed.
- Adding a colour later: one enum entry + one texture file.

### Spawning (`ModEntities.init`)

- `BiomeModifications.addSpawn` for Plains, Sunflower Plains, Meadow, Forest, Birch Forest, Savanna;
  `MobCategory.CREATURE`, weight 8, group 4-8.

### Drops (`data/red_woods/loot_table/entities/pigeon.json`)

- Vanilla `minecraft:feather` 0-2 (+ looting), `red_woods:raw_bird` 1 (cooked if on fire, + looting), same
  shape as `crow.json`.

### Registration and assets

- `ModEntities`: `PIGEON` entity type (`CREATURE`, size ~0.5 x 0.6, tracking range 8), `PIGEON_SPAWN_EGG`,
  attributes registration, spawns.
- Spawn egg in the creative tab next to the crow's; added to the datagen item-model list.
- `ModSounds`: `PIGEON_COO` (ambient), `PIGEON_HURT`, `PIGEON_DEATH`; entries in `sounds.json`, subtitles in
  `en_us.json`. Ambient interval similar to the duck (~200 ticks).
- Lang: `entity.red_woods.pigeon`, `item.red_woods.pigeon_spawn_egg`, subtitles.

### Client

- `PigeonRenderer` (MobRenderer), `PigeonRenderState` (variant, flight blend, head-bob phase, peck state),
  `PigeonModel`, layer in `ModModelLayers`, registered in `Red_woodsClient`.
- Animations: head-bob synced to walk cycle (the signature pigeon move), peck idle, wings folded on ground and
  flapping in flight, flight blend eased like the crow's `flight` value.
- Texture path: `textures/entity/pigeon/<variant>_pigeon.png`.

### Art handoff

**Art received (2026-12-13):** `pigeon_brown.bbmodel` and `pigeon_blue_grey.bbmodel` (Blockbench, in the
user's `~/Desktop/drive-download-20261213T185937Z-1-001/`). Same geometry and the same 32x32 box-UV layout in both,
so it's one `PigeonModel` with two textures. No placeholder model or textures are needed.

The files are in Blockbench's *block* format, not "Modded Entity", so they can't be exported straight to Java.
The builder converts them to a `LayerDefinition` by hand (10 cubes, box UV with the `uv_offset` values given)
and extracts the embedded PNGs to `textures/entity/pigeon/{brown,blue_grey}_pigeon.png`. The conversion fixes
these issues without changing how the bird looks:

- Groups are pivoted at the default `[8,8,8]`, not at joints. Re-pivot head (neck base), wings (shoulder) and
  legs (hip) so the animations rotate correctly.
- The body, both wings and the tail rotate per cube (15° on X) around the cube's own corner. Entity models
  rotate parts, not cubes, so each rotated cube becomes its own part with that pivot and rotation.
- The tail cube sits inside the `body` group. It becomes its own `tail` part (it already has its own UV offset).
- `right_wing` is nested inside `left_wing`. Flatten them into two sibling parts.
- Left and right may be swapped relative to Minecraft's convention (the `left_wing` cube is on the −x side).
  Check in game and rename if needed.
- Legs and feet are zero-thickness planes. Keep them as they are (vanilla does this too).

**Bone names the animations target:** `body`, `head`, `left_wing`, `right_wing`, `tail`, `left_leg`, `right_leg`.

**Sounds:** not in this delivery yet. See the open question.

### Tests (gametests in `RedWoodsGameTests`)

- Pigeon spawns; variant is valid; variant survives save/load (round-trip through NBT).
- Variant is saved by name: loading a pigeon saved as `brown` yields brown.
- Sprinting player nearby makes a grounded pigeon fly; a walking player does not.
- Hitting one pigeon makes nearby pigeons flush too.
- A fox / wild cat / ocelot targets a nearby pigeon; a tamed cat does not.
- A pigeon damaged but alive flies away.
- Pigeons cannot be bred or tamed (seeds do nothing).

## Left to the builder

- Exact calibration numbers (speeds, radii, timings), marked as calibration constants.
- Whether explosions trigger a flush (only if a cheap hook exists).
- Placeholder model shape and placeholder sounds.
- Exact hitbox size.
