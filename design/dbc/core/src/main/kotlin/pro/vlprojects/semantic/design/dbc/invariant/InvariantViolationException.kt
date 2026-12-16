package pro.vlprojects.semantic.design.dbc.invariant

import pro.vlprojects.semantic.design.dbc.ContractViolationException

public open class InvariantViolationException(message: String) : ContractViolationException(message)
