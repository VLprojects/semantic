package pro.vlprojects.semantic.type.factory

import pro.vlprojects.semantic.type.Typed

public abstract class TypedIntFactory<T : Typed<Int>>(
    transform: (Int) -> T,
) : TypedFactory<T, Int>(transform, String::toInt)
