package pro.vlprojects.semantic.type.simple.factory

import pro.vlprojects.semantic.type.simple.Typed

public abstract class TypedIntFactory<T : Typed<Int>>(
    transform: (Int) -> T,
) : TypedFactory<T, Int>(transform, String::toInt)
