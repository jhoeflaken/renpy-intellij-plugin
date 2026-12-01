package io.mayasoft.renpy.project.sdk

import com.intellij.openapi.components.PersistentStateComponent
import com.intellij.openapi.components.Service
import com.intellij.openapi.components.State
import com.intellij.openapi.components.Storage
import com.intellij.openapi.project.Project

@Service(Service.Level.PROJECT)
@State(
    name = "RenPyProjectSdkSettings",
    storages = [Storage("renpy.xml")]
)
class RenPyProjectSdkSettings : PersistentStateComponent<RenPyProjectSdkSettings.State> {

    data class State(
        var sdkPath: String? = null,
        var customExecutablePath: String? = null
    )

    private var myState = State()

    override fun getState(): State = myState

    override fun loadState(state: State) {
        myState = state
    }

    var sdkPath: String?
        get() = myState.sdkPath
        set(value) {
            myState.sdkPath = value
        }

    var customExecutablePath: String?
        get() = myState.customExecutablePath
        set(value) {
            myState.customExecutablePath = value
        }

    fun getEffectiveSdkPath(): String? {
        val configured = myState.sdkPath
        if (RenPySdkUtil.isValidRenPySdk(configured)) return configured
        return RenPySdkUtil.detectInstalledSdk()
    }

    companion object {
        fun getInstance(project: Project): RenPyProjectSdkSettings =
            project.getService(RenPyProjectSdkSettings::class.java)
    }
}
