package pro.vlprojects.semantic.type.factory

import pro.vlprojects.semantic.type.Typed

public abstract class TypedLongFactory<T : Typed<Long>>(
    transform: (Long) -> T,
) : TypedFactory<T, Long>(transform, String::toLong)
