package pro.vlprojects.semantic.type.jackson

import pro.vlprojects.semantic.type.Typed
import pro.vlprojects.semantic.type.factory.TypedFactory
import tools.jackson.core.JsonParser
import tools.jackson.databind.DeserializationContext
import tools.jackson.databind.JavaType
import tools.jackson.databind.deser.std.StdDeserializer

internal class TypedDeserializer(
    wrapperType: JavaType,
    private val factory: TypedFactory<Typed<Any>, Any>,
    private val underlyingType: JavaType,
) : StdDeserializer<Typed<*>>(wrapperType) {

    override fun deserialize(parser: JsonParser, context: DeserializationContext): Typed<*>? {
        val underlyingValue = context.readValue<Any>(parser, this.underlyingType)

        return this.factory
            .runCatching { this.of(underlyingValue) }
            .getOrElse { failure ->
                context.handleInstantiationProblem(this.handledType(), underlyingValue, failure) as Typed<*>?
            }
    }
}
