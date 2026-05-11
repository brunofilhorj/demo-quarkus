package org.testes.demoquarkus.domain.broker.event

interface EventHandler {
    fun handle(event: String): HandlingDecision
}

sealed class HandlingDecision {
    object Success : HandlingDecision()
    object Retry : HandlingDecision()
    object Discard: HandlingDecision()
}