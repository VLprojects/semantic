package pro.vlprojects.semantic.type

import java.math.BigInteger

public abstract class TypedBigIntegerFactory<T : Typed<BigInteger>>(
    transform: (BigInteger) -> T,
) : TypedFactory<T, BigInteger>(transform, String::toBigInteger)
