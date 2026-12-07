package pro.vlprojects.semantic.type.jackson

import pro.vlprojects.semantic.type.factory.TypedFactory
import tools.jackson.databind.DeserializationContext
import tools.jackson.databind.KeyDeserializer

internal class TypedKeyDeserializer(
    private val typedClass: Class<*>,
    private val factory: TypedFactory<*, *>,
) : KeyDeserializer() {

    override fun deserializeKey(key: String, context: DeserializationContext): Any? = this.factory
        .runCatching { this.parse(key) }
        .getOrElse { failure ->
            context.handleWeirdKey(this.typedClass, key, "Typed rejects the key, [cause: %s]", failure.message)
        }
}
