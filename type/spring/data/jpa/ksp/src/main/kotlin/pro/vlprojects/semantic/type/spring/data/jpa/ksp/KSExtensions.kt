package pro.vlprojects.semantic.type.spring.data.jpa.ksp

import com.google.devtools.ksp.symbol.KSAnnotation
import com.google.devtools.ksp.symbol.KSClassDeclaration
import com.google.devtools.ksp.symbol.KSType
import com.google.devtools.ksp.symbol.KSTypeAlias
import com.google.devtools.ksp.symbol.KSTypeArgument
import com.google.devtools.ksp.symbol.KSTypeParameter

internal fun KSAnnotation.isOf(qualifiedName: String) = this
    .annotationType
    .resolve()
    .declaration
    .qualifiedName
    ?.asString() == qualifiedName

// KSP leaves the type parameters of an indirect supertype and of a type alias unsubstituted,
// so the walk substitutes them itself: O(supertypes) time, O(depth of the hierarchy) memory.
internal fun KSType.resolveTypeArgument(supertypeName: String, index: Int): KSType? {
    val declaration = this.declaration
    val substitutions = this.resolveSubstitutions()

    return when {
        declaration is KSTypeAlias -> {
            declaration
                .type
                .resolve()
                .substitute(substitutions)
                .resolveTypeArgument(supertypeName, index)
        }

        declaration !is KSClassDeclaration -> {
            null
        }

        declaration.qualifiedName?.asString() == supertypeName -> {
            this.arguments[index].type?.resolve()
        }

        else -> {
            declaration
                .superTypes
                .map { supertype -> supertype.resolve().substitute(substitutions) }
                .firstNotNullOfOrNull { supertype -> supertype.resolveTypeArgument(supertypeName, index) }
        }
    }
}

private fun KSType.resolveSubstitutions() = this
    .declaration
    .typeParameters
    .map { parameter -> parameter.name.asString() }
    .zip(this.arguments)
    .toMap()

private fun KSType.substitute(substitutions: Map<String, KSTypeArgument>) = this
    .arguments
    .map { argument -> argument.substitute(substitutions) }
    .let(::replace)

private fun KSTypeArgument.substitute(substitutions: Map<String, KSTypeArgument>): KSTypeArgument {
    val parameter = this.type?.resolve()?.declaration as? KSTypeParameter

    return parameter
        ?.name
        ?.asString()
        ?.let(substitutions::get)
        ?: this
}
