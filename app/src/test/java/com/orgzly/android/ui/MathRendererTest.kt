package com.orgzly.android.ui

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner
import org.robolectric.ParameterizedRobolectricTestRunner.Parameters
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import ru.noties.jlatexmath.JLatexMathAndroid
import ru.noties.jlatexmath.JLatexMathDrawable

/**
 * Formulas must actually draw something.
 *
 * Some glyphs are at code 173 (soft hyphen) in JLaTeXMath's fonts, which Android never
 * draws. The app's assets move them to code 198 (see tools/jlatexmath-soft-hyphen-fix.py).
 */
@RunWith(ParameterizedRobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [36])
class MathRendererTest(private val latex: String) {

    companion object {
        @JvmStatic
        @Parameters(name = "{0}")
        fun data(): Collection<String> = listOf(
            "x",
            "\\Omega",
            "\\varOmega",
            "\\otimes",
            "\\rightleftharpoons",
            "\\nleqslant",
            "\\Gamma\\Delta\\Theta\\Lambda\\Xi\\Pi\\Sigma\\Upsilon\\Phi\\Psi",
        )
    }

    @Before
    fun setUp() {
        JLatexMathAndroid.init(ApplicationProvider.getApplicationContext())
    }

    @Test
    fun drawsSomething() {
        val drawable = JLatexMathDrawable.builder(latex)
            .textSize(64f)
            .color(Color.BLACK)
            .build()

        val bitmap = Bitmap.createBitmap(
            drawable.intrinsicWidth.coerceAtLeast(1),
            drawable.intrinsicHeight.coerceAtLeast(1),
            Bitmap.Config.ARGB_8888)

        drawable.draw(Canvas(bitmap))

        val pixels = IntArray(bitmap.width * bitmap.height)
        bitmap.getPixels(pixels, 0, bitmap.width, 0, 0, bitmap.width, bitmap.height)

        assertTrue("No pixels drawn for $latex", pixels.any { Color.alpha(it) > 0 })
    }
}
