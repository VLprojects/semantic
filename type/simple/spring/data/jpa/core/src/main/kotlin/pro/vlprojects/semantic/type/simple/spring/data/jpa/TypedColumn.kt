package pro.vlprojects.semantic.type.simple.spring.data.jpa

import org.hibernate.annotations.TypeBinderType
import java.lang.annotation.Inherited

@Inherited
@MustBeDocumented
@Target(AnnotationTarget.CLASS)
@TypeBinderType(binder = TypedColumnBinder::class)
public annotation class TypedColumn
