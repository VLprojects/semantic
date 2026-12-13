package pro.vlprojects.semantic.type.simple.factory

import pro.vlprojects.semantic.type.simple.Typed
import java.time.Year

public abstract class TypedYearFactory<T : Typed<Year>>(
    transform: (Year) -> T,
) : TypedFactory<T, Year>(transform, Year::parse)
