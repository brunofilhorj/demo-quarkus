package org.testes.demoquarkus.domain.broker.consumer

import org.testes.demoquarkus.domain.broker.consumer.BrokerMessage

interface BrokerConsumer {
    val resource: String
    val maxMessages: Int
    fun poll(maxMessages: Int): List<BrokerMessage>
    fun ack(message: BrokerMessage)
    fun nack(message: BrokerMessage)
}