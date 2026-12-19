package io.github.shubhamshrivastava26.motionlab.ui.navigation

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import io.github.shubhamshrivastava26.motionlab.R
import io.github.shubhamshrivastava26.motionlab.ui.compare.CompareRoute
import io.github.shubhamshrivastava26.motionlab.ui.lab.LabRoute
import io.github.shubhamshrivastava26.motionlab.ui.presets.PresetsRoute
import kotlinx.serialization.Serializable

@Serializable
data object LabKey : NavKey

@Serializable
data object CompareKey : NavKey

@Serializable
data object PresetsKey : NavKey

private enum class TopLevel(val key: NavKey, @StringRes val label: Int, @DrawableRes val icon: Int) {
    Lab(LabKey, R.string.tab_lab, R.drawable.ic_tune),
    Compare(CompareKey, R.string.tab_compare, R.drawable.ic_compare),
    Presets(PresetsKey, R.string.tab_presets, R.drawable.ic_library),
}

/**
 * Three top-level destinations on a Navigation 3 back stack. The Lab is always at the bottom,
 * so Back from Compare or Presets returns to it, and Back from the Lab leaves the app.
 * The scaffold switches between a bottom bar and a rail depending on window size.
 */
@Composable
fun MotionLabApp() {
    val backStack = rememberNavBackStack(LabKey)
    val current = backStack.lastOrNull() ?: LabKey

    fun goTo(key: NavKey) {
        if (current == key) return
        while (backStack.size > 1) backStack.removeAt(backStack.lastIndex)
        if (key != LabKey) backStack.add(key)
    }

    NavigationSuiteScaffold(
        navigationSuiteItems = {
            TopLevel.entries.forEach { destination ->
                item(
                    selected = current == destination.key,
                    onClick = { goTo(destination.key) },
                    icon = { Icon(painterResource(destination.icon), contentDescription = null) },
                    label = { Text(stringResource(destination.label)) },
                )
            }
        },
    ) {
        NavDisplay(
            backStack = backStack,
            onBack = { if (backStack.size > 1) backStack.removeAt(backStack.lastIndex) },
            entryProvider = entryProvider {
                entry<LabKey> { LabRoute() }
                entry<CompareKey> { CompareRoute() }
                entry<PresetsKey> { PresetsRoute(onOpenInLab = { goTo(LabKey) }) }
            },
        )
    }
}
