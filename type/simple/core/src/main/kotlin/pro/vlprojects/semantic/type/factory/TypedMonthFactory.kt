package pro.vlprojects.semantic.type.factory

import pro.vlprojects.semantic.type.Typed
import java.time.Month

public abstract class TypedMonthFactory<T : Typed<Month>>(
    transform: (Month) -> T,
) : TypedFactory<T, Month>(transform, Month::valueOf)
