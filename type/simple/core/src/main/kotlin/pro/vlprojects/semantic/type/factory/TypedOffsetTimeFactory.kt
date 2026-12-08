package pro.vlprojects.semantic.type.factory

import pro.vlprojects.semantic.type.Typed
import java.time.OffsetTime

public abstract class TypedOffsetTimeFactory<T : Typed<OffsetTime>>(
    transform: (OffsetTime) -> T,
) : TypedFactory<T, OffsetTime>(transform, OffsetTime::parse)
