package pro.vlprojects.semantic.architecture.style.archunit

import com.tngtech.archunit.lang.ArchRule
import com.tngtech.archunit.lang.syntax.ArchRuleDefinition
import pro.vlprojects.semantic.architecture.style.LayerDependencyPolicy

public object LayerDependencyRule {

    public fun create(): ArchRule = this.createRule(policy = null)

    public fun create(policy: LayerDependencyPolicy): ArchRule = this.createRule(policy = policy)

    private fun createRule(policy: LayerDependencyPolicy?): ArchRule = ArchRuleDefinition
        .classes()
        .should(LayerDependencyCondition(declaredPolicy = policy))
}
