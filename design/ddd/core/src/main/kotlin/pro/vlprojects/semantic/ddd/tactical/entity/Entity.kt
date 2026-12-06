package pro.vlprojects.semantic.ddd.tactical.entity

import pro.vlprojects.semantic.ddd.tactical.DomainObject
import pro.vlprojects.semantic.ddd.tactical.id.Identifiable
import pro.vlprojects.semantic.ddd.tactical.id.Identifier

public interface Entity<E : Entity<E, I>, out I : Identifier> :
    DomainObject,
    Identifiable<I>,
    Versioned
