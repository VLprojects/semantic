package pro.vlprojects.semantic.type.simple.factory

import pro.vlprojects.semantic.type.simple.Typed

public abstract class TypedDoubleFactory<T : Typed<Double>>(
    transform: (Double) -> T,
) : TypedFactory<T, Double>(transform, String::toDouble)
