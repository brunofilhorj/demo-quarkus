package org.testes.demoquarkus.application.web.actuator

import jakarta.enterprise.context.ApplicationScoped
import jakarta.inject.Inject
import org.eclipse.microprofile.health.HealthCheck
import org.eclipse.microprofile.health.HealthCheckResponse
import org.eclipse.microprofile.health.Readiness
import org.testes.demoquarkus.domain.broker.consumer.GenericBrokerWorker

@Readiness
@ApplicationScoped
class BrokerClientHealthCheck(
    @Inject private val genericBrokerWorker: GenericBrokerWorker
) : HealthCheck {

    override fun call(): HealthCheckResponse? {
        val statuses = genericBrokerWorker.executorStatus()
        val isHealthy = statuses.values.all { it == "RUNNING" }

        val responseBuilder = HealthCheckResponse.named("Broker Client Health Check")

        statuses.forEach { (client, status) ->
            val clientId = client::class.java.superclass.simpleName
            responseBuilder.withData("$clientId-${client.resource}", status)
        }

        return if (isHealthy) {
            responseBuilder.up().build()
        } else {
            responseBuilder.down().build()
        }
    }
}