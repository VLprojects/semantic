package pro.vlprojects.semantic.type.spring.data.jpa.ksp

import com.google.devtools.ksp.processing.CodeGenerator
import com.squareup.kotlinpoet.AnnotationSpec
import com.squareup.kotlinpoet.FileSpec
import com.squareup.kotlinpoet.ParameterizedTypeName.Companion.parameterizedBy
import com.squareup.kotlinpoet.TypeSpec
import com.squareup.kotlinpoet.asClassName
import com.squareup.kotlinpoet.ksp.addOriginatingKSFile
import com.squareup.kotlinpoet.ksp.writeTo
import pro.vlprojects.semantic.type.spring.data.jpa.TypedAttributeConverter
import jakarta.persistence.Converter

internal class TypedAttributeConverterWriter(private val generator: CodeGenerator) {

    fun write(definition: TypedAttributeConverterDefinition) {
        val converterName = definition.wrapperClass.simpleNames.joinToString(separator = "", postfix = CONVERTER_SUFFIX)
        val converterSupertype = TYPED_ATTRIBUTE_CONVERTER.parameterizedBy(
            definition.wrapperClass,
            definition.valueType,
        )

        val converter = TypeSpec
            .classBuilder(converterName)
            .addModifiers(definition.visibility)
            .addAnnotation(AUTO_APPLIED_CONVERTER)
            .superclass(converterSupertype)
            .addSuperclassConstructorParameter(definition.factory)
            .addOriginatingKSFile(definition.source)
            .build()

        FileSpec
            .builder(definition.wrapperClass.packageName, converterName)
            .addType(converter)
            .build()
            .writeTo(this.generator, aggregating = false)
    }

    private companion object {

        const val CONVERTER_SUFFIX = "Converter"

        val TYPED_ATTRIBUTE_CONVERTER = TypedAttributeConverter::class.asClassName()

        val AUTO_APPLIED_CONVERTER = AnnotationSpec
            .builder(Converter::class)
            .addMember("autoApply = true")
            .build()
    }
}
