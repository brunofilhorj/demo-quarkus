package org.testes.demoquarkus.domain.broker.event

import jakarta.enterprise.context.ApplicationScoped
import jakarta.enterprise.inject.Instance
import org.testes.demoquarkus.domain.broker.event.EventListener

@ApplicationScoped
class EventDispatcher(
    handlers: Instance<EventHandler>
) {

    private val handlersByQueue: Map<String, List<EventHandler>>

    init {
        val map = mutableMapOf<String, MutableList<EventHandler>>()

        handlers.forEach { handler ->
            val realClass = handler::class.java.superclass ?: handler::class.java
            val annotation = realClass.getAnnotation(EventListener::class.java)
                ?: return@forEach

            map.computeIfAbsent(annotation.queueName) { mutableListOf() }
                .add(handler)
        }

        handlersByQueue = map
    }

    fun dispatch(queueName: String, event: String): HandlingDecision {
        val handlers = handlersByQueue[queueName] ?: return HandlingDecision.Success

        var decision: HandlingDecision = HandlingDecision.Success

        for (handler in handlers) {
            try {
                handler.handle(event).let { handlingDecision ->
                    if (handlingDecision == HandlingDecision.Retry) return HandlingDecision.Retry
                    if (handlingDecision == HandlingDecision.Discard) decision = HandlingDecision.Discard
                }
            } catch (e: Exception) {
                return HandlingDecision.Retry
            }
        }

        return decision
    }
}