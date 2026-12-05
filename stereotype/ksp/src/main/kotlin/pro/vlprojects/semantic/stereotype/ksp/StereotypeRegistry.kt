package pro.vlprojects.semantic.stereotype.ksp

internal class StereotypeRegistry {

    val stereotypes: Map<String, StereotypeDefinition>
        field = sortedMapOf()

    fun register(identifier: String, definition: StereotypeDefinition) {
        this.stereotypes[identifier] = definition
    }

    fun isRegistered(identifier: String) = identifier in this.stereotypes

    fun hasStereotypes() = this.stereotypes.isNotEmpty()
}
