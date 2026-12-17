package com.mousai.shadowjoinery.core

/**
 * Level data: 4 chapters, 3 shadows each, 12 shadows total.
 *
 * Each shadow is authored by placing the building and choosing the lamp
 * position that solves it; the target outline is then derived with
 * [castShadow]. Authoring this way guarantees every shipped level is
 * actually solvable — the unit tests verify that the solving lamp scores
 * above [LOCK_THRESHOLD] for all twelve shadows, and that the lamp's
 * starting position does not.
 */

/** One playable shadow: a building plus where the lamp starts and solves. */
data class ShadowLevel(
    val building: Building,
    val lampStart: Lamp,
    val solutionLamp: Lamp,
    val hint: String,
)

/** A chapter: three shadows that together light one wing of the courtyard. */
data class Chapter(
    val index: Int,
    val title: String,
    val shadows: List<ShadowLevel>,
) {
    init {
        require(shadows.size == SHADOWS_PER_CHAPTER) {
            "chapter $index must have $SHADOWS_PER_CHAPTER shadows, has ${shadows.size}"
        }
    }
}

const val SHADOWS_PER_CHAPTER = 3
const val CHAPTER_COUNT = 4

/** Courtyard bounds the lamp can be dragged within, metres from centre. */
const val LAMP_BOUND = 6.0
const val LAMP_MIN_HEIGHT = 1.2
const val LAMP_MAX_HEIGHT = 5.0

private fun shadow(
    id: String,
    name: String,
    position: Vec2,
    height: Double,
    outline: List<Vec2>,
    lampStart: Lamp,
    solutionLamp: Lamp,
    hint: String,
): ShadowLevel {
    require(solutionLamp.height > height) {
        "$id: solution lamp must be above the roof"
    }
    val draft = Building(id, name, position, height, outline, outline)
    val target = castShadow(solutionLamp, draft)
    return ShadowLevel(
        building = draft.copy(target = target),
        lampStart = lampStart,
        solutionLamp = solutionLamp,
        hint = hint,
    )
}

private fun rect(halfWidth: Double, halfDepth: Double): List<Vec2> = outlineOf(
    -halfWidth to -halfDepth,
    halfWidth to -halfDepth,
    halfWidth to halfDepth,
    -halfWidth to halfDepth,
)

private fun roofline(halfWidth: Double, halfDepth: Double): List<Vec2> = outlineOf(
    -halfWidth to 0.0,
    -halfWidth * 0.55 to -halfDepth,
    halfWidth * 0.55 to -halfDepth,
    halfWidth to 0.0,
    halfWidth * 0.55 to halfDepth,
    -halfWidth * 0.55 to halfDepth,
)

object Levels {

    val chapters: List<Chapter> = listOf(
        Chapter(
            index = 1,
            title = "Gate of First Light",
            shadows = listOf(
                shadow(
                    id = "gate",
                    name = "Courtyard Gate",
                    position = Vec2(0.0, -3.2),
                    height = 1.6,
                    outline = rect(0.9, 0.35),
                    lampStart = Lamp(Vec2(-3.5, -3.5), 3.0),
                    solutionLamp = Lamp(Vec2(1.8, -4.6), 3.2),
                    hint = "Bring the lamp behind the gate, a little to the east.",
                ),
                shadow(
                    id = "screen-wall",
                    name = "Screen Wall",
                    position = Vec2(-2.6, -1.4),
                    height = 1.3,
                    outline = rect(0.25, 1.0),
                    lampStart = Lamp(Vec2(3.0, 2.0), 2.6),
                    solutionLamp = Lamp(Vec2(-4.4, -0.6), 2.8),
                    hint = "The screen wall wants its shadow thrown east, across the stones.",
                ),
                shadow(
                    id = "well",
                    name = "Old Well",
                    position = Vec2(2.4, -0.8),
                    height = 0.9,
                    outline = rect(0.45, 0.45),
                    lampStart = Lamp(Vec2(-2.0, 3.0), 2.2),
                    solutionLamp = Lamp(Vec2(3.6, -2.4), 2.4),
                    hint = "Low building, long shadow: keep the lamp low and close.",
                ),
            ),
        ),
        Chapter(
            index = 2,
            title = "Hall of Quiet Bells",
            shadows = listOf(
                shadow(
                    id = "main-hall",
                    name = "Main Hall",
                    position = Vec2(0.0, 0.6),
                    height = 2.4,
                    outline = roofline(1.6, 0.8),
                    lampStart = Lamp(Vec2(4.5, 4.5), 4.2),
                    solutionLamp = Lamp(Vec2(-2.8, -1.8), 4.0),
                    hint = "The hall is tall — the lamp must climb above its ridge.",
                ),
                shadow(
                    id = "bell-frame",
                    name = "Bell Frame",
                    position = Vec2(-3.0, 1.6),
                    height = 1.9,
                    outline = rect(0.5, 0.5),
                    lampStart = Lamp(Vec2(2.5, -3.0), 3.4),
                    solutionLamp = Lamp(Vec2(-4.6, 3.2), 3.6),
                    hint = "Throw the bell's shadow toward the hall steps.",
                ),
                shadow(
                    id = "drum-frame",
                    name = "Drum Frame",
                    position = Vec2(3.0, 1.6),
                    height = 1.9,
                    outline = rect(0.5, 0.5),
                    lampStart = Lamp(Vec2(-2.5, -3.0), 3.4),
                    solutionLamp = Lamp(Vec2(4.6, 3.2), 3.6),
                    hint = "Mirror of the bell: lamp to the south-east corner.",
                ),
            ),
        ),
        Chapter(
            index = 3,
            title = "Pavilion of Rain",
            shadows = listOf(
                shadow(
                    id = "pavilion",
                    name = "Rain Pavilion",
                    position = Vec2(-1.8, 3.0),
                    height = 2.0,
                    outline = roofline(0.9, 0.9),
                    lampStart = Lamp(Vec2(3.5, -2.5), 3.8),
                    solutionLamp = Lamp(Vec2(-3.8, 1.2), 3.4),
                    hint = "The pavilion roof is wide; centre the shadow on the pond stones.",
                ),
                shadow(
                    id = "bridge",
                    name = "Stone Bridge",
                    position = Vec2(1.2, 3.4),
                    height = 1.1,
                    outline = rect(1.3, 0.4),
                    lampStart = Lamp(Vec2(-4.0, 0.0), 2.4),
                    solutionLamp = Lamp(Vec2(1.0, 5.2), 2.6),
                    hint = "Stand the lamp beyond the bridge so its arch falls on the water.",
                ),
                shadow(
                    id = "pine",
                    name = "Old Pine",
                    position = Vec2(3.4, 3.2),
                    height = 2.8,
                    outline = roofline(0.8, 0.6),
                    lampStart = Lamp(Vec2(-3.0, -3.5), 4.6),
                    solutionLamp = Lamp(Vec2(5.0, 1.4), 4.4),
                    hint = "Tallest silhouette in the garden — raise the lamp high.",
                ),
            ),
        ),
        Chapter(
            index = 4,
            title = "Tower of the Last Ember",
            shadows = listOf(
                shadow(
                    id = "tower",
                    name = "Ember Tower",
                    position = Vec2(0.0, 4.6),
                    height = 3.4,
                    outline = rect(0.7, 0.7),
                    lampStart = Lamp(Vec2(5.0, -4.0), 4.8),
                    solutionLamp = Lamp(Vec2(-2.2, 2.4), 4.9),
                    hint = "The tower only answers a lamp near the top of its arc.",
                ),
                shadow(
                    id = "library",
                    name = "Library Wing",
                    position = Vec2(-3.2, 4.4),
                    height = 2.2,
                    outline = roofline(1.2, 0.7),
                    lampStart = Lamp(Vec2(4.0, 0.5), 3.6),
                    solutionLamp = Lamp(Vec2(-5.0, 2.6), 3.8),
                    hint = "Slide the library shadow along the west wall.",
                ),
                shadow(
                    id = "ancestral-hall",
                    name = "Ancestral Hall",
                    position = Vec2(3.2, 4.4),
                    height = 2.6,
                    outline = roofline(1.4, 0.8),
                    lampStart = Lamp(Vec2(-4.5, -1.0), 4.4),
                    solutionLamp = Lamp(Vec2(5.2, 2.8), 4.2),
                    hint = "The last shadow falls east, toward the rising light.",
                ),
            ),
        ),
    )

    init {
        require(chapters.size == CHAPTER_COUNT)
        val ids = chapters.flatMap { it.shadows }.map { it.building.id }
        require(ids.size == ids.toSet().size) { "shadow ids must be unique" }
    }

    val allShadows: List<ShadowLevel> get() = chapters.flatMap { it.shadows }

    fun chapter(index: Int): Chapter = chapters.first { it.index == index }
}
