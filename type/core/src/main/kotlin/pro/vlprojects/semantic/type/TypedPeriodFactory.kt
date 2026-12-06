package pro.vlprojects.semantic.type

import java.time.Period

public abstract class TypedPeriodFactory<T : Typed<Period>>(
    transform: (Period) -> T,
) : TypedFactory<T, Period>(transform, Period::parse)
