package pro.vlprojects.semantic.ddd.tactical.entity

import pro.vlprojects.semantic.ddd.tactical.id.Identifiable
import pro.vlprojects.semantic.ddd.tactical.id.Identifier

public interface Entity<out I : Identifier> : Identifiable<I>, Versioned
