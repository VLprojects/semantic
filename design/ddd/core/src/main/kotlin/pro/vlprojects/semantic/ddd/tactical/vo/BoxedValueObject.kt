package pro.vlprojects.semantic.ddd.tactical.vo

public interface BoxedValueObject<out T : Any> : ValueObject {

    public val value: T
}
