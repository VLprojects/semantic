package pro.vlprojects.semantic.type.simple.jackson

import pro.vlprojects.semantic.type.simple.Typed
import pro.vlprojects.semantic.type.simple.factory.TypedFactory
import tools.jackson.core.JsonParser
import tools.jackson.databind.DeserializationContext
import tools.jackson.databind.JavaType
import tools.jackson.databind.deser.std.StdDeserializer

internal class TypedDeserializer(
    wrapperType: JavaType,
    private val factory: TypedFactory<Typed<Any>, Any>,
    private val valueType: JavaType,
) : StdDeserializer<Typed<*>>(wrapperType) {

    override fun deserialize(parser: JsonParser, context: DeserializationContext): Typed<*>? {
        val value = context.readValue<Any>(parser, valueType)

        return factory
            .runCatching { this.of(value) }
            .getOrElse { failure ->
                context.handleInstantiationProblem(handledType(), value, failure) as Typed<*>?
            }
    }
}
