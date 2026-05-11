package org.testes.demoquarkus.resource.sqs.consumer

import jakarta.enterprise.context.ApplicationScoped
import org.eclipse.microprofile.config.inject.ConfigProperty
import org.testes.demoquarkus.domain.broker.consumer.BrokerConsumer
import org.testes.demoquarkus.domain.broker.consumer.BrokerMessage
import software.amazon.awssdk.services.sqs.SqsClient

@ApplicationScoped
class SqsBrokerConsumer(
    private val sqsClient: SqsClient,
    @param:ConfigProperty(name = "brokers.sqs.queues.orders-created-queue")
    override val resource: String,
    @param:ConfigProperty(name = "brokers.sqs.poll.max-messages", defaultValue = "10")
    override val maxMessages: Int,
) : BrokerConsumer {

    override fun poll(maxMessages: Int): List<BrokerMessage> {
        val response = sqsClient.receiveMessage {
            it.queueUrl(resource)
            it.maxNumberOfMessages(maxMessages)
            it.waitTimeSeconds(20)
        }

        return response.messages().map { msg ->
            object : BrokerMessage {
                override val id = msg.messageId()
                override val body = msg.body()
                override val receiptHandle = msg.receiptHandle()
                override val raw = msg
            }
        }
    }

    override fun ack(message: BrokerMessage) {
        sqsClient.deleteMessage {
            it.queueUrl(resource)
            it.receiptHandle(message.receiptHandle)
        }
    }

    override fun nack(message: BrokerMessage) {
        /**
         * SQS automatically retries,
         * so we don't do anything here and let the message become visible again after the visibility timeout.
         */
    }
}
