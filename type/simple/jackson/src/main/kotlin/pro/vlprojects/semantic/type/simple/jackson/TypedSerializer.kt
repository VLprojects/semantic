package pro.vlprojects.semantic.type.simple.jackson

import pro.vlprojects.semantic.type.simple.Typed
import tools.jackson.core.JsonGenerator
import tools.jackson.databind.SerializationContext
import tools.jackson.databind.ser.std.StdSerializer

internal object TypedSerializer : StdSerializer<Typed<*>>(Typed::class.java) {

    override fun serialize(typed: Typed<*>, generator: JsonGenerator, context: SerializationContext) {
        context.writeValue(generator, typed.value)
    }
}
