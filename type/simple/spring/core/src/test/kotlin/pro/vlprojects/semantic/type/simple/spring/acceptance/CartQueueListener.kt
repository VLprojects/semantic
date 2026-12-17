package pro.vlprojects.semantic.type.simple.spring.acceptance

import org.springframework.amqp.rabbit.annotation.RabbitListener
import org.springframework.messaging.handler.annotation.Header
import java.util.concurrent.CompletableFuture

class CartQueueListener {

    val received = CompletableFuture<CartId>()

    @RabbitListener(queues = [RabbitConfiguration.QUEUE])
    fun receive(@Header("cartId") cartId: CartId) {
        received.complete(cartId)
    }
}
