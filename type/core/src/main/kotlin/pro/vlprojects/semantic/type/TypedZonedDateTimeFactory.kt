package pro.vlprojects.semantic.type

import java.time.ZonedDateTime

public abstract class TypedZonedDateTimeFactory<T : Typed<ZonedDateTime>>(
    transform: (ZonedDateTime) -> T,
) : TypedFactory<T, ZonedDateTime>(transform, ZonedDateTime::parse)
