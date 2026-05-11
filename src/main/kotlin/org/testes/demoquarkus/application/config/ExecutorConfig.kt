package org.testes.demoquarkus.application.config

import jakarta.enterprise.context.ApplicationScoped
import jakarta.ws.rs.Produces
import org.eclipse.microprofile.context.ManagedExecutor

@ApplicationScoped
class ExecutorConfig {

    @Produces
    @ApplicationScoped
    fun managedExecutor(): ManagedExecutor =
        ManagedExecutor.builder()
            .maxAsync(10)
            .maxQueued(100)
            .build()
}