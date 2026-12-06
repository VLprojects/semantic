package pro.vlprojects.semantic.type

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

public typealias TypedString = AbstractTyped<String>

public typealias TypedBoolean = AbstractTyped<Boolean>

public typealias TypedChar = AbstractTyped<Char>

public typealias TypedInt = AbstractTyped<Int>

public typealias TypedLong = AbstractTyped<Long>

public typealias TypedFloat = AbstractTyped<Float>

public typealias TypedDouble = AbstractTyped<Double>

public typealias TypedBigInteger = AbstractTyped<BigInteger>

public typealias TypedBigDecimal = AbstractTyped<BigDecimal>

public typealias TypedUuid = AbstractTyped<UUID>

public typealias TypedInstant = AbstractTyped<Instant>

public typealias TypedLocalDate = AbstractTyped<LocalDate>

public typealias TypedLocalTime = AbstractTyped<LocalTime>

public typealias TypedLocalDateTime = AbstractTyped<LocalDateTime>

public typealias TypedOffsetTime = AbstractTyped<OffsetTime>

public typealias TypedOffsetDateTime = AbstractTyped<OffsetDateTime>

public typealias TypedZonedDateTime = AbstractTyped<ZonedDateTime>

public typealias TypedYear = AbstractTyped<Year>

public typealias TypedYearMonth = AbstractTyped<YearMonth>

public typealias TypedMonth = AbstractTyped<Month>

public typealias TypedDuration = AbstractTyped<Duration>

public typealias TypedPeriod = AbstractTyped<Period>
