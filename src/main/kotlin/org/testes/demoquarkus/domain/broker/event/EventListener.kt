package org.testes.demoquarkus.domain.broker.event

@Target(AnnotationTarget.CLASS)
@Retention(AnnotationRetention.RUNTIME)
annotation class EventListener(
    val queueName: String
)