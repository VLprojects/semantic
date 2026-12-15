package pro.vlprojects.semantic.ddd.tactical.aggregate

import pro.vlprojects.semantic.ddd.tactical.entity.Versioned
import pro.vlprojects.semantic.ddd.tactical.id.Identifiable
import pro.vlprojects.semantic.ddd.tactical.id.Identifier

public interface Revision<out I : Identifier> :
    Identifiable<I>,
    Versioned {

    public val name: String
}
