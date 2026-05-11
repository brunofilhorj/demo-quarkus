package org.testes.demoquarkus.resource.sqs.config

import jakarta.enterprise.context.ApplicationScoped
import jakarta.enterprise.inject.Produces
import org.eclipse.microprofile.config.inject.ConfigProperty
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

@ApplicationScoped
class ExecutorProducer(
    @param:ConfigProperty(name = "brokers.sqs.poll.threads")
    private val threads: Int
) {

    @Produces
    @ApplicationScoped
    fun executor(): ExecutorService =
        Executors.newFixedThreadPool(threads)
}
