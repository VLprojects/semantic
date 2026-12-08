package pro.vlprojects.semantic.type.spring.data.jpa.ksp

import com.google.devtools.ksp.symbol.KSClassDeclaration
import com.google.devtools.ksp.symbol.KSType
import com.google.devtools.ksp.symbol.KSTypeAlias
import com.google.devtools.ksp.symbol.KSTypeArgument
import com.google.devtools.ksp.symbol.KSTypeParameter
import com.google.devtools.ksp.symbol.KSTypeReference
import pro.vlprojects.semantic.type.Typed

// KSP keeps the type parameters of an indirect supertype and of a type alias unsubstituted,
// so the resolver binds them on its way up: O(supertypes) time, O(depth of the hierarchy) memory.
internal class ValueTypeResolver {

    fun resolve(wrapper: KSClassDeclaration): KSType? {
        val wrapperType = wrapper.asStarProjectedType()
        val typedSupertype = resolveTypedSupertype(wrapperType)
        val valueArgument = typedSupertype?.arguments?.single()

        return valueArgument?.type?.resolve()
    }

    private fun resolveTypedSupertype(type: KSType): KSType? {
        val declaration = type.declaration

        return when {
            declaration is KSTypeAlias -> {
                val unboundType = declaration.type.resolve()
                val aliasedType = bindTypeArguments(unboundType, type)

                resolveTypedSupertype(aliasedType)
            }

            declaration !is KSClassDeclaration -> {
                null
            }

            declaration.qualifiedName?.asString() == TYPED -> {
                type
            }

            else -> {
                declaration
                    .superTypes
                    .map(KSTypeReference::resolve)
                    .map { supertype -> bindTypeArguments(supertype, type) }
                    .firstNotNullOfOrNull(::resolveTypedSupertype)
            }
        }
    }

    private fun bindTypeArguments(supertype: KSType, subtype: KSType): KSType {
        val parameterNames = subtype.declaration.typeParameters.map { parameter -> parameter.name.asString() }
        val argumentsByParameterName = parameterNames.zip(subtype.arguments).toMap()
        val boundArguments = supertype.arguments.map { argument ->
            val parameterName = resolveParameterName(argument)

            argumentsByParameterName[parameterName] ?: argument
        }

        return supertype.replace(boundArguments)
    }

    private fun resolveParameterName(argument: KSTypeArgument): String? {
        val parameter = argument.type?.resolve()?.declaration as? KSTypeParameter

        return parameter?.name?.asString()
    }

    private companion object {

        val TYPED = Typed::class.java.name
    }
}
