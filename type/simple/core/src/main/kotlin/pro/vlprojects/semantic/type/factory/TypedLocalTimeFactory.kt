package pro.vlprojects.semantic.type.factory

import pro.vlprojects.semantic.type.Typed
import java.time.LocalTime

public abstract class TypedLocalTimeFactory<T : Typed<LocalTime>>(
    transform: (LocalTime) -> T,
) : TypedFactory<T, LocalTime>(transform, LocalTime::parse)
