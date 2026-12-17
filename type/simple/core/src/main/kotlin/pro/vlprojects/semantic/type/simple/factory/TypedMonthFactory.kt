package pro.vlprojects.semantic.type.simple.factory

import pro.vlprojects.semantic.type.simple.Typed
import java.time.Month

public abstract class TypedMonthFactory<T : Typed<Month>>(
    transform: (Month) -> T,
) : TypedFactory<T, Month>(transform, Month::valueOf)
