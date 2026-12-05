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
    private val codeGenerator: CodeGenerator,
    private val logger: KSPLogger,
) : SymbolProcessor {

    private val definitions = sortedMapOf<String, StereotypeDefinition>()

    private val sources = mutableListOf<KSFile>()

    override fun process(resolver: Resolver): List<KSAnnotated> {
        resolver
            .getSymbolsWithAnnotation(STEREOTYPE_ANNOTATION)
            .filterIsInstance<KSClassDeclaration>()
            .forEach(::register)

        return emptyList()
    }

    override fun finish() {
        if (this.definitions.isEmpty()) {
            return
        }

        this.sources
            .toTypedArray()
            .let { files -> Dependencies(aggregating = true, *files) }
            .let { dependencies -> this.codeGenerator.createNewFileByPath(dependencies, STEREOTYPE_LOCATION, "") }
            .use { output -> MAPPER.writeValue(output, StereotypeMetadata(this.definitions)) }
    }

    @OptIn(KspExperimental::class)
    private fun register(declaration: KSClassDeclaration) {
        val qualifiedName = declaration.qualifiedName?.asString() ?: return
        val stereotype = declaration.getAnnotationsByType(Stereotype::class).single()
        val identifier = stereotype.id.ifEmpty { qualifiedName.removePrefix(VENDOR_PACKAGE_PREFIX) }

        when (identifier) {
            in this.definitions -> {
                this.logger.error("Stereotype identifier is not unique, [id: $identifier]", declaration)
            }

            else -> {
                this.definitions[identifier] = this
                    .resolveAssignmentTarget(declaration.classKind, qualifiedName)
                    .let { target -> stereotype.toDefinition(target) }

                declaration.containingFile?.let(this.sources::add)
            }
        }
    }

    private fun Stereotype.toDefinition(assignmentTarget: String) = StereotypeDefinition(
        displayName = this.name.takeUnless(String::isEmpty),
        assignments = listOf(assignmentTarget),
        groups = this.groups.toList(),
        priority = this.priority,
        inherited = this.inherited,
    )

    private fun resolveAssignmentTarget(classKind: ClassKind, qualifiedName: String) = when (classKind) {
        ClassKind.ANNOTATION_CLASS -> "@$qualifiedName"
        else -> qualifiedName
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
