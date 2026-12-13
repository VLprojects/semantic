package pro.vlprojects.semantic.type.simple.factory

import pro.vlprojects.semantic.type.simple.Typed
import java.time.YearMonth

public abstract class TypedYearMonthFactory<T : Typed<YearMonth>>(
    transform: (YearMonth) -> T,
) : TypedFactory<T, YearMonth>(transform, YearMonth::parse)
