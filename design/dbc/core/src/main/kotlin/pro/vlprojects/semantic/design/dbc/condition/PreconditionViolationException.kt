package pro.vlprojects.semantic.design.dbc.condition

import pro.vlprojects.semantic.design.dbc.ContractViolationException

public open class PreconditionViolationException(message: String) : ContractViolationException(message)
