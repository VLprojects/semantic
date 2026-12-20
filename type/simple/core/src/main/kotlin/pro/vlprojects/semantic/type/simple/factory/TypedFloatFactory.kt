package pro.vlprojects.semantic.type.simple.factory

import pro.vlprojects.semantic.type.simple.Typed

public abstract class TypedFloatFactory<T : Typed<Float>>(
    transform: (Float) -> T,
) : TypedFactory<T, Float>(transform, String::toFloat)
