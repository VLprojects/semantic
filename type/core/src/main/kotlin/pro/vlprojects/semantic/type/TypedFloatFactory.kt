package pro.vlprojects.semantic.type

public abstract class TypedFloatFactory<T : Typed<Float>>(
    transform: (Float) -> T,
) : TypedFactory<T, Float>(transform, String::toFloat)
