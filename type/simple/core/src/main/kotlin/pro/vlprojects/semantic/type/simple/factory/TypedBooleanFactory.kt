package pro.vlprojects.semantic.type.simple.factory

import pro.vlprojects.semantic.type.simple.Typed

public abstract class TypedBooleanFactory<T : Typed<Boolean>>(
    transform: (Boolean) -> T,
) : TypedFactory<T, Boolean>(transform, String::toBooleanStrict)
