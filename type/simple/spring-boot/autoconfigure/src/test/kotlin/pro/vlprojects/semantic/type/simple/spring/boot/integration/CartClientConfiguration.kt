package pro.vlprojects.semantic.type.simple.spring.boot.integration

import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.test.web.client.MockRestServiceServer
import org.springframework.web.client.support.RestClientHttpServiceGroupConfigurer
import org.springframework.web.service.registry.ImportHttpServices

@Configuration(proxyBeanMethods = false)
@ImportHttpServices(CartClient::class)
class CartClientConfiguration {

    @Bean
    fun cartServer() = CartServer()

    @Bean
    fun cartClientConfigurer(cartServer: CartServer) = RestClientHttpServiceGroupConfigurer { groups ->
        groups.forEachClient { _, clientBuilder ->
            clientBuilder.baseUrl("http://localhost")
            cartServer.server = MockRestServiceServer
                .bindTo(clientBuilder)
                .build()
        }
    }
}
