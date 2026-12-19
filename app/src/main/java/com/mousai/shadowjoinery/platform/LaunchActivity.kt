package com.mousai.shadowjoinery.platform

import com.pico.spatial.ui.platform.stub.SpatialLaunchActivity

/**
 * Launch activity for the default WindowContainer.
 *
 * The PICO Spatial SDK requires the launch activity to extend
 * [SpatialLaunchActivity]; the SDK delegate behind it binds this activity
 * to the [com.pico.spatial.ui.foundation.dsl.DefaultWindowContainer]
 * declared in [mainApp]. AndroidManifest.xml configures it with
 * `@style/Theme.SpatialApp` and the `pico.spatial.windowcontainer.*`
 * meta-data (id "Main", default size 1600x900, resize type 0).
 *
 * There is deliberately no `onCreate`/`setContentView` here: spatial
 * content is declared in [SpatialApplication] via the SDK DSL, not set
 * on the activity.
 */
class LaunchActivity : SpatialLaunchActivity()
