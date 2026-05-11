package org.testes.demoquarkus.resource.sqs.handler

import jakarta.enterprise.context.ApplicationScoped
import org.testes.demoquarkus.domain.broker.event.EventHandler
import org.testes.demoquarkus.domain.broker.event.HandlingDecision
import org.testes.demoquarkus.domain.broker.event.EventListener
import java.time.LocalDateTime

@ApplicationScoped
@EventListener("orders-created-queue")
class OrderCreatedHandler : EventHandler {

    override fun handle(event: String): HandlingDecision {
        println("${LocalDateTime.now()} Handling Sqs OrderCreatedEvent: $event")
        // Simulate processing logic
        return HandlingDecision.Success
    }
}