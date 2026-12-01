package io.mayasoft.renpy.execution

import com.intellij.execution.actions.ConfigurationContext
import com.intellij.execution.actions.RunConfigurationProducer
import com.intellij.openapi.actionSystem.CommonDataKeys
import com.intellij.openapi.actionSystem.impl.SimpleDataContext
import com.intellij.openapi.util.Ref
import com.intellij.testFramework.fixtures.BasePlatformTestCase

class RenPyRunConfigurationProducerTest : BasePlatformTestCase() {

    fun testSetupConfigurationFromScriptFile() {
        val script = myFixture.addFileToProject("game/script.rpy", "label start:\n    return\n")
        val dataContext = SimpleDataContext.builder()
            .add(CommonDataKeys.PROJECT, project)
            .add(CommonDataKeys.PSI_ELEMENT, script)
            .add(CommonDataKeys.VIRTUAL_FILE, script.virtualFile)
            .build()

        val context = ConfigurationContext.getFromContext(dataContext)
        val producer = RunConfigurationProducer.getInstance(RenPyRunConfigurationProducer::class.java)
        val configurationFromContext = producer.createConfigurationFromContext(context)

        assertNotNull("Expected RunConfigurationFromContext to be created", configurationFromContext)
        val config = configurationFromContext!!.configuration as RenPyRunConfiguration
        assertEquals("run", config.command)
        assertTrue(config.name.startsWith("Run Game"))
        val expectedDir = script.virtualFile.parent.parent.path
        assertEquals(expectedDir, config.gameDirectory)
    }
}
