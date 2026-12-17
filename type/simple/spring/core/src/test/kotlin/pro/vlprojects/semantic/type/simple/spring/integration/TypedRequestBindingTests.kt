package pro.vlprojects.semantic.type.simple.spring.integration

import org.junit.jupiter.api.Test
import org.springframework.format.support.DefaultFormattingConversionService
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.get
import org.springframework.test.web.servlet.setup.MockMvcBuilders
import pro.vlprojects.semantic.type.simple.spring.TypedBoxingConverter
import jakarta.servlet.http.Cookie

class TypedRequestBindingTests {

    private val conversionService = DefaultFormattingConversionService()

    private val mockMvc: MockMvc

    private val uuid = "0192f0c1-7a3e-7c2d-9b1a-3f4e5d6c7b8a"

    private val otherUuid = "0192f0c1-7a3e-7c2d-9b1a-3f4e5d6c7b8b"

    init {
        conversionService.addConverter(TypedBoxingConverter { conversionService })

        mockMvc = MockMvcBuilders
            .standaloneSetup(CartController())
            .setConversionService(conversionService)
            .build()
    }

    @Test
    fun `binds a typed path variable`() {
        mockMvc.get("/carts/$uuid").andExpect {
            status { isOk() }
            content { string(uuid) }
        }
    }

    @Test
    fun `binds a typed request parameter`() {
        mockMvc.get("/carts?quantity=3").andExpect {
            status { isOk() }
            content { string("3") }
        }
    }

    @Test
    fun `binds a typed request header`() {
        mockMvc.get("/carts/current") { header("X-Cart-Id", uuid) }.andExpect {
            status { isOk() }
            content { string(uuid) }
        }
    }

    @Test
    fun `binds a typed cookie`() {
        mockMvc.get("/carts/remembered") { cookie(Cookie("cartId", uuid)) }.andExpect {
            status { isOk() }
            content { string(uuid) }
        }
    }

    @Test
    fun `binds typed properties of an object from request parameters`() {
        mockMvc.get("/carts/search?cartId=$uuid&quantity=3").andExpect {
            status { isOk() }
            content { string("$uuid, 3") }
        }
    }

    @Test
    fun `answers bad request to text that is not a value`() {
        mockMvc.get("/carts/not-a-uuid").andExpect {
            status { isBadRequest() }
        }
    }

    @Test
    fun `answers bad request to a value the typed value rejects`() {
        mockMvc.get("/carts/by-email?email=not-an-email").andExpect {
            status { isBadRequest() }
        }
    }

    @Test
    fun `binds a list of typed request parameters`() {
        mockMvc.get("/carts/list?ids=$uuid,$otherUuid").andExpect {
            status { isOk() }
            content { string("$uuid, $otherUuid") }
        }
    }

    @Test
    fun `binds an array of typed request parameters`() {
        mockMvc.get("/carts/array?ids=$uuid&ids=$otherUuid").andExpect {
            status { isOk() }
            content { string("$uuid, $otherUuid") }
        }
    }

    @Test
    fun `binds an optional typed request parameter`() {
        mockMvc.get("/carts/optional?cartId=$uuid").andExpect {
            status { isOk() }
            content { string(uuid) }
        }
    }

    @Test
    fun `binds a missing optional typed request parameter as empty`() {
        mockMvc.get("/carts/optional").andExpect {
            status { isOk() }
            content { string("none") }
        }
    }

    @Test
    fun `binds a typed request parameter in the annotated format`() {
        mockMvc.get("/birthdays?birthday=08.12.2026").andExpect {
            status { isOk() }
            content { string("2026-12-08") }
        }
    }
}
