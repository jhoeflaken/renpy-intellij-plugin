package io.mayasoft.renpy.execution

import com.intellij.execution.configurations.LocatableRunConfigurationOptions
import com.intellij.openapi.components.StoredProperty

class RenPyRunConfigurationOptions : LocatableRunConfigurationOptions() {

    private val myGameDirectory: StoredProperty<String?> = string("").provideDelegate(this, "gameDirectory")
    private val myCommand: StoredProperty<String?> = string("run").provideDelegate(this, "command")
    private val mySdkPath: StoredProperty<String?> = string("").provideDelegate(this, "sdkPath")
    private val myAdditionalArguments: StoredProperty<String?> = string("").provideDelegate(this, "additionalArguments")

    var gameDirectory: String?
        get() = myGameDirectory.getValue(this)
        set(value) = myGameDirectory.setValue(this, value)

    var command: String?
        get() = myCommand.getValue(this) ?: "run"
        set(value) = myCommand.setValue(this, value)

    var sdkPath: String?
        get() = mySdkPath.getValue(this)
        set(value) = mySdkPath.setValue(this, value)

    var additionalArguments: String?
        get() = myAdditionalArguments.getValue(this)
        set(value) = myAdditionalArguments.setValue(this, value)
}
