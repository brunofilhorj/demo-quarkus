package org.testes.demoquarkus.resource.sqs.config

import jakarta.enterprise.context.ApplicationScoped
import jakarta.ws.rs.Produces
import org.eclipse.microprofile.config.inject.ConfigProperty
import software.amazon.awssdk.auth.credentials.DefaultCredentialsProvider
import software.amazon.awssdk.regions.Region
import software.amazon.awssdk.services.sqs.SqsClient
import java.net.URI

@ApplicationScoped
class AwsClientProducer(
    @param:ConfigProperty(name = "brokers.sqs.endpoint")
    private val sqsEndpoint: String,
    @param:ConfigProperty(name = "brokers.sqs.region")
    private val awsRegion: String,
) {

    @Produces
    @ApplicationScoped
    fun sqsClient(): SqsClient {
        return SqsClient.builder()
            .endpointOverride(URI.create(sqsEndpoint))
            .region(Region.of(awsRegion))
            .credentialsProvider(DefaultCredentialsProvider.builder().build())
            .build()
    }
}
