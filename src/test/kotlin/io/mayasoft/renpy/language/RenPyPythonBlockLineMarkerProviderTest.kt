package io.mayasoft.renpy.language

import com.intellij.testFramework.fixtures.BasePlatformTestCase

class RenPyPythonBlockLineMarkerProviderTest : BasePlatformTestCase() {

    fun testPythonBlockGutterMarker() {
        myFixture.configureByText(
            "script.rpy",
            """
            init python:
                score = 100
                hero = "Alex"
            
            label start:
                "Hello"
                python:
                    score += 10
                return
            """.trimIndent()
        )

        val gutters = myFixture.findAllGutters()
        val pythonGutters = gutters.filter { it.tooltipText?.contains("Python Block", ignoreCase = true) == true }
        assertEquals(2, pythonGutters.size)
    }
}
