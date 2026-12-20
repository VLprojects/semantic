package pro.vlprojects.semantic.type.simple.spring.data.jpa.ksp

import com.google.devtools.ksp.getAllSuperTypes
import com.google.devtools.ksp.symbol.ClassKind
import com.google.devtools.ksp.symbol.KSAnnotation
import com.google.devtools.ksp.symbol.KSClassDeclaration
import com.google.devtools.ksp.symbol.KSType
import com.squareup.kotlinpoet.CodeBlock
import com.squareup.kotlinpoet.ksp.toClassName
import pro.vlprojects.semantic.type.simple.factory.DeclaredFactory
import pro.vlprojects.semantic.type.simple.factory.TypedFactory

internal class FactoryExpressionResolver {

    fun resolve(wrapper: KSClassDeclaration): CodeBlock? {
        val factory = resolveDeclaredFactory(wrapper) ?: resolveCompanionFactory(wrapper)

        return factory?.let(::toInstanceExpression)
    }

    // The value of a class literal in an annotation is read through its type: KSP cannot load the class itself.
    private fun resolveDeclaredFactory(wrapper: KSClassDeclaration): KSClassDeclaration? {
        val annotation = wrapper.annotations.singleOrNull(::isDeclaredFactory) ?: return null
        val factoryType = annotation.arguments.single().value as KSType

        return factoryType.declaration as? KSClassDeclaration
    }

    private fun resolveCompanionFactory(wrapper: KSClassDeclaration) = wrapper
        .declarations
        .filterIsInstance<KSClassDeclaration>()
        .singleOrNull { declaration -> declaration.isCompanionObject && isTypedFactory(declaration) }

    private fun isDeclaredFactory(annotation: KSAnnotation) = annotation
        .annotationType
        .resolve()
        .declaration
        .qualifiedName
        ?.asString() == DECLARED_FACTORY

    private fun isTypedFactory(declaration: KSClassDeclaration) = declaration
        .getAllSuperTypes()
        .any { supertype -> supertype.declaration.qualifiedName?.asString() == TYPED_FACTORY }

    private fun toInstanceExpression(factory: KSClassDeclaration): CodeBlock {
        val factoryClass = factory.toClassName()

        return when (factory.classKind) {
            ClassKind.OBJECT -> CodeBlock.of("%T", factoryClass)
            else -> CodeBlock.of("%T()", factoryClass)
        }
    }

    private companion object {

        val DECLARED_FACTORY = DeclaredFactory::class.java.name

        val TYPED_FACTORY = TypedFactory::class.java.name
    }
}
