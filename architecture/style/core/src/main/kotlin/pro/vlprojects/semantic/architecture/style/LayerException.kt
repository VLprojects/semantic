package pro.vlprojects.semantic.architecture.style

public abstract class LayerException(
    message: String,
    cause: Throwable? = null,
) : RuntimeException(message, cause)
