package sk.typecek.jetbrains.highlight

import com.intellij.lang.BracePair
import com.intellij.lang.PairedBraceMatcher
import com.intellij.psi.PsiFile
import com.intellij.psi.tree.IElementType
import sk.typecek.jetbrains.lang.TypecekTokenTypes

class TypecekBraceMatcher : PairedBraceMatcher {
    override fun getPairs(): Array<BracePair> = PAIRS

    override fun isPairedBracesAllowedBeforeType(lbraceType: IElementType, contextType: IElementType?): Boolean = true

    override fun getCodeConstructStart(file: PsiFile?, openingBraceOffset: Int): Int = openingBraceOffset

    companion object {
        private val PAIRS = arrayOf(
            BracePair(TypecekTokenTypes.TAG_OPEN, TypecekTokenTypes.TAG_CLOSE, true),
            BracePair(TypecekTokenTypes.TAG_OPEN_RAW, TypecekTokenTypes.TAG_CLOSE_RAW, true)
        )
    }
}
