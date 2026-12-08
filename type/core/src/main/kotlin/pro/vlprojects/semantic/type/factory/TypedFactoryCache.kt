package pro.vlprojects.semantic.type.factory

internal class TypedFactoryCache<V>(
    private val resolve: (Class<*>) -> V,
) : ClassValue<V>() {

    override fun computeValue(wrapperClass: Class<*>) = resolve(wrapperClass)
}
