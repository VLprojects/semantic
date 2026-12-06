package pro.vlprojects.semantic.type.unit

import pro.vlprojects.semantic.type.AbstractTyped
import java.io.Serializable

class Sample<V : Serializable>(value: V) : AbstractTyped<V>(value)
