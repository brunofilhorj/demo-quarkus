package org.testes.demoquarkus.domain.entity

class OrderCreatedEvent(
    val id: String,
    val orderId: String,
    val amount: Double
)
