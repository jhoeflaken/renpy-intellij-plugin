package io.mayasoft.renpy.launcher

import java.io.File

object RenPyEditPyGenerator {

    fun generateEditPyContent(ideCommand: String? = null): String {
        val commandList = if (ideCommand != null) {
            "[\"$ideCommand\"]"
        } else {
            "[\"idea64.exe\", \"pycharm64.exe\", \"idea\", \"pycharm\", \"idea.sh\", \"pycharm.sh\"]"
        }

        return """
            # .edit.py - Ren'Py Launcher Editor Integration for JetBrains IDEs (IntelliJ IDEA / PyCharm)
            # Generated automatically by renpy-intellij-plugin

            import os
            import subprocess
            import renpy.editor

            class JetBrainsEditor(renpy.editor.Editor):
                def __init__(self):
                    super(JetBrainsEditor, self).__init__()
                    self.candidates = $commandList

                def find_executable(self):
                    custom = os.environ.get("JETBRAINS_IDE")
                    if custom and os.path.exists(custom):
                        return custom
                    for candidate in self.candidates:
                        try:
                            # Test if executable is in PATH
                            subprocess.Popen([candidate, "--version"], stdout=subprocess.PIPE, stderr=subprocess.PIPE)
                            return candidate
                        except Exception:
                            continue
                    return self.candidates[0]

                def open(self, filename, line=None, **kwargs):
                    exe = self.find_executable()
                    args = [exe]
                    if line:
                        args.extend(["--line", str(line)])
                    args.append(filename)
                    try:
                        subprocess.Popen(args)
                    except Exception as e:
                        print("Failed to launch JetBrains IDE editor:", e)

            renpy.editor.editor = JetBrainsEditor()
        """.trimIndent()
    }

    fun writeEditPy(targetDir: File, ideCommand: String? = null): File {
        val file = File(targetDir, ".edit.py")
        file.writeText(generateEditPyContent(ideCommand))
        return file
    }
}
