package pro.vlprojects.semantic.type.simple.unit.factory

import pro.vlprojects.semantic.type.simple.factory.TypedStringFactory

class CouponFactory(transform: (String) -> Coupon) : TypedStringFactory<Coupon>(transform)
