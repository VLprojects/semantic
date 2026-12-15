package pro.vlprojects.semantic.type.factory

import pro.vlprojects.semantic.type.Typed
import java.time.Period

public abstract class TypedPeriodFactory<T : Typed<Period>>(
    transform: (Period) -> T,
) : TypedFactory<T, Period>(transform, Period::parse)
