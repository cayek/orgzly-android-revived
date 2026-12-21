package com.orgzly.android.ui

import android.graphics.Canvas
import android.graphics.Paint
import android.text.Spannable
import android.text.Spanned
import android.text.style.ForegroundColorSpan
import android.text.style.ReplacementSpan
import android.util.LruCache
import android.view.View
import android.widget.TextView
import com.google.android.material.color.MaterialColors
import com.orgzly.BuildConfig
import com.orgzly.android.ui.views.style.MathSpan
import com.orgzly.android.util.LogUtils
import ru.noties.jlatexmath.JLatexMathDrawable
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * Draws the LaTeX formulas marked with [MathSpan]s by [com.orgzly.android.util.OrgFormatter].
 *
 * Each formula's source range is covered by a [FormulaSpan], which draws the formula
 * in its place. The text itself is unchanged, so tapping a formula still maps to the
 * right place in the source.
 */
object MathRenderer {
    private val TAG = MathRenderer::class.java.name

    private const val DISPLAY_SCALE = 1.2f

    private val FAILED = Any()

    private val cache = LruCache<String, Any>(256)

    /**
     * Render all math in [text], which is about to be displayed in [view].
     */
    @JvmStatic
    fun render(view: TextView, text: Spannable) {
        val spans = text.getSpans(0, text.length, MathSpan::class.java)

        if (spans.isEmpty()) {
            return
        }

        val color = view.currentTextColor
        val maxWidth = availableWidth(view)

        spans.forEach { span ->
            val start = text.getSpanStart(span)
            val end = text.getSpanEnd(span)

            val textSize = if (span.display) view.textSize * DISPLAY_SCALE else view.textSize

            val drawable = drawable(span.latex, textSize, color)

            if (drawable != null) {
                text.setSpan(FormulaSpan(drawable, maxWidth), start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
            } else {
                // Leave the source displayed, in the error color
                val errorColor = MaterialColors.getColor(
                    view, androidx.appcompat.R.attr.colorError, color)
                text.setSpan(ForegroundColorSpan(errorColor), start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
            }
        }
    }

    private fun drawable(latex: String, textSize: Float, color: Int): JLatexMathDrawable? {
        val key = "$textSize|$color|$latex"

        val cached = cache.get(key)
        if (cached != null) {
            return cached as? JLatexMathDrawable
        }

        val drawable = try {
            JLatexMathDrawable.builder(latex)
                .textSize(textSize)
                .color(color)
                .align(JLatexMathDrawable.ALIGN_LEFT)
                .build()

        } catch (e: Throwable) {
            if (BuildConfig.LOG_DEBUG) LogUtils.d(TAG, "Failed to render $latex: $e")
            null
        }

        cache.put(key, drawable ?: FAILED)

        return drawable
    }

    /**
     * Width a formula can take before it is scaled down. The view is not always
     * laid out yet (e.g. when binding a list item), so fall back to its parent or the screen.
     */
    private fun availableWidth(view: TextView): Int {
        val width = when {
            view.width > 0 -> view.width
            ((view.parent as? View)?.width ?: 0) > 0 -> (view.parent as View).width
            else -> view.resources.displayMetrics.widthPixels
        }

        return max(1, width - view.totalPaddingLeft - view.totalPaddingRight)
    }

    /**
     * Draws [drawable] in place of the text it covers, with the formula's baseline
     * on the text baseline. Formulas wider than [maxWidth] are scaled down.
     */
    class FormulaSpan(val drawable: JLatexMathDrawable, private val maxWidth: Int) : ReplacementSpan() {
        private val width = drawable.intrinsicWidth
        private val height = drawable.intrinsicHeight
        private val depth = min(drawable.icon().iconDepth, height)

        private val scale = if (width > maxWidth) maxWidth.toFloat() / width else 1f

        override fun getSize(paint: Paint, text: CharSequence?, start: Int, end: Int, fm: Paint.FontMetricsInt?): Int {
            if (fm != null) {
                val textFm = paint.fontMetricsInt

                val ascent = -((height - depth) * scale).roundToInt()
                val descent = (depth * scale).roundToInt()

                fm.ascent = min(textFm.ascent, ascent)
                fm.top = min(textFm.top, fm.ascent)
                fm.descent = max(textFm.descent, descent)
                fm.bottom = max(textFm.bottom, fm.descent)
                fm.leading = textFm.leading
            }

            return (width * scale).roundToInt()
        }

        override fun draw(canvas: Canvas, text: CharSequence?, start: Int, end: Int, x: Float, top: Int, y: Int, bottom: Int, paint: Paint) {
            val save = canvas.save()
            try {
                canvas.translate(x, y - (height - depth) * scale)
                if (scale != 1f) {
                    canvas.scale(scale, scale)
                }
                drawable.draw(canvas)
            } finally {
                canvas.restoreToCount(save)
            }
        }
    }
}
