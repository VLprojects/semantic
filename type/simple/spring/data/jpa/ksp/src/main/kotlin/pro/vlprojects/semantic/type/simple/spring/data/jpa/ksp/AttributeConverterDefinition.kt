package pro.vlprojects.semantic.type.simple.spring.data.jpa.ksp

import com.google.devtools.ksp.symbol.KSFile
import com.squareup.kotlinpoet.ClassName
import com.squareup.kotlinpoet.CodeBlock
import com.squareup.kotlinpoet.KModifier
import com.squareup.kotlinpoet.TypeName

internal class AttributeConverterDefinition(
    val wrapperClass: ClassName,
    val valueType: TypeName,
    val factoryExpression: CodeBlock,
    val visibility: KModifier,
    val source: KSFile,
)
