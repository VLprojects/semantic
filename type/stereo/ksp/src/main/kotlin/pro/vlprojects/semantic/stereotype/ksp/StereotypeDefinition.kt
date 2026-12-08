package pro.vlprojects.semantic.stereotype.ksp

import com.fasterxml.jackson.annotation.JsonInclude

internal class StereotypeDefinition(
    @field:JsonInclude(JsonInclude.Include.NON_NULL)
    val displayName: String?,
    val assignments: List<String>,
    val groups: List<String>,
    val priority: Int,
    val inherited: Boolean,
)
