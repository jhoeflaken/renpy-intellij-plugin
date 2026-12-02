package io.mayasoft.renpy.colors

import com.intellij.testFramework.fixtures.BasePlatformTestCase
import java.awt.Color

class RenPyColorLineMarkerProviderTest : BasePlatformTestCase() {

    fun testColorParsing() {
        val color6 = RenPyColorUtil.parseColor("\"#c8ffc8\"")
        assertNotNull(color6)
        assertEquals(200, color6!!.red)
        assertEquals(255, color6.green)
        assertEquals(200, color6.blue)
        assertEquals(255, color6.alpha)

        val color3 = RenPyColorUtil.parseColor("'#4bc'")
        assertNotNull(color3)
        assertEquals(0x44, color3!!.red)
        assertEquals(0xbb, color3.green)
        assertEquals(0xcc, color3.blue)

        val color8 = RenPyColorUtil.parseColor("\"#0099cc80\"")
        assertNotNull(color8)
        assertEquals(0x00, color8!!.red)
        assertEquals(0x99, color8.green)
        assertEquals(0xcc, color8.blue)
        assertEquals(0x80, color8.alpha)

        val color4 = RenPyColorUtil.parseColor("\"#1234\"")
        assertNotNull(color4)
        assertEquals(0x11, color4!!.red)
        assertEquals(0x22, color4.green)
        assertEquals(0x33, color4.blue)
        assertEquals(0x44, color4.alpha)

        assertNull(RenPyColorUtil.parseColor("\"not a color\""))
        assertNull(RenPyColorUtil.parseColor("\"#12\""))
        assertNull(RenPyColorUtil.parseColor("\"#12345\""))
    }

    fun testColorFormatting() {
        val formatted = RenPyColorUtil.formatColorHex(Color(255, 0, 128), "\"#000\"")
        assertEquals("\"#ff0080\"", formatted)

        val formattedSingle = RenPyColorUtil.formatColorHex(Color(0, 255, 0), "'#000'")
        assertEquals("'#00ff00'", formattedSingle)

        val formattedAlpha = RenPyColorUtil.formatColorHex(Color(0, 0, 255, 128), "\"#00000000\"")
        assertEquals("\"#0000ff80\"", formattedAlpha)
    }

    fun testColorProviderGetAndSetColor() {
        val file = myFixture.configureByText(
            "script.rpy",
            """
            define e = Character("Eileen", color="#c8ffc8")
            define gui.accent_color = '#0099cc'
            """.trimIndent()
        )

        val provider = RenPyColorLineMarkerProvider()

        // 1. Check Eileen's color
        val offset1 = file.text.indexOf("#c8ffc8")
        val element1 = file.findElementAt(offset1)
        assertNotNull(element1)
        val parent1 = element1!!.parent
        val color1 = provider.getColorFrom(element1) ?: provider.getColorFrom(parent1)
        assertNotNull(color1)
        assertEquals(200, color1!!.red)
        assertEquals(255, color1.green)
        assertEquals(200, color1.blue)

        // 2. Check gui.accent_color
        val offset2 = file.text.indexOf("#0099cc")
        val element2 = file.findElementAt(offset2)
        assertNotNull(element2)
        val parent2 = element2!!.parent
        val color2 = provider.getColorFrom(element2) ?: provider.getColorFrom(parent2)
        assertNotNull(color2)
        assertEquals(0x00, color2!!.red)
        assertEquals(0x99, color2.green)
        assertEquals(0xcc, color2.blue)

        // 3. Test setColorTo
        val target = if (provider.getColorFrom(element1) != null) element1 else parent1
        provider.setColorTo(target, Color(255, 0, 0))
        assertTrue(myFixture.editor.document.text.contains("#ff0000"))

        // 4. Test calling setColorTo again or on invalidated element (closing dialog or dragging)
        // Should not throw PsiInvalidElementAccessException
        provider.setColorTo(target, Color(0, 255, 0))
    }
    fun testGutterColorMarkerCount() {
        myFixture.configureByText(
            "script.rpy",
            """
            define e = Character("Eileen", color="#c8ffc8")
            """.trimIndent()
        )
        val gutters = myFixture.findAllGutters()
        val colorGutters = gutters.filter { (it.tooltipText != null && it.tooltipText!!.contains("color", ignoreCase = true)) || it.icon != null }
        assertEquals(1, colorGutters.size)
    }
}
