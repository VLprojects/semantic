package pro.vlprojects.semantic.type.jackson

import pro.vlprojects.semantic.type.Typed
import pro.vlprojects.semantic.type.factory.DeclaredFactoryResolver
import pro.vlprojects.semantic.type.factory.TypedFactory
import tools.jackson.core.JsonParser
import tools.jackson.databind.JavaType
import tools.jackson.databind.cfg.MapperConfig
import tools.jackson.databind.exc.InvalidDefinitionException

internal fun JavaType.isTyped() = this.isTypeOrSubTypeOf(Typed::class.java)

internal fun Class<*>.isTyped() = Typed::class.java.isAssignableFrom(this)

internal fun JavaType.resolveTypedFactory(
    factoryResolver: DeclaredFactoryResolver,
    config: MapperConfig<*>,
) = this.rawClass
    .let(factoryResolver::resolve)
    ?.also { factory -> this.checkCreatedBy(factory, config) }
    ?.toValueFactory()
    ?: throw this.toDefinitionException("Typed has no declared factory, [type: ${this.rawClass.name}]")

internal fun TypedFactory<*, *>.resolveUnderlyingType(config: MapperConfig<*>) = this
    .resolveTypeParameters(config)
    .last()

private fun JavaType.checkCreatedBy(factory: TypedFactory<*, *>, config: MapperConfig<*>) {
    val createdType = factory
        .resolveTypeParameters(config)
        .first()

    if (createdType.rawClass != this.rawClass) {
        throw this.toDefinitionException(
            "Declared factory creates another type, [type: ${this.rawClass.name}, factory: ${factory.javaClass.name}]",
        )
    }
}

private fun TypedFactory<*, *>.resolveTypeParameters(config: MapperConfig<*>) = this
    .javaClass
    .let(config::constructType)
    .let { type -> config.typeFactory.findTypeParameters(type, TypedFactory::class.java) }

// The factory is checked to create the type, so it accepts the value the type is read from.
@Suppress("UNCHECKED_CAST")
private fun TypedFactory<*, *>.toValueFactory() = this as TypedFactory<Typed<Any>, Any>

private fun JavaType.toDefinitionException(message: String) = InvalidDefinitionException.from(
    null as JsonParser?,
    message,
    this,
)
