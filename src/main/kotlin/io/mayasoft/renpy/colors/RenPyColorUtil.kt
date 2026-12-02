package io.mayasoft.renpy.colors

import java.awt.Color

/**
 * Utility functions for parsing and formatting hex color literals in Ren'Py scripts.
 * Supports #rgb, #rgba, #rrggbb, and #rrggbbaa in single or double quotes.
 */
@Suppress("UseJBColor")
object RenPyColorUtil {

    private val HEX_COLOR_REGEX = Regex("""^["']#([0-9a-fA-F]{3}|[0-9a-fA-F]{4}|[0-9a-fA-F]{6}|[0-9a-fA-F]{8})["']$""")

    /**
     * Parses a hex string literal like `"#c8ffc8"`, `"#4bc"`, `"#0099ccff"` into a [Color].
     */
    fun parseColor(text: String): Color? {
        val trimmed = text.trim()
        val match = HEX_COLOR_REGEX.matchEntire(trimmed) ?: return null
        val hex = match.groupValues[1]

        return try {
            when (hex.length) {
                3 -> { // #rgb -> #rrggbb
                    val r = hex.substring(0, 1).repeat(2).toInt(16)
                    val g = hex.substring(1, 2).repeat(2).toInt(16)
                    val b = hex.substring(2, 3).repeat(2).toInt(16)
                    Color(r, g, b)
                }
                4 -> { // #rgba -> #rrggbbaa
                    val r = hex.substring(0, 1).repeat(2).toInt(16)
                    val g = hex.substring(1, 2).repeat(2).toInt(16)
                    val b = hex.substring(2, 3).repeat(2).toInt(16)
                    val a = hex.substring(3, 4).repeat(2).toInt(16)
                    Color(r, g, b, a)
                }
                6 -> { // #rrggbb
                    val r = hex.substring(0, 2).toInt(16)
                    val g = hex.substring(2, 4).toInt(16)
                    val b = hex.substring(4, 6).toInt(16)
                    Color(r, g, b)
                }
                8 -> { // #rrggbbaa
                    val r = hex.substring(0, 2).toInt(16)
                    val g = hex.substring(2, 4).toInt(16)
                    val b = hex.substring(4, 6).toInt(16)
                    val a = hex.substring(6, 8).toInt(16)
                    Color(r, g, b, a)
                }
                else -> null
            }
        } catch (_: NumberFormatException) {
            null
        }
    }

    /**
     * Formats a [Color] into a hex string matching the quotation style of the original token.
     */
    fun formatColorHex(color: Color, originalText: String): String {
        val quote = if (originalText.startsWith("'")) "'" else "\""
        val hex = if (color.alpha == 255) {
            String.format("#%02x%02x%02x", color.red, color.green, color.blue)
        } else {
            String.format("#%02x%02x%02x%02x", color.red, color.green, color.blue, color.alpha)
        }
        return "$quote$hex$quote"
    }
}
