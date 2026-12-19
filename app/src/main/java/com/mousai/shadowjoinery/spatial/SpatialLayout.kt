package com.mousai.shadowjoinery.spatial

import com.mousai.shadowjoinery.core.GameState
import com.mousai.shadowjoinery.core.Levels

/**
 * Multi-window layout model for the spatial scene.
 *
 * The game presents two spatial windows over a passthrough background:
 *
 *  - [WindowRole.COURTYARD]: the central window holding the floating
 *    courtyard model, the draggable lamp, and the cast shadows.
 *  - [WindowRole.CODEX]: a side window listing chapters and shadows, which
 *    ones are lit, the active target outline, and hints.
 *
 * This file models the layout in platform-neutral terms (metres, degrees)
 * so the arrangement logic is testable. The PICO Spatial SDK binding in
 * `platform/SpatialApplication.kt` declares the two windows with the SDK
 * DSL (DefaultWindowContainer for the courtyard, WindowContainer id
 * "codex" for the codex); translating these metre/degree anchors into
 * SDK placement is still to come with the 3D scene.
 */

/** Role of a spatial window in the scene. */
enum class WindowRole { COURTYARD, CODEX }

/**
 * One spatial window: where it floats relative to the player and how big it
 * is. Distances/angles are in metres/degrees from the player's head pose at
 * scene start; the SDK re-anchors them as the player moves.
 */
data class SpatialWindow(
    val role: WindowRole,
    val distanceMetres: Double,
    val azimuthDegrees: Double,
    val elevationDegrees: Double,
    val widthMetres: Double,
    val heightMetres: Double,
) {
    init {
        require(distanceMetres > 0.0) { "window distance must be positive" }
        require(widthMetres > 0.0 && heightMetres > 0.0) { "window size must be positive" }
    }
}

/** The full scene arrangement: passthrough plus the two windows. */
data class SceneLayout(
    val passthroughEnabled: Boolean,
    val windows: List<SpatialWindow>,
) {
    fun window(role: WindowRole): SpatialWindow = windows.first { it.role == role }
}

object SpatialLayout {

    /**
     * Default arrangement: courtyard centred at arm's-plus length so the
     * whole model and its shadows fit the field of view, codex angled in
     * from the right where a glance (not a head turn) reaches it.
     */
    fun defaultLayout(): SceneLayout = SceneLayout(
        passthroughEnabled = true,
        windows = listOf(
            SpatialWindow(
                role = WindowRole.COURTYARD,
                distanceMetres = 1.6,
                azimuthDegrees = 0.0,
                elevationDegrees = -8.0,
                widthMetres = 1.5,
                heightMetres = 1.1,
            ),
            SpatialWindow(
                role = WindowRole.CODEX,
                distanceMetres = 1.4,
                azimuthDegrees = 38.0,
                elevationDegrees = -4.0,
                widthMetres = 0.55,
                heightMetres = 0.8,
            ),
        ),
    )

    /** One codex row: what the side window shows for a single shadow. */
    data class CodexEntry(
        val chapterTitle: String,
        val shadowId: String,
        val shadowName: String,
        val lit: Boolean,
        val active: Boolean,
        val hint: String,
    )

    /** Codex contents derived from the current game state. */
    fun codexEntries(state: GameState): List<CodexEntry> =
        Levels.chapters.flatMap { chapter ->
            chapter.shadows.map { shadow ->
                CodexEntry(
                    chapterTitle = chapter.title,
                    shadowId = shadow.building.id,
                    shadowName = shadow.building.name,
                    lit = shadow.building.id in state.litShadowIds,
                    active = shadow.building.id == state.activeShadowId,
                    hint = shadow.hint,
                )
            }
        }
}

/**
 * Passthrough background window: the real room shows through behind the
 * floating courtyard. In-headset this maps to a PICO Spatial SDK mixed
 * stage with passthrough enabled; the courtyard and codex windows anchor
 * inside it. [opacity] is how much virtual tint sits over the room feed —
 * kept low so the player's own walls/floor read as the shadow surface.
 */
data class PassthroughBackground(
    val enabled: Boolean = true,
    val opacity: Double = 0.15,
    val roomScale: Boolean = true,
) {
    init { require(opacity in 0.0..1.0) { "passthrough opacity must be 0..1" } }
}

/** Input source currently moving the lamp. */
enum class LampInput { RAY_DRAG, HAND_DRAG, SLIDER_FINE_CONTROL }

/**
 * Ray/hand lamp dragging: the player points a controller ray (or pinches
 * with hand tracking) at the lamp and drags it around the courtyard.
 * [grab] starts a drag only when the ray hit lands near the lamp;
 * [dragTo] converts the ray's courtyard-plane hit into a lamp move through
 * the same clamped [GameState.moveLampTo] the 2D preview uses, so shadow
 * alignment scoring is identical in-headset and on the flat preview.
 */
class RayDragLampController(private val grabRadiusMetres: Double = 0.8) {
    var activeInput: LampInput? = null
        private set

    fun grab(state: GameState, rayHit: com.mousai.shadowjoinery.core.Vec2, input: LampInput): Boolean {
        if (input == LampInput.SLIDER_FINE_CONTROL) return false
        val grabbed = rayHit.distanceTo(state.lamp.position) <= grabRadiusMetres
        activeInput = if (grabbed) input else null
        return grabbed
    }

    fun dragTo(state: GameState, rayHit: com.mousai.shadowjoinery.core.Vec2): GameState =
        if (activeInput == null) state else state.moveLampTo(rayHit)

    fun release() { activeInput = null }
}

/**
 * Slider fine-control fallback for the simulator: when hand tracking or
 * ray input is unsteady, two sliders nudge the lamp in small steps along
 * the courtyard X/Z axes. [nudge] applies one slider step; [setFromSliders]
 * maps absolute slider positions (0..1) onto the lamp bounds.
 */
object SliderFineControl {
    const val STEP_METRES = 0.05

    fun nudge(state: GameState, dxSteps: Int, dzSteps: Int): GameState =
        state.moveLampTo(
            com.mousai.shadowjoinery.core.Vec2(
                state.lamp.position.x + dxSteps * STEP_METRES,
                state.lamp.position.z + dzSteps * STEP_METRES,
            ),
        )

    fun setFromSliders(state: GameState, xFraction: Double, zFraction: Double): GameState {
        val bound = com.mousai.shadowjoinery.core.LAMP_BOUND
        return state.moveLampTo(
            com.mousai.shadowjoinery.core.Vec2(
                (xFraction.coerceIn(0.0, 1.0) * 2 - 1) * bound,
                (zFraction.coerceIn(0.0, 1.0) * 2 - 1) * bound,
            ),
        )
    }
}
