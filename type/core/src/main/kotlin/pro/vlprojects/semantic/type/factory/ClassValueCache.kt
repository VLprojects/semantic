package pro.vlprojects.semantic.type.factory

internal class ClassValueCache<V>(
    private val compute: (Class<*>) -> V,
) : ClassValue<V>() {

    override fun computeValue(type: Class<*>) = compute(type)
}
