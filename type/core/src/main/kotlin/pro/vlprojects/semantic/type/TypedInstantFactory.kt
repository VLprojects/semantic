package pro.vlprojects.semantic.type

import java.time.Instant

public abstract class TypedInstantFactory<T : Typed<Instant>>(
    transform: (Instant) -> T,
) : TypedFactory<T, Instant>(transform, Instant::parse)
