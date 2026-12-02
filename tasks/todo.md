# Tasks: duck behaviour

## Task 1: Gametest for surface floating (regression for 1.6.60)
**Description:** Lock in the sinking fix with a gametest.
**Acceptance criteria:**
- [x] Duck spawned submerged in a water column rises and settles near the surface
- [x] Duck pushed down again re-surfaces
**Verification:** `./gradlew runGameTest`, `./gradlew build`
**Dependencies:** None
**Files:** `src/gametest/java/.../RedWoodsGameTests.java`
**Scope:** Small

## Task 2: Faster swimming
**Description:** Give ducks full water speed via `WATER_MOVEMENT_EFFICIENCY` in `createAttributes()`.
**Acceptance criteria:**
- [x] Attribute confirmed to exist in the 26.3 jar
- [x] Duck has water movement efficiency 1.0 vs a default Animal below 1.0 (gametest asserts the attribute; displacement comparison was not robust)
**Verification:** gametest + `./gradlew build`; manual: duck paddles across a pond
**Dependencies:** Task 1
**Files:** `DuckEntity.java`, gametests
**Scope:** Small

### Checkpoint: after Tasks 1-2
- [ ] Build + gametests pass, ducks float and swim in `runClient`

## Task 3: Stronger water preference
**Description:** Make `SeekWaterGoal` run before `RandomStrollGoal` and trigger more often when water is within range; stay put on water instead of strolling out.
**Acceptance criteria:**
- [ ] Duck on land with water within 10 blocks reaches water within a bounded number of ticks (gametest)
- [ ] Duck in water does not immediately leave it
**Verification:** gametest + `./gradlew build`; manual observation
**Dependencies:** Task 2
**Files:** `DuckEntity.java`, gametests
**Scope:** Small

## Task 4: Release housekeeping
**Description:** Bump patch version, add CHANGELOG entry (per AGENTS.md).
**Acceptance criteria:**
- [ ] `gradle.properties` version incremented, `CHANGELOG.md` entry under the matching header
**Verification:** `./gradlew build`
**Dependencies:** Tasks 1-3
**Files:** `gradle.properties`, `CHANGELOG.md`
**Scope:** XS
