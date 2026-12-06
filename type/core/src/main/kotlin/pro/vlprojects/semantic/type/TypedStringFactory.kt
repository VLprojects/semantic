package pro.vlprojects.semantic.type

public abstract class TypedStringFactory<T : Typed<String>>(
    transform: (String) -> T,
) : TypedFactory<T, String>(transform, { value -> value })
