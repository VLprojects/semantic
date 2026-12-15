package pro.vlprojects.semantic.ddd.tactical.exception

import pro.vlprojects.semantic.ddd.tactical.id.Identifier
import kotlin.reflect.KClass

public open class AggregateNotFoundException(
    entityClass: KClass<*>,
    identifier: Identifier?,
    message: String = "Aggregate is not found, [class: ${entityClass.simpleName}, id: $identifier]",
) : EntityNotFoundException(entityClass, identifier, message)
