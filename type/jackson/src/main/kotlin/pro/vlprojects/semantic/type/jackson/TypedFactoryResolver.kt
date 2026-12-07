package pro.vlprojects.semantic.type.jackson

import pro.vlprojects.semantic.type.Typed
import pro.vlprojects.semantic.type.factory.DeclaredFactoryResolver
import pro.vlprojects.semantic.type.factory.TypedFactory
import tools.jackson.core.JsonParser
import tools.jackson.databind.JavaType
import tools.jackson.databind.cfg.MapperConfig
import tools.jackson.databind.exc.InvalidDefinitionException

internal class TypedFactoryResolver(
    private val declaredFactoryResolver: DeclaredFactoryResolver,
) {

    fun resolve(wrapper: JavaType, config: MapperConfig<*>): TypedFactory<Typed<Any>, Any> {
        val factory = this.declaredFactoryResolver.resolve(wrapper.rawClass)
            ?: throw this.createDefinitionException(
                wrapper,
                "Typed has no declared factory, [type: ${wrapper.rawClass.name}]",
            )
        val created = this
            .resolveTypeParameters(factory, config)
            .first()

        if (created.rawClass != wrapper.rawClass) {
            throw this.createDefinitionException(
                wrapper,
                "Declared factory creates another type, [type: ${wrapper.rawClass.name}, factory: ${factory.javaClass.name}]",
            )
        }

        return this.toValueFactory(factory)
    }

    fun resolvePrimitive(factory: TypedFactory<*, *>, config: MapperConfig<*>): JavaType = this
        .resolveTypeParameters(factory, config)
        .last()

    private fun resolveTypeParameters(factory: TypedFactory<*, *>, config: MapperConfig<*>) = factory
        .javaClass
        .let(config::constructType)
        .let { factoryType -> config.typeFactory.findTypeParameters(factoryType, TypedFactory::class.java) }

    // The factory is checked to create the wrapper, so it accepts the primitive the wrapper is read from.
    @Suppress("UNCHECKED_CAST")
    private fun toValueFactory(factory: TypedFactory<*, *>) = factory as TypedFactory<Typed<Any>, Any>

    private fun createDefinitionException(wrapper: JavaType, message: String) = InvalidDefinitionException.from(
        null as JsonParser?,
        message,
        wrapper,
    )
}
