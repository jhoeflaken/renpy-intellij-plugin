package io.mayasoft.renpy.project.theme

import java.awt.Color
import java.awt.image.BufferedImage
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import javax.imageio.ImageIO

/**
 * Represents a Ren'Py GUI color scheme configuration.
 */
data class RenPyColorScheme(
    val name: String,
    val accentHex: String,
    val isLight: Boolean
) {
    override fun toString(): String = name
}

/**
 * Utility for Ren'Py color calculations, presets, and GUI theme generation.
 */
@Suppress("UseJBColor", "UndesirableClassUsage")
object RenPyColorThemeUtil {

    val PRESETS = listOf(
        RenPyColorScheme("Cyan / Dark (Default)", "#0099cc", false),
        RenPyColorScheme("Sky Blue / Dark", "#2c82c9", false),
        RenPyColorScheme("Emerald Green / Dark", "#00a86b", false),
        RenPyColorScheme("Coral Red / Dark", "#d9534f", false),
        RenPyColorScheme("Amethyst Purple / Dark", "#9b59b6", false),
        RenPyColorScheme("Sunset Orange / Dark", "#e67e22", false),
        RenPyColorScheme("Teal / Dark", "#1abc9c", false),
        RenPyColorScheme("Crimson / Dark", "#e74c3c", false),
        RenPyColorScheme("Gold / Dark", "#f1c40f", false),
        RenPyColorScheme("Rose Pink / Dark", "#e91e63", false),
        RenPyColorScheme("Navy Blue / Light", "#006699", true),
        RenPyColorScheme("Forest Green / Light", "#1e824c", true),
        RenPyColorScheme("Burgundy / Light", "#96281b", true),
        RenPyColorScheme("Deep Purple / Light", "#674172", true),
        RenPyColorScheme("Slate / Light", "#34495e", true),
        RenPyColorScheme("Custom...", "#0099cc", false)
    )

    data class ComputedGuiColors(
        val accentColor: String,
        val idleColor: String,
        val idleSmallColor: String,
        val hoverColor: String,
        val selectedColor: String,
        val insensitiveColor: String,
        val mutedColor: String,
        val hoverMutedColor: String,
        val textColor: String,
        val interfaceTextColor: String
    )

    fun computeColors(accentHex: String, isLight: Boolean): ComputedGuiColors {
        val cleanHex = normalizeHex(accentHex)
        val accent = parseColor(cleanHex)

        return if (!isLight) {
            // Dark Background Theme
            val hover = blend(accent, Color.WHITE, 0.4f)
            val muted = blend(accent, Color.BLACK, 0.6f)
            val hoverMuted = blend(accent, Color.BLACK, 0.4f)

            ComputedGuiColors(
                accentColor = toHex(accent),
                idleColor = "#888888",
                idleSmallColor = "#aaaaaa",
                hoverColor = toHex(hover),
                selectedColor = "#ffffff",
                insensitiveColor = "#8888887f",
                mutedColor = toHex(muted),
                hoverMutedColor = toHex(hoverMuted),
                textColor = "#ffffff",
                interfaceTextColor = "#ffffff"
            )
        } else {
            // Light Background Theme
            val hover = blend(accent, Color.BLACK, 0.25f)
            val muted = blend(accent, Color.WHITE, 0.6f)
            val hoverMuted = blend(accent, Color.WHITE, 0.4f)

            ComputedGuiColors(
                accentColor = toHex(accent),
                idleColor = "#606060",
                idleSmallColor = "#404040",
                hoverColor = toHex(hover),
                selectedColor = "#000000",
                insensitiveColor = "#6060607f",
                mutedColor = toHex(muted),
                hoverMutedColor = toHex(hoverMuted),
                textColor = "#404040",
                interfaceTextColor = "#404040"
            )
        }
    }

    fun normalizeHex(hex: String): String {
        val trimmed = hex.trim().removeSurrounding("'", "'").removeSurrounding("\"", "\"").trim().removePrefix("#")
        return when (trimmed.length) {
            3 -> "#" + trimmed.map { "$it$it" }.joinToString("")
            6, 8 -> "#$trimmed"
            else -> "#0099cc"
        }
    }

    private fun parseColor(hex: String): Color {
        val clean = hex.removePrefix("#")
        return try {
            val rgb = clean.take(6).toInt(16)
            Color(rgb)
        } catch (_: Exception) {
            Color(0, 153, 204)
        }
    }

    private fun toHex(color: Color): String {
        return String.format("#%02x%02x%02x", color.red, color.green, color.blue)
    }

    private fun blend(c1: Color, c2: Color, ratio: Float): Color {
        val r = (c1.red * (1f - ratio) + c2.red * ratio).toInt().coerceIn(0, 255)
        val g = (c1.green * (1f - ratio) + c2.green * ratio).toInt().coerceIn(0, 255)
        val b = (c1.blue * (1f - ratio) + c2.blue * ratio).toInt().coerceIn(0, 255)
        return Color(r, g, b)
    }

    /**
     * Tints an image byte array to match the specified accent color and light/dark theme.
     */
    fun tintImage(imageBytes: ByteArray, accentColor: Color, isLight: Boolean): ByteArray {
        try {
            val original = ImageIO.read(ByteArrayInputStream(imageBytes)) ?: return imageBytes
            val width = original.width
            val height = original.height
            val tinted = BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB)

            val hsb = FloatArray(3)
            Color.RGBtoHSB(accentColor.red, accentColor.green, accentColor.blue, hsb)
            val targetHue = hsb[0]
            val targetSat = hsb[1]

            for (y in 0 until height) {
                for (x in 0 until width) {
                    val argb = original.getRGB(x, y)
                    val alpha = (argb shr 24) and 0xff
                    if (alpha == 0) {
                        tinted.setRGB(x, y, 0)
                        continue
                    }

                    val red = (argb shr 16) and 0xff
                    val green = (argb shr 8) and 0xff
                    val blue = argb and 0xff

                    val pixelHsb = FloatArray(3)
                    Color.RGBtoHSB(red, green, blue, pixelHsb)

                    val newSat = (pixelHsb[1] * targetSat).coerceIn(0f, 1f)
                    var newBri = pixelHsb[2]

                    if (isLight) {
                        newBri = (1f - (1f - newBri) * 0.9f).coerceIn(0f, 1f)
                    }

                    val newRgb = Color.HSBtoRGB(targetHue, newSat, newBri)
                    val resultArgb = (alpha shl 24) or (newRgb and 0x00ffffff)
                    tinted.setRGB(x, y, resultArgb)
                }
            }

            val baos = ByteArrayOutputStream()
            ImageIO.write(tinted, "png", baos)
            return baos.toByteArray()
        } catch (_: Exception) {
            return imageBytes
        }
    }

    /**
     * Updates colors in an existing gui.rpy file content.
     */
    fun updateGuiRpyColors(content: String, colors: ComputedGuiColors): String {
        var result = content
        result = replaceOrAddDefine(result, "gui.accent_color", "'${colors.accentColor}'")
        result = replaceOrAddDefine(result, "gui.idle_color", "'${colors.idleColor}'")
        result = replaceOrAddDefine(result, "gui.idle_small_color", "'${colors.idleSmallColor}'")
        result = replaceOrAddDefine(result, "gui.hover_color", "'${colors.hoverColor}'")
        result = replaceOrAddDefine(result, "gui.selected_color", "'${colors.selectedColor}'")
        result = replaceOrAddDefine(result, "gui.insensitive_color", "'${colors.insensitiveColor}'")
        result = replaceOrAddDefine(result, "gui.muted_color", "'${colors.mutedColor}'")
        result = replaceOrAddDefine(result, "gui.hover_muted_color", "'${colors.hoverMutedColor}'")
        result = replaceOrAddDefine(result, "gui.text_color", "'${colors.textColor}'")
        result = replaceOrAddDefine(result, "gui.interface_text_color", "'${colors.interfaceTextColor}'")
        return result
    }

    private fun replaceOrAddDefine(text: String, variableName: String, value: String): String {
        val pattern = Regex("""(?m)^(\s*define\s+${Regex.escape(variableName)}\s*=\s*)(['"].*?['"]|#?[0-9a-fA-F]+|\S+)""")
        return if (pattern.containsMatchIn(text)) {
            pattern.replace(text) { matchResult ->
                matchResult.groupValues[1] + value
            }
        } else {
            "$text\ndefine $variableName = $value\n"
        }
    }
}
