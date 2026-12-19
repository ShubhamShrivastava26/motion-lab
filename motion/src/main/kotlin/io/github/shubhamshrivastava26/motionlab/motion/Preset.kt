package io.github.shubhamshrivastava26.motionlab.motion

import kotlinx.serialization.Serializable

/** A named spec, either one of the starters or one the user saved. */
@Serializable
data class Preset(
    val id: String,
    val name: String,
    val spec: MotionSpec,
    val note: String = "",
    val builtIn: Boolean = false,
)

/** Starter presets: Compose's spring constants, Material 3 motion tokens, and a few with personality. */
object BuiltInPresets {

    val all: List<Preset> = listOf(
        spring("m3-expressive-fast", "Expressive fast", 0.6f, 800f, "Material 3 expressive, fast spatial"),
        spring("m3-expressive-default", "Expressive default", 0.8f, 380f, "Material 3 expressive, default spatial"),
        spring("m3-expressive-slow", "Expressive slow", 0.8f, 200f, "Material 3 expressive, slow spatial"),
        spring("m3-standard-fast", "Standard fast", 0.9f, 1_400f, "Material 3 standard, fast spatial"),
        spring("m3-standard-default", "Standard default", 0.9f, 700f, "Material 3 standard, default spatial"),
        spring("compose-medium-bouncy", "Medium bouncy", 0.5f, 400f, "Spring.DampingRatioMediumBouncy with StiffnessMediumLow"),
        spring("compose-high-bouncy", "Jelly", 0.2f, 400f, "Spring.DampingRatioHighBouncy, for fun"),
        spring("compose-no-bounce", "No bounce", 1f, 1_500f, "Spring.DampingRatioNoBouncy with StiffnessMedium"),
        tween("m3-emphasized-decelerate", "Emphasized enter", 400, CubicBezier.EmphasizedDecelerate, "Material 3 emphasized decelerate, for things arriving"),
        tween("m3-emphasized-accelerate", "Emphasized exit", 200, CubicBezier.EmphasizedAccelerate, "Material 3 emphasized accelerate, for things leaving"),
        tween("m3-standard", "Standard", 300, CubicBezier.Standard, "Material 3 standard easing"),
        tween("compose-fast-out-slow-in", "Fast out, slow in", 300, CubicBezier.FastOutSlowIn, "Compose's FastOutSlowInEasing"),
        tween("back-out", "Back out", 500, CubicBezier.BackOut, "Overshoots a little, then settles"),
        tween("linear", "Linear", 300, CubicBezier.Linear, "LinearEasing, for progress and colour fades"),
    )

    fun byId(id: String): Preset? = all.firstOrNull { it.id == id }

    private fun spring(id: String, name: String, damping: Float, stiffness: Float, note: String) =
        Preset(id = id, name = name, spec = MotionSpec.Spring(damping, stiffness), note = note, builtIn = true)

    private fun tween(id: String, name: String, duration: Int, easing: CubicBezier, note: String) =
        Preset(id = id, name = name, spec = MotionSpec.Tween(duration, 0, easing), note = note, builtIn = true)
}
