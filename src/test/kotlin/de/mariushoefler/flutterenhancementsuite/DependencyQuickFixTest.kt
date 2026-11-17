package de.mariushoefler.flutterenhancementsuite

import com.intellij.codeInsight.daemon.impl.AnnotationHolderImpl
import com.intellij.lang.annotation.AnnotationSession
import com.intellij.openapi.command.WriteCommandAction
import com.intellij.testFramework.fixtures.BasePlatformTestCase
import de.mariushoefler.flutterenhancementsuite.inspections.DependencyQuickFix
import de.mariushoefler.flutterenhancementsuite.inspections.PackageUpdateExternalAnnotator
import de.mariushoefler.flutterenhancementsuite.utils.FileParser

class DependencyQuickFixTest : BasePlatformTestCase() {
    @Suppress("DEPRECATION")
    fun testUpdatesDirectDependenciesAndPreservesOtherEntries() {
        val pubspec = """
            dependencies:
              first: ^1.0.0 # keep this
              current: ^2.0.0
              local:
                path: ../local
              ranged: '>=1.0.0 <3.0.0'
            dependency_overrides:
              first: 1.0.0
            dev_dependencies:
              second: "1.0.0+2"
        """.trimIndent()
        val file = myFixture.configureByText("pubspec.yaml", pubspec)
        val dependencies = FileParser.collectDependencies(file)
        val updates = FileParser.checkVersions(dependencies.keys) { name ->
            if (name == "second") "1.0.0+10" else "2.0.0"
        }

        assertEquals(listOf("first", "second"), updates.map { it.dependency.name })
        val holder = AnnotationHolderImpl(AnnotationSession(file), false)
        holder.runAnnotatorWithContext(file) { _, annotations ->
            PackageUpdateExternalAnnotator().apply(file, updates, annotations)
        }
        val actions = holder.first().quickFixes.orEmpty().map { it.quickFix }
        assertEquals(
            listOf("Update package", "Update package without running pub get", "Update all packages"),
            actions.map { it.text }
        )
        myFixture.checkPreviewAndLaunchAction(actions.last())

        myFixture.checkResult(
            pubspec.replace("first: ^1.0.0", "first: ^2.0.0")
                .replace("second: \"1.0.0+2\"", "second: \"^1.0.0+10\"")
        )
    }

    fun testSkipsDependencyChangedSinceUpdateCheck() {
        val file = myFixture.configureByText(
            "pubspec.yaml",
            "dependencies:\n  first: ^1.0.0\n  second: ^1.0.0"
        )
        val dependencies = FileParser.collectDependencies(file)
        val updates = FileParser.checkVersions(dependencies.keys) { "2.0.0" }
        val anchor = dependencies.getValue(updates.first().dependency)
        val secondRange = dependencies.getValue(updates.last().dependency).textRange
        val fix = DependencyQuickFix(anchor, updates, forcePubGet = false)
        WriteCommandAction.runWriteCommandAction(project) {
            myFixture.editor.document.replaceString(secondRange.startOffset, secondRange.endOffset, "^3.0.0")
            fix.invoke(project, file, anchor, anchor)
        }

        myFixture.checkResult("dependencies:\n  first: ^2.0.0\n  second: ^3.0.0")
    }
}
