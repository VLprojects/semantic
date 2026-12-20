package pro.vlprojects.semantic.type.simple.factory

import pro.vlprojects.semantic.type.simple.Typed

public abstract class TypedLongFactory<T : Typed<Long>>(
    transform: (Long) -> T,
) : TypedFactory<T, Long>(transform, String::toLong)
