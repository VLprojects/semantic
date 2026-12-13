package pro.vlprojects.semantic.type.simple.spring.data.jpa.integration

import pro.vlprojects.semantic.type.simple.TypedString
import pro.vlprojects.semantic.type.simple.factory.TypedStringFactory

class Phone private constructor(value: String) : TypedString(value) {

    companion object Factory : TypedStringFactory<Phone>(::Phone)
}
