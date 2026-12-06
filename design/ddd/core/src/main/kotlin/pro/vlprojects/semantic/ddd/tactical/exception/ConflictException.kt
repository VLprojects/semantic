package pro.vlprojects.semantic.ddd.tactical.exception

import pro.vlprojects.semantic.ddd.tactical.id.Identifier
import kotlin.reflect.KClass

public open class ConflictException(
    public val entityClass: KClass<*>,
    public open val identifier: Identifier,
    message: String = "Entity conflicts with its stored state, [class: ${entityClass.simpleName}, id: $identifier]",
) : RuntimeException(message)
