# Design notes — Shadow Joinery · 合影成庭 (Spatial)

## One-line pitch

Drag a lamp around a floating courtyard in your room; when each building's
shadow lands exactly on its target outline, that wing of the courtyard lights
up. Twelve shadows, four chapters, one fully lit courtyard.

## Why spatial

The core verb — moving a light source in three-dimensional space and reading
the shadow it throws — is native to XR. On a flat screen it is a slider; in a
headset it is reaching out, taking the lamp, and walking its light around the
model. The design leans on the three spatial ingredients the PICO Space
Program rewards:

- **Passthrough**: the courtyard is a physical-feeling model on your table,
  not a room you are teleported into. Your real room stays visible.
- **Multi-window**: courtyard centre stage; codex window to the right with
  chapter progress, the active outline, and hints. Glancing sideways beats
  menu-diving mid-puzzle.
- **Hand/ray input**: grab the lamp with a ray (simulator-safe) or hand
  (in-headset), drag, release. Sliders remain as a precision fallback.

## Core loop

1. A chapter opens: three buildings, three faint target outlines.
2. The player drags the lamp. Shadows slide and stretch in real time; the
   target outline brightens as alignment improves (the score in
   `ShadowAlignment.kt` drives the glow).
3. At lock threshold the shadow snaps in, the building lights, a chime
   sounds, and the next shadow activates.
4. Lighting all three shadows completes the chapter and unlocks the next.
5. Twelve lit shadows = the whole courtyard glowing over passthrough.

## Chapters

| # | Chapter | Shadows |
|---|---------|---------|
| 1 | Gate of First Light | Courtyard Gate, Screen Wall, Old Well |
| 2 | Hall of Quiet Bells | Main Hall, Bell Frame, Drum Frame |
| 3 | Pavilion of Rain | Rain Pavilion, Stone Bridge, Old Pine |
| 4 | Tower of the Last Ember | Ember Tower, Library Wing, Ancestral Hall |

Difficulty ramps through building height (taller buildings need a higher
lamp and throw longer, touchier shadows) and through solution positions that
move farther from the lamp's start.

## Technical shape

- **Pure-Kotlin core** (`core/`): shadow projection by similar triangles,
  Gaussian alignment scoring, level data, immutable progression state. No
  Android dependencies; unit-tested on the JVM. Levels are authored by
  solution lamp position and the target outline is derived, so every level
  is solvable by construction — the tests prove it for all twelve.
- **Spatial layout model** (`spatial/`): platform-neutral window placement
  (distance/azimuth/elevation/size in metres and degrees) plus codex
  contents derived from game state.
- **PICO Spatial SDK shell** (`platform/` + `ui/`): `SpatialApplication`
  calls `launch(::mainApp)`, declaring the courtyard
  `DefaultWindowContainer` and the codex `WindowContainer`;
  `LaunchActivity` extends `SpatialLaunchActivity`. Both windows render
  the shared game state with PICO design components and drive the same
  core (lamp sliders/nudges, lock, codex selection). Translating the
  layout model's metre/degree anchors into SDK placement comes with the
  3D scene.

## Roadmap to submission (deadline 2027-02-02)

1. ✅ Core logic, level data, tests, layout model
2. ✅ Spatial SDK windows: courtyard + codex WindowContainers in code
   (emulator run still pending — macOS/Windows host)
3. Spatial SDK scene: passthrough Stage, 3D courtyard, ray-drag lamp
4. 3D courtyard models, real shadow rendering matched to core maths, sound
5. Polish: chapter-complete lighting sequence, hints, comfort options
6. APK release, demo video (simulator capture incl. agentic build workflow),
   Devpost submission — Android track + Best Use of Agentic Workflow

## Agentic workflow note

This project is being built with an AI coding agent (design, Kotlin core,
tests, repository, and later the simulator build loop via the PICO CLI),
which is also its entry for the Best Use of Agentic Workflow category. The
demo video will show the agent-driven build process alongside gameplay.
