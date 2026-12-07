package pro.vlprojects.semantic.type.jackson

import pro.vlprojects.semantic.type.Typed
import pro.vlprojects.semantic.type.factory.TypedFactory
import tools.jackson.core.JsonParser
import tools.jackson.databind.JavaType
import tools.jackson.databind.cfg.MapperConfig
import tools.jackson.databind.exc.InvalidDefinitionException
import java.lang.reflect.Field
import java.lang.reflect.Modifier

// A companion object named Factory compiles to a static field of that name.
private const val FACTORY_FIELD_NAME = "Factory"

internal fun JavaType.isTyped() = this.isTypeOrSubTypeOf(Typed::class.java)

internal fun Class<*>.isTyped() = Typed::class.java.isAssignableFrom(this)

internal fun JavaType.resolveValueType(config: MapperConfig<*>) = config
    .typeFactory
    .findFirstTypeParameter(this, Typed::class.java)

internal fun JavaType.resolveTypedFactory() = this.rawClass.resolveTypedFactory()
    ?: throw this.toMissingFactoryException()

private fun Class<*>.resolveTypedFactory() = this
    .fields
    .filter(Field::isStatic)
    .filter { field -> field.name == FACTORY_FIELD_NAME }
    .map { field -> field.get(null) }
    .filterIsInstance<TypedFactory<Typed<Any>, Any>>()
    .singleOrNull()

private fun Field.isStatic() = this.modifiers.let(Modifier::isStatic)

private fun JavaType.toMissingFactoryException() = InvalidDefinitionException.from(
    null as JsonParser?,
    "Typed has no factory, [type: ${this.rawClass.name}]",
    this,
)
