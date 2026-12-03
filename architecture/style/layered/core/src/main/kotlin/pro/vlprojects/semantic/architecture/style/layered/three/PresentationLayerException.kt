package pro.vlprojects.semantic.architecture.style.layered.three

import pro.vlprojects.semantic.architecture.style.LayerException

public abstract class PresentationLayerException(
    message: String,
    cause: Throwable? = null,
) : LayerException(message, cause)
