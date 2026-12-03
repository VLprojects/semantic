package pro.vlprojects.semantic.architecture.style.layered.four

import pro.vlprojects.semantic.architecture.style.LayerException

public abstract class PersistenceLayerException(
    message: String,
    cause: Throwable? = null,
) : LayerException(message, cause)
