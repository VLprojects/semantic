package pro.vlprojects.semantic.type.jackson

import pro.vlprojects.semantic.type.Typed
import tools.jackson.core.JsonGenerator
import tools.jackson.databind.SerializationContext
import tools.jackson.databind.ser.std.StdSerializer

internal object TypedSerializer : StdSerializer<Typed<*>>(Typed::class.java) {

    override fun serialize(value: Typed<*>, generator: JsonGenerator, context: SerializationContext) {
        context.writeValue(generator, value.value)
    }
}
