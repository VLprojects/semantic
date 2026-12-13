package pro.vlprojects.semantic.type.simple.spring.data.mongodb.integration

import pro.vlprojects.semantic.type.simple.TypedLocalDate
import pro.vlprojects.semantic.type.simple.factory.DeclaredFactory
import pro.vlprojects.semantic.type.simple.factory.TypedLocalDateFactory
import java.time.LocalDate

@DeclaredFactory(DeliveryDate.Factory::class)
class DeliveryDate private constructor(value: LocalDate) : TypedLocalDate(value) {

    companion object Factory : TypedLocalDateFactory<DeliveryDate>(::DeliveryDate)
}
