package pro.vlprojects.semantic.type.simple.spring.data.jpa.acceptance

import pro.vlprojects.semantic.type.simple.TypedString
import pro.vlprojects.semantic.type.simple.factory.TypedStringFactory

class Seat private constructor(value: String) : TypedString(value) {

    companion object Factory : TypedStringFactory<Seat>(::Seat)
}
