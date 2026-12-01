package io.mayasoft.renpy.project.sdk

import com.intellij.testFramework.fixtures.BasePlatformTestCase

class RenPyProjectSdkSettingsTest : BasePlatformTestCase() {

    fun testDefaultSettings() {
        val settings = RenPyProjectSdkSettings.getInstance(project)
        assertNull(settings.sdkPath)
    }

    fun testSaveAndRetrieveSdkPath() {
        val settings = RenPyProjectSdkSettings.getInstance(project)
        settings.sdkPath = "/custom/sdk/path"
        assertEquals("/custom/sdk/path", settings.sdkPath)

        val state = settings.state
        assertEquals("/custom/sdk/path", state.sdkPath)

        val newSettings = RenPyProjectSdkSettings()
        newSettings.loadState(state)
        assertEquals("/custom/sdk/path", newSettings.sdkPath)
    }

    fun testConfigurableLifecycle() {
        val configurable = RenPySdkConfigurable(project)
        assertEquals("Ren'Py SDK", configurable.displayName)
        assertNotNull(configurable.createComponent())

        val settings = RenPyProjectSdkSettings.getInstance(project)
        settings.sdkPath = null

        configurable.reset()
        assertFalse(configurable.isModified)

        settings.sdkPath = "/new/path"
        assertTrue(configurable.isModified)

        configurable.reset()
        assertFalse(configurable.isModified)
    }
}
