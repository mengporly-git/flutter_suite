package de.mariushoefler.flutterenhancementsuite

import com.intellij.codeInsight.lookup.LookupElementBuilder
import com.intellij.codeInsight.lookup.LookupElementDecorator
import com.intellij.codeInsight.lookup.LookupElementPresentation
import com.intellij.testFramework.fixtures.BasePlatformTestCase
import de.mariushoefler.flutterenhancementsuite.completion.FlutterIconCompletionContributor

class IconCompletionTest : BasePlatformTestCase() {
    private fun iconsAtCaret(code: String) = with(myFixture.configureByText("main.dart", code)) {
        FlutterIconCompletionContributor().iconsFor(checkNotNull(findElementAt(myFixture.caretOffset)))
    }

    fun testIconPreviewPreservesDartCompletion() {
        val icons = checkNotNull(iconsAtCaret("final icon = lib.FontAwesome.gl<caret>ass;"))
        val original = LookupElementBuilder.create("glass").withTypeText("IconData")
        val contributor = FlutterIconCompletionContributor()
        val preview = contributor.decorate(original, icons)
        assertSame(original, (preview as LookupElementDecorator<*>).delegate)
        assertNotNull(LookupElementPresentation.renderElement(preview).typeIcon)
        val unknown = LookupElementBuilder.create("unknownIconName")
        assertSame(unknown, contributor.decorate(unknown, icons))
    }

    fun testUnrelatedExpressionsAreIgnored() {
        assertNull(iconsAtCaret("final icon = Other.<caret>glass;"))
        assertNull(iconsAtCaret("final icon = FontAwesome + <caret>glass;"))
    }
}
