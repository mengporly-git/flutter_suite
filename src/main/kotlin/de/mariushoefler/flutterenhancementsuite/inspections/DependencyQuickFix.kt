package de.mariushoefler.flutterenhancementsuite.inspections

import com.intellij.codeInsight.intention.FileModifier.SafeFieldForPreview
import com.intellij.codeInsight.intention.preview.IntentionPreviewUtils
import com.intellij.codeInspection.LocalQuickFixOnPsiElement
import com.intellij.openapi.project.Project
import com.intellij.psi.PsiDocumentManager
import com.intellij.psi.PsiElement
import com.intellij.psi.PsiFile
import de.mariushoefler.flutterenhancementsuite.models.VersionDescription
import de.mariushoefler.flutterenhancementsuite.utils.FileParser
import de.mariushoefler.flutterenhancementsuite.utils.FlutterProjectUtils

class DependencyQuickFix(
    psiElement: PsiElement,
    @SafeFieldForPreview private val updates: List<VersionDescription>,
    private val forcePubGet: Boolean
) : LocalQuickFixOnPsiElement(psiElement) {
    override fun getFamilyName(): String = if (updates.size > 1) "Update all packages" else "Update package"

    override fun startInWriteAction() = true

    override fun getText(): String =
        if (!forcePubGet && updates.size == 1) "Update package without running pub get" else familyName

    override fun invoke(project: Project, file: PsiFile, startElement: PsiElement, endElement: PsiElement) {
        val document = file.viewProvider.document ?: return
        val inPreview = IntentionPreviewUtils.isIntentionPreviewActive()
        if (!inPreview) PsiDocumentManager.getInstance(project).commitDocument(document)

        val dependencies = FileParser.collectDependencies(file)
        val replacements = updates.mapNotNull { update ->
            val scalar = dependencies[update.dependency] ?: return@mapNotNull null
            val quote = scalar.text.first()
            val newConstraint = "^${update.latestVersion}"
            val replacement = if (quote == '\'' || quote == '"') "$quote$newConstraint$quote" else newConstraint
            scalar.textRange to replacement
        }
        if (replacements.isEmpty()) return

        for ((range, replacement) in replacements.sortedByDescending { it.first.startOffset }) {
            document.replaceString(range.startOffset, range.endOffset, replacement)
        }
        if (forcePubGet && !inPreview) FlutterProjectUtils.runPackagesGet(file, project)
    }
}
