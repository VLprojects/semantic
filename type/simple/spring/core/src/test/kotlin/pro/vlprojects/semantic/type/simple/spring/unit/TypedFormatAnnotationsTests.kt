package pro.vlprojects.semantic.type.simple.spring.unit

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.springframework.core.convert.ConversionFailedException
import org.springframework.core.convert.TypeDescriptor
import org.springframework.format.support.DefaultFormattingConversionService
import pro.vlprojects.semantic.type.simple.spring.TypedBoxingConverter
import pro.vlprojects.semantic.type.simple.spring.TypedUnboxingConverter
import java.time.LocalDate

class TypedFormatAnnotationsTests {

    private val conversionService = DefaultFormattingConversionService()

    private val textType = TypeDescriptor.valueOf(String::class.java)

    private val birthdayType = PersonForm::class.java
        .getDeclaredField("birthday")
        .let(::TypeDescriptor)

    private val birthday = Birthday.of(LocalDate.of(2026, 12, 8))

    init {
        conversionService.addConverter(TypedBoxingConverter { conversionService })
        conversionService.addConverter(TypedUnboxingConverter { conversionService })
    }

    @Test
    fun `converts text to a typed value in the format the typed value is annotated with`() {
        val typed = conversionService.convert("08.12.2026", textType, birthdayType)

        assertEquals(birthday, typed)
    }

    @Test
    fun `fails to convert text in the annotated format to a typed value without the annotation`() {
        assertThrows<ConversionFailedException> { conversionService.convert("08.12.2026", Birthday::class.java) }
    }

    @Test
    fun `converts a typed value to text in the format the typed value is annotated with`() {
        val text = conversionService.convert(birthday, birthdayType, textType)

        assertEquals("08.12.2026", text)
    }
}
