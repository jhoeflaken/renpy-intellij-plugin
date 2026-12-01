package io.mayasoft.renpy.benchmark

import com.intellij.psi.util.PsiTreeUtil
import com.intellij.testFramework.fixtures.BasePlatformTestCase
import io.mayasoft.renpy.flow.RenPyStoryFlowBuilder
import io.mayasoft.renpy.language.RenPyFile
import io.mayasoft.renpy.psi.RenPyLabelStatement
import kotlin.system.measureTimeMillis

class RenPyPerformanceBenchmarkTest : BasePlatformTestCase() {

    fun testLargeProjectIndexingAndParsingPerformance() {
        val totalLabels = 250
        val sb = StringBuilder()
        sb.appendLine("label start:")
        sb.appendLine("    jump label_1\n")

        for (i in 1 until totalLabels) {
            sb.appendLine("label label_$i:")
            sb.appendLine("    \"Dialogue step $i\"")
            sb.appendLine("    \$ current_step = $i")
            if (i % 5 == 0) {
                sb.appendLine("    menu:")
                sb.appendLine("        \"Branch A\":")
                sb.appendLine("            jump label_${i + 1}")
                sb.appendLine("        \"Branch B\":")
                sb.appendLine("            jump label_${(i + 2).coerceAtMost(totalLabels - 1)}")
            } else {
                sb.appendLine("    jump label_${(i + 1).coerceAtMost(totalLabels - 1)}")
            }
            sb.appendLine()
        }
        sb.appendLine("label label_${totalLabels - 1}:")
        sb.appendLine("    \"End of story\"")
        sb.appendLine("    return\n")

        val parseTime = measureTimeMillis {
            val file = myFixture.configureByText("large_script.rpy", sb.toString()) as RenPyFile
            assertNotNull(file)
            val labels = PsiTreeUtil.findChildrenOfType(file, RenPyLabelStatement::class.java)
            assertTrue("Should parse at least 200 labels", labels.size >= 200)
        }

        assertTrue("Large script with $totalLabels labels should parse in under 3000ms (took ${parseTime}ms)", parseTime < 3000)

        val flowTime = measureTimeMillis {
            val file = myFixture.file as RenPyFile
            val graph = RenPyStoryFlowBuilder.buildFromFile(file)
            assertNotNull(graph)
            assertTrue(graph.nodes.size >= totalLabels)
            val mermaid = graph.toMermaid()
            assertTrue(mermaid.isNotEmpty())
        }

        assertTrue("Story flow graph for $totalLabels labels should build in under 2000ms (took ${flowTime}ms)", flowTime < 2000)
    }
}
