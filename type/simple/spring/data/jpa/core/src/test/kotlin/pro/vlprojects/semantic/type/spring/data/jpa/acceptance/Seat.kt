package pro.vlprojects.semantic.type.spring.data.jpa.acceptance

import pro.vlprojects.semantic.type.TypedString
import pro.vlprojects.semantic.type.factory.TypedStringFactory

class Seat private constructor(value: String) : TypedString(value) {

    companion object Factory : TypedStringFactory<Seat>(::Seat)
}
