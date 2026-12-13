package pro.vlprojects.semantic.type.simple.factory

import pro.vlprojects.semantic.type.simple.Typed
import java.time.ZonedDateTime

public abstract class TypedZonedDateTimeFactory<T : Typed<ZonedDateTime>>(
    transform: (ZonedDateTime) -> T,
) : TypedFactory<T, ZonedDateTime>(transform, ZonedDateTime::parse)
