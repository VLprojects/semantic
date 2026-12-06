package pro.vlprojects.semantic.type

public abstract class TypedLongFactory<T : Typed<Long>>(
    transform: (Long) -> T,
) : TypedFactory<T, Long>(transform, String::toLong)
