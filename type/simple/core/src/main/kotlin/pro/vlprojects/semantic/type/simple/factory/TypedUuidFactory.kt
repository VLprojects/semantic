package pro.vlprojects.semantic.type.simple.factory

import pro.vlprojects.semantic.type.simple.Typed
import java.util.UUID

public abstract class TypedUuidFactory<T : Typed<UUID>>(
    transform: (UUID) -> T,
) : TypedFactory<T, UUID>(transform, UUID::fromString)
