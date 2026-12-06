package pro.vlprojects.semantic.type.factory

import pro.vlprojects.semantic.type.Typed
import java.util.UUID

public abstract class TypedUuidFactory<T : Typed<UUID>>(
    transform: (UUID) -> T,
) : TypedFactory<T, UUID>(transform, UUID::fromString)
