package pro.vlprojects.semantic.type

public abstract class TypedIntFactory<T : Typed<Int>>(
    transform: (Int) -> T,
) : TypedFactory<T, Int>(transform, String::toInt)
