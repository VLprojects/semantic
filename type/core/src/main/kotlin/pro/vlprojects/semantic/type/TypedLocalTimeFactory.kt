package pro.vlprojects.semantic.type

import java.time.LocalTime

public abstract class TypedLocalTimeFactory<T : Typed<LocalTime>>(
    transform: (LocalTime) -> T,
) : TypedFactory<T, LocalTime>(transform, LocalTime::parse)
