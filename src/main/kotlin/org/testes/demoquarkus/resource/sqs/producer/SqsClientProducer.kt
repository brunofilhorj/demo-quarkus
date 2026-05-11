package org.testes.demoquarkus.resource.sqs.producer

import jakarta.enterprise.context.ApplicationScoped
import software.amazon.awssdk.services.sqs.SqsClient
import software.amazon.awssdk.services.sqs.model.SendMessageRequest

@ApplicationScoped
class SqsClientProducer(
    private val sqsClient: SqsClient
) {

    fun send(queueUrl: String, message: String) {
        val request = SendMessageRequest.builder()
            .queueUrl(queueUrl)
            .messageBody(message)
            .build()

        sqsClient.sendMessage(request)
    }
}
