package com.mousai.shadowjoinery.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.mousai.shadowjoinery.core.LAMP_BOUND
import com.mousai.shadowjoinery.core.LAMP_MAX_HEIGHT
import com.mousai.shadowjoinery.core.LAMP_MIN_HEIGHT
import com.mousai.shadowjoinery.core.Levels
import com.mousai.shadowjoinery.platform.CODEX_WINDOW_ID
import com.mousai.shadowjoinery.platform.ShadowJoineryStore
import com.mousai.shadowjoinery.spatial.SliderFineControl
import com.pico.spatial.ui.design.Button
import com.pico.spatial.ui.design.Slider
import com.pico.spatial.ui.design.Text
import com.pico.spatial.ui.platform.containers.openWindowContainer

/**
 * Courtyard window content: the default WindowContainer declared in
 * `mainApp`. Renders the live [ShadowJoineryStore] state with PICO design
 * components and drives the same pure-Kotlin core the unit tests cover:
 * lamp sliders go through [SliderFineControl] (the simulator fine-control
 * fallback), nudge buttons step the lamp, and the lock button calls
 * `GameState.attemptLock()`.
 *
 * Ray/hand dragging of a 3D lamp is the next scene milestone; until the
 * 3D courtyard lands, these spatial-window controls are how the lamp
 * moves in-headset, so every level stays completable in the emulator.
 */
@Composable
fun CourtyardWindow() {
    val state = ShadowJoineryStore.state
    val context = LocalContext.current
    var message by remember { mutableStateOf("") }

    val chapter = Levels.chapter(state.currentChapter)
    val scorePercent = (state.activeScore * 100).toInt()
    val lampXFraction = ((state.lamp.position.x / LAMP_BOUND) + 1.0) / 2.0
    val lampZFraction = ((state.lamp.position.z / LAMP_BOUND) + 1.0) / 2.0

    Column(modifier = Modifier.padding(24.dp)) {
        Text(text = "Shadow Joinery · 合影成庭")
        Spacer(modifier = Modifier.height(12.dp))
        Text(text = "${chapter.title} — ${state.activeShadow.building.name}")
        Text(
            text = "Alignment $scorePercent% · " +
                "lit ${state.litShadowIds.size}/${Levels.allShadows.size} shadows",
        )
        Text(text = state.activeShadow.hint)
        if (state.isCourtyardComplete) {
            Text(text = "The courtyard is lit. 合影成庭。")
        }
        if (message.isNotEmpty()) {
            Text(text = message)
        }

        Spacer(modifier = Modifier.height(20.dp))
        Text(text = "Lamp X")
        Slider(
            value = lampXFraction.toFloat(),
            onValueChange = { fraction ->
                ShadowJoineryStore.update { current ->
                    SliderFineControl.setFromSliders(
                        current,
                        fraction.toDouble(),
                        ((current.lamp.position.z / LAMP_BOUND) + 1.0) / 2.0,
                    )
                }
            },
        )
        Text(text = "Lamp Z")
        Slider(
            value = lampZFraction.toFloat(),
            onValueChange = { fraction ->
                ShadowJoineryStore.update { current ->
                    SliderFineControl.setFromSliders(
                        current,
                        ((current.lamp.position.x / LAMP_BOUND) + 1.0) / 2.0,
                        fraction.toDouble(),
                    )
                }
            },
        )
        Text(text = "Lamp height")
        Slider(
            value = state.lamp.height.toFloat(),
            onValueChange = { height ->
                ShadowJoineryStore.update { current ->
                    current.moveLampTo(current.lamp.position, height.toDouble())
                }
            },
            valueRange = LAMP_MIN_HEIGHT.toFloat()..LAMP_MAX_HEIGHT.toFloat(),
        )

        Spacer(modifier = Modifier.height(16.dp))
        Row {
            Button(
                onClick = {
                    ShadowJoineryStore.update { SliderFineControl.nudge(it, -1, 0) }
                },
            ) { Text(text = "← West") }
            Spacer(modifier = Modifier.width(12.dp))
            Button(
                onClick = {
                    ShadowJoineryStore.update { SliderFineControl.nudge(it, 1, 0) }
                },
            ) { Text(text = "East →") }
            Spacer(modifier = Modifier.width(12.dp))
            Button(
                onClick = {
                    ShadowJoineryStore.update { SliderFineControl.nudge(it, 0, -1) }
                },
            ) { Text(text = "↑ North") }
            Spacer(modifier = Modifier.width(12.dp))
            Button(
                onClick = {
                    ShadowJoineryStore.update { SliderFineControl.nudge(it, 0, 1) }
                },
            ) { Text(text = "South ↓") }
        }

        Spacer(modifier = Modifier.height(16.dp))
        Row {
            Button(
                onClick = {
                    val (next, locked) = ShadowJoineryStore.state.attemptLock()
                    if (locked) {
                        ShadowJoineryStore.update { next }
                        message = "Shadow locked in. That part of the courtyard lights up."
                    } else {
                        message = "Not aligned yet — keep moving the lamp."
                    }
                },
            ) { Text(text = "Lock shadow") }
            Spacer(modifier = Modifier.width(12.dp))
            Button(
                onClick = { context.openWindowContainer(CODEX_WINDOW_ID) },
            ) { Text(text = "Open codex") }
        }
    }
}
