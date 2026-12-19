package io.github.shubhamshrivastava26.motionlab.motion

import java.math.BigDecimal
import java.math.RoundingMode
import kotlin.math.abs

/** The shapes of code the export sheet can produce. */
enum class SnippetStyle(val label: String) {
    Spec("Spec"),
    AnimateAsState("animateFloatAsState"),
    Animatable("Animatable"),
}

/**
 * Turns a [MotionSpec] into Compose code a developer would actually keep:
 * named Compose constants where the values match one, Material 3 token names as comments,
 * trailing commas, and only the imports the snippet uses.
 */
object ComposeCodeGenerator {

    private const val INDENT = "    "

    fun generate(spec: MotionSpec, name: String, style: SnippetStyle): String {
        val identifier = identifierFor(name)
        val imports = sortedSetOf<String>()
        val specCode = specExpression(spec, imports, typed = style == SnippetStyle.Spec)

        val body = when (style) {
            SnippetStyle.Spec -> "val ${identifier}Spec = $specCode"

            SnippetStyle.AnimateAsState -> {
                imports += "androidx.compose.animation.core.animateFloatAsState"
                imports += "androidx.compose.runtime.getValue"
                buildString {
                    appendLine("val progress by animateFloatAsState(")
                    appendLine("${INDENT}targetValue = if (visible) 1f else 0f,")
                    appendLine("${INDENT}animationSpec = ${specCode.indentContinuation(1)},")
                    appendLine("${INDENT}label = \"$identifier\",")
                    append(")")
                }
            }

            SnippetStyle.Animatable -> {
                imports += "androidx.compose.animation.core.Animatable"
                imports += "androidx.compose.runtime.LaunchedEffect"
                imports += "androidx.compose.runtime.remember"
                buildString {
                    appendLine("val progress = remember { Animatable(0f) }")
                    appendLine("LaunchedEffect(visible) {")
                    appendLine("${INDENT}progress.animateTo(")
                    appendLine("${INDENT}${INDENT}targetValue = if (visible) 1f else 0f,")
                    appendLine("${INDENT}${INDENT}animationSpec = ${specCode.indentContinuation(2)},")
                    appendLine("$INDENT)")
                    append("}")
                }
            }
        }

        return buildString {
            imports.forEach { appendLine("import $it") }
            appendLine()
            appendLine(body)
        }
    }

    /** Just the spec expression, for a one-line copy. */
    fun specOnly(spec: MotionSpec): String = specExpression(spec, sortedSetOf(), typed = false)

    private fun specExpression(spec: MotionSpec, imports: MutableSet<String>, typed: Boolean): String =
        when (spec) {
            is MotionSpec.Spring -> {
                imports += "androidx.compose.animation.core.spring"
                val damping = dampingConstant(spec.dampingRatio)
                val stiffness = stiffnessConstant(spec.stiffness)
                if (damping != null || stiffness != null) imports += "androidx.compose.animation.core.Spring"
                buildString {
                    appendLine(if (typed) "spring<Float>(" else "spring(")
                    appendLine("${INDENT}dampingRatio = ${damping ?: floatLiteral(spec.dampingRatio)},")
                    appendLine("${INDENT}stiffness = ${stiffness ?: floatLiteral(spec.stiffness)},")
                    append(")")
                }
            }

            is MotionSpec.Tween -> {
                imports += "androidx.compose.animation.core.tween"
                val easing = easingExpression(spec.easing, imports)
                val token = materialTokenName(spec.easing)
                buildString {
                    appendLine(if (typed) "tween<Float>(" else "tween(")
                    appendLine("${INDENT}durationMillis = ${spec.durationMillis},")
                    if (spec.delayMillis > 0) appendLine("${INDENT}delayMillis = ${spec.delayMillis},")
                    append("${INDENT}easing = $easing,")
                    if (token != null) append(" // Material 3 $token")
                    appendLine()
                    append(")")
                }
            }
        }

    private fun easingExpression(easing: CubicBezier, imports: MutableSet<String>): String {
        val named = listOf(
            CubicBezier.Linear to "LinearEasing",
            CubicBezier.FastOutSlowIn to "FastOutSlowInEasing",
            CubicBezier.LinearOutSlowIn to "LinearOutSlowInEasing",
            CubicBezier.FastOutLinearIn to "FastOutLinearInEasing",
        ).firstOrNull { (curve, _) -> curve.isCloseTo(easing) }?.second

        return if (named != null) {
            imports += "androidx.compose.animation.core.$named"
            named
        } else {
            imports += "androidx.compose.animation.core.CubicBezierEasing"
            with(easing) {
                "CubicBezierEasing(${floatLiteral(x1)}, ${floatLiteral(y1)}, ${floatLiteral(x2)}, ${floatLiteral(y2)})"
            }
        }
    }

    private fun materialTokenName(easing: CubicBezier): String? = listOf(
        CubicBezier.Standard to "standard easing",
        CubicBezier.StandardDecelerate to "standard decelerate easing",
        CubicBezier.StandardAccelerate to "standard accelerate easing",
        CubicBezier.EmphasizedDecelerate to "emphasized decelerate easing",
        CubicBezier.EmphasizedAccelerate to "emphasized accelerate easing",
    ).firstOrNull { (curve, _) -> curve.isCloseTo(easing) }?.second

    private fun dampingConstant(value: Float): String? = mapOf(
        0.2f to "Spring.DampingRatioHighBouncy",
        0.5f to "Spring.DampingRatioMediumBouncy",
        0.75f to "Spring.DampingRatioLowBouncy",
        1f to "Spring.DampingRatioNoBouncy",
    ).entries.firstOrNull { abs(it.key - value) < 1e-4f }?.value

    private fun stiffnessConstant(value: Float): String? = mapOf(
        10_000f to "Spring.StiffnessHigh",
        1_500f to "Spring.StiffnessMedium",
        400f to "Spring.StiffnessMediumLow",
        200f to "Spring.StiffnessLow",
        50f to "Spring.StiffnessVeryLow",
    ).entries.firstOrNull { abs(it.key - value) < 1e-2f }?.value

    /** `0.6f`, `380f`, `-0.25f`: at most three decimals, no trailing zeros. */
    fun floatLiteral(value: Float): String {
        val rounded = BigDecimal(value.toDouble()).setScale(3, RoundingMode.HALF_UP).stripTrailingZeros()
        val plain = if (rounded.signum() == 0) "0" else rounded.toPlainString()
        return "${plain}f"
    }

    /** "Snappy card!" becomes `snappyCard`; names that can't make an identifier fall back to `motion`. */
    fun identifierFor(name: String): String {
        val words = name.split(Regex("[^A-Za-z0-9]+")).filter { it.isNotBlank() }
        if (words.isEmpty()) return "motion"
        val camel = words.mapIndexed { index, word ->
            val lower = word.lowercase()
            if (index == 0) lower else lower.replaceFirstChar { it.uppercaseChar() }
        }.joinToString("")
        return if (camel.first().isDigit()) "motion$camel" else camel
    }

    /** Indents every line after the first, so a multi-line expression nests inside a call. */
    private fun String.indentContinuation(levels: Int): String {
        val pad = INDENT.repeat(levels)
        return lines().mapIndexed { index, line -> if (index == 0) line else pad + line }.joinToString("\n")
    }
}
