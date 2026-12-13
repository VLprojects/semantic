package pro.vlprojects.semantic.type.simple.spring.data.jpa.ksp

import com.google.devtools.ksp.processing.Resolver
import com.google.devtools.ksp.processing.SymbolProcessor
import com.google.devtools.ksp.symbol.KSAnnotated
import com.google.devtools.ksp.symbol.KSClassDeclaration
import com.google.devtools.ksp.symbol.KSDeclaration
import com.google.devtools.ksp.symbol.KSFile

internal class TypedAttributeConverterProcessor(
    private val definitionResolver: AttributeConverterDefinitionResolver,
    private val writer: AttributeConverterWriter,
) : SymbolProcessor {

    override fun process(resolver: Resolver): List<KSAnnotated> {
        resolver
            .getNewFiles()
            .flatMap(KSFile::declarations)
            .flatMap(::collectClasses)
            .mapNotNull(this.definitionResolver::resolve)
            .forEach(this.writer::write)

        return emptyList()
    }

    private fun collectClasses(declaration: KSDeclaration): Sequence<KSClassDeclaration> = when (declaration) {
        is KSClassDeclaration -> sequenceOf(declaration) + declaration.declarations.flatMap(::collectClasses)
        else -> emptySequence()
    }
}
