package pro.vlprojects.semantic.type.unit.factory

import pro.vlprojects.semantic.type.TypedString
import pro.vlprojects.semantic.type.factory.DeclaredFactory

@DeclaredFactory(CouponFactory::class)
class Coupon internal constructor(value: String) : TypedString(value)
