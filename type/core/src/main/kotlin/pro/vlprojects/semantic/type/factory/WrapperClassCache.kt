package pro.vlprojects.semantic.type.factory

internal class WrapperClassCache<V>(
    private val resolve: (Class<*>) -> V,
) : ClassValue<V>() {

    override fun computeValue(wrapperClass: Class<*>) = resolve(wrapperClass)
}
