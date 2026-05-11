package org.testes.demoquarkus.domain.broker.consumer

import io.quarkus.runtime.Startup
import jakarta.annotation.PostConstruct
import jakarta.annotation.PreDestroy
import jakarta.enterprise.context.ApplicationScoped
import jakarta.enterprise.inject.Instance
import org.eclipse.microprofile.context.ManagedExecutor
import org.testes.demoquarkus.domain.broker.consumer.BrokerMessage
import org.testes.demoquarkus.domain.broker.event.EventDispatcher
import org.testes.demoquarkus.domain.broker.event.HandlingDecision
import java.util.concurrent.CompletableFuture
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicBoolean

@Startup
@ApplicationScoped
class GenericBrokerWorker(
    private val dispatcher: EventDispatcher,
    private val executor: ManagedExecutor,
    private val brokerClients: Instance<BrokerConsumer>,
) {

    private val running = AtomicBoolean(true)
    private val futures = ConcurrentHashMap<BrokerConsumer, CompletableFuture<Void>>()

    @PostConstruct
    fun start() {
        brokerClients.forEach { client ->
            startClient(client)
        }
    }

    @PreDestroy
    fun stop() {
        running.set(false)

        futures.forEach { (_, future) ->
            future.cancel(true)
        }
    }

    fun executorStatus(): Map<BrokerConsumer, String> {
        return futures.mapValues { (_, future) ->
            when {
                future.isCancelled -> "CANCELLED"
                future.isCompletedExceptionally -> "FAILED"
                future.isDone -> "FINISHED"
                else -> "RUNNING"
            }
        }
    }

    private fun startClient(client: BrokerConsumer) {
        val future = executor.runAsync {
            pollLoop(client)
        }.whenComplete { _, throwable ->
            if (throwable != null) {
                println("Error in broker client ${client.resource}: ${throwable.message}")
                if (running.get())
                    startClient(client) // restart
            } else {
                println("Broker client ${client.resource} stopped gracefully")
            }
        }

        futures[client] = future
    }

    private fun pollLoop(client: BrokerConsumer) {
        while (running.get()) {
            try {
                val messages = client.poll(client.maxMessages)
                messages.forEach { message ->
                    processMessage(client.resource, message, client)
                }
            } catch (ex: Exception) {
                println("Error polling ${client.resource}: ${ex.message}")
                Thread.sleep(2000) // backoff simples
            }
        }
    }

    private fun processMessage(queueName: String, message: BrokerMessage, client: BrokerConsumer) {
        try {
            val decision = dispatcher.dispatch(queueName, message.body)
            val decisionName = decision::class.simpleName
            when (decision) {
                HandlingDecision.Success,
                HandlingDecision.Discard -> client.ack(message).also { println("Msg ${message.id} ack by $decisionName") }
                HandlingDecision.Retry -> client.nack(message).also { println("Msg ${message.id} nack by $decisionName") }
            }
        } catch (ex: Exception) {
            client.nack(message).also { println("Message nack ${message.id} by ex: ${ex.message}") }
        }
    }
}