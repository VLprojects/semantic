package pro.vlprojects.semantic.type.factory

import pro.vlprojects.semantic.type.Typed
import java.time.ZonedDateTime

public abstract class TypedZonedDateTimeFactory<T : Typed<ZonedDateTime>>(
    transform: (ZonedDateTime) -> T,
) : TypedFactory<T, ZonedDateTime>(transform, ZonedDateTime::parse)
