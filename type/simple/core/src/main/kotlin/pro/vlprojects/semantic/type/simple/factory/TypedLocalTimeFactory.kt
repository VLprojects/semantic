package pro.vlprojects.semantic.type.simple.factory

import pro.vlprojects.semantic.type.simple.Typed
import java.time.LocalTime

public abstract class TypedLocalTimeFactory<T : Typed<LocalTime>>(
    transform: (LocalTime) -> T,
) : TypedFactory<T, LocalTime>(transform, LocalTime::parse)
