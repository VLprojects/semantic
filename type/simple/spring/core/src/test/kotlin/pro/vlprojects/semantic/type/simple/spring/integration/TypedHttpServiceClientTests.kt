package pro.vlprojects.semantic.type.simple.spring.integration

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.springframework.format.support.DefaultFormattingConversionService
import org.springframework.http.MediaType
import org.springframework.test.web.client.MockRestServiceServer
import org.springframework.test.web.client.match.MockRestRequestMatchers.header
import org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo
import org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess
import org.springframework.web.client.RestClient
import org.springframework.web.client.support.RestClientAdapter
import org.springframework.web.service.invoker.HttpServiceProxyFactory
import pro.vlprojects.semantic.type.simple.spring.TypedUnboxingConverter
import java.time.LocalDate
import java.util.UUID

class TypedHttpServiceClientTests {

    private val conversionService = DefaultFormattingConversionService()

    private val restClientBuilder = RestClient
        .builder()
        .baseUrl("http://localhost")

    private val server = MockRestServiceServer
        .bindTo(restClientBuilder)
        .build()

    private val client: CartClient

    private val uuid = UUID.fromString("0192f0c1-7a3e-7c2d-9b1a-3f4e5d6c7b8a")

    init {
        conversionService.addConverter(TypedUnboxingConverter { conversionService })

        val adapter = restClientBuilder
            .build()
            .let(RestClientAdapter::create)

        client = HttpServiceProxyFactory
            .builderFor(adapter)
            .conversionService(conversionService)
            .build()
            .createClient(CartClient::class.java)
    }

    @Test
    fun `writes a typed path variable and request parameter as their values`() {
        server
            .expect(requestTo("http://localhost/carts/$uuid?quantity=3"))
            .andRespond(withSuccess("cart", MediaType.TEXT_PLAIN))

        val cart = client.getCart(CartId.of(uuid), Quantity.of(3))

        assertEquals("cart", cart)
        server.verify()
    }

    @Test
    fun `writes a typed request header as its value`() {
        server
            .expect(requestTo("http://localhost/carts/current"))
            .andExpect(header("X-Cart-Id", uuid.toString()))
            .andRespond(withSuccess("cart", MediaType.TEXT_PLAIN))

        val cart = client.getCurrentCart(CartId.of(uuid))

        assertEquals("cart", cart)
        server.verify()
    }

    @Test
    fun `writes the value of a typed value whatever its toString`() {
        server
            .expect(requestTo("http://localhost/users/neo/carts"))
            .andRespond(withSuccess("carts", MediaType.TEXT_PLAIN))

        val carts = client.getCarts(Nickname("neo"))

        assertEquals("carts", carts)
        server.verify()
    }

    @Test
    fun `writes a list of typed request parameters as their values`() {
        val otherUuid = UUID.fromString("0192f0c1-7a3e-7c2d-9b1a-3f4e5d6c7b8b")

        server
            .expect(requestTo("http://localhost/carts/list?ids=$uuid&ids=$otherUuid"))
            .andRespond(withSuccess("carts", MediaType.TEXT_PLAIN))

        val carts = client.getCartList(listOf(CartId.of(uuid), CartId.of(otherUuid)))

        assertEquals("carts", carts)
        server.verify()
    }

    @Test
    fun `writes a typed request parameter in the annotated format`() {
        server
            .expect(requestTo("http://localhost/birthdays?birthday=08.12.2026"))
            .andRespond(withSuccess("birthday", MediaType.TEXT_PLAIN))

        val birthday = LocalDate
            .of(2026, 12, 8)
            .let(Birthday::of)

        val result = client.getBirthday(birthday)

        assertEquals("birthday", result)
        server.verify()
    }
}
