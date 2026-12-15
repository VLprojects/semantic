package pro.vlprojects.semantic.type.unit.factory

import pro.vlprojects.semantic.type.factory.TypedStringFactory

class CouponFactory(transform: (String) -> Coupon) : TypedStringFactory<Coupon>(transform)
