package pro.vlprojects.semantic.type.simple.jackson

import pro.vlprojects.semantic.type.simple.Typed
import tools.jackson.core.JsonGenerator
import tools.jackson.databind.SerializationContext
import tools.jackson.databind.ser.std.StdSerializer

// Written as text of the value, which the factory parses back.
internal object TypedKeySerializer : StdSerializer<Typed<*>>(Typed::class.java) {

    override fun serialize(typed: Typed<*>, generator: JsonGenerator, context: SerializationContext) {
        typed
            .value
            .toString()
            .let(generator::writeName)
    }
}
