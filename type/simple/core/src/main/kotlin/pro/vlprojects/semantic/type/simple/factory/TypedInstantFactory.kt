package pro.vlprojects.semantic.type.simple.factory

import pro.vlprojects.semantic.type.simple.Typed
import java.time.Instant

public abstract class TypedInstantFactory<T : Typed<Instant>>(
    transform: (Instant) -> T,
) : TypedFactory<T, Instant>(transform, Instant::parse)
