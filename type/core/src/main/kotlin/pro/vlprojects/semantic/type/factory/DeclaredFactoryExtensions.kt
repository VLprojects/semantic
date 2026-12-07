package pro.vlprojects.semantic.type.factory

import java.lang.reflect.Field
import java.lang.reflect.Modifier

public fun Class<*>.resolveDeclaredFactory(): TypedFactory<*, *>? = this
    .getAnnotation(DeclaredFactory::class.java)
    ?.value
    ?.java
    ?.let { factoryClass -> factoryClass.resolveInstance() }

// An object keeps its instance in a static field of its own type, a companion in one of its enclosing class.
private fun Class<out TypedFactory<*, *>>.resolveInstance() = this.resolveStaticValueOf(this)
    ?: this.declaringClass?.resolveStaticValueOf(this)
    ?: this.createInstance()
    ?: error("Declared factory has no instance, [factory: ${this.name}]")

private fun Class<*>.resolveStaticValueOf(type: Class<out TypedFactory<*, *>>) = this
    .fields
    .filter(Field::isStatic)
    .singleOrNull { field -> field.type == type }
    ?.get(null)
    ?.let(type::cast)

private fun Class<out TypedFactory<*, *>>.createInstance() = this
    .constructors
    .singleOrNull { constructor -> constructor.parameterCount == 0 }
    ?.newInstance()
    ?.let(this::cast)

private fun Field.isStatic() = this.modifiers.let(Modifier::isStatic)
