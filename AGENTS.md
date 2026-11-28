# AGENTS.md

Guidance for AI coding agents (Codex etc.) working on this Fabric mod for **Minecraft 26.3**.

## Project facts

- Loader: Fabric (Fabric Loader `0.20.1`, Fabric Develop recommendation at update time)
- Minecraft: 26.3 (unobfuscated, Mojang names)
- Java: **25** (Gradle and Loom both need it to run)
- Build: Gradle 9.x via the wrapper (`./gradlew`), Fabric Loom **no-remap** plugin
- Read `gradle.properties` first. It is the source of truth for `minecraft_version`, `loader_version`, `fabric_api_version`, and `mod_version`.

## Rules for 26.x (do not use 1.21.x habits)

1. **No mappings.** 26.x ships deobfuscated. Do not add a `mappings` block, Yarn, or `mappings_channel` overrides. Use official Mojang names as they appear in the game jar.
2. **Loom plugin id is `net.fabricmc.fabric-loom`**, not `fabric-loom`. Do not switch it.
3. **No remapping configurations.** Use `implementation` / `compileOnly` / `runtimeOnly`, not `modImplementation` / `modApi` / `include` patterns from older Loom. If unsure, check the Fabric docs for the current no-remap setup.
4. **Java 25 everywhere.** `options.release = 25`, mixin compatibility level `JAVA_25`, and `fabric.mod.json` depends on `"java": ">=25"`.
5. **Do not copy code from 1.21.x examples or old tutorials.** Class names, registries, and rendering APIs changed. Verify against the actual 26.3 jar or the current Fabric docs before using any API.
6. **Do not guess version pins.** Fabric API, Loader, and Loom versions are per Minecraft version. Check the [Fabric develop page](https://fabricmc.net/develop/) and Modrinth for Fabric API before changing pins. The current 26.3 recommendations are Loader `0.20.1`, Fabric API `0.166.0+26.3`, and Loom `1.19-SNAPSHOT`; keep `gradle.properties` as the project source of truth.
7. 26.3 may track snapshot changes. If a build breaks after a version bump, check the Fabric API changelog before rewriting code.

## Commands

```bash
./gradlew build            # compile, test, and produce the jar in build/libs
./gradlew runClient        # launch a dev client
./gradlew runServer        # launch a dev server
./gradlew test             # unit tests
./gradlew runGametest      # Fabric game tests, if configured
./gradlew --refresh-dependencies build   # when dependency resolution looks stale
```

Run `./gradlew build` after every non-trivial change and fix errors before finishing. If `runClient` is not possible in your environment, say so instead of claiming it works.

## Project layout

```
src/main/java/<package>/          common code (both sides)
src/client/java/<package>/        client-only code (split source sets)
src/main/resources/
  fabric.mod.json                 mod metadata and entrypoints
  <modid>.mixins.json             mixin config
  assets/<modid>/                 models, blockstates, textures, lang
  data/<modid>/                   recipes, loot tables, tags, worldgen
gradle.properties                 version pins and mod properties
```

- Keep client-only classes in `src/client`. Never reference client classes from common code.
- Entrypoints are declared in `fabric.mod.json`: `main` (`ModInitializer`), `client` (`ClientModInitializer`), `fabric-datagen` if used.

## Coding conventions

- Register everything (blocks, items, entities, etc.) during mod initialization using the current 26.3 registry APIs. Check how the game itself registers an equivalent object.
- Every registered block or item needs matching JSON assets (blockstate, model, item definition, lang entry, loot table where relevant). Add them in the same change as the Java.
- Prefer Fabric API events over mixins. Use a mixin only when no event exists, keep it minimal, and prefer injecting over overwriting.
- Mixin classes live in a `mixin` package and are listed in `<modid>.mixins.json`. Use the `client` array for client-only mixins.
- Use `Identifier` with the mod namespace for all IDs. Keep the mod ID lowercase with underscores.
- Do not use reflection or access internals when an access widener or public API will do.
- Log with SLF4J (`LoggerFactory.getLogger(MOD_ID)`), never `System.out`.

## Versioning and releases

- Mod version format: `{mod_version}+{mc_version}`, for example `1.2.0+26.3`.
- For every major code or gameplay change (a new feature, user-visible behavior change, or substantial fix), increment the patch number in `gradle.properties` by one, for example `1.6.34` to `1.6.35`. Keep the Minecraft version suffix unchanged. Documentation-only changes and internal refactors do not require a version bump.
- Add an entry to `CHANGELOG.md` for every repository change, including internal refactors and documentation-only changes. Put versioned work under a header matching `gradle.properties` (`{version}+{minecraft_version}`); reserve `Unreleased` for changes not yet assigned a version.
- Never commit tokens. Publishing credentials (Modrinth, CurseForge) come from environment variables or CI secrets.

## Before you finish a task

- [ ] `CHANGELOG.md` has an entry for every change in this task
- [ ] `gradle.properties` version is incremented for any major code or gameplay change
- [ ] `./gradlew build` passes
- [ ] New blocks/items have all JSON assets and lang entries
- [ ] No 1.21.x-only APIs, no `mappings` block, no `modImplementation`
- [ ] `fabric.mod.json` and mixin config updated if you added entrypoints or mixins
- [ ] Anything you could not test is stated plainly in your summary

## Git
- Create a new branch before starting each task, named `type/short-description` (for example, `feat/smooth-stone-variants`).
- Conventional commits: `feat:`, `fix:`, `chore:`, `docs:`. Branch: `type/short-description`.
- One PR per change. In the PR description say what changed and how you tested it.

## Do not

- Change Minecraft, Loom, Gradle, or Java versions unless asked.
- Edit generated files, `build/`, `.gradle/`, or `run/`.
- Add dependencies without saying why.
- Invent API names. If you cannot confirm a class or method exists in 26.3, say so and look it up.
