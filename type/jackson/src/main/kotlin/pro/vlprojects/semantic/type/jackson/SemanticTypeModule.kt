package pro.vlprojects.semantic.type.jackson

import pro.vlprojects.semantic.type.factory.TypedFactoryResolver
import tools.jackson.core.Version
import tools.jackson.databind.JacksonModule

public class SemanticTypeModule : JacksonModule() {

    private val factoryResolver = TypedFactoryResolver()

    override fun getModuleName(): String = "semantic-type-jackson"

    override fun version(): Version = Version.unknownVersion()

    override fun setupModule(context: SetupContext) {
        context
            .addSerializers(TypedSerializers)
            .addKeySerializers(TypedKeySerializers)
            .addDeserializers(TypedDeserializers(factoryResolver))
            .addKeyDeserializers(TypedKeyDeserializers(factoryResolver))
    }
}
