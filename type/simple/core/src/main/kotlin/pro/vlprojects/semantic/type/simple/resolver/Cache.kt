package pro.vlprojects.semantic.type.simple.resolver

internal class Cache<V>(
    private val resolve: (Class<*>) -> V,
) : ClassValue<V>() {

    override fun computeValue(wrapperClass: Class<*>) = resolve(wrapperClass)
}
