package pro.vlprojects.semantic.type.jackson

import pro.vlprojects.semantic.type.Typed
import pro.vlprojects.semantic.type.factory.TypedFactory
import tools.jackson.core.JsonParser
import tools.jackson.databind.DeserializationContext
import tools.jackson.databind.JavaType
import tools.jackson.databind.deser.std.StdDeserializer

internal class TypedDeserializer(
    typedType: JavaType,
    private val factory: TypedFactory<Typed<Any>, Any>,
    private val valueType: JavaType,
) : StdDeserializer<Typed<*>>(typedType) {

    override fun deserialize(parser: JsonParser, context: DeserializationContext): Typed<*>? {
        val value = context.readValue<Any>(parser, this.valueType)

        return this.factory
            .runCatching { this.of(value) }
            .getOrElse { failure ->
                context.handleInstantiationProblem(this.handledType(), value, failure) as Typed<*>?
            }
    }
}
