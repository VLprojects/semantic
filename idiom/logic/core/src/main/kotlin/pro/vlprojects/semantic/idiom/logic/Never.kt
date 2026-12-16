package pro.vlprojects.semantic.idiom.logic

public data object Never : Predicate<Any?> {

    override fun evaluate(target: Any?): Boolean = false
}
