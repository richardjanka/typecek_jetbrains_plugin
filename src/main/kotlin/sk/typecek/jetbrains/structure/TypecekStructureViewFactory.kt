package sk.typecek.jetbrains.structure

import com.intellij.ide.structureView.StructureViewBuilder
import com.intellij.ide.structureView.StructureViewModel
import com.intellij.ide.structureView.StructureViewModelBase
import com.intellij.ide.structureView.StructureViewTreeElement
import com.intellij.ide.structureView.TreeBasedStructureViewBuilder
import com.intellij.ide.util.treeView.smartTree.SortableTreeElement
import com.intellij.lang.PsiStructureViewFactory
import com.intellij.navigation.ItemPresentation
import com.intellij.openapi.editor.Editor
import com.intellij.psi.PsiFile
import com.intellij.psi.util.PsiTreeUtil
import sk.typecek.jetbrains.TypecekIcons
import sk.typecek.jetbrains.lang.TypecekFile
import sk.typecek.jetbrains.psi.TypecekBlockStatement
import sk.typecek.jetbrains.psi.TypecekImportTag
import sk.typecek.jetbrains.psi.TypecekPartialTag
import javax.swing.Icon

class TypecekStructureViewFactory : PsiStructureViewFactory {
    override fun getStructureViewBuilder(psiFile: PsiFile): StructureViewBuilder? {
        if (psiFile !is TypecekFile) return null
        return object : TreeBasedStructureViewBuilder() {
            override fun createStructureViewModel(editor: Editor?): StructureViewModel =
                TypecekStructureViewModel(psiFile)
        }
    }
}

private class TypecekStructureViewModel(file: TypecekFile) :
    StructureViewModelBase(file, TypecekStructureViewElement(file)),
    StructureViewModel.ElementInfoProvider {

    override fun isAlwaysShowsPlus(element: StructureViewTreeElement): Boolean = false
    override fun isAlwaysLeaf(element: StructureViewTreeElement): Boolean =
        element.value !is TypecekFile && element.value !is TypecekBlockStatement
}

private class TypecekStructureViewElement(private val element: com.intellij.psi.PsiElement) :
    StructureViewTreeElement, SortableTreeElement {

    override fun getValue(): Any = element
    override fun navigate(requestFocus: Boolean) {
        (element as? com.intellij.pom.Navigatable)?.navigate(requestFocus)
    }
    override fun canNavigate(): Boolean = (element as? com.intellij.pom.Navigatable)?.canNavigate() ?: false
    override fun canNavigateToSource(): Boolean = canNavigate()

    override fun getAlphaSortKey(): String = (presentation.presentableText ?: "")

    override fun getPresentation(): ItemPresentation = object : ItemPresentation {
        override fun getPresentableText(): String = when (element) {
            is TypecekFile -> element.name
            is TypecekImportTag -> "import ${element.typeName ?: "?"} from ${element.fromPath ?: "?"}"
            is TypecekPartialTag -> "> ${element.partialPath ?: "?"}"
            is TypecekBlockStatement -> "#${element.directiveName ?: "?"}"
            else -> element.text.take(40)
        }

        override fun getIcon(unused: Boolean): Icon? = when (element) {
            is TypecekFile -> TypecekIcons.FILE
            else -> null
        }
    }

    override fun getChildren(): Array<StructureViewTreeElement> {
        val children = mutableListOf<StructureViewTreeElement>()
        if (element is TypecekFile) {
            PsiTreeUtil.findChildrenOfAnyType(element, TypecekImportTag::class.java).forEach {
                children += TypecekStructureViewElement(it)
            }
            element.children.forEach { collectBlocks(it, children) }
            PsiTreeUtil.findChildrenOfAnyType(element, TypecekPartialTag::class.java).forEach {
                children += TypecekStructureViewElement(it)
            }
        } else if (element is TypecekBlockStatement) {
            element.children.forEach { collectBlocks(it, children) }
        }
        return children.toTypedArray()
    }

    private fun collectBlocks(child: com.intellij.psi.PsiElement, into: MutableList<StructureViewTreeElement>) {
        if (child is TypecekBlockStatement) {
            into += TypecekStructureViewElement(child)
        } else {
            child.children.forEach { collectBlocks(it, into) }
        }
    }
}
