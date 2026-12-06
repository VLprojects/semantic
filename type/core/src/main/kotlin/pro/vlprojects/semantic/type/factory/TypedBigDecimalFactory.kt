package pro.vlprojects.semantic.type.factory

import pro.vlprojects.semantic.type.Typed
import java.math.BigDecimal

public abstract class TypedBigDecimalFactory<T : Typed<BigDecimal>>(
    transform: (BigDecimal) -> T,
) : TypedFactory<T, BigDecimal>(transform, String::toBigDecimal)
