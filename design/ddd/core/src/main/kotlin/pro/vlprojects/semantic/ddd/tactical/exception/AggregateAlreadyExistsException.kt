package pro.vlprojects.semantic.ddd.tactical.exception

import pro.vlprojects.semantic.ddd.tactical.id.Identifier
import kotlin.reflect.KClass

public open class AggregateAlreadyExistsException(
    entityClass: KClass<*>,
    identifier: Identifier,
    message: String = "Aggregate already exists, [class: ${entityClass.simpleName}, id: $identifier]",
) : EntityAlreadyExistsException(entityClass, identifier, message)
