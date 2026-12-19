package io.github.shubhamshrivastava26.motionlab.motion

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ComposeCodeGeneratorTest {

    @Test
    fun usesComposeConstantsWhenValuesMatch() {
        val code = ComposeCodeGenerator.generate(
            MotionSpec.Spring(dampingRatio = 0.5f, stiffness = 400f),
            name = "Bouncy card",
            style = SnippetStyle.Spec,
        )
        assertEquals(
            """
            import androidx.compose.animation.core.Spring
            import androidx.compose.animation.core.spring

            val bouncyCardSpec = spring<Float>(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessMediumLow,
            )

            """.trimIndent(),
            code,
        )
    }

    @Test
    fun writesPlainNumbersAndSkipsTheSpringImportOtherwise() {
        val code = ComposeCodeGenerator.generate(MotionSpec.Spring(0.62f, 385f), "card", SnippetStyle.Spec)
        assertTrue(code.contains("dampingRatio = 0.62f,"))
        assertTrue(code.contains("stiffness = 385f,"))
        assertFalse(code.contains("import androidx.compose.animation.core.Spring\n"))
    }

    @Test
    fun animateAsStateSnippetNestsTheSpec() {
        val code = ComposeCodeGenerator.generate(
            MotionSpec.Tween(durationMillis = 400, delayMillis = 0, easing = CubicBezier.EmphasizedDecelerate),
            name = "Sheet enter",
            style = SnippetStyle.AnimateAsState,
        )
        assertEquals(
            """
            import androidx.compose.animation.core.CubicBezierEasing
            import androidx.compose.animation.core.animateFloatAsState
            import androidx.compose.animation.core.tween
            import androidx.compose.runtime.getValue

            val progress by animateFloatAsState(
                targetValue = if (visible) 1f else 0f,
                animationSpec = tween(
                    durationMillis = 400,
                    easing = CubicBezierEasing(0.05f, 0.7f, 0.1f, 1f), // Material 3 emphasized decelerate easing
                ),
                label = "sheetEnter",
            )

            """.trimIndent(),
            code,
        )
    }

    @Test
    fun animatableSnippetIncludesDelayAndNamedEasing() {
        val code = ComposeCodeGenerator.generate(
            MotionSpec.Tween(durationMillis = 250, delayMillis = 50, easing = CubicBezier.FastOutSlowIn),
            name = "x",
            style = SnippetStyle.Animatable,
        )
        assertTrue(code.contains("import androidx.compose.animation.core.FastOutSlowInEasing"))
        assertTrue(code.contains("            delayMillis = 50,"))
        assertTrue(code.contains("            easing = FastOutSlowInEasing,"))
        assertTrue(code.contains("LaunchedEffect(visible) {"))
    }

    @Test
    fun formatsFloatLiterals() {
        assertEquals("0.6f", ComposeCodeGenerator.floatLiteral(0.6f))
        assertEquals("380f", ComposeCodeGenerator.floatLiteral(380f))
        assertEquals("0f", ComposeCodeGenerator.floatLiteral(-0.0001f))
        assertEquals("-0.25f", ComposeCodeGenerator.floatLiteral(-0.25f))
        assertEquals("0.333f", ComposeCodeGenerator.floatLiteral(1f / 3f))
        assertEquals("10000f", ComposeCodeGenerator.floatLiteral(10_000f))
    }

    @Test
    fun buildsIdentifiersFromNames() {
        assertEquals("snappyCard", ComposeCodeGenerator.identifierFor("Snappy card!"))
        assertEquals("fastOutSlowIn", ComposeCodeGenerator.identifierFor("Fast out, slow in"))
        assertEquals("motion3dFlip", ComposeCodeGenerator.identifierFor("3D flip"))
        assertEquals("motion", ComposeCodeGenerator.identifierFor("  ✨  "))
    }
}
