package sk.typecek.jetbrains.highlight

enum class TypecekHostKind {
    TypeScript,
    Html,
    Scss,
    Plain;

    companion object {
        fun fromFileName(name: String?): TypecekHostKind =
            when {
                name?.endsWith(".ts.tc") == true -> TypeScript
                name?.endsWith(".html.tc") == true -> Html
                name?.endsWith(".scss.tc") == true -> Scss
                name?.endsWith(".css.tc") == true -> Scss
                else -> Plain
            }
    }
}
