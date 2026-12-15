package pro.vlprojects.semantic.type.factory

import pro.vlprojects.semantic.type.Typed
import java.time.OffsetDateTime

public abstract class TypedOffsetDateTimeFactory<T : Typed<OffsetDateTime>>(
    transform: (OffsetDateTime) -> T,
) : TypedFactory<T, OffsetDateTime>(transform, OffsetDateTime::parse)
