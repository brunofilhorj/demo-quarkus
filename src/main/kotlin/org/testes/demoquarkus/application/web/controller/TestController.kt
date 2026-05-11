package org.testes.demoquarkus.application.web.controller

import jakarta.enterprise.context.ApplicationScoped
import jakarta.ws.rs.Consumes
import jakarta.ws.rs.POST
import jakarta.ws.rs.Path
import jakarta.ws.rs.Produces
import jakarta.ws.rs.core.MediaType
import jakarta.ws.rs.core.Response
import org.apache.kafka.clients.producer.KafkaProducer
import org.apache.kafka.clients.producer.ProducerRecord
import org.testes.demoquarkus.domain.entity.OrderCreatedEvent
import org.testes.demoquarkus.application.config.JsonMapper
import org.testes.demoquarkus.resource.sqs.producer.SqsClientProducer
import java.util.*

@ApplicationScoped
@Path("/test")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
class TestController(
    private val producer: SqsClientProducer,
    private val mapper: JsonMapper
) {

    data class CreateOrderRequest(
        val orderId: String,
        val amount: Double
    )

    /**
     * Envia um OrderCreatedEvent para a fila orders-created-queue
     */
    @POST
    @Path("/order-created")
    fun sendOrderCreated(request: CreateOrderRequest): Response {
        val event = OrderCreatedEvent(
            id = UUID.randomUUID().toString(),
            orderId = request.orderId,
            amount = request.amount
        )

        producer.send("orders-created-queue", mapper.toJson(event))

        return Response.ok(
            mapOf(
                "status" to "sent",
                "queue" to "orders-created-queue",
                "eventId" to event.id
            )
        ).build()
    }

    val producerProps = Properties().apply {
        put("bootstrap.servers", "localhost:9092")
        put("key.serializer", "org.apache.kafka.common.serialization.StringSerializer")
        put("value.serializer", "org.apache.kafka.common.serialization.StringSerializer")
    }
    private val kafkaClient: KafkaProducer<String, String> = KafkaProducer(producerProps)

    @POST
    @Path("/publish")
    fun publish(request: CreateOrderRequest): Response {
        val event = OrderCreatedEvent(
            id = UUID.randomUUID().toString(),
            orderId = request.orderId,
            amount = request.amount
        )
        kafkaClient.send(ProducerRecord("orders-created-topic", mapper.toJson(event)))
        kafkaClient.flush()

        return Response.ok(
            mapOf(
                "status" to "sent",
                "queue" to "orders-created-queue",
                "eventId" to event.id
            )
        ).build()
    }
}
