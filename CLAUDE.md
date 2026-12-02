# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

`AGENTS.md` holds the project rules (Minecraft 26.3 / no mappings / Java 25 / no-remap Loom, versioning, changelog, commit conventions, "before you finish" checklist). Read it first; it is not repeated here.

## Commands

```bash
./gradlew build                 # compile, gametests, verifyGeneratedResources, jars in build/libs (CI runs this)
./gradlew runClient             # dev client
./gradlew runDatagen            # regenerate src/main/generated (providers in src/client/.../datagen)
./gradlew runGameTest           # Fabric gametests only (src/gametest, mod id red_woods_test)
```

Gametests are a separate source set (`src/gametest`); there is no unit-test source set. Single gametest: filter inside `RedWoodsGameTests` (no Gradle filter flag is configured).

## Architecture

- **Source sets** (`loom.splitEnvironmentSourceSets()`): `main` (common), `client` (renderers, models, **and all datagen**), `gametest`. Common code must never reference client classes.
- **Generated resources are checked in** at `src/main/generated` and packaged with the jar. After adding/changing blocks, items, recipes, tags or loot, run datagen and commit the output. `verifyGeneratedResources` (part of `check`) fails the build if generated files aren't packaged or if generated vanilla `assets/minecraft/{blockstates,models}` leak into the jar (those are excluded on purpose). Hand-written assets live in `src/main/resources`.
- **Registration** is split across `Mod*` classes in `redllamaaa.red_woods` (`ModBlocks`, `ModWoods`, `ModEntities`, `ModSounds`, `ModFoods`, ...), all invoked in order from `Red_woods.onInitialize()`. New registries must be hooked in there.
- **`WoodFamily`** registers a whole wood type (log, planks, stairs, doors, signs, boats, shelves, bookshelf, etc.) from a name via `WoodFamily.create(name)` and keeps a static list of families. `ModWoods` creates the families (`willow`, `fever`) plus their one-off blocks. Datagen providers iterate these families/lists, so adding a wood type usually means one `create` call plus lang/texture assets rather than per-block datagen edits.
- **Vanilla-variant blocks** (stairs/slabs/walls/fences made from vanilla materials) are registered through `ModBlocks.register*Variant(s)` helpers called from `Red_woods`, and flammability is registered directly with Fabric's registry.
- **Datagen** entry is `Red_woodsDataGenerator` in `src/client`, with one provider per concern under `client/datagen` (model, loot, recipe, block/item tags, barrels, lecterns, beehives).
- **Entities**: `DuckEntity` (`entity/`) is a custom `Animal` with its renderer/models/layers in `src/client/.../client/model`. Registered in `ModEntities`; drops come from loot tables under `data/red_woods/loot_table`.
- **Structures**: willow/fever trees are placed from structure NBT (`data/red_woods/structure`) by `StructureSaplingBlock`, not feature JSON.
- Mixins are in `redllamaaa.red_woods.mixin`, configured in `red_woods.mixins.json`.

## Repo notes

- `.agents/skills/` has local skills (`minecraft-modding`, `minecraft-world-generation`).
- CI (`.github/workflows/build.yml`) just runs `./gradlew build` on JDK 25; `sync-wiki.yml` syncs the wiki.
- `run/`, `build/`, `.gradle/` are not to be edited.

## Code navigation

Always use the Graphify MCP tools (`mcp__36bcee6a-…__graphify_find`, `graphify_callers`, `graphify_node`, `graphify_impact`, `graphify_tests_for`, `graphify_file_neighbors`, `query_graph`) for code structure questions (definitions, callers, impact, tests) before falling back to grep. They are deferred: load them with ToolSearch first. If a result's `commitSha` differs from `git rev-parse HEAD`, read the current file instead. Use grep only for literal strings, config values and unindexed files.

## Subagents
- Delegate code review to `code-reviewer` after any code change.
- Delegate test runs to `test-runner` so verbose output stays out of the main context.
- Don't delegate small, targeted edits.
