package pro.vlprojects.semantic.type.simple.factory

import pro.vlprojects.semantic.type.simple.Typed
import java.time.OffsetDateTime

public abstract class TypedOffsetDateTimeFactory<T : Typed<OffsetDateTime>>(
    transform: (OffsetDateTime) -> T,
) : TypedFactory<T, OffsetDateTime>(transform, OffsetDateTime::parse)
