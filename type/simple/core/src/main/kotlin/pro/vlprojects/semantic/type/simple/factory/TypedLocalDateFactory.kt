package pro.vlprojects.semantic.type.simple.factory

import pro.vlprojects.semantic.type.simple.Typed
import java.time.LocalDate

public abstract class TypedLocalDateFactory<T : Typed<LocalDate>>(
    transform: (LocalDate) -> T,
) : TypedFactory<T, LocalDate>(transform, LocalDate::parse)
