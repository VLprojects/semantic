package pro.vlprojects.semantic.type.factory

internal class ClassValueCache<V>(
    private val loader: (Class<*>) -> V,
) : ClassValue<V>() {

    override fun computeValue(type: Class<*>) = loader(type)
}
