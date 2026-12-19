package io.github.shubhamshrivastava26.motionlab.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import io.github.shubhamshrivastava26.motionlab.AppContainer
import io.github.shubhamshrivastava26.motionlab.MotionLabApplication

/** The app-wide container, for building ViewModels with `viewModel { ... }`. */
@Composable
fun appContainer(): AppContainer =
    (LocalContext.current.applicationContext as MotionLabApplication).container
