package com.mousai.shadowjoinery

import com.mousai.shadowjoinery.core.Building
import com.mousai.shadowjoinery.core.GameState
import com.mousai.shadowjoinery.core.LOCK_THRESHOLD
import com.mousai.shadowjoinery.core.Lamp
import com.mousai.shadowjoinery.core.Levels
import com.mousai.shadowjoinery.core.MAX_SHADOW_OFFSET
import com.mousai.shadowjoinery.core.Vec2
import com.mousai.shadowjoinery.core.alignmentScore
import com.mousai.shadowjoinery.core.castShadow
import com.mousai.shadowjoinery.core.isAligned
import com.mousai.shadowjoinery.core.shadowOffset
import com.mousai.shadowjoinery.core.solvingLampPosition
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import com.mousai.shadowjoinery.spatial.Codex
import com.mousai.shadowjoinery.spatial.LampInput
import com.mousai.shadowjoinery.spatial.RayDragLampController
import com.mousai.shadowjoinery.spatial.SliderFineControl
import org.junit.Test

class ShadowAlignmentTest {

    private fun building(height: Double = 2.0) = Building(
        id = "test",
        name = "Test Hall",
        position = Vec2(0.0, 0.0),
        height = height,
        outline = listOf(Vec2(-0.5, -0.5), Vec2(0.5, -0.5), Vec2(0.5, 0.5), Vec2(-0.5, 0.5)),
        target = listOf(Vec2(-0.5, -0.5), Vec2(0.5, -0.5), Vec2(0.5, 0.5), Vec2(-0.5, 0.5)),
    )

    @Test
    fun `lamp directly overhead throws shadow onto the building itself`() {
        val offset = shadowOffset(Lamp(Vec2(0.0, 0.0), 4.0), building())
        assertEquals(0.0, offset.length(), 1e-9)
    }

    @Test
    fun `shadow falls away from the lamp`() {
        // Lamp west of the building: shadow must land east of it.
        val offset = shadowOffset(Lamp(Vec2(-3.0, 0.0), 4.0), building())
        assertTrue(offset.x > 0.0)
        assertEquals(0.0, offset.z, 1e-9)
    }

    @Test
    fun `lower lamp throws a longer shadow`() {
        val high = shadowOffset(Lamp(Vec2(-3.0, 0.0), 5.0), building()).length()
        val low = shadowOffset(Lamp(Vec2(-3.0, 0.0), 2.5), building()).length()
        assertTrue(low > high)
    }

    @Test
    fun `lamp below roof height clamps instead of exploding`() {
        val offset = shadowOffset(Lamp(Vec2(-1.0, 0.0), 1.0), building(height = 2.0))
        assertTrue(offset.length() <= MAX_SHADOW_OFFSET + 1e-9)
    }

    @Test
    fun `score is one when shadow sits on target and decays with distance`() {
        val level = Levels.allShadows.first()
        val perfect = alignmentScore(level.solutionLamp, level.building)
        assertTrue("solution should lock, scored $perfect", perfect >= LOCK_THRESHOLD)
        val far = alignmentScore(
            level.solutionLamp.copy(position = level.solutionLamp.position + Vec2(3.0, 3.0)),
            level.building,
        )
        assertTrue(far < perfect)
        assertTrue(far < LOCK_THRESHOLD)
    }

    @Test
    fun `every shipped level is solvable and starts unsolved`() {
        assertEquals(12, Levels.allShadows.size)
        for (level in Levels.allShadows) {
            assertTrue(
                "${level.building.id} must be solvable at its solution lamp",
                isAligned(level.solutionLamp, level.building),
            )
            assertFalse(
                "${level.building.id} must not start already aligned",
                isAligned(level.lampStart, level.building),
            )
        }
    }

    @Test
    fun `solving lamp position recovers a locking lamp`() {
        for (level in Levels.allShadows) {
            val solved = solvingLampPosition(level.building, level.solutionLamp.height)
            assertTrue(
                "${level.building.id}: inverse solution should lock",
                isAligned(solved, level.building),
            )
        }
    }

    @Test
    fun `cast shadow keeps outline point count`() {
        val level = Levels.allShadows.first()
        assertEquals(
            level.building.outline.size,
            castShadow(level.lampStart, level.building).size,
        )
    }

    @Test
    fun `locking advances through chapters and completes the courtyard`() {
        var state = GameState()
        repeat(12) {
            val level = state.activeShadow
            state = state.moveLampTo(level.solutionLamp.position, level.solutionLamp.height)
            val (next, locked) = state.attemptLock()
            assertTrue("shadow ${level.building.id} should lock", locked)
            state = next
        }
        assertTrue(state.isCourtyardComplete)
        assertEquals(12, state.litShadowIds.size)
    }

    @Test
    fun `lamp drag is clamped to the courtyard`() {
        val state = GameState().moveLampTo(Vec2(100.0, -100.0), height = 100.0)
        assertTrue(state.lamp.position.x <= 6.0)
        assertTrue(state.lamp.position.z >= -6.0)
        assertTrue(state.lamp.height <= 5.0)
    }

    @Test
    fun `later chapters stay locked until earlier ones are lit`() {
        val state = GameState()
        assertTrue(state.isChapterUnlocked(Levels.chapter(1)))
        assertFalse(state.isChapterUnlocked(Levels.chapter(2)))
        // Selecting a shadow in a locked chapter is a no-op.
        val lockedShadow = Levels.chapter(2).shadows.first().building.id
        assertEquals(state.activeShadowId, state.selectShadow(lockedShadow).activeShadowId)
    }

    @Test
    fun `ray drag grabs lamp only within grab radius`() {
        val state = GameState()
        val controller = RayDragLampController()
        assertFalse(controller.grab(state, Vec2(5.0, 5.0), LampInput.RAY_DRAG))
        assertTrue(controller.grab(state, state.lamp.position, LampInput.HAND_DRAG))
        val moved = controller.dragTo(state, Vec2(1.0, 1.0))
        assertEquals(1.0, moved.lamp.position.x, 1e-9)
        controller.release()
        assertEquals(moved, controller.dragTo(moved, Vec2(2.0, 2.0)))
    }

    @Test
    fun `slider fine control nudges and clamps`() {
        val state = GameState()
        val nudged = SliderFineControl.nudge(state, 2, -1)
        assertEquals(state.lamp.position.x + 2 * SliderFineControl.STEP_METRES,
            nudged.lamp.position.x, 1e-9)
        val clamped = SliderFineControl.setFromSliders(state, 2.0, -1.0)
        assertEquals(6.0, clamped.lamp.position.x, 1e-9)
        assertEquals(-6.0, clamped.lamp.position.z, 1e-9)
    }

    @Test
    fun `codex lists four chapters and twelve shadows`() {
        val sections = Codex.sections(GameState())
        assertEquals(4, sections.size)
        assertEquals(12, sections.sumOf { it.totalCount })
        assertTrue(sections.first().unlocked)
    }
}
