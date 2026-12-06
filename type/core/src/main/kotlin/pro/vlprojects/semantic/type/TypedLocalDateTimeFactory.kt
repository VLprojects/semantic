package pro.vlprojects.semantic.type

import java.time.LocalDateTime

public abstract class TypedLocalDateTimeFactory<T : Typed<LocalDateTime>>(
    transform: (LocalDateTime) -> T,
) : TypedFactory<T, LocalDateTime>(transform, LocalDateTime::parse)
