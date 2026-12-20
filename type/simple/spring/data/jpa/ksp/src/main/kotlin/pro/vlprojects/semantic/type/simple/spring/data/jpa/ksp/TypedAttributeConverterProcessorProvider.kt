package pro.vlprojects.semantic.type.simple.spring.data.jpa.ksp

import com.google.devtools.ksp.processing.SymbolProcessor
import com.google.devtools.ksp.processing.SymbolProcessorEnvironment
import com.google.devtools.ksp.processing.SymbolProcessorProvider

public class TypedAttributeConverterProcessorProvider : SymbolProcessorProvider {

    override fun create(environment: SymbolProcessorEnvironment): SymbolProcessor {
        val valueTypeResolver = ValueTypeResolver()
        val factoryExpressionResolver = FactoryExpressionResolver()
        val definitionResolver = AttributeConverterDefinitionResolver(valueTypeResolver, factoryExpressionResolver)
        val writer = AttributeConverterWriter(environment.codeGenerator)

        return TypedAttributeConverterProcessor(definitionResolver, writer)
    }
}
