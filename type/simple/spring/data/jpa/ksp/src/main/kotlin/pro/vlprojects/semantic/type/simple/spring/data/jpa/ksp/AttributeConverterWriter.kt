package pro.vlprojects.semantic.type.simple.spring.data.jpa.ksp

import com.google.devtools.ksp.processing.CodeGenerator
import com.squareup.kotlinpoet.AnnotationSpec
import com.squareup.kotlinpoet.ClassName
import com.squareup.kotlinpoet.FileSpec
import com.squareup.kotlinpoet.ParameterizedTypeName.Companion.parameterizedBy
import com.squareup.kotlinpoet.TypeSpec
import com.squareup.kotlinpoet.asClassName
import com.squareup.kotlinpoet.ksp.addOriginatingKSFile
import com.squareup.kotlinpoet.ksp.writeTo
import pro.vlprojects.semantic.type.simple.spring.data.jpa.TypedAttributeConverter
import jakarta.persistence.Converter

internal class AttributeConverterWriter(private val generator: CodeGenerator) {

    fun write(definition: AttributeConverterDefinition) {
        val converterName = resolveConverterName(definition.wrapperClass)
        val converterSupertype = TYPED_ATTRIBUTE_CONVERTER.parameterizedBy(
            definition.wrapperClass,
            definition.valueType,
        )

        val converter = TypeSpec
            .classBuilder(converterName)
            .addModifiers(definition.visibility)
            .addAnnotation(AUTO_APPLIED_CONVERTER)
            .superclass(converterSupertype)
            .addSuperclassConstructorParameter(definition.factoryExpression)
            .addOriginatingKSFile(definition.source)
            .build()

        FileSpec
            .get(definition.wrapperClass.packageName, converter)
            .writeTo(this.generator, aggregating = false)
    }

    private fun resolveConverterSupertype(definition: AttributeConverterDefinition) =
        TYPED_ATTRIBUTE_CONVERTER.parameterizedBy(definition.wrapperClass, definition.valueType)

    private fun resolveConverterName(wrapperClass: ClassName) =
        wrapperClass.simpleNames.joinToString(separator = "", postfix = CONVERTER_SUFFIX)

    private companion object {

        const val CONVERTER_SUFFIX = "Converter"

        val TYPED_ATTRIBUTE_CONVERTER = TypedAttributeConverter::class.asClassName()

        val AUTO_APPLIED_CONVERTER = AnnotationSpec
            .builder(Converter::class)
            .addMember("autoApply = true")
            .build()
    }
}
