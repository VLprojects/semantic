package pro.vlprojects.semantic.type.factory

internal class CacheByClass<V>(
    private val resolve: (Class<*>) -> V,
) : ClassValue<V>() {

    override fun computeValue(type: Class<*>) = resolve(type)
}
