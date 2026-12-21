package com.orgzly.android.util

import com.orgzly.android.ui.views.style.MathSpan
import org.hamcrest.CoreMatchers.equalTo
import org.hamcrest.MatcherAssert.assertThat
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner
import org.robolectric.ParameterizedRobolectricTestRunner.Parameters
import org.robolectric.annotation.Config

@RunWith(ParameterizedRobolectricTestRunner::class)
@Config(sdk = [36])
class OrgFormatterMathTest(private val param: Parameter) : OrgFormatterTest() {

    data class Math(val start: Int, val end: Int, val latex: String, val display: Boolean)

    data class Parameter(
        val inputString: String,
        val outputString: String,
        val expected: List<Math>)

    companion object {
        @JvmStatic
        @Parameters(name = "{index}: {0}")
        fun data(): Collection<Parameter> {
            return listOf(
                // Inline
                Parameter("\$x\$", "\$x\$", listOf(Math(0, 3, "x", false))),
                Parameter("Euler: \$e^{i\\pi}+1=0\$.", "Euler: \$e^{i\\pi}+1=0\$.", listOf(Math(7, 21, "e^{i\\pi}+1=0", false))),
                Parameter("a \\(x^2\\) b", "a \\(x^2\\) b", listOf(Math(2, 9, "x^2", false))),
                Parameter("\$a\$ and \$b\$", "\$a\$ and \$b\$", listOf(Math(0, 3, "a", false), Math(8, 11, "b", false))),

                // Display
                Parameter("\$\$\\sum_i x_i\$\$", "\$\$\\sum_i x_i\$\$", listOf(Math(0, 14, "\\sum_i x_i", true))),
                Parameter("\\[\n\\int_0^1 f\n\\]", "\\[\n\\int_0^1 f\n\\]", listOf(Math(0, 16, "\\int_0^1 f", true))),
                Parameter(
                    "\\begin{equation}\na=b\n\\end{equation}",
                    "\\begin{equation}\na=b\n\\end{equation}",
                    listOf(Math(0, 35, "a=b", true))),
                Parameter(
                    "\\begin{align*}a&=b\\end{align*}",
                    "\\begin{align*}a&=b\\end{align*}",
                    listOf(Math(0, 30, "\\begin{align*}a&=b\\end{align*}", true))),

                // Not math
                Parameter("It costs \$5 and \$10.", "It costs \$5 and \$10.", emptyList()),
                Parameter("\$ x \$", "\$ x \$", emptyList()),
                Parameter("\\\$x\\\$", "\\\$x\\\$", emptyList()),
                Parameter("\$x\$1", "\$x\$1", emptyList()),
                Parameter("=\$x\$= and ~\\(y\\)~", "\$x\$ and \\(y\\)", emptyList()),
                Parameter("#+begin_src latex\n\$x\$\n#+end_src", "#+begin_src latex\n\$x\$\n#+end_src", emptyList()),

                // Markup must not touch the inside of formulas
                Parameter("\$a_1 * b_2 * c\$", "\$a_1 * b_2 * c\$", listOf(Math(0, 15, "a_1 * b_2 * c", false))),
                Parameter("\$x_i\$ and \$y_i\$", "\$x_i\$ and \$y_i\$", listOf(Math(0, 5, "x_i", false), Math(10, 15, "y_i", false))),
                Parameter("\$/a/\$", "\$/a/\$", listOf(Math(0, 5, "/a/", false))),

                // Markup around formulas still works, and formulas are kept
                Parameter("*bold \$x\$*", "bold \$x\$", listOf(Math(5, 8, "x", false))),
                Parameter("/a/ \$b\$ *c*", "a \$b\$ c", listOf(Math(2, 5, "b", false))),

                // Not inside bracket links
                Parameter("[[id:1][\$x\$]]", "\$x\$", emptyList())
            )
        }
    }

    @Test
    fun testMath() {
        val ssb = OrgFormatter.parse(param.inputString, context)

        val msg = "${param.inputString} -> $ssb"

        assertThat(msg, ssb.toString(), equalTo(param.outputString))

        val found = ssb.getSpans(0, ssb.length, MathSpan::class.java)
            .map { Math(ssb.getSpanStart(it), ssb.getSpanEnd(it), it.latex, it.display) }
            .sortedBy { it.start }

        assertThat(msg, found, equalTo(param.expected))
    }
}
