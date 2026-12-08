package pro.vlprojects.semantic.type.factory

import pro.vlprojects.semantic.type.Typed

public abstract class TypedFloatFactory<T : Typed<Float>>(
    transform: (Float) -> T,
) : TypedFactory<T, Float>(transform, String::toFloat)
