package de.mariushoefler.flutterenhancementsuite.utils

import com.intellij.psi.PsiFile
import com.jetbrains.lang.dart.util.PubspecYamlUtil
import java.util.regex.Pattern

const val REGEX_DEPENDENCY =
    """^\s*(?!version|sdk|ref)\S+:\s*[<|=>^]*([0-9]+\.[0-9]+\.[0-9]+\+?\S*)"""

fun String.isPubPackageName(): Boolean {
    val regexPattern = Pattern.compile(REGEX_DEPENDENCY)
    return regexPattern.matcher(this).find()
}

fun PsiFile.isPubspecFile(): Boolean {
    return PubspecYamlUtil.isPubspecFile(this.virtualFile)
}
