package com.mousai.shadowjoinery.spatial

import com.mousai.shadowjoinery.core.GameState
import com.mousai.shadowjoinery.core.Levels

/**
 * Codex side-window content: the second spatial window next to the
 * courtyard. It lists every chapter and shadow, marks lit/active ones,
 * shows the active shadow's alignment progress, and lets the player tap a
 * shadow in an unlocked chapter to make it active. The 2D preview renders
 * the same lines so the multi-window split is visible before the in-headset
 * binding lands.
 */
object Codex {

    data class ChapterSection(
        val title: String,
        val unlocked: Boolean,
        val litCount: Int,
        val totalCount: Int,
        val rows: List<SpatialLayout.CodexEntry>,
    )

    fun sections(state: GameState): List<ChapterSection> =
        Levels.chapters.map { chapter ->
            ChapterSection(
                title = chapter.title,
                unlocked = state.isChapterUnlocked(chapter),
                litCount = state.chapterProgress(chapter),
                totalCount = chapter.shadows.size,
                rows = SpatialLayout.codexEntries(state)
                    .filter { it.chapterTitle == chapter.title },
            )
        }

    /** One-line status for the codex header / preview HUD. */
    fun summaryLine(state: GameState): String =
        "Codex: lit ${state.litShadowIds.size}/${Levels.allShadows.size} shadows · " +
            "active ${state.activeShadow.building.name} " +
            "(${(state.activeScore * 100).toInt()}% aligned)"
}
