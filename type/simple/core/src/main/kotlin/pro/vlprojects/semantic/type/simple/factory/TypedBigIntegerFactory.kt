package pro.vlprojects.semantic.type.simple.factory

import pro.vlprojects.semantic.type.simple.Typed
import java.math.BigInteger

public abstract class TypedBigIntegerFactory<T : Typed<BigInteger>>(
    transform: (BigInteger) -> T,
) : TypedFactory<T, BigInteger>(transform, String::toBigInteger)
