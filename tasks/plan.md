# Implementation Plan: Duck swimming and land/water preference

## Overview
Ducks (`entity/DuckEntity.java`) currently bob at the surface (fixed in 1.6.60), but swim at the same speed as on land, hop via `FloatGoal`, and only rarely seek water (`SeekWaterGoal` is priority 6, below `RandomStrollGoal` at 5, and fires 1% of ticks). Goal: ducks swim well and prefer staying near water.

## Architecture Decisions
- All changes stay in `DuckEntity` (+ one gametest file). No new classes, no mixins.
- Water speed via the vanilla `Attributes.WATER_MOVEMENT_EFFICIENCY` attribute, not custom velocity code (verify it exists in the 26.3 jar first).
- Reorder/retune existing goals before adding new ones.
- Tasks tracked in `tasks/todo.md`.

## Task List
See `tasks/todo.md`.

## Risks and Mitigations
| Risk | Impact | Mitigation |
|------|--------|------------|
| Attribute name/API differs in 26.3 | Med | Check the game jar before coding (AGENTS.md rule); fall back to scaling velocity in `tick()` |
| Bob code in `tick()` fights goal movement | Med | Only touches Y velocity; gametest asserts duck stays at the surface while moving |
| Gametest can't observe pathing reliably | Low | Assert on goal state / position over N ticks, not exact paths |

## Open Questions
- Should ducks return to water only at dusk/night, or any time? (Plan assumes any time, tunable constant.)
