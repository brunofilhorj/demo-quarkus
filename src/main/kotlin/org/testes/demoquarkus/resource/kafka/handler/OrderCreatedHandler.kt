package org.testes.demoquarkus.resource.kafka.handler

import jakarta.enterprise.context.ApplicationScoped
import org.testes.demoquarkus.domain.broker.event.EventHandler
import org.testes.demoquarkus.domain.broker.event.HandlingDecision
import org.testes.demoquarkus.domain.broker.event.EventListener
import java.time.LocalDateTime

@ApplicationScoped
@EventListener("orders-created-topic")
class OrderCreatedHandler : EventHandler {

    override fun handle(event: String): HandlingDecision {
        println("${LocalDateTime.now()} Handling Kafka OrderCreatedEvent: $event")
        // Simulate processing logic
        return HandlingDecision.Success
    }
}