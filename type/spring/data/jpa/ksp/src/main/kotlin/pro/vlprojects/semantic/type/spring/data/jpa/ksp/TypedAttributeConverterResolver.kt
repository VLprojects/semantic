package pro.vlprojects.semantic.type.spring.data.jpa.ksp

import com.google.devtools.ksp.getAllSuperTypes
import com.google.devtools.ksp.getVisibility
import com.google.devtools.ksp.isOpen
import com.google.devtools.ksp.symbol.ClassKind
import com.google.devtools.ksp.symbol.KSClassDeclaration
import com.google.devtools.ksp.symbol.KSDeclaration
import com.google.devtools.ksp.symbol.KSType
import com.google.devtools.ksp.symbol.Visibility
import com.squareup.kotlinpoet.CodeBlock
import com.squareup.kotlinpoet.KModifier
import com.squareup.kotlinpoet.ksp.toClassName
import com.squareup.kotlinpoet.ksp.toTypeName
import pro.vlprojects.semantic.type.Typed
import pro.vlprojects.semantic.type.factory.DeclaredFactory
import pro.vlprojects.semantic.type.factory.TypedFactory
import jakarta.persistence.Embeddable

internal class TypedAttributeConverterResolver {

    fun resolve(declaration: KSClassDeclaration) = declaration
        .takeIf(::isConvertible)
        ?.let(::toDefinition)

    private fun toDefinition(declaration: KSClassDeclaration): TypedAttributeConverterDefinition? {
        val visibility = resolveVisibility(declaration)
        val valueType = resolveValueType(declaration)
        val factory = resolveFactory(declaration)
        val source = declaration.containingFile

        return when {
            visibility == null -> null
            valueType == null -> null
            factory == null -> null
            source == null -> null
            else -> TypedAttributeConverterDefinition(declaration.toClassName(), valueType, factory, visibility, source)
        }
    }

    // An open class would convert a subclass back to itself, an embeddable is mapped without a converter.
    private fun isConvertible(declaration: KSClassDeclaration) = when {
        declaration.classKind != ClassKind.CLASS -> false
        declaration.isOpen() -> false
        declaration.typeParameters.isNotEmpty() -> false
        declaration.hasAnnotation(EMBEDDABLE) -> false
        else -> true
    }

    private fun resolveVisibility(declaration: KSClassDeclaration): KModifier? {
        val visibilities = generateSequence<KSDeclaration>(declaration, KSDeclaration::parentDeclaration)
            .map(KSDeclaration::getVisibility)
            .toSet()

        return when {
            !VISIBLE.containsAll(visibilities) -> null
            Visibility.INTERNAL in visibilities -> KModifier.INTERNAL
            else -> KModifier.PUBLIC
        }
    }

    private fun resolveValueType(declaration: KSClassDeclaration) = declaration
        .asStarProjectedType()
        .resolveTypeArgument(TYPED, TYPED_VALUE_INDEX)
        ?.makeNotNullable()
        ?.toTypeName()

    private fun resolveFactory(declaration: KSClassDeclaration) = resolveDeclaredFactory(declaration)
        ?: resolveCompanionFactory(declaration)

    private fun resolveDeclaredFactory(declaration: KSClassDeclaration): CodeBlock? {
        val factoryClass = declaration
            .annotations
            .singleOrNull { annotation -> annotation.isOf(DECLARED_FACTORY) }
            ?.arguments
            ?.single()
            ?.value as? KSType
        val factoryDeclaration = factoryClass?.declaration as? KSClassDeclaration

        return when (factoryDeclaration?.classKind) {
            null -> null
            ClassKind.OBJECT -> CodeBlock.of("%T", factoryDeclaration.toClassName())
            else -> CodeBlock.of("%T()", factoryDeclaration.toClassName())
        }
    }

    private fun resolveCompanionFactory(declaration: KSClassDeclaration) = declaration
        .declarations
        .filterIsInstance<KSClassDeclaration>()
        .singleOrNull { nested -> nested.isCompanionObject && nested.isTypedFactory() }
        ?.let { companion -> CodeBlock.of("%T", companion.toClassName()) }

    private fun KSClassDeclaration.isTypedFactory() = this
        .getAllSuperTypes()
        .any { supertype -> supertype.declaration.qualifiedName?.asString() == TYPED_FACTORY }

    private fun KSClassDeclaration.hasAnnotation(qualifiedName: String) = this
        .annotations
        .any { annotation -> annotation.isOf(qualifiedName) }

    private companion object {

        val TYPED = Typed::class.java.name

        const val TYPED_VALUE_INDEX = 0

        val TYPED_FACTORY = TypedFactory::class.java.name

        val DECLARED_FACTORY = DeclaredFactory::class.java.name

        val EMBEDDABLE = Embeddable::class.java.name

        val VISIBLE = setOf(Visibility.PUBLIC, Visibility.INTERNAL)
    }
}
