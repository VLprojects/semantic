package pro.vlprojects.semantic.type.spring.data.mongodb.integration

import pro.vlprojects.semantic.type.TypedLocalDate
import pro.vlprojects.semantic.type.factory.DeclaredFactory
import pro.vlprojects.semantic.type.factory.TypedLocalDateFactory
import java.time.LocalDate

@DeclaredFactory(DeliveryDate.Factory::class)
class DeliveryDate private constructor(value: LocalDate) : TypedLocalDate(value) {

    companion object Factory : TypedLocalDateFactory<DeliveryDate>(::DeliveryDate)
}
