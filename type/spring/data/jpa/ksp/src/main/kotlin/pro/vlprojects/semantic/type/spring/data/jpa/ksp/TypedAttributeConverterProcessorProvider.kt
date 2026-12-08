package pro.vlprojects.semantic.type.spring.data.jpa.ksp

import com.google.devtools.ksp.processing.SymbolProcessor
import com.google.devtools.ksp.processing.SymbolProcessorEnvironment
import com.google.devtools.ksp.processing.SymbolProcessorProvider

public class TypedAttributeConverterProcessorProvider : SymbolProcessorProvider {

    override fun create(environment: SymbolProcessorEnvironment): SymbolProcessor = TypedAttributeConverterProcessor(
        TypedAttributeConverterResolver(),
        TypedAttributeConverterWriter(environment.codeGenerator),
    )
}
