package pro.vlprojects.semantic.type.simple.spring.data.jpa.unit

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import pro.vlprojects.semantic.type.simple.spring.data.jpa.unit.Mapping.listCollectionColumns
import pro.vlprojects.semantic.type.simple.spring.data.jpa.unit.Mapping.listColumns
import pro.vlprojects.semantic.type.simple.spring.data.jpa.unit.Mapping.listColumnsWithoutSnakeCase

class TypedColumnBinderTests {

    @Test
    fun `the columns of a key and a value object are named after their fields, an untyped embeddable keeps its own`() {
        assertEquals(setOf("id", "email", "value", "unit"), listColumns(Cart::class))
    }

    @Test
    fun `the columns of references of one type are named after their fields`() {
        assertEquals(setOf("id", "cart_id", "previous_cart_id", "source_cart"), listColumns(Purchase::class))
    }

    @Test
    fun `the columns of late initialized fields are named after them`() {
        assertEquals(setOf("id", "cart_id"), listColumns(Refund::class))
    }

    @Test
    fun `the column of a typed value inside an embeddable is named after its field`() {
        assertEquals(setOf("id", "city", "street"), listColumns(Customer::class))
    }

    @Test
    fun `the column of a field of a mapped superclass is named after it`() {
        assertEquals(setOf("id", "cart_id"), listColumns(Shipment::class))
    }

    @Test
    fun `the column of a field of a subclass is named after it in the table of the hierarchy`() {
        assertEquals(setOf("id", "cart_id", "dtype"), listColumns(Payment::class))
    }

    @Test
    fun `the element of a collection keeps the column JPA gives it`() {
        assertEquals(setOf("cart_id", "value"), listCollectionColumns(Cart::class, "recipients"))
    }

    @Test
    fun `the element of a collection of typed keys keeps the column JPA gives it`() {
        assertEquals(setOf("purchase_id", "value"), listCollectionColumns(Purchase::class, "relatedCartIds"))
    }

    @Test
    fun `a join column refers to a typed key by the name of its field`() {
        assertEquals(setOf("id", "cart_id"), listColumns(CartItem::class))
    }

    @Test
    fun `the inverse side of a relation adds no column to the table of a typed key`() {
        assertEquals(setOf("id", "email", "value", "unit"), listColumns(Cart::class))
        assertEquals(setOf("id", "cart_id"), listColumns(CartItem::class))
    }

    @Test
    fun `a join table of a one to many relation refers to typed keys by the names of their fields`() {
        assertEquals(setOf("wishlist_id", "carts_id"), listCollectionColumns(Wishlist::class, "carts"))
    }

    @Test
    fun `a join table of a many to many relation refers to typed keys by the names of their fields`() {
        assertEquals(setOf("coupon_id", "carts_id"), listCollectionColumns(Coupon::class, "carts"))
    }

    @Test
    fun `a one to one relation refers to a typed key by the name of its field`() {
        assertEquals(setOf("id", "cart_id"), listColumns(Invoice::class))
    }

    @Test
    fun `the column takes the name of its field as the physical naming strategy gives it`() {
        assertEquals(
            setOf("id", "cartId", "previousCartId", "source_cart"),
            listColumnsWithoutSnakeCase(Purchase::class),
        )
    }
}
