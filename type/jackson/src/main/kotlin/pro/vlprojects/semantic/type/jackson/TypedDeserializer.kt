package pro.vlprojects.semantic.type.jackson

import pro.vlprojects.semantic.type.Typed
import pro.vlprojects.semantic.type.factory.TypedFactory
import tools.jackson.core.JsonParser
import tools.jackson.databind.DeserializationContext
import tools.jackson.databind.JavaType
import tools.jackson.databind.deser.std.StdDeserializer

internal class TypedDeserializer(
    type: JavaType,
    private val factory: TypedFactory<Typed<Any>, Any>,
    private val valueType: JavaType,
) : StdDeserializer<Any>(type) {

    override fun deserialize(parser: JsonParser, context: DeserializationContext): Any? {
        val value = context.readValue<Any>(parser, this.valueType)

        return try {
            this.factory.of(value)
        } catch (failure: RuntimeException) {
            context.handleInstantiationProblem(this.handledType(), value, failure)
        }
    }
}
