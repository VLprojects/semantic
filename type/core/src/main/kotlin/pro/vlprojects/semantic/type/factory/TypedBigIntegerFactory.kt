package pro.vlprojects.semantic.type.factory

import pro.vlprojects.semantic.type.Typed
import java.math.BigInteger

public abstract class TypedBigIntegerFactory<T : Typed<BigInteger>>(
    transform: (BigInteger) -> T,
) : TypedFactory<T, BigInteger>(transform, String::toBigInteger)
