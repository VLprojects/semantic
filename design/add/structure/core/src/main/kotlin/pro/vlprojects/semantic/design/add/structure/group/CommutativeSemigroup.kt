package pro.vlprojects.semantic.design.add.structure.group

import pro.vlprojects.semantic.design.add.structure.operation.CommutativeOperation

public fun interface CommutativeSemigroup<A> : Semigroup<A>, CommutativeOperation<A>
