package pro.vlprojects.semantic.idiom.logic.standard

internal data object Always : StandardPredicate<Any?> {
    override fun evaluate(target: Any?): Boolean = true
}
