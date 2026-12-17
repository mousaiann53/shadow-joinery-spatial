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
 * so the arrangement logic is testable now; the PICO Spatial SDK binding
 * will translate [SpatialWindow] values into SDK window anchors.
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
                    shadowName = shadow.building.name,
                    lit = shadow.building.id in state.litShadowIds,
                    active = shadow.building.id == state.activeShadowId,
                    hint = shadow.hint,
                )
            }
        }
}
