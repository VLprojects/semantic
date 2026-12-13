package pro.vlprojects.semantic.type.simple.spring.integration

import pro.vlprojects.semantic.type.simple.TypedLocalDate
import pro.vlprojects.semantic.type.simple.factory.DeclaredFactory
import pro.vlprojects.semantic.type.simple.factory.TypedLocalDateFactory
import java.time.LocalDate

@DeclaredFactory(Birthday.Factory::class)
class Birthday private constructor(value: LocalDate) : TypedLocalDate(value) {

    companion object Factory : TypedLocalDateFactory<Birthday>(::Birthday)
}
