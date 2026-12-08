package pro.vlprojects.semantic.type.spring.data.jpa.integration

import pro.vlprojects.semantic.type.TypedString
import pro.vlprojects.semantic.type.factory.TypedStringFactory

class Phone private constructor(value: String) : TypedString(value) {

    companion object Factory : TypedStringFactory<Phone>(::Phone)
}
