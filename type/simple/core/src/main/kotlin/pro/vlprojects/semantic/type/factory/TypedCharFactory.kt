package pro.vlprojects.semantic.type.factory

import pro.vlprojects.semantic.type.Typed

public abstract class TypedCharFactory<T : Typed<Char>>(
    transform: (Char) -> T,
) : TypedFactory<T, Char>(transform, String::single)
