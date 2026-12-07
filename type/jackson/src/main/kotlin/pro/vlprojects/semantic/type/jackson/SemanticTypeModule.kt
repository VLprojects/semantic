package pro.vlprojects.semantic.type.jackson

import pro.vlprojects.semantic.type.factory.DeclaredFactoryResolver
import tools.jackson.core.Version
import tools.jackson.databind.JacksonModule

public class SemanticTypeModule : JacksonModule() {

    private val factoryResolver = DeclaredFactoryResolver().let(::TypedFactoryResolver)

    override fun getModuleName(): String = "semantic-type-jackson"

    override fun version(): Version = Version.unknownVersion()

    override fun setupModule(context: SetupContext) {
        context
            .addSerializers(TypedSerializers)
            .addKeySerializers(TypedKeySerializers)
            .addDeserializers(TypedDeserializers(this.factoryResolver))
            .addKeyDeserializers(TypedKeyDeserializers(this.factoryResolver))
    }
}
