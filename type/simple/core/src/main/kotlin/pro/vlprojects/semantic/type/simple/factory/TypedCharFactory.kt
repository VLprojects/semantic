package pro.vlprojects.semantic.type.simple.factory

import pro.vlprojects.semantic.type.simple.Typed

public abstract class TypedCharFactory<T : Typed<Char>>(
    transform: (Char) -> T,
) : TypedFactory<T, Char>(transform, String::single)
