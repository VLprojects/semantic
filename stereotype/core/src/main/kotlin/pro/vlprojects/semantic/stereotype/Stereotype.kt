package pro.vlprojects.semantic.stereotype

@MustBeDocumented
@Target(AnnotationTarget.ANNOTATION_CLASS, AnnotationTarget.CLASS)
public annotation class Stereotype(
    val id: String = "",
    val name: String = "",
    val groups: Array<String> = [],
    val priority: Int = 0,
    val inherited: Boolean = true,
)
