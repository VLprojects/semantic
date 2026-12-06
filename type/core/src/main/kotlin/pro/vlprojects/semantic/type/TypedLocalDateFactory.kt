package pro.vlprojects.semantic.type

import java.time.LocalDate

public abstract class TypedLocalDateFactory<T : Typed<LocalDate>>(
    transform: (LocalDate) -> T,
) : TypedFactory<T, LocalDate>(transform, LocalDate::parse)
