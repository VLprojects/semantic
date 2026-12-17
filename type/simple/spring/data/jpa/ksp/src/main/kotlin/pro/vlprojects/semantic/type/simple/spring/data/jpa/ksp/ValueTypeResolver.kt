package pro.vlprojects.semantic.type.simple.spring.data.jpa.ksp

import com.google.devtools.ksp.getAllSuperTypes
import com.google.devtools.ksp.symbol.KSClassDeclaration
import com.google.devtools.ksp.symbol.KSPropertyDeclaration
import com.google.devtools.ksp.symbol.KSType
import pro.vlprojects.semantic.type.simple.Typed

internal class ValueTypeResolver {

    // The compiler binds the type parameters of the supertypes and type aliases of the wrapper to the value property.
    fun resolve(wrapper: KSClassDeclaration): KSType? {
        if (!isTyped(wrapper)) {
            return null
        }

        val wrapperType = wrapper.asStarProjectedType()
        val valueProperty = wrapper.getAllProperties().single(::isValueProperty)

        return valueProperty.asMemberOf(wrapperType)
    }

    private fun isTyped(wrapper: KSClassDeclaration) = wrapper
        .getAllSuperTypes()
        .any { supertype -> supertype.declaration.qualifiedName?.asString() == TYPED }

    private fun isValueProperty(property: KSPropertyDeclaration) = property.simpleName.asString() == VALUE_PROPERTY

    private companion object {

        val TYPED = Typed::class.java.name

        val VALUE_PROPERTY = Typed<*>::value.name
    }
}
