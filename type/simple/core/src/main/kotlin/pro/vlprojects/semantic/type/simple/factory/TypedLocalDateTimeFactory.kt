package pro.vlprojects.semantic.type.simple.factory

import pro.vlprojects.semantic.type.simple.Typed
import java.time.LocalDateTime

public abstract class TypedLocalDateTimeFactory<T : Typed<LocalDateTime>>(
    transform: (LocalDateTime) -> T,
) : TypedFactory<T, LocalDateTime>(transform, LocalDateTime::parse)
