package pro.vlprojects.semantic.type.factory

import pro.vlprojects.semantic.type.Typed
import java.time.Duration

public abstract class TypedDurationFactory<T : Typed<Duration>>(
    transform: (Duration) -> T,
) : TypedFactory<T, Duration>(transform, Duration::parse)
