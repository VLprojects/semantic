package pro.vlprojects.semantic.type

import java.util.UUID

public abstract class TypedUuidFactory<T : Typed<UUID>>(
    transform: (UUID) -> T,
) : TypedFactory<T, UUID>(transform, UUID::fromString)
