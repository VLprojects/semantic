package pro.vlprojects.semantic.type

import java.time.Year

public abstract class TypedYearFactory<T : Typed<Year>>(
    transform: (Year) -> T,
) : TypedFactory<T, Year>(transform, Year::parse)
