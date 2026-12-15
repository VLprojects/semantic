package pro.vlprojects.semantic.design.dbc.condition

import kotlin.contracts.ExperimentalContracts
import kotlin.contracts.InvocationKind
import kotlin.contracts.contract

@OptIn(ExperimentalContracts::class)
public inline fun pre(condition: Boolean, message: () -> String) {
    contract {
        returns() implies condition
        callsInPlace(message, InvocationKind.AT_MOST_ONCE)
    }
    if (condition) return

    throw message().let(::PreconditionViolationException)
}

@OptIn(ExperimentalContracts::class)
public inline fun post(condition: Boolean, message: () -> String) {
    contract {
        returns() implies condition
        callsInPlace(message, InvocationKind.AT_MOST_ONCE)
    }
    if (condition) return

    throw message().let(::PostconditionViolationException)
}
