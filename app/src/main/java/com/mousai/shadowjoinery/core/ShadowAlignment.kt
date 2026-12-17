package com.mousai.shadowjoinery.core

import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min

/**
 * Core shadow maths for Shadow Joinery.
 *
 * The courtyard is modelled in a simple 2.5D space: the ground plane is
 * (x, z) in metres, y is height. A building is a vertical silhouette whose
 * footprint centre sits at [Building.position] and whose top edge is
 * [Building.height] metres above the ground. The player drags a [Lamp]
 * around the courtyard; light from the lamp throws the building's shadow
 * onto the ground plane (or the courtyard wall, modelled as the same plane
 * for scoring purposes).
 *
 * Everything in this file is pure Kotlin with no Android dependencies so it
 * can be unit-tested on the JVM and reused unchanged inside the spatial
 * scene.
 */

/** A point on the ground plane, in metres. x = east, z = south. */
data class Vec2(val x: Double, val z: Double) {
    operator fun plus(other: Vec2) = Vec2(x + other.x, z + other.z)
    operator fun minus(other: Vec2) = Vec2(x - other.x, z - other.z)
    operator fun times(scale: Double) = Vec2(x * scale, z * scale)
    fun length(): Double = hypot(x, z)
    fun distanceTo(other: Vec2): Double = (this - other).length()
}

/** The draggable light source. [height] is metres above the ground plane. */
data class Lamp(val position: Vec2, val height: Double) {
    init {
        require(height > 0.0) { "lamp height must be positive, was $height" }
    }
}

/**
 * One courtyard building whose shadow the player must align.
 *
 * [outline] is the building's silhouette as ground-plane offsets from
 * [position]; the cast shadow is this outline translated (and slightly
 * stretched) by the lamp geometry. [target] is where the shadow's outline
 * must land, in absolute ground-plane coordinates.
 */
data class Building(
    val id: String,
    val name: String,
    val position: Vec2,
    val height: Double,
    val outline: List<Vec2>,
    val target: List<Vec2>,
) {
    init {
        require(height > 0.0) { "building height must be positive, was $height" }
        require(outline.isNotEmpty()) { "building $id needs a silhouette outline" }
        require(outline.size == target.size) {
            "building $id: outline (${outline.size}) and target (${target.size}) must pair up"
        }
    }
}

/**
 * Where the top of [building] throws its shadow, relative to the building's
 * base, for a given [lamp].
 *
 * Similar triangles: the ray from the lamp (height H) through the building
 * top (height h) hits the ground at a horizontal offset of
 * (building - lamp) * h / (H - h) beyond the building. A lamp at or below
 * roof height throws an infinitely long shadow, so the offset is clamped to
 * [MAX_SHADOW_OFFSET] metres — in game terms the shadow washes off the
 * courtyard and scores nothing.
 */
fun shadowOffset(lamp: Lamp, building: Building): Vec2 {
    val clearance = lamp.height - building.height
    if (clearance <= MIN_CLEARANCE) {
        val away = building.position - lamp.position
        val len = away.length()
        return if (len < 1e-9) Vec2(MAX_SHADOW_OFFSET, 0.0)
        else away * (MAX_SHADOW_OFFSET / len)
    }
    val scale = building.height / clearance
    val offset = (building.position - lamp.position) * scale
    val len = offset.length()
    return if (len > MAX_SHADOW_OFFSET) offset * (MAX_SHADOW_OFFSET / len) else offset
}

/** The cast shadow outline of [building] under [lamp], absolute coordinates. */
fun castShadow(lamp: Lamp, building: Building): List<Vec2> {
    val offset = shadowOffset(lamp, building)
    // The shadow stretches a little as it lengthens: points farther from the
    // building axis land proportionally farther out. Modelled as a mild
    // uniform scale of the silhouette around the building position.
    val stretch = 1.0 + min(offset.length(), MAX_SHADOW_OFFSET) * STRETCH_PER_METRE
    return building.outline.map { point ->
        building.position + point * stretch + offset
    }
}

/**
 * Alignment score in [0, 1]: 1.0 when the cast shadow sits exactly on the
 * target outline, decaying smoothly as the mean outline error grows.
 *
 * The decay is Gaussian with sigma = [SCORE_SIGMA] metres, so the player
 * gets a readable "warmer / colder" signal long before the lock threshold.
 */
fun alignmentScore(lamp: Lamp, building: Building): Double {
    val shadow = castShadow(lamp, building)
    val meanError = shadow.zip(building.target) { cast, want -> cast.distanceTo(want) }
        .average()
    val score = exp(-(meanError * meanError) / (2.0 * SCORE_SIGMA * SCORE_SIGMA))
    return min(1.0, max(0.0, score))
}

/** True when the shadow is close enough to lock in and light the chapter. */
fun isAligned(lamp: Lamp, building: Building): Boolean =
    alignmentScore(lamp, building) >= LOCK_THRESHOLD

/**
 * The lamp position that aligns [building]'s shadow perfectly, at a chosen
 * lamp [height]. Used for level validation (every shipped level must be
 * solvable) and for the hint system ("the lamp wants to be over there").
 *
 * Inverts [shadowOffset]: the required offset is target-centroid minus
 * building position (ignoring the small stretch term), and
 * lamp = building - offset * (H - h) / h.
 */
fun solvingLampPosition(building: Building, height: Double): Lamp {
    require(height > building.height) {
        "lamp height $height must exceed building height ${building.height} to solve"
    }
    val targetCentre = building.target.fold(Vec2(0.0, 0.0)) { acc, p -> acc + p } *
        (1.0 / building.target.size)
    val outlineCentre = building.outline.fold(Vec2(0.0, 0.0)) { acc, p -> acc + p } *
        (1.0 / building.outline.size)
    val requiredOffset = targetCentre - building.position - outlineCentre
    val lampPos = building.position - requiredOffset * ((height - building.height) / building.height)
    return Lamp(lampPos, height)
}

/** Lamp must clear the roof by at least this much for a finite shadow. */
const val MIN_CLEARANCE = 0.05

/** Shadows longer than this are treated as washed off the courtyard. */
const val MAX_SHADOW_OFFSET = 12.0

/** Silhouette stretch per metre of shadow length. */
const val STRETCH_PER_METRE = 0.02

/** Gaussian sigma (metres of mean outline error) for the alignment score. */
const val SCORE_SIGMA = 0.35

/** Score at or above which a shadow locks in. */
const val LOCK_THRESHOLD = 0.92

/** Small helper so level data can stay terse. */
internal fun outlineOf(vararg points: Pair<Double, Double>): List<Vec2> =
    points.map { (x, z) -> Vec2(x, z) }

/** Absolute-value clamp used by the lamp drag bounds. */
internal fun clamp(value: Double, low: Double, high: Double): Double =
    min(high, max(low, value))

internal fun nearlyEqual(a: Double, b: Double, epsilon: Double = 1e-9): Boolean =
    abs(a - b) <= epsilon
