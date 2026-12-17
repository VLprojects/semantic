package pro.vlprojects.semantic.type.simple.unit.factory

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import pro.vlprojects.semantic.type.simple.factory.TypedBigDecimalFactory
import pro.vlprojects.semantic.type.simple.factory.TypedBigIntegerFactory
import pro.vlprojects.semantic.type.simple.factory.TypedBooleanFactory
import pro.vlprojects.semantic.type.simple.factory.TypedCharFactory
import pro.vlprojects.semantic.type.simple.factory.TypedDoubleFactory
import pro.vlprojects.semantic.type.simple.factory.TypedDurationFactory
import pro.vlprojects.semantic.type.simple.factory.TypedFloatFactory
import pro.vlprojects.semantic.type.simple.factory.TypedInstantFactory
import pro.vlprojects.semantic.type.simple.factory.TypedIntFactory
import pro.vlprojects.semantic.type.simple.factory.TypedLocalDateFactory
import pro.vlprojects.semantic.type.simple.factory.TypedLocalDateTimeFactory
import pro.vlprojects.semantic.type.simple.factory.TypedLocalTimeFactory
import pro.vlprojects.semantic.type.simple.factory.TypedLongFactory
import pro.vlprojects.semantic.type.simple.factory.TypedMonthFactory
import pro.vlprojects.semantic.type.simple.factory.TypedOffsetDateTimeFactory
import pro.vlprojects.semantic.type.simple.factory.TypedOffsetTimeFactory
import pro.vlprojects.semantic.type.simple.factory.TypedPeriodFactory
import pro.vlprojects.semantic.type.simple.factory.TypedStringFactory
import pro.vlprojects.semantic.type.simple.factory.TypedUuidFactory
import pro.vlprojects.semantic.type.simple.factory.TypedYearFactory
import pro.vlprojects.semantic.type.simple.factory.TypedYearMonthFactory
import pro.vlprojects.semantic.type.simple.factory.TypedZonedDateTimeFactory
import pro.vlprojects.semantic.type.simple.unit.Sample
import java.math.BigDecimal
import java.math.BigInteger
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.Month
import java.time.OffsetDateTime
import java.time.OffsetTime
import java.time.Period
import java.time.Year
import java.time.YearMonth
import java.time.ZonedDateTime
import java.util.UUID

class TypedFactoriesTests {

    @Test
    fun `a factory of a text parses text as it is`() {
        assertEquals(" a b ", object : TypedStringFactory<Sample<String>>(::Sample) {}.parse(" a b ").value)
    }

    @Test
    fun `a factory of a boolean parses only true and false`() {
        val factory = object : TypedBooleanFactory<Sample<Boolean>>(::Sample) {}

        assertEquals(true, factory.parse("true").value)
        assertThrows<IllegalArgumentException> { factory.parse("yes") }
    }

    @Test
    fun `a factory of a char parses only one char`() {
        val factory = object : TypedCharFactory<Sample<Char>>(::Sample) {}

        assertEquals('a', factory.parse("a").value)
        assertThrows<IllegalArgumentException> { factory.parse("ab") }
    }

    @Test
    fun `factories of numbers parse numbers`() {
        assertEquals(42, object : TypedIntFactory<Sample<Int>>(::Sample) {}.parse("42").value)
        assertEquals(42L, object : TypedLongFactory<Sample<Long>>(::Sample) {}.parse("42").value)
        assertEquals(4.2f, object : TypedFloatFactory<Sample<Float>>(::Sample) {}.parse("4.2").value)
        assertEquals(4.2, object : TypedDoubleFactory<Sample<Double>>(::Sample) {}.parse("4.2").value)
        assertEquals(
            BigInteger.TEN,
            object : TypedBigIntegerFactory<Sample<BigInteger>>(::Sample) {}.parse("10").value,
        )
        assertEquals(
            BigDecimal("4.20"),
            object : TypedBigDecimalFactory<Sample<BigDecimal>>(::Sample) {}.parse("4.20").value,
        )
    }

    @Test
    fun `a factory of a uuid parses a uuid`() {
        val text = "0b6d3c1e-5f0a-4a8e-9a43-2f6c1d7e8b90"

        assertEquals(UUID.fromString(text), object : TypedUuidFactory<Sample<UUID>>(::Sample) {}.parse(text).value)
    }

    @Test
    fun `factories of time parse iso text`() {
        assertEquals(
            Instant.EPOCH,
            object : TypedInstantFactory<Sample<Instant>>(::Sample) {}.parse("1970-01-01T00:00:00Z").value,
        )
        assertEquals(
            LocalDate.of(2026, 12, 7),
            object : TypedLocalDateFactory<Sample<LocalDate>>(::Sample) {}.parse("2026-12-07").value,
        )
        assertEquals(
            LocalTime.NOON,
            object : TypedLocalTimeFactory<Sample<LocalTime>>(::Sample) {}.parse("12:00").value,
        )
        assertEquals(
            LocalDateTime.of(2026, 12, 7, 12, 0),
            object : TypedLocalDateTimeFactory<Sample<LocalDateTime>>(::Sample) {}.parse("2026-12-07T12:00").value,
        )
        assertEquals(
            OffsetTime.parse("12:00Z"),
            object : TypedOffsetTimeFactory<Sample<OffsetTime>>(::Sample) {}.parse("12:00Z").value,
        )
        assertEquals(
            OffsetDateTime.parse("2026-12-07T12:00Z"),
            object : TypedOffsetDateTimeFactory<Sample<OffsetDateTime>>(::Sample) {}.parse("2026-12-07T12:00Z").value,
        )
        assertEquals(
            ZonedDateTime.parse("2026-12-07T12:00Z[UTC]"),
            object : TypedZonedDateTimeFactory<Sample<ZonedDateTime>>(
                ::Sample,
            ) {}.parse("2026-12-07T12:00Z[UTC]").value,
        )
    }

    @Test
    fun `factories of calendar parts parse iso text`() {
        assertEquals(Year.of(2026), object : TypedYearFactory<Sample<Year>>(::Sample) {}.parse("2026").value)
        assertEquals(
            YearMonth.of(2026, 12),
            object : TypedYearMonthFactory<Sample<YearMonth>>(::Sample) {}.parse("2026-12").value,
        )
        assertEquals(Month.DECEMBER, object : TypedMonthFactory<Sample<Month>>(::Sample) {}.parse("DECEMBER").value)
    }

    @Test
    fun `factories of amounts of time parse iso text`() {
        assertEquals(
            Duration.ofMinutes(90),
            object : TypedDurationFactory<Sample<Duration>>(::Sample) {}.parse("PT1H30M").value,
        )
        assertEquals(Period.ofDays(3), object : TypedPeriodFactory<Sample<Period>>(::Sample) {}.parse("P3D").value)
    }
}
