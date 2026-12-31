package de.mariushoefler.flutterenhancementsuite.refactoring

import com.intellij.openapi.project.Project
import com.intellij.openapi.vfs.VirtualFile
import com.jetbrains.lang.dart.ide.refactoring.ServerRefactoring
import org.dartlang.analysis.server.protocol.ExtractWidgetOptions
import org.dartlang.analysis.server.protocol.RefactoringFeedback
import org.dartlang.analysis.server.protocol.RefactoringKind

internal class WidgetFileRefactoring(project: Project, file: VirtualFile, offset: Int, length: Int) :
    ServerRefactoring(project, "Extract Widget", RefactoringKind.EXTRACT_WIDGET, file, offset, length) {

    private val widgetOptions = ExtractWidgetOptions("NewWidget")

    override fun getOptions() = widgetOptions

    // Widget extraction needs only the name supplied by the dialog.
    override fun setFeedback(feedback: RefactoringFeedback) = Unit

    fun updateName(name: String) {
        widgetOptions.name = name
        setOptions(true, null)
    }
}
