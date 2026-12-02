# Implementation Plan: Crow behaviour review

## Overview
The crow is currently a re-skinned `Parrot` (`CrowEntity extends Parrot`) with long cross-country flights, faster speeds, a custom model with flap-flap-glide flight and a sitting pose. This plan compares that against real crow behaviour and other Minecraft crow mods, and lists the gaps to close, smallest and most valuable first.

## Review: what a crow is (real life)
- **Social:** pairs/families in spring and summer, big flocks in autumn/winter; communal night roosts (safety from owls, information sharing).
- **Wary but bold:** shy of people in the wild, intelligent, recognises threats, mobs predators.
- **Opportunist omnivore:** scavenges, walks/struts on the ground foraging, caches (hides) surplus food and remembers where.
- **Mimics sounds** (corvids can imitate); loud "caw" calls.
- **Flight:** powerful, steady, deliberate wing beats; travels between roost and foraging grounds.

## Review: other mods
| Mod | Crow behaviour worth noting |
|---|---|
| Flock (Modrinth) | Crows spawn in Plains/Swamp and pick up (steal) items dropped nearby |
| Crow Buddy (Fabric) | Tameable crow, seed taming, right-click to toggle sitting, scavenges items like an Allay with a taste for shiny items |
| Animal Garden – Common Raven | Wanders, takes ground items, drops them off later (even into hoppers) |
| Alex's Mobs | Tameable crow/raven that carries small items for its owner |
| Atmospheric Fauna | Client-side ambient crows only (particles-style, no gameplay) |
| Fan suggestions (Minecraft feedback) | Wild crows flee players within ~5 blocks; tamed crows perch on shoulders/perches |

## Review: current state vs. reality
| Aspect | Today | Gap |
|---|---|---|
| Flight | Long flights, spread wings, flap-flap-glide | Done |
| Mimicry / jukebox dance / taming (seeds) / sit | Inherited from Parrot | Done (mimicry is realistic) |
| Sounds | Vanilla parrot sounds | **No caw** |
| Wild wariness | Ignores players | **Should flee** |
| Ground behaviour | Stands still between flights (wander goal removed) | **No foraging/strolling** |
| Flocks | Spawn group 1-3, no cohesion | **No flock behaviour** |
| Day/night | None | **No roosting** |
| Scavenging | None | Optional: **the signature crow trait in other mods** |
| Shoulder | Works mechanically but invisible (vanilla layer only draws parrots) | **Bug-like gap** |
| Spawning | No placement rules (can spawn on leaves/in air) | **Needs rules** |
| Texture | Generated placeholder | User to paint |

## Architecture decisions
- Keep extending `Parrot`: free flight, taming, sitting, mimicry, jukebox. Add behaviour as extra goals in `CrowEntity#registerGoals`, each small and self-contained.
- Reuse vanilla goals where they exist (`AvoidEntityGoal`, `WaterAvoidingRandomStrollGoal`, `FollowMobGoal`) before writing new ones.
- Wild-only behaviours (fleeing, item theft) check `!isTame()`; tamed crows keep parrot owner behaviour.
- Spawn rules via overriding `Mob#checkSpawnRules` in `CrowEntity` (no mixin needed).

## Task List
See `tasks/todo.md` (default task list target).

## Risks and mitigations
| Risk | Impact | Mitigation |
|---|---|---|
| Caw sound needs `.ogg` assets we don't have | Med | Needs user-supplied or CC0 audio; fall back to parrot sounds meanwhile |
| Custom shoulder layer needs access to player shoulder NBT in render (mixin-prone) | High | Fallback task: disallow shoulder perching for crows |
| Item scavenging interacts with other mods/hoppers/duping | Med | Optional phase, whitelist of items, gametest |
| Goal priority clashes with Parrot's FollowOwner/Sit goals | Med | Gametests for sit, follow, flee; priorities documented |
| Client can't be driven headless; visuals unverifiable by tests | Low | Manual check list per task in `runClient` |

## Decisions (answered)
1. Scavenging: **neither**. Phase 3 dropped.
2. Shoulder: **custom render layer** (large; mixin risk accepted).
3. Caw audio: **assistant to find a public-domain/CC0 sound**; user approves source and licence before it is added.
4. Crops: **cosmetic only**; crows never harm farms.
