package pro.vlprojects.semantic.type.simple.jackson

import pro.vlprojects.semantic.type.simple.factory.TypedFactory
import tools.jackson.databind.DeserializationContext
import tools.jackson.databind.KeyDeserializer

internal class TypedKeyDeserializer(
    private val typedClass: Class<*>,
    private val factory: TypedFactory<*, *>,
) : KeyDeserializer() {

    override fun deserializeKey(key: String, context: DeserializationContext): Any? = factory
        .runCatching { this.parse(key) }
        .getOrElse { failure ->
            context.handleWeirdKey(typedClass, key, "Typed rejects the key, [cause: %s]", failure.message)
        }
}
