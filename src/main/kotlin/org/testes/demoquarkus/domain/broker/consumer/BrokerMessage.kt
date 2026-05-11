package org.testes.demoquarkus.domain.broker.consumer

interface BrokerMessage {
    val id: String
    val body: String
    val receiptHandle: String
    val raw: Any? get() = null
}