package pro.vlprojects.semantic.type.simple.factory

import pro.vlprojects.semantic.type.simple.Typed

public abstract class TypedStringFactory<T : Typed<String>>(
    transform: (String) -> T,
) : TypedFactory<T, String>(transform, { value -> value })
