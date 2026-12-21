package com.orgzly.android.ui.views.style

/**
 * Marks a LaTeX math fragment in the parsed text.
 *
 * The span covers the whole fragment, delimiters included, which stays in the text
 * unchanged, so offsets between the source and the displayed text are not affected.
 * [com.orgzly.android.ui.MathRenderer] then draws the formula over that range.
 *
 * @param latex the formula, without delimiters (or the whole environment for `\begin{align}` and similar)
 * @param display true for display (block) math, false for inline math
 */
class MathSpan(val latex: String, val display: Boolean)
