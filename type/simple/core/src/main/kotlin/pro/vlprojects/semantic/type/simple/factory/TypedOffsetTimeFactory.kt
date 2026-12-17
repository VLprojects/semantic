package pro.vlprojects.semantic.type.simple.factory

import pro.vlprojects.semantic.type.simple.Typed
import java.time.OffsetTime

public abstract class TypedOffsetTimeFactory<T : Typed<OffsetTime>>(
    transform: (OffsetTime) -> T,
) : TypedFactory<T, OffsetTime>(transform, OffsetTime::parse)
