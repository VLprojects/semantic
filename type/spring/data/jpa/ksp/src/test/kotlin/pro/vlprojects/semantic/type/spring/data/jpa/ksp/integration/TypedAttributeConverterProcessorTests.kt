package pro.vlprojects.semantic.type.spring.data.jpa.ksp.integration

import com.tschuchort.compiletesting.JvmCompilationResult
import com.tschuchort.compiletesting.KotlinCompilation
import com.tschuchort.compiletesting.KotlinCompilation.ExitCode
import com.tschuchort.compiletesting.SourceFile
import com.tschuchort.compiletesting.configureKsp
import com.tschuchort.compiletesting.kspSourcesDir
import com.tschuchort.compiletesting.useKsp2
import org.jetbrains.kotlin.compiler.plugin.ExperimentalCompilerApi
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import pro.vlprojects.semantic.type.spring.data.jpa.ksp.TypedAttributeConverterProcessorProvider
import java.lang.reflect.ParameterizedType
import java.util.UUID
import jakarta.persistence.AttributeConverter
import jakarta.persistence.Converter

@OptIn(ExperimentalCompilerApi::class)
class TypedAttributeConverterProcessorTests {

    @Test
    fun `a typed value with a factory in its companion gets an auto-applied converter`() {
        val result = this.compile(
            """
            package com.example

            import pro.vlprojects.semantic.type.TypedString
            import pro.vlprojects.semantic.type.factory.TypedStringFactory

            class Email private constructor(value: String) : TypedString(value) {

                companion object Factory : TypedStringFactory<Email>(::Email)
            }
            """,
        )
        val converterClass = result.classLoader.loadClass("com.example.EmailConverter")

        assertTrue(converterClass.getAnnotation(Converter::class.java).autoApply)
        assertEquals("a@b.c", this.convertToEntityAttribute(converterClass, "a@b.c").toString())
    }

    @Test
    fun `a typed value takes a declared factory class through its constructor`() {
        val result = this.compile(
            """
            package com.example

            import pro.vlprojects.semantic.type.TypedLong
            import pro.vlprojects.semantic.type.factory.DeclaredFactory
            import pro.vlprojects.semantic.type.factory.TypedLongFactory

            @DeclaredFactory(BarcodeFactory::class)
            class Barcode internal constructor(value: Long) : TypedLong(value)

            class BarcodeFactory : TypedLongFactory<Barcode>(::Barcode)
            """,
        )
        val converterClass = result.classLoader.loadClass("com.example.BarcodeConverter")

        assertEquals("42", this.convertToEntityAttribute(converterClass, 42L).toString())
    }

    @Test
    fun `a typed value takes a declared factory object as it is`() {
        val result = this.compile(
            """
            package com.example

            import pro.vlprojects.semantic.type.TypedInt
            import pro.vlprojects.semantic.type.factory.DeclaredFactory
            import pro.vlprojects.semantic.type.factory.TypedIntFactory

            @DeclaredFactory(QuantityFactory::class)
            class Quantity internal constructor(value: Int) : TypedInt(value)

            object QuantityFactory : TypedIntFactory<Quantity>(::Quantity)
            """,
        )
        val converterClass = result.classLoader.loadClass("com.example.QuantityConverter")

        assertEquals("7", this.convertToEntityAttribute(converterClass, 7).toString())
    }

    @Test
    fun `the column of a converter takes the value type resolved through the supertypes`() {
        val result = this.compile(
            """
            package com.example

            import pro.vlprojects.semantic.type.AbstractTyped
            import pro.vlprojects.semantic.type.factory.TypedUuidFactory
            import java.util.UUID

            abstract class Identifier<V : Any>(value: V) : AbstractTyped<V>(value)

            class OrderId private constructor(value: UUID) : Identifier<UUID>(value) {

                companion object Factory : TypedUuidFactory<OrderId>(::OrderId)
            }
            """,
        )
        val converterSupertype = result.classLoader
            .loadClass("com.example.OrderIdConverter")
            .genericSuperclass as ParameterizedType

        assertEquals(UUID::class.java, converterSupertype.actualTypeArguments.last())
    }

    @Test
    fun `a nested typed value gets a converter named after its outer classes`() {
        val compilation = this.prepare(
            """
            package com.example

            import pro.vlprojects.semantic.type.TypedString
            import pro.vlprojects.semantic.type.factory.TypedStringFactory

            class Order {

                class Number private constructor(value: String) : TypedString(value) {

                    companion object Factory : TypedStringFactory<Number>(::Number)
                }
            }
            """,
        )

        this.compile(compilation)

        assertEquals(setOf("OrderNumberConverter.kt"), this.collectGeneratedFileNames(compilation))
    }

    @Test
    fun `an internal typed value gets an internal converter`() {
        val compilation = this.prepare(
            """
            package com.example

            import pro.vlprojects.semantic.type.TypedString
            import pro.vlprojects.semantic.type.factory.TypedStringFactory

            internal class Sku private constructor(value: String) : TypedString(value) {

                companion object Factory : TypedStringFactory<Sku>(::Sku)
            }
            """,
        )
        this.compile(compilation)

        val converterSource = compilation.kspSourcesDir
            .resolve("kotlin/com/example/SkuConverter.kt")
            .readText()

        assertTrue("internal class SkuConverter" in converterSource)
    }

    @Test
    fun `a class that a converter cannot map gets none`() {
        val compilation = this.prepare(
            """
            package com.example

            import jakarta.persistence.Embeddable
            import pro.vlprojects.semantic.type.AbstractTyped
            import pro.vlprojects.semantic.type.TypedString
            import pro.vlprojects.semantic.type.factory.TypedStringFactory

            @Embeddable
            class Login private constructor(value: String) : TypedString(value) {

                companion object Factory : TypedStringFactory<Login>(::Login)
            }

            open class Nickname protected constructor(value: String) : TypedString(value) {

                companion object Factory : TypedStringFactory<Nickname>(::Nickname)
            }

            abstract class Code(value: String) : TypedString(value)

            class Title(value: String) : TypedString(value)

            class Box<V : Any>(value: V) : AbstractTyped<V>(value)

            class Catalog {

                private class Entry private constructor(value: String) : TypedString(value) {

                    companion object Factory : TypedStringFactory<Entry>(::Entry)
                }
            }
            """,
        )

        this.compile(compilation)

        assertEquals(emptySet<String>(), this.collectGeneratedFileNames(compilation))
    }

    private fun prepare(source: String) = KotlinCompilation()
        .apply {
            this.sources = listOf(SourceFile.kotlin("Source.kt", source))
            this.inheritClassPath = true
            this.useKsp2()
            this.configureKsp { symbolProcessorProviders += TypedAttributeConverterProcessorProvider() }
        }

    private fun compile(source: String) = source
        .let(::prepare)
        .let(::compile)

    private fun compile(compilation: KotlinCompilation): JvmCompilationResult {
        val result = compilation.compile()

        assertEquals(ExitCode.OK, result.exitCode, result.messages)

        return result
    }

    private fun collectGeneratedFileNames(compilation: KotlinCompilation) = compilation.kspSourcesDir
        .walk()
        .filter { file -> file.isFile }
        .map { file -> file.name }
        .toSet()

    // The converter is generated, so its generic types are known only at runtime.
    @Suppress("UNCHECKED_CAST")
    private fun convertToEntityAttribute(converterClass: Class<*>, value: Any) = converterClass
        .getDeclaredConstructor()
        .newInstance()
        .let { converter -> converter as AttributeConverter<Any, Any> }
        .convertToEntityAttribute(value)
}
