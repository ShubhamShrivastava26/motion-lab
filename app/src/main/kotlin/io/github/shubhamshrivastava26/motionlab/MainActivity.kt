package io.github.shubhamshrivastava26.motionlab

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import io.github.shubhamshrivastava26.motionlab.ui.navigation.MotionLabApp
import io.github.shubhamshrivastava26.motionlab.ui.theme.MotionLabTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent {
            MotionLabTheme {
                MotionLabApp()
            }
        }
    }
}
