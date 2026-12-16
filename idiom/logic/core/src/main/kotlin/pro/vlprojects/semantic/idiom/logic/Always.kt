package pro.vlprojects.semantic.idiom.logic

public data object Always : Predicate<Any?> {

    override fun evaluate(target: Any?): Boolean = true
}
