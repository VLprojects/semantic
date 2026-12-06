package pro.vlprojects.semantic.type

public abstract class TypedCharFactory<T : Typed<Char>>(
    transform: (Char) -> T,
) : TypedFactory<T, Char>(transform, String::single)
