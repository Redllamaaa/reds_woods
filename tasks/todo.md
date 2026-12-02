# Crow behaviour review: task list

## Phase 0: Decisions
- [x] Answer the four open questions in `tasks/plan.md`: no scavenging (Phase 3 dropped), custom shoulder render layer (Task 4 L path), help finding a caw sound (Task 7), crows cosmetic only (no crop eating)

## Phase 1: Basic believability
- [x] **Task 1: Wild crows flee players**  (S)
  - Done with a custom `AvoidPlayerGoal` that flies ~14 blocks directly away and stays above the terrain. Vanilla `AvoidEntityGoal` only looks for ground spots and didn't work for a flying crow. Spectators are ignored, but creative players do scare crows.
  - Accept: untamed crow within 6 blocks of a player moves away; tamed crow does not. Tamed sit/follow unaffected.
  - Verify: gametest (spawn crow + player, assert distance grows; tame crow stays); `./gradlew build`; manual in `runClient`.
  - Files: `CrowEntity.java`, `RedWoodsGameTests.java`
- [x] **Task 1b: Cat-style taming**  (S)
  - Cat-style: hold seeds and wild crows within ~10 blocks come to you and don't flee; sprinting scares them. Feeding tames with the parrot's 1-in-10 chance. (Ocelot-style head-turn scaring was too strict in play: turning to feed the crow spooked it.)
- [x] **Task 2: Ground foraging stroll**  (S)
  - Done with a custom `ForageGoal`: 20-40 s ground sessions alternating 2-6 block struts (never toward water) with 1-4 s of standing around; about every other session ends in a flight (~1 per minute), and flights can't interrupt a session. Walking goes via `CrowMoveControl`, which walks with gravity for a requested tick and otherwise flies like the parrot. The vanilla stroll goal would have used the flying controller and hopped. Head bobs twice per stride in `CrowModel`.
  - Accept: crow no longer freezes between flights; walk animation uses head bob.
  - Verify: build; manual walk check.
  - Files: `CrowEntity.java`, `CrowModel.java`
- [x] **Task 3: Spawn placement rules**  (S)
  - Done: `checkSpawnRules` override for natural and chunk-generation spawns needs a sturdy non-leaf block below and the vanilla animal light level (`isBrightEnoughToSpawn`). Any solid block, not vanilla's grass-only animal tag, so it doesn't depend on the Dappled Forest floor.
  - Accept: spawns never occur on leaves or mid-air; egg/spawner spawns still work.
  - Verify: gametest for spawn-rule helper; build.
  - Files: `CrowEntity.java`, gametests
- [x] **Task 4: Render the crow on the player's shoulder**  (L, split when started: 4a find how vanilla stores/reads shoulder entity data; 4b client layer + mixin)
  - Done without mixins: vanilla only syncs shoulder *parrot variants*, so a server tick listener flags crow shoulders in a synced Fabric attachment (`red_woods:crow_shoulders`), and `CrowOnShoulderLayer` (registered on every `AvatarRenderer`) draws the crow at vanilla's parrot offsets in a perched pose.
  - Accept: no invisible crow on the player's shoulder.
  - Verify: manual: sneak-right-click tamed crow.
  - Files: `CrowEntity.java` (XS) / new client layer + mixin (L, split further if chosen)

### Checkpoint: Phase 1
- [ ] Build + all gametests pass
- [ ] Manual: wild crow flees, walks, flies long, spawns on ground only
- [ ] Review with user

## Phase 2: Social and daily rhythm
- [x] **Task 5: Flocks**  (M)
  - Done: spawn groups of 3-5; a wild crow starting a long flight calls grounded wild crows within 16 blocks (`callFlock`) to the same spot, spread up to 2 blocks; answering crows don't call others; tamed crows never join. Fleeing is not shared yet.
  - Group spawn size 3-5 and a `FollowMobGoal`-style cohesion so flocks fly roughly together (shared flight destination near flock leader).
  - Accept: spawned groups stay within ~20 blocks while flying; single crows still fine.
  - Verify: gametest spawning 4 crows and asserting spread after N ticks; build.
  - Files: `ModEntities.java`, `CrowEntity.java`
- [x] **Task 6: Roost at night**  (M)
  - Done: `RoostGoal` (priority 1, wild only) flies to the nearest treetop within 12 blocks (`findRoost`, nearest-first via `BlockPos.spiralAround`) when `isDarkOutside()`, then perches in the sitting pose until dawn; stays put if no tree. Not communal yet (each crow picks its own nearest tree). Night behaviour itself is not game-tested: changing the time would affect every concurrent test.
  - At dusk crows fly to a nearby log/leaf block, land and stay until dawn; skip when tamed.
  - Accept: at night most wild crows are perched/on the ground; they resume flights at day.
  - Verify: gametest with set time; manual.
  - Files: `CrowEntity.java`
- [x] **Task 7: Caw sounds**  (S; first find a public-domain/CC0 crow call and get user approval of the source and licence)
  - Ambient/hurt/death events in `ModSounds`, `sounds.json`, lang subtitles, override parrot sounds (keep mimicry).
  - Done: three clips (`caw1-3.ogg`) cut from the public-domain USGS American crow recording on Wikimedia Commons (File:Corvus_brachyrhynchos_call.ogg); hurt = caw1 at pitch 1.4, death = caw3 at pitch 0.7 via `sounds.json`. Parrot mob mimicry kept.
  - Accept: crows caw instead of chirp; subtitles present.
  - Verify: build; manual listen.
  - Files: `ModSounds.java`, `CrowEntity.java`, `sounds.json`, `en_us.json`, `.ogg` assets

### Checkpoint: Phase 2
- [ ] Build + gametests pass; manual day/night cycle check

## Phase 3: Scavenging (DROPPED: user chose cosmetic wildlife only)
- [ ] **Task 8: Wild crows pick up dropped items**  (M)
  - Whitelisted items (seeds, gold nuggets...); flies off and later drops them.
  - Accept: dropped whitelisted item near crow disappears into crow; no item duplication; hoppers/other mods unaffected.
  - Verify: gametest for pickup and for no-dupe; build.
- [ ] **Task 9: Tamed crow fetches items to owner**  (M)
  - Depends on Task 8. Tamed crow collects whitelisted drops and delivers to owner.
  - Verify: gametest; manual.

## Phase 4: Polish
- [x] **Task 10: Animation polish**  (S): take-off/landing now ease over ~4 ticks via a client-side `flight` blend (wings, body lean, tail, legs). Perch lean skipped: the sitting pose already settles the body.
- [x] **Task 11: Hand-painted texture** (user): paint over `crow_untextured.png`; replace `textures/entity/crow/crow.png` Done: the hand-painted 64x64 texture from crow_updated.bbmodel is now crow.png.
- [x] **Task 12: Housekeeping** (XS): renamed `DuckModelLayers` to `ModModelLayers` (holds both mobs, one file instead of two). Version stays 1.6.57: the whole crow branch is one feature release.

### Checkpoint: Complete
- [ ] All tasks done, `./gradlew build` passes, user review
