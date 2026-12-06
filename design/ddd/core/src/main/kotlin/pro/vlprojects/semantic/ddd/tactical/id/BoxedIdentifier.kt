package pro.vlprojects.semantic.ddd.tactical.id

import pro.vlprojects.semantic.ddd.tactical.vo.BoxedValueObject
import java.io.Serializable

public interface BoxedIdentifier<out T : Serializable> :
    Identifier,
    BoxedValueObject<T>
