package pro.vlprojects.semantic.type.jackson

import pro.vlprojects.semantic.type.Typed
import tools.jackson.core.JsonGenerator
import tools.jackson.databind.SerializationContext
import tools.jackson.databind.ser.std.StdSerializer

// Written as text of the value, which the factory parses back.
internal object TypedKeySerializer : StdSerializer<Typed<*>>(Typed::class.java) {

    override fun serialize(value: Typed<*>, generator: JsonGenerator, context: SerializationContext) {
        value.value
            .toString()
            .let(generator::writeName)
    }
}
