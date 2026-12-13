package pro.vlprojects.semantic.type.simple.spring.data.jpa.ksp.integration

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
import pro.vlprojects.semantic.type.simple.spring.data.jpa.ksp.TypedAttributeConverterProcessorProvider
import java.lang.reflect.ParameterizedType
import java.util.UUID
import jakarta.persistence.AttributeConverter
import jakarta.persistence.Converter

@OptIn(ExperimentalCompilerApi::class)
class TypedAttributeConverterProcessorTests {

    @Test
    fun `a wrapper with a factory in its companion gets an auto-applied converter`() {
        val compilation = this.prepare(
            """
            package com.example

            import pro.vlprojects.semantic.type.simple.TypedString
            import pro.vlprojects.semantic.type.simple.factory.TypedStringFactory

            class Email private constructor(value: String) : TypedString(value) {

                companion object Factory : TypedStringFactory<Email>(::Email)
            }
            """,
        )

        val result = this.compile(compilation)
        val converter = this.createConverter(result, "com.example.EmailConverter")

        assertTrue(converter.javaClass.getAnnotation(Converter::class.java).autoApply)
        assertEquals("a@b.c", converter.convertToEntityAttribute("a@b.c").toString())
    }

    @Test
    fun `a wrapper creates its declared factory class through the constructor`() {
        val compilation = this.prepare(
            """
            package com.example

            import pro.vlprojects.semantic.type.simple.TypedLong
            import pro.vlprojects.semantic.type.simple.factory.DeclaredFactory
            import pro.vlprojects.semantic.type.simple.factory.TypedLongFactory

            @DeclaredFactory(BarcodeFactory::class)
            class Barcode internal constructor(value: Long) : TypedLong(value)

            class BarcodeFactory : TypedLongFactory<Barcode>(::Barcode)
            """,
        )

        val result = this.compile(compilation)
        val converter = this.createConverter(result, "com.example.BarcodeConverter")

        assertEquals("42", converter.convertToEntityAttribute(42L).toString())
    }

    @Test
    fun `a wrapper takes its declared factory object as it is`() {
        val compilation = this.prepare(
            """
            package com.example

            import pro.vlprojects.semantic.type.simple.TypedInt
            import pro.vlprojects.semantic.type.simple.factory.DeclaredFactory
            import pro.vlprojects.semantic.type.simple.factory.TypedIntFactory

            @DeclaredFactory(QuantityFactory::class)
            class Quantity internal constructor(value: Int) : TypedInt(value)

            object QuantityFactory : TypedIntFactory<Quantity>(::Quantity)
            """,
        )

        val result = this.compile(compilation)
        val converter = this.createConverter(result, "com.example.QuantityConverter")

        assertEquals("7", converter.convertToEntityAttribute(7).toString())
    }

    @Test
    fun `a wrapper prefers its declared factory to its companion`() {
        val compilation = this.prepare(
            """
            package com.example

            import pro.vlprojects.semantic.type.simple.TypedString
            import pro.vlprojects.semantic.type.simple.factory.DeclaredFactory
            import pro.vlprojects.semantic.type.simple.factory.TypedStringFactory

            @DeclaredFactory(UppercaseCodeFactory::class)
            class Code internal constructor(value: String) : TypedString(value) {

                companion object Factory : TypedStringFactory<Code>(::Code)
            }

            object UppercaseCodeFactory : TypedStringFactory<Code>({ value -> Code(value.uppercase()) })
            """,
        )

        val result = this.compile(compilation)
        val converter = this.createConverter(result, "com.example.CodeConverter")

        assertEquals("AB", converter.convertToEntityAttribute("ab").toString())
    }

    @Test
    fun `a wrapper that implements Typed itself gets a converter`() {
        val compilation = this.prepare(
            """
            package com.example

            import pro.vlprojects.semantic.type.simple.Typed
            import pro.vlprojects.semantic.type.simple.factory.TypedLongFactory

            class Points private constructor(override val value: Long) : Typed<Long> {

                override fun toString() = value.toString()

                companion object Factory : TypedLongFactory<Points>(::Points)
            }
            """,
        )

        val result = this.compile(compilation)
        val converter = this.createConverter(result, "com.example.PointsConverter")
        val converterSupertype = converter.javaClass.genericSuperclass as ParameterizedType

        assertEquals("5", converter.convertToEntityAttribute(5L).toString())
        assertEquals(Long::class.javaObjectType, converterSupertype.actualTypeArguments.last())
    }

    @Test
    fun `a converter takes the value type bound through the supertypes of the wrapper`() {
        val compilation = this.prepare(
            """
            package com.example

            import pro.vlprojects.semantic.type.simple.AbstractTyped
            import pro.vlprojects.semantic.type.simple.factory.TypedUuidFactory
            import java.util.UUID

            abstract class Identifier<V : Any>(value: V) : AbstractTyped<V>(value)

            class OrderId private constructor(value: UUID) : Identifier<UUID>(value) {

                companion object Factory : TypedUuidFactory<OrderId>(::OrderId)
            }
            """,
        )

        val result = this.compile(compilation)
        val converter = this.createConverter(result, "com.example.OrderIdConverter")
        val converterSupertype = converter.javaClass.genericSuperclass as ParameterizedType

        assertEquals(UUID::class.java, converterSupertype.actualTypeArguments.last())
    }

    @Test
    fun `a nested wrapper gets a converter named after its outer classes`() {
        val compilation = this.prepare(
            """
            package com.example

            import pro.vlprojects.semantic.type.simple.TypedString
            import pro.vlprojects.semantic.type.simple.factory.TypedStringFactory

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
    fun `an internal wrapper gets an internal converter`() {
        val compilation = this.prepare(
            """
            package com.example

            import pro.vlprojects.semantic.type.simple.TypedString
            import pro.vlprojects.semantic.type.simple.factory.TypedStringFactory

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
    fun `a public wrapper inside an internal class gets an internal converter`() {
        val compilation = this.prepare(
            """
            package com.example

            import pro.vlprojects.semantic.type.simple.TypedString
            import pro.vlprojects.semantic.type.simple.factory.TypedStringFactory

            internal class Warehouse {

                class Slot private constructor(value: String) : TypedString(value) {

                    companion object Factory : TypedStringFactory<Slot>(::Slot)
                }
            }
            """,
        )

        this.compile(compilation)

        val converterSource = compilation.kspSourcesDir
            .resolve("kotlin/com/example/WarehouseSlotConverter.kt")
            .readText()

        assertTrue("internal class WarehouseSlotConverter" in converterSource)
    }

    @Test
    fun `a class that a converter cannot map gets none`() {
        val compilation = this.prepare(
            """
            package com.example

            import jakarta.persistence.Embeddable
            import pro.vlprojects.semantic.type.simple.AbstractTyped
            import pro.vlprojects.semantic.type.simple.Typed
            import pro.vlprojects.semantic.type.simple.TypedString
            import pro.vlprojects.semantic.type.simple.factory.DeclaredFactory
            import pro.vlprojects.semantic.type.simple.factory.TypedStringFactory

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

            abstract class Shelf {

                protected class Place private constructor(value: String) : TypedString(value) {

                    companion object Factory : TypedStringFactory<Place>(::Place)
                }
            }

            class Label private constructor(value: String) : TypedString(value) {

                companion object Limits {

                    const val MAX_LENGTH = 32
                }
            }

            @DeclaredFactory(StatusFactory::class)
            object Status : TypedString("active")

            class StatusFactory : TypedStringFactory<Status>({ Status })

            enum class Color(override val value: String) : Typed<String> {
                RED("red"),
            }

            interface Named : Typed<String>
            """,
        )

        this.compile(compilation)

        assertEquals(emptySet<String>(), this.collectGeneratedFileNames(compilation))
    }

    private fun prepare(source: String) = KotlinCompilation().apply {
        this.sources = listOf(SourceFile.kotlin("Source.kt", source))
        this.inheritClassPath = true
        this.useKsp2()
        this.configureKsp { symbolProcessorProviders += TypedAttributeConverterProcessorProvider() }
    }

    private fun compile(compilation: KotlinCompilation): JvmCompilationResult {
        val result = compilation.compile()

        assertEquals(ExitCode.OK, result.exitCode, result.messages)

        return result
    }

    // The converter is generated, so its types are known only at runtime.
    @Suppress("UNCHECKED_CAST")
    private fun createConverter(result: JvmCompilationResult, converterName: String): AttributeConverter<Any, Any> {
        val converter = result.classLoader
            .loadClass(converterName)
            .getDeclaredConstructor()
            .newInstance()

        return converter as AttributeConverter<Any, Any>
    }

    private fun collectGeneratedFileNames(compilation: KotlinCompilation) = compilation.kspSourcesDir
        .walk()
        .filter { file -> file.isFile }
        .map { file -> file.name }
        .toSet()
}
