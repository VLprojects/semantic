package pro.vlprojects.semantic.type.spring.integration

import pro.vlprojects.semantic.type.TypedLocalDate
import pro.vlprojects.semantic.type.factory.DeclaredFactory
import pro.vlprojects.semantic.type.factory.TypedLocalDateFactory
import java.time.LocalDate

@DeclaredFactory(Birthday.Factory::class)
class Birthday private constructor(value: LocalDate) : TypedLocalDate(value) {

    companion object Factory : TypedLocalDateFactory<Birthday>(::Birthday)
}
