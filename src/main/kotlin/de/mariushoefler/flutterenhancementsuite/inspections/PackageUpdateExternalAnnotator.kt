package de.mariushoefler.flutterenhancementsuite.inspections

import com.intellij.codeInspection.InspectionManager
import com.intellij.codeInspection.ProblemHighlightType
import com.intellij.lang.annotation.AnnotationHolder
import com.intellij.lang.annotation.ExternalAnnotator
import com.intellij.lang.annotation.HighlightSeverity
import com.intellij.openapi.project.DumbAware
import com.intellij.psi.PsiFile
import de.mariushoefler.flutterenhancementsuite.models.DependencyConstraint
import de.mariushoefler.flutterenhancementsuite.models.VersionDescription
import de.mariushoefler.flutterenhancementsuite.utils.FileParser
import de.mariushoefler.flutterenhancementsuite.utils.isPubspecFile

/**
 * Package Update Availability Annotator
 *
 * @author Marius Höfler
 * @since v1.5.0
 */
class PackageUpdateExternalAnnotator : ExternalAnnotator<Set<DependencyConstraint>, List<VersionDescription>>(), DumbAware {

    override fun collectInformation(file: PsiFile): Set<DependencyConstraint>? =
        if (file.isPubspecFile()) FileParser.collectDependencies(file).keys else null

    override fun doAnnotate(dependencies: Set<DependencyConstraint>?): List<VersionDescription> =
        FileParser.checkVersions(dependencies.orEmpty())

    override fun apply(file: PsiFile, annotationResult: List<VersionDescription>?, holder: AnnotationHolder) {
        if (annotationResult.isNullOrEmpty()) return
        val manager = InspectionManager.getInstance(file.project)
        val dependencies = FileParser.collectDependencies(file)
        val updates = annotationResult.filter { it.dependency in dependencies }

        for (update in updates) {
            val element = dependencies.getValue(update.dependency)
            val message = "There's a new version available: ${update.latestVersion}"
            val descriptor = manager.createProblemDescriptor(
                element, element, message, ProblemHighlightType.WARNING, true
            )
            val annotation = holder.newAnnotation(HighlightSeverity.WEAK_WARNING, "Update package")
                .range(element)
                .tooltip(message)
                .problemGroup { "Flutter" }
                .newLocalQuickFix(DependencyQuickFix(element, listOf(update), true), descriptor)
                .registerFix()
                .newLocalQuickFix(DependencyQuickFix(element, listOf(update), false), descriptor)
                .registerFix()

            if (updates.size > 1) {
                annotation.newLocalQuickFix(DependencyQuickFix(element, updates, true), descriptor).registerFix()
            }
            annotation.create()
        }
    }
}
