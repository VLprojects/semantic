package pro.vlprojects.semantic.type.spring.data.jpa.ksp

import com.google.devtools.ksp.symbol.KSFile
import com.squareup.kotlinpoet.ClassName
import com.squareup.kotlinpoet.CodeBlock
import com.squareup.kotlinpoet.KModifier
import com.squareup.kotlinpoet.TypeName

internal class TypedAttributeConverterDefinition(
    val wrapperClass: ClassName,
    val valueType: TypeName,
    val factory: CodeBlock,
    val visibility: KModifier,
    val source: KSFile,
)
