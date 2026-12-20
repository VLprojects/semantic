package pro.vlprojects.semantic.type.simple.factory

import pro.vlprojects.semantic.type.simple.Typed
import java.time.Period

public abstract class TypedPeriodFactory<T : Typed<Period>>(
    transform: (Period) -> T,
) : TypedFactory<T, Period>(transform, Period::parse)
