package io.mayasoft.renpy.project.theme

import com.intellij.testFramework.fixtures.BasePlatformTestCase
import java.awt.Color

class RenPyColorThemeUtilTest : BasePlatformTestCase() {

    fun testComputeColorsDarkTheme() {
        val colors = RenPyColorThemeUtil.computeColors("#0099cc", false)

        assertEquals("#0099cc", colors.accentColor)
        assertEquals("#888888", colors.idleColor)
        assertEquals("#aaaaaa", colors.idleSmallColor)
        assertEquals("#ffffff", colors.selectedColor)
        assertEquals("#ffffff", colors.textColor)
        assertEquals("#ffffff", colors.interfaceTextColor)
        assertEquals("#8888887f", colors.insensitiveColor)
        assertTrue("Hover color should be lighter hex", colors.hoverColor.startsWith("#"))
        assertTrue("Muted color should be darker hex", colors.mutedColor.startsWith("#"))
    }

    fun testComputeColorsLightTheme() {
        val colors = RenPyColorThemeUtil.computeColors("#006699", true)

        assertEquals("#006699", colors.accentColor)
        assertEquals("#606060", colors.idleColor)
        assertEquals("#404040", colors.idleSmallColor)
        assertEquals("#000000", colors.selectedColor)
        assertEquals("#404040", colors.textColor)
        assertEquals("#404040", colors.interfaceTextColor)
        assertEquals("#6060607f", colors.insensitiveColor)
    }

    fun testNormalizeHex() {
        assertEquals("#aabbcc", RenPyColorThemeUtil.normalizeHex("#abc"))
        assertEquals("#0099cc", RenPyColorThemeUtil.normalizeHex("0099cc"))
        assertEquals("#112233", RenPyColorThemeUtil.normalizeHex("'#112233'"))
        assertEquals("#0099cc", RenPyColorThemeUtil.normalizeHex("invalid"))
    }

    fun testUpdateGuiRpyColors() {
        val original = """
# GUI colors
define gui.accent_color = '#000000'
define gui.idle_color = '#111111'
define gui.hover_color = '#222222'
define gui.selected_color = '#333333'
define gui.text_color = '#444444'
define gui.interface_text_color = '#555555'
""".trimIndent()

        val computed = RenPyColorThemeUtil.computeColors("#00a86b", false)
        val updated = RenPyColorThemeUtil.updateGuiRpyColors(original, computed)

        assertTrue(updated.contains("define gui.accent_color = '#00a86b'"))
        assertTrue(updated.contains("define gui.idle_color = '#888888'"))
        assertTrue(updated.contains("define gui.selected_color = '#ffffff'"))
        assertTrue(updated.contains("define gui.text_color = '#ffffff'"))
    }

    fun testTintImage() {
        // Create a 2x2 test image in memory
        val img = java.awt.image.BufferedImage(2, 2, java.awt.image.BufferedImage.TYPE_INT_ARGB)
        img.setRGB(0, 0, java.awt.Color.CYAN.rgb)
        img.setRGB(1, 1, java.awt.Color.WHITE.rgb)
        val baos = java.io.ByteArrayOutputStream()
        javax.imageio.ImageIO.write(img, "png", baos)
        val originalBytes = baos.toByteArray()

        val tintedBytes = RenPyColorThemeUtil.tintImage(originalBytes, Color.RED, false)
        assertNotNull(tintedBytes)
        assertTrue(tintedBytes.isNotEmpty())

        val readBack = javax.imageio.ImageIO.read(java.io.ByteArrayInputStream(tintedBytes))
        assertNotNull(readBack)
        assertEquals(2, readBack.width)
        assertEquals(2, readBack.height)
    }
}
