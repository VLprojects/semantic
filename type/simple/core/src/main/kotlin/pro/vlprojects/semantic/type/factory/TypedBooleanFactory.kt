package pro.vlprojects.semantic.type.factory

import pro.vlprojects.semantic.type.Typed

public abstract class TypedBooleanFactory<T : Typed<Boolean>>(
    transform: (Boolean) -> T,
) : TypedFactory<T, Boolean>(transform, String::toBooleanStrict)
