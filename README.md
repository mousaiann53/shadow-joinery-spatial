# Shadow Joinery · 合影成庭 — Spatial

A brand-new spatial puzzle game built from scratch for the **PICO Space Program**
(Android track). A floating courtyard hangs in your room over passthrough. You
drag a lamp with ray/hand input; the buildings cast long shadows across the
courtyard wall and floor. When a shadow settles exactly onto its target
outline, that part of the courtyard lights up. Align all twelve shadows across
four chapters and the whole courtyard glows.

This is an entirely new work created during the PICO Space Program competition
period, designed around spatial interaction from the ground up.

## Gameplay

- **Drag the lamp.** Point a ray (or your hand) at the lamp and move it around
  the courtyard. Every building's shadow slides and stretches in real time.
- **Match the outline.** Each level shows a faint target outline on the wall or
  floor. The closer the cast shadow sits to the outline, the brighter the
  outline burns — full alignment locks the shadow in and lights the chapter.
- **Four chapters, twelve shadows.** Each chapter is a small cluster of
  courtyard buildings (gate, hall, pavilion, bridge, tower…); three shadows
  per chapter, each with its own target outline and lamp sweet spot.
- **Fine control fallback.** If hand tracking is unsteady in the simulator,
  the lamp can also be nudged with on-screen sliders, so every level stays
  completable with ray input alone.

## Spatial features

- **Passthrough background** — the courtyard model floats in the player's
  real room instead of a closed virtual scene.
- **Multi-window layout** — the courtyard occupies the central window; a side
  window carries the chapter/codex view (which shadows are lit, target
  outlines, hints). See `spatial/SpatialLayout.kt` for the window model.
- **Ray-drag lamp input** — the core verb is moving a light source in space
  and watching shadows respond, an interaction that only makes sense in XR.

## Tech

- **Kotlin / Android**, targeting the **PICO Spatial SDK** on PICO OS.
- Pure-Kotlin game core (`core/` package) with no Android dependencies:
  shadow projection, alignment scoring, level data, and chapter progression.
  The core is unit-tested on the JVM.
- Additional category: **Best Use of Agentic Workflow** — the game is being
  built with an AI coding agent driving the PICO CLI/simulator loop.

## Status

Early development, simulator-first. What exists today:

- ✅ Shadow projection + alignment scoring core, with unit tests
  (`ShadowAlignment.kt`, `ShadowAlignmentTest.kt`)
- ✅ Level data for all 4 chapters / 12 shadows (`Levels.kt`)
- ✅ Chapter progression state machine (`GameState.kt`)
- ✅ Multi-window layout model (`SpatialLayout.kt`)
- ✅ Android app skeleton (`MainActivity`) rendering a 2D courtyard preview
  with a draggable lamp, driven by the same core logic
- 🚧 PICO Spatial SDK integration (passthrough + spatial windows in-headset)
- 🚧 3D courtyard models, lighting, sound

No APK has been published yet; the first simulator build is the next milestone.

## Build & run

Requirements: Android Studio (or the PICO CLI toolchain) with JDK 17.

```bash
./gradlew :app:assembleDebug      # build the Android app
./gradlew :app:testDebugUnitTest  # run the core-logic unit tests
```

The core logic in `app/src/main/java/com/mousai/shadowjoinery/core/` has no
Android dependencies and can also be compiled and tested with plain `kotlinc`.

## Project layout

```
app/src/main/java/com/mousai/shadowjoinery/
  MainActivity.kt          Android entry point, 2D courtyard preview
  core/
    ShadowAlignment.kt     lamp -> shadow projection, alignment scoring
    Levels.kt              4 chapters, 12 shadows, target outlines
    GameState.kt           chapter/shadow progression
  spatial/
    SpatialLayout.kt       passthrough + multi-window layout model
app/src/test/java/com/mousai/shadowjoinery/
  ShadowAlignmentTest.kt   unit tests for the core logic
docs/DESIGN.md             design notes
```

## License

MIT — see [LICENSE](LICENSE).
