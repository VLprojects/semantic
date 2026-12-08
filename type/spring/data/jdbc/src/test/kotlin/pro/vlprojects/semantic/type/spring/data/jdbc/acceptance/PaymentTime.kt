package pro.vlprojects.semantic.type.spring.data.jdbc.acceptance

import pro.vlprojects.semantic.type.TypedInstant
import pro.vlprojects.semantic.type.factory.DeclaredFactory
import pro.vlprojects.semantic.type.factory.TypedInstantFactory
import java.time.Instant

@DeclaredFactory(PaymentTime.Factory::class)
class PaymentTime private constructor(value: Instant) : TypedInstant(value) {

    companion object Factory : TypedInstantFactory<PaymentTime>(::PaymentTime)
}
