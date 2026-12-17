package com.mousai.shadowjoinery.core

/**
 * Progression state: which shadows are lit, which chapter is open, and how
 * the lamp is currently placed. Immutable — every interaction returns a new
 * state, which keeps the spatial scene and the 2D preview in sync by simply
 * re-rendering from the latest value.
 */
data class GameState(
    val litShadowIds: Set<String> = emptySet(),
    val currentChapter: Int = 1,
    val activeShadowId: String = Levels.chapters.first().shadows.first().building.id,
    val lamp: Lamp = Levels.chapters.first().shadows.first().lampStart,
) {
    /** The shadow the player is currently trying to align. */
    val activeShadow: ShadowLevel
        get() = Levels.allShadows.first { it.building.id == activeShadowId }

    /** Live alignment score for the active shadow, 0..1. */
    val activeScore: Double
        get() = alignmentScore(lamp, activeShadow.building)

    val isCourtyardComplete: Boolean
        get() = litShadowIds.size == Levels.allShadows.size

    fun chapterProgress(chapter: Chapter): Int =
        chapter.shadows.count { it.building.id in litShadowIds }

    fun isChapterComplete(chapter: Chapter): Boolean =
        chapterProgress(chapter) == chapter.shadows.size

    /** Chapters unlock in order: chapter N opens once N-1 is fully lit. */
    fun isChapterUnlocked(chapter: Chapter): Boolean =
        chapter.index == 1 ||
            isChapterComplete(Levels.chapter(chapter.index - 1))

    /**
     * Move the lamp (ray drag in-headset, touch drag in the 2D preview).
     * The lamp is clamped to the courtyard bounds so a wild drag cannot
     * throw it out of the play space.
     */
    fun moveLampTo(position: Vec2, height: Double = lamp.height): GameState = copy(
        lamp = Lamp(
            position = Vec2(
                clamp(position.x, -LAMP_BOUND, LAMP_BOUND),
                clamp(position.z, -LAMP_BOUND, LAMP_BOUND),
            ),
            height = clamp(height, LAMP_MIN_HEIGHT, LAMP_MAX_HEIGHT),
        ),
    )

    /**
     * Try to lock the active shadow at the current lamp position.
     * Returns the updated state and whether the shadow lit. On success the
     * next unlit shadow in the chapter (or the next chapter's first shadow)
     * becomes active and the lamp resets to that shadow's start position.
     */
    fun attemptLock(): Pair<GameState, Boolean> {
        if (!isAligned(lamp, activeShadow.building)) return this to false
        val lit = litShadowIds + activeShadowId
        val next = Levels.allShadows.firstOrNull { it.building.id !in lit }
        val advanced = if (next == null) {
            copy(litShadowIds = lit)
        } else {
            copy(
                litShadowIds = lit,
                currentChapter = Levels.chapters
                    .first { chapter -> chapter.shadows.any { it.building.id == next.building.id } }
                    .index,
                activeShadowId = next.building.id,
                lamp = next.lampStart,
            )
        }
        return advanced to true
    }

    /** Select a shadow directly (codex window tap), if its chapter is open. */
    fun selectShadow(shadowId: String): GameState {
        val chapter = Levels.chapters.firstOrNull { candidate ->
            candidate.shadows.any { it.building.id == shadowId }
        } ?: return this
        if (!isChapterUnlocked(chapter)) return this
        val shadow = chapter.shadows.first { it.building.id == shadowId }
        return copy(
            currentChapter = chapter.index,
            activeShadowId = shadowId,
            lamp = shadow.lampStart,
        )
    }
}
