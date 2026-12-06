package pro.vlprojects.semantic.type

public abstract class TypedDoubleFactory<T : Typed<Double>>(
    transform: (Double) -> T,
) : TypedFactory<T, Double>(transform, String::toDouble)
