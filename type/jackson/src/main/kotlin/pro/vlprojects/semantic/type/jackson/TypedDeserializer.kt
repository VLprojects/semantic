package pro.vlprojects.semantic.type.jackson

import pro.vlprojects.semantic.type.Typed
import pro.vlprojects.semantic.type.factory.TypedFactory
import tools.jackson.core.JsonParser
import tools.jackson.databind.DeserializationContext
import tools.jackson.databind.JavaType
import tools.jackson.databind.deser.std.StdDeserializer

internal class TypedDeserializer(
    externalType: JavaType,
    private val factory: TypedFactory<Typed<Any>, Any>,
    private val internalType: JavaType,
) : StdDeserializer<Typed<*>>(externalType) {

    override fun deserialize(parser: JsonParser, context: DeserializationContext): Typed<*>? {
        val internalValue = context.readValue<Any>(parser, internalType)

        return factory
            .runCatching { this.of(internalValue) }
            .getOrElse { failure ->
                context.handleInstantiationProblem(handledType(), internalValue, failure) as Typed<*>?
            }
    }
}
