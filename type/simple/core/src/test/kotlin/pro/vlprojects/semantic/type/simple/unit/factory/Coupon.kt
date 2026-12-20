package pro.vlprojects.semantic.type.simple.unit.factory

import pro.vlprojects.semantic.type.simple.TypedString
import pro.vlprojects.semantic.type.simple.factory.DeclaredFactory

@DeclaredFactory(CouponFactory::class)
class Coupon internal constructor(value: String) : TypedString(value)
