package pro.vlprojects.semantic.type.factory

import pro.vlprojects.semantic.type.Typed

public abstract class TypedDoubleFactory<T : Typed<Double>>(
    transform: (Double) -> T,
) : TypedFactory<T, Double>(transform, String::toDouble)
