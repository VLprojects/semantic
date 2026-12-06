package pro.vlprojects.semantic.type

import java.time.YearMonth

public abstract class TypedYearMonthFactory<T : Typed<YearMonth>>(
    transform: (YearMonth) -> T,
) : TypedFactory<T, YearMonth>(transform, YearMonth::parse)
