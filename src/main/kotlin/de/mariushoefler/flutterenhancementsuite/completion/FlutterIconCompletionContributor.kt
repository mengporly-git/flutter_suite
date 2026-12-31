package de.mariushoefler.flutterenhancementsuite.completion

import com.intellij.codeInsight.completion.CompletionContributor
import com.intellij.codeInsight.completion.CompletionParameters
import com.intellij.codeInsight.completion.CompletionResultSet
import com.intellij.codeInsight.lookup.LookupElement
import com.intellij.codeInsight.lookup.LookupElementDecorator
import com.intellij.codeInsight.lookup.LookupElementPresentation
import com.intellij.psi.PsiElement
import com.intellij.psi.util.PsiTreeUtil
import de.mariushoefler.flutterenhancementsuite.editor.FlutterIcons
import de.mariushoefler.flutterenhancementsuite.editor.icons.FontAwesomeIcons
import de.mariushoefler.flutterenhancementsuite.editor.icons.IonIcons
import de.mariushoefler.flutterenhancementsuite.editor.icons.MaterialCommunityIcons
import de.mariushoefler.flutterenhancementsuite.editor.icons.MdiIcons

class FlutterIconCompletionContributor : CompletionContributor() {
    override fun fillCompletionVariants(parameters: CompletionParameters, result: CompletionResultSet) {
        val icons = iconsFor(parameters.position) ?: return
        result.runRemainingContributors(parameters) { suggestion ->
            val original = suggestion.lookupElement
            val decorated = decorate(original, icons)
            result.passResult(if (decorated === original) suggestion else suggestion.withLookupElement(decorated))
        }
    }

    internal fun iconsFor(position: PsiElement): FlutterIcons<*>? {
        val dot = PsiTreeUtil.prevVisibleLeaf(position) ?: return null
        if (!dot.textMatches(".")) return null
        return when (PsiTreeUtil.prevVisibleLeaf(dot)?.text) {
            "FontAwesome" -> FontAwesomeIcons
            "Ionicons" -> IonIcons
            "MaterialCommunityIcons" -> MaterialCommunityIcons
            "MdiIcons" -> MdiIcons
            else -> null
        }
    }

    internal fun decorate(original: LookupElement, icons: FlutterIcons<*>): LookupElement {
        val icon = icons.getIcon(original.lookupString) ?: return original
        return object : LookupElementDecorator<LookupElement>(original) {
            override fun renderElement(presentation: LookupElementPresentation) {
                super.renderElement(presentation)
                presentation.setTypeText("", icon)
                presentation.isTypeIconRightAligned = true
            }
        }
    }
}
