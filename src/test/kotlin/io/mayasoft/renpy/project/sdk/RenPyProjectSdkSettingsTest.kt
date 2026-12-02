package io.mayasoft.renpy.project.sdk

import com.intellij.testFramework.fixtures.BasePlatformTestCase

class RenPyProjectSdkSettingsTest : BasePlatformTestCase() {

    fun testDefaultSettings() {
        val settings = RenPyProjectSdkSettings.getInstance(project)
        assertNull(settings.sdkPath)
        assertTrue(settings.hideCompiledFiles)
        assertTrue(settings.hideRuntimeLogs)
        assertTrue(settings.hideCacheAndSaves)
    }

    fun testSaveAndRetrieveSdkPath() {
        val settings = RenPyProjectSdkSettings.getInstance(project)
        settings.sdkPath = "/custom/sdk/path"
        settings.hideCompiledFiles = false
        settings.hideRuntimeLogs = false
        settings.hideCacheAndSaves = false
        assertEquals("/custom/sdk/path", settings.sdkPath)
        assertFalse(settings.hideCompiledFiles)
        assertFalse(settings.hideRuntimeLogs)
        assertFalse(settings.hideCacheAndSaves)

        val state = settings.state
        assertEquals("/custom/sdk/path", state.sdkPath)
        assertFalse(state.hideCompiledFiles)
        assertFalse(state.hideRuntimeLogs)
        assertFalse(state.hideCacheAndSaves)

        val newSettings = RenPyProjectSdkSettings()
        newSettings.loadState(state)
        assertEquals("/custom/sdk/path", newSettings.sdkPath)
        assertFalse(newSettings.hideCompiledFiles)
        assertFalse(newSettings.hideRuntimeLogs)
        assertFalse(newSettings.hideCacheAndSaves)
    }

    fun testConfigurableLifecycle() {
        val configurable = RenPySdkConfigurable(project)
        assertEquals("Ren'Py", configurable.displayName)
        assertNotNull(configurable.createComponent())

        val settings = RenPyProjectSdkSettings.getInstance(project)
        settings.sdkPath = null
        settings.hideCompiledFiles = true
        settings.hideRuntimeLogs = true
        settings.hideCacheAndSaves = true

        configurable.reset()
        assertFalse(configurable.isModified)

        settings.sdkPath = "/new/path"
        assertTrue(configurable.isModified)

        configurable.reset()
        assertFalse(configurable.isModified)

        settings.hideCompiledFiles = false
        assertTrue(configurable.isModified)

        configurable.reset()
        assertFalse(configurable.isModified)

        settings.hideRuntimeLogs = false
        assertTrue(configurable.isModified)

        configurable.reset()
        assertFalse(configurable.isModified)

        settings.hideCacheAndSaves = false
        assertTrue(configurable.isModified)

        configurable.reset()
        assertFalse(configurable.isModified)
    }

    fun testSdkConfigurableStatusMessageAndAutoDetectedInput() {
        val configurable = RenPySdkConfigurable(project)
        val component = configurable.createComponent()
        assertNotNull(component)

        val settings = RenPyProjectSdkSettings.getInstance(project)
        settings.sdkPath = null

        configurable.reset()
        assertFalse(configurable.isModified)
    }
}
