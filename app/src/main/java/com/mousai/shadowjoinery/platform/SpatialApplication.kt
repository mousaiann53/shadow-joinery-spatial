package com.mousai.shadowjoinery.platform

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.mousai.shadowjoinery.core.GameState
import com.mousai.shadowjoinery.ui.CodexWindow
import com.mousai.shadowjoinery.ui.CourtyardWindow
import com.pico.spatial.ui.design.PicoTheme
import com.pico.spatial.ui.foundation.dsl.DefaultWindowContainer
import com.pico.spatial.ui.foundation.dsl.Form
import com.pico.spatial.ui.foundation.dsl.SpatialAppScope
import com.pico.spatial.ui.foundation.dsl.WindowContainer
import com.pico.spatial.ui.foundation.dsl.launch

/**
 * Shared game state for every spatial window.
 *
 * The courtyard window and the codex window are separate PICO
 * WindowContainers (each backed by its own Activity), so the state they
 * share cannot live in a single composition. It lives here as Compose
 * snapshot state: either window writes a new immutable [GameState] and
 * both windows recompose from it. All rules stay in the pure-Kotlin core.
 */
object ShadowJoineryStore {
    var state: GameState by mutableStateOf(GameState())
        private set

    fun update(transform: (GameState) -> GameState) {
        state = transform(state)
    }
}

/**
 * Application entry point for the PICO Spatial SDK.
 *
 * [launch] is the SDK's `Application.launch(block: SpatialAppScope.() -> Unit)`
 * extension: it starts the spatial app context and runs [mainApp] as the
 * declaration of every spatial container in the app. The manifest points
 * `android:name` of `<application>` at this class.
 */
class SpatialApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        launch(::mainApp)
    }
}

/**
 * Spatial container declarations, in [SpatialAppScope] as the SDK requires.
 *
 * - [DefaultWindowContainer] is the first window, started by PICO OS and
 *   configured in AndroidManifest.xml (id "Main", 1600x900, launched by
 *   [LaunchActivity]). It hosts the courtyard: chapter, active shadow,
 *   alignment score, and the lamp controls.
 * - [WindowContainer] with id "codex" is the second, planar window: the
 *   chapter/codex list. The courtyard opens it with the SDK's
 *   `Context.openWindowContainer("codex")`.
 *
 * Both windows render the same [ShadowJoineryStore] state through PICO
 * design components under [PicoTheme].
 */
fun mainApp(appScope: SpatialAppScope) = with(appScope) {
    DefaultWindowContainer {
        PicoTheme {
            CourtyardWindow()
        }
    }
    WindowContainer(
        id = CODEX_WINDOW_ID,
        form = Form.Planar,
    ) {
        PicoTheme {
            CodexWindow()
        }
    }
}

/** WindowContainer id of the codex side window. */
const val CODEX_WINDOW_ID = "codex"
