package pro.vlprojects.semantic.stereotype.ksp

import com.google.devtools.ksp.KspExperimental
import com.google.devtools.ksp.getAnnotationsByType
import com.google.devtools.ksp.processing.CodeGenerator
import com.google.devtools.ksp.processing.Dependencies
import com.google.devtools.ksp.processing.KSPLogger
import com.google.devtools.ksp.processing.Resolver
import com.google.devtools.ksp.processing.SymbolProcessor
import com.google.devtools.ksp.symbol.ClassKind
import com.google.devtools.ksp.symbol.KSAnnotated
import com.google.devtools.ksp.symbol.KSClassDeclaration
import com.google.devtools.ksp.symbol.KSFile
import pro.vlprojects.semantic.stereotype.Stereotype
import tools.jackson.databind.SerializationFeature
import tools.jackson.databind.json.JsonMapper

internal class StereotypeProcessor(
    private val generator: CodeGenerator,
    private val logger: KSPLogger,
) : SymbolProcessor {

    private val registry = StereotypeRegistry()

    private val sources = mutableListOf<KSFile>()

    override fun process(resolver: Resolver): List<KSAnnotated> {
        resolver
            .getSymbolsWithAnnotation(STEREOTYPE_ANNOTATION, inDepth = true)
            .filterIsInstance<KSClassDeclaration>()
            .forEach(::register)

        return emptyList()
    }

    override fun finish() {
        if (!this.registry.hasStereotypes()) {
            return
        }

        this.sources
            .toTypedArray()
            .let { files -> Dependencies(aggregating = true, *files) }
            .let { dependencies -> this.generator.createNewFileByPath(dependencies, STEREOTYPE_LOCATION, "") }
            .use { output -> MAPPER.writeValue(output, this.registry) }
    }

    @OptIn(KspExperimental::class)
    private fun register(declaration: KSClassDeclaration) {
        val qualifiedName = declaration.qualifiedName?.asString()

        if (qualifiedName == null) {
            this.logger.error(
                "Stereotype is not allowed on a local class, [class: ${declaration.simpleName.asString()}]",
                declaration,
            )

            return
        }

        val stereotype = declaration.getAnnotationsByType(Stereotype::class).single()
        val identifier = stereotype.id.ifEmpty { qualifiedName.removePrefix(VENDOR_PACKAGE_PREFIX) }

        if (this.registry.isRegistered(identifier)) {
            this.logger.error("Stereotype identifier is not unique, [id: $identifier]", declaration)

            return
        }

        this
            .resolveBinaryName(declaration.packageName.asString(), qualifiedName)
            .let { binaryName -> this.resolveAssignmentTarget(declaration.classKind, binaryName) }
            .let { target -> stereotype.toDefinition(target) }
            .let { definition -> this.registry.register(identifier, definition) }

        declaration.containingFile?.let(this.sources::add)
    }

    private fun Stereotype.toDefinition(assignmentTarget: String) = StereotypeDefinition(
        displayName = this.name.takeUnless(String::isEmpty),
        assignments = listOf(assignmentTarget),
        groups = this.groups.toList(),
        priority = this.priority,
        inherited = this.inherited,
    )

    private fun resolveBinaryName(packageName: String, qualifiedName: String) = when {
        packageName.isEmpty() -> {
            qualifiedName.replace('.', '$')
        }

        else -> {
            qualifiedName
                .removePrefix("$packageName.")
                .replace('.', '$')
                .let { nestedName -> "$packageName.$nestedName" }
        }
    }

    private fun resolveAssignmentTarget(classKind: ClassKind, binaryName: String) = when (classKind) {
        ClassKind.ANNOTATION_CLASS -> "@$binaryName"
        else -> binaryName
    }

    private companion object {

        private val STEREOTYPE_ANNOTATION = Stereotype::class.java.name

        private const val STEREOTYPE_LOCATION = "META-INF/jmolecules-stereotypes.json"

        private const val VENDOR_PACKAGE_PREFIX = "pro.vlprojects."

        private val MAPPER = JsonMapper
            .builder()
            .enable(SerializationFeature.INDENT_OUTPUT)
            .build()
    }
}
