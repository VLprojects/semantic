package pro.vlprojects.semantic.type.spring.data.jpa.ksp

import com.google.devtools.ksp.processing.Resolver
import com.google.devtools.ksp.processing.SymbolProcessor
import com.google.devtools.ksp.symbol.KSAnnotated
import com.google.devtools.ksp.symbol.KSClassDeclaration
import com.google.devtools.ksp.symbol.KSDeclaration
import com.google.devtools.ksp.symbol.KSFile

internal class TypedAttributeConverterProcessor(
    private val resolver: TypedAttributeConverterResolver,
    private val writer: TypedAttributeConverterWriter,
) : SymbolProcessor {

    override fun process(resolver: Resolver): List<KSAnnotated> {
        resolver
            .getNewFiles()
            .flatMap(KSFile::declarations)
            .flatMap(::collectClasses)
            .mapNotNull(this.resolver::resolve)
            .forEach(this.writer::write)

        return emptyList()
    }

    private fun collectClasses(declaration: KSDeclaration): Sequence<KSClassDeclaration> = when (declaration) {
        is KSClassDeclaration -> {
            declaration
                .declarations
                .flatMap(::collectClasses)
                .plus(declaration)
        }

        else -> {
            emptySequence()
        }
    }
}
