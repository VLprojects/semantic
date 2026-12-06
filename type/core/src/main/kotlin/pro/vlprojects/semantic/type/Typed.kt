package pro.vlprojects.semantic.type

import java.io.Serializable

public interface Typed<out V : Serializable> {
    public val value: V
}
