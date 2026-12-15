package pro.vlprojects.semantic.ddd.tactical.exception

import pro.vlprojects.semantic.ddd.tactical.id.Identifier
import kotlin.reflect.KClass

public open class EntityAlreadyExistsException(
    public val entityClass: KClass<*>,
    public open val identifier: Identifier,
    message: String = "Entity already exists, [class: ${entityClass.simpleName}, id: $identifier]",
) : RuntimeException(message)
