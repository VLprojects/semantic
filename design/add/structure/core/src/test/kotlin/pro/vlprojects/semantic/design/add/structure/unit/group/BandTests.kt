package pro.vlprojects.semantic.design.add.structure.unit.group

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import pro.vlprojects.semantic.design.add.structure.group.Band

class BandTests {

    @Test
    fun `a band performs its operation over operands in their order`() {
        val defaults = mapOf("host" to "localhost", "port" to "8080")
        val file = mapOf("port" to "9090")
        val environment = mapOf("host" to "example.org")

        assertEquals(mapOf("host" to "example.org", "port" to "9090"), overlay.over(defaults, file, environment))
        assertEquals(mapOf("host" to "localhost", "port" to "8080"), overlay.over(file, environment, defaults))
    }

    @Test
    fun `a layer applied twice in a row is applied once`() {
        val defaults = mapOf("host" to "localhost")
        val environment = mapOf("host" to "example.org")

        assertEquals(overlay.over(defaults, environment), overlay.over(defaults, environment, environment))
    }

    @Test
    fun `a band repeats its operation as an idempotent operation without an operation`() {
        var operations = 0
        val counting = Band<Int> { left, _ ->
            operations++
            left
        }

        assertEquals(7, counting.repeat(times = 1_000_000).over(7))
        assertEquals(0, operations)
    }

    @Test
    fun `a repetition fewer than once is rejected`() {
        assertThrows<IllegalArgumentException> { overlay.repeat(times = 0) }
    }

    private val overlay = Band<Map<String, String>> { left, right -> left + right }
}
