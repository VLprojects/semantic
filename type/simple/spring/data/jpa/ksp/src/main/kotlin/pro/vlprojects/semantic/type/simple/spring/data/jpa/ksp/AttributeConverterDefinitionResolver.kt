package pro.vlprojects.semantic.type.simple.spring.data.jpa.ksp

import com.google.devtools.ksp.KspExperimental
import com.google.devtools.ksp.getVisibility
import com.google.devtools.ksp.isAnnotationPresent
import com.google.devtools.ksp.isOpen
import com.google.devtools.ksp.symbol.ClassKind
import com.google.devtools.ksp.symbol.KSClassDeclaration
import com.google.devtools.ksp.symbol.KSDeclaration
import com.google.devtools.ksp.symbol.Visibility
import com.squareup.kotlinpoet.KModifier
import com.squareup.kotlinpoet.ksp.toClassName
import com.squareup.kotlinpoet.ksp.toTypeName
import jakarta.persistence.Embeddable

internal class AttributeConverterDefinitionResolver(
    private val valueTypeResolver: ValueTypeResolver,
    private val factoryExpressionResolver: FactoryExpressionResolver,
) {

    fun resolve(wrapper: KSClassDeclaration): AttributeConverterDefinition? {
        if (!isAutoApplicable(wrapper)) {
            return null
        }

        val valueType = valueTypeResolver.resolve(wrapper) ?: return null
        val factoryExpression = factoryExpressionResolver.resolve(wrapper) ?: return null
        val source = wrapper.containingFile ?: return null
        val wrapperClass = wrapper.toClassName()
        val valueTypeName = valueType.toTypeName()
        val visibility = resolveVisibility(wrapper)

        return AttributeConverterDefinition(wrapperClass, valueTypeName, factoryExpression, visibility, source)
    }

    // An open class would convert a subclass back to itself, an embeddable is mapped without a converter.
    @OptIn(KspExperimental::class)
    private fun isAutoApplicable(wrapper: KSClassDeclaration) = when {
        wrapper.classKind != ClassKind.CLASS -> false
        wrapper.isOpen() -> false
        wrapper.typeParameters.isNotEmpty() -> false
        wrapper.isAnnotationPresent(Embeddable::class) -> false
        isHidden(wrapper) -> false
        else -> true
    }

    private fun resolveVisibility(wrapper: KSClassDeclaration) = when {
        isInternal(wrapper) -> KModifier.INTERNAL
        else -> KModifier.PUBLIC
    }

    private fun isHidden(wrapper: KSClassDeclaration) = collectVisibilities(wrapper)
        .any { visibility -> visibility !in EXPOSED_VISIBILITIES }

    private fun isInternal(wrapper: KSClassDeclaration) = collectVisibilities(wrapper)
        .any { visibility -> visibility == Visibility.INTERNAL }

    // A nested class is visible as far as the least visible of its outer classes.
    private fun collectVisibilities(wrapper: KSClassDeclaration) =
        generateSequence<KSDeclaration>(wrapper, KSDeclaration::parentDeclaration)
            .map(KSDeclaration::getVisibility)

    private companion object {

        val EXPOSED_VISIBILITIES = setOf(Visibility.PUBLIC, Visibility.INTERNAL)
    }
}
