package com.mousai.shadowjoinery

import android.app.Activity
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.os.Bundle
import android.view.MotionEvent
import android.view.View
import com.mousai.shadowjoinery.core.GameState
import com.mousai.shadowjoinery.core.Levels
import com.mousai.shadowjoinery.core.Vec2
import com.mousai.shadowjoinery.core.castShadow
import com.mousai.shadowjoinery.spatial.Codex
import com.mousai.shadowjoinery.spatial.RayDragLampController
import com.mousai.shadowjoinery.spatial.LampInput
import com.mousai.shadowjoinery.spatial.PassthroughBackground
import com.mousai.shadowjoinery.spatial.SliderFineControl

/**
 * Android entry point.
 *
 * Today this renders a top-down 2D preview of the courtyard driven by the
 * exact same core logic ([GameState], [castShadow]) that the spatial scene
 * will use: drag the lamp, watch the active building's shadow move, and tap
 * the lamp when the outline burns bright to lock the shadow in.
 *
 * The PICO Spatial SDK binding (passthrough background, courtyard + codex
 * spatial windows, ray-drag input) replaces this preview in-headset; the
 * layout model for that scene lives in `spatial/SpatialLayout.kt`.
 */
class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(CourtyardView(this))
    }
}

/** Top-down courtyard preview: buildings, target outlines, shadows, lamp. */
class CourtyardView(context: Context) : View(context) {

    private var state: GameState = GameState()
    private var draggingLamp = false

    // Same controllers the spatial scene uses: ray/hand drag for the lamp,
    // slider fine-control as the simulator fallback, passthrough behind.
    private val rayDrag = RayDragLampController()
    private val passthrough = PassthroughBackground()

    private val groundPaint = Paint().apply { color = Color.rgb(24, 28, 38) }
    private val buildingPaint = Paint().apply { color = Color.rgb(196, 164, 110) }
    private val litPaint = Paint().apply { color = Color.rgb(255, 214, 120) }
    private val shadowPaint = Paint().apply {
        color = Color.argb(150, 10, 12, 20); style = Paint.Style.FILL
    }
    private val targetPaint = Paint().apply {
        color = Color.rgb(120, 200, 255); style = Paint.Style.STROKE; strokeWidth = 3f
    }
    private val lampPaint = Paint().apply { color = Color.rgb(255, 236, 170) }
    private val textPaint = Paint().apply {
        color = Color.WHITE; textSize = 42f; isAntiAlias = true
    }

    // World metres -> screen pixels. Courtyard spans roughly [-7, 7] metres.
    private fun scale(): Float = minOf(width, height) / 15f
    private fun sx(x: Double): Float = width / 2f + (x * scale()).toFloat()
    private fun sy(z: Double): Float = height / 2f + (z * scale()).toFloat()
    private fun wx(px: Float): Double = ((px - width / 2f) / scale()).toDouble()
    private fun wz(py: Float): Double = ((py - height / 2f) / scale()).toDouble()

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), groundPaint)

        val chapter = Levels.chapter(state.currentChapter)
        for (shadow in chapter.shadows) {
            val building = shadow.building
            // Target outline the shadow must land on.
            drawPolygon(canvas, building.target, targetPaint)
            // Cast shadow under the current lamp.
            drawPolygon(canvas, castShadow(state.lamp, building), shadowPaint)
            // The building itself; lit once its shadow has locked in.
            val paint = if (building.id in state.litShadowIds) litPaint else buildingPaint
            drawPolygon(
                canvas,
                building.outline.map { building.position + it },
                paint,
            )
        }

        // The lamp the player drags.
        canvas.drawCircle(sx(state.lamp.position.x), sy(state.lamp.position.z), 26f, lampPaint)

        val scorePercent = (state.activeScore * 100).toInt()
        canvas.drawText(
            "${chapter.title} — ${state.activeShadow.building.name}: $scorePercent%",
            32f, 64f, textPaint,
        )
        canvas.drawText(
            "Lit ${state.litShadowIds.size}/${Levels.allShadows.size} · drag lamp, tap it to lock",
            32f, 118f, textPaint,
        )
        // Codex side-window summary (second spatial window in-headset).
        canvas.drawText(Codex.summaryLine(state), 32f, 172f, textPaint)
        // Slider fine-control fallback tracks along the bottom edge.
        drawSlider(canvas, height - 90f, (state.lamp.position.x / 6.0 + 1) / 2, "lamp X slider")
        drawSlider(canvas, height - 40f, (state.lamp.position.z / 6.0 + 1) / 2, "lamp Z slider")
        if (state.isCourtyardComplete) {
            canvas.drawText("The courtyard is lit. 合影成庭。", 32f, 226f, textPaint)
        }
    }

    private fun drawSlider(canvas: Canvas, y: Float, fraction: Double, label: String) {
        val left = 32f; val right = width - 32f
        canvas.drawLine(left, y, right, y, targetPaint)
        canvas.drawCircle(left + (right - left) * fraction.toFloat(), y, 16f, lampPaint)
        canvas.drawText(label, left, y - 24f, textPaint)
    }

    private fun drawPolygon(canvas: Canvas, points: List<Vec2>, paint: Paint) {
        if (points.size < 2) return
        val path = android.graphics.Path()
        path.moveTo(sx(points.first().x), sy(points.first().z))
        for (point in points.drop(1)) path.lineTo(sx(point.x), sy(point.z))
        path.close()
        canvas.drawPath(path, paint)
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        val touch = Vec2(wx(event.x), wz(event.y))
        when (event.action) {
            MotionEvent.ACTION_DOWN -> {
                // Bottom strip = slider fine-control fallback.
                if (event.y > height - 120f) {
                    val fraction = ((event.x - 32f) / (width - 64f)).toDouble()
                    state = if (event.y > height - 65f) {
                        SliderFineControl.setFromSliders(
                            state, (state.lamp.position.x / 6.0 + 1) / 2, fraction,
                        )
                    } else {
                        SliderFineControl.setFromSliders(
                            state, fraction, (state.lamp.position.z / 6.0 + 1) / 2,
                        )
                    }
                    invalidate(); return true
                }
                draggingLamp = rayDrag.grab(state, touch, LampInput.RAY_DRAG)
                if (!draggingLamp) {
                    // Tap away from the lamp: try to lock the shadow in.
                    val (next, locked) = state.attemptLock()
                    if (locked) state = next
                }
            }
            MotionEvent.ACTION_MOVE -> {
                if (draggingLamp) state = rayDrag.dragTo(state, touch)
            }
            MotionEvent.ACTION_UP -> { draggingLamp = false; rayDrag.release() }
        }
        invalidate()
        return true
    }
}
