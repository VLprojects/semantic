package pro.vlprojects.semantic.design.add.structure.unit.group

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import pro.vlprojects.semantic.design.add.structure.group.Band

class BandTests {

    @Test
    fun `a later layer of settings overrides an earlier one`() {
        assertEquals(
            mapOf("server.port" to "9090", "spring.datasource.url" to "jdbc:postgresql://db/prod"),
            overlay.over(application, applicationProd, environment),
        )
    }

    @Test
    fun `the order of layers matters`() {
        assertEquals(
            mapOf("server.port" to "8080", "spring.datasource.url" to "jdbc:postgresql://localhost/app"),
            overlay.over(applicationProd, environment, application),
        )
    }

    @Test
    fun `a profile listed twice is applied once`() {
        assertEquals(
            overlay.over(application, applicationProd),
            overlay.over(application, applicationProd, applicationProd),
        )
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

    private val application = mapOf(
        "server.port" to "8080",
        "spring.datasource.url" to "jdbc:postgresql://localhost/app",
    )

    private val applicationProd = mapOf("spring.datasource.url" to "jdbc:postgresql://db/prod")

    private val environment = mapOf("server.port" to "9090")

    private val overlay = Band<Map<String, String>> { left, right -> left + right }
}
