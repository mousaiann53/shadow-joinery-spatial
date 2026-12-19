package com.mousai.shadowjoinery.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.mousai.shadowjoinery.platform.ShadowJoineryStore
import com.mousai.shadowjoinery.spatial.Codex
import com.pico.spatial.ui.design.Button
import com.pico.spatial.ui.design.Text

/**
 * Codex window content: the second WindowContainer (id "codex") declared
 * in `mainApp`, opened from the courtyard window.
 *
 * Lists every chapter and shadow from [Codex.sections] over the shared
 * [ShadowJoineryStore] state. Tapping a shadow in an unlocked chapter
 * makes it active through `GameState.selectShadow()`, and the courtyard
 * window recomposes with the new target immediately.
 */
@Composable
fun CodexWindow() {
    val state = ShadowJoineryStore.state

    Column(modifier = Modifier.padding(24.dp)) {
        Text(text = "Codex")
        Text(text = Codex.summaryLine(state))

        for (section in Codex.sections(state)) {
            Spacer(modifier = Modifier.height(16.dp))
            val lockNote = if (section.unlocked) "" else " (locked)"
            Text(
                text = "${section.title} — " +
                    "${section.litCount}/${section.totalCount} lit$lockNote",
            )
            for (row in section.rows) {
                val marker = when {
                    row.lit -> "✓ lit"
                    row.active -> "● active"
                    else -> "○"
                }
                if (section.unlocked) {
                    Button(
                        onClick = {
                            ShadowJoineryStore.update { it.selectShadow(row.shadowId) }
                        },
                    ) {
                        Text(text = "$marker ${row.shadowName}")
                    }
                } else {
                    Text(text = "$marker ${row.shadowName}")
                }
                if (row.active) {
                    Text(text = row.hint)
                }
            }
        }
    }
}
