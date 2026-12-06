package pro.vlprojects.semantic.type

public abstract class TypedBooleanFactory<T : Typed<Boolean>>(
    transform: (Boolean) -> T,
) : TypedFactory<T, Boolean>(transform, String::toBooleanStrict)
