package pro.vlprojects.semantic.type.simple.jackson

import tools.jackson.core.Version
import tools.jackson.core.util.VersionUtil
import tools.jackson.databind.JacksonModule

public class SemanticTypeModule : JacksonModule() {

    override fun getModuleName(): String = "semantic-type-simple-jackson"

    // Unknown outside a JAR: the version comes from its manifest.
    override fun version(): Version = VersionUtil.parseVersion(
        SemanticTypeModule::class.java.`package`.implementationVersion,
        "pro.vlprojects.semantic",
        "semantic-type-simple-jackson",
    )

    override fun setupModule(context: SetupContext) {
        context
            .addSerializers(TypedSerializers)
            .addKeySerializers(TypedKeySerializers)
            .addDeserializers(TypedDeserializers)
            .addKeyDeserializers(TypedKeyDeserializers)
    }
}
