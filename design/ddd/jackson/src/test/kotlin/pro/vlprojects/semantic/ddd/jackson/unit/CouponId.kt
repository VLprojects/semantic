package pro.vlprojects.semantic.ddd.jackson.unit

import pro.vlprojects.semantic.ddd.tactical.id.AbstractId

class CouponId(barcode: Barcode) : AbstractId<String>(barcode.digits)
