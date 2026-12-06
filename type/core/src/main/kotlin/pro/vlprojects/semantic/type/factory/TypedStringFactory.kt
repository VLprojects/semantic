package pro.vlprojects.semantic.type.factory

import pro.vlprojects.semantic.type.Typed

public abstract class TypedStringFactory<T : Typed<String>>(
    transform: (String) -> T,
) : TypedFactory<T, String>(transform, { value -> value })
