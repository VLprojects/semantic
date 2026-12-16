package pro.vlprojects.semantic.design.dbc

// Unchecked: Spring rolls a transaction back on a RuntimeException only.
public abstract class ContractViolationException(message: String) : RuntimeException(message)
