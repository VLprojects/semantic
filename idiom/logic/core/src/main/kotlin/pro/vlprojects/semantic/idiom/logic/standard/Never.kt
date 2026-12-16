package pro.vlprojects.semantic.idiom.logic.standard

internal data object Never : StandardPredicate<Any?> {
    override fun evaluate(target: Any?): Boolean = false
}
