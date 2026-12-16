package pro.vlprojects.semantic.correctness.rule

public class BusinessRule<in T> internal constructor(
    private val satisfied: T.() -> Boolean,
    private val message: T.() -> String,
) {

    public fun check(target: T) {
        if (target.satisfied()) return
        throw target.message().let(::BusinessRuleException)
    }
}
