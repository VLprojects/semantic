package pro.vlprojects.semantic.type.simple.spring.data.jdbc.acceptance

import pro.vlprojects.semantic.type.simple.TypedInstant
import pro.vlprojects.semantic.type.simple.factory.DeclaredFactory
import pro.vlprojects.semantic.type.simple.factory.TypedInstantFactory
import java.time.Instant

@DeclaredFactory(PaymentTime.Factory::class)
class PaymentTime private constructor(value: Instant) : TypedInstant(value) {

    companion object Factory : TypedInstantFactory<PaymentTime>(::PaymentTime)
}
