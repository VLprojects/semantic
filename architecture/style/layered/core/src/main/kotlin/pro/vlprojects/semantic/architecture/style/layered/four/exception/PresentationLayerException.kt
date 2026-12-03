package pro.vlprojects.semantic.architecture.style.layered.four.exception

import pro.vlprojects.semantic.architecture.style.LayerException

public abstract class PresentationLayerException(
    message: String,
    cause: Throwable? = null,
) : LayerException(message, cause)
