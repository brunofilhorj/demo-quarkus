package org.testes.demoquarkus.resource.kafka.consumer

import jakarta.enterprise.context.ApplicationScoped
import org.apache.kafka.clients.consumer.ConsumerConfig
import org.apache.kafka.clients.consumer.ConsumerRecord
import org.apache.kafka.clients.consumer.KafkaConsumer
import org.apache.kafka.clients.consumer.OffsetAndMetadata
import org.apache.kafka.common.TopicPartition
import org.apache.kafka.common.serialization.Deserializer
import org.apache.kafka.common.serialization.StringDeserializer
import org.eclipse.microprofile.config.inject.ConfigProperty
import org.testes.demoquarkus.domain.broker.consumer.BrokerConsumer
import org.testes.demoquarkus.domain.broker.consumer.BrokerMessage
import java.time.Duration
import java.util.Properties

@ApplicationScoped
class KafkaBrokerConsumer(
    @param:ConfigProperty(name = "brokers.kafka.topics.orders-created-topic")
    override val resource: String,
    @param:ConfigProperty(name = "brokers.kafka.poll.max-messages", defaultValue = "10")
    override val maxMessages: Int,
    @param:ConfigProperty(name = "brokers.kafka.bootstrap-servers")
    private val bootstrapServers: String,
    @param:ConfigProperty(name = "brokers.kafka.group-id")
    private val groupId: String
) : BrokerConsumer {

    private val consumer: KafkaConsumer<String, String>

    init {
        val factory = KafkaConsumerFactory(bootstrapServers, groupId)
        consumer = factory.createConsumer()
        consumer.subscribe(listOf(resource))
    }

    override fun poll(maxMessages: Int): List<BrokerMessage> {
        val records = consumer.poll(Duration.ofSeconds(1))
        return records.map { record ->
            object: BrokerMessage {
                override val id = record.offset().toString()
                override val body = record.value()
                override val receiptHandle = "${record.topic()}-${record.partition()}-${record.offset()}"
                override val raw = record
            }
        }.take(maxMessages)
    }

    override fun ack(message: BrokerMessage) {
        val record = message.raw as ConsumerRecord<*, *>
        consumer.commitSync(
            mapOf(
                TopicPartition(record.topic(), record.partition()) to OffsetAndMetadata(record.offset() + 1)
            )
        )
    }

    override fun nack(message: BrokerMessage) {
        /**
         * Kafka don't remove messages automatically,
         * so we just don't commit the offset, and it will be reprocessed in the next poll
         */
    }

    internal class KafkaConsumerFactory(
        private val bootstrapServers: String,
        private val groupId: String,
        private val keyDeserializer: Class<out Deserializer<*>> = StringDeserializer::class.java,
        private val valueDeserializer: Class<out Deserializer<*>> = StringDeserializer::class.java
    ) {
        fun <K, V> createConsumer(): KafkaConsumer<K, V> {
            val props = Properties().apply {
                put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers)
                put(ConsumerConfig.GROUP_ID_CONFIG, groupId)
                put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, keyDeserializer)
                put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, valueDeserializer)
                put(ConsumerConfig.ENABLE_AUTO_COMMIT_CONFIG, "false")
                put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest")
            }
            return KafkaConsumer<K, V>(props)
        }
    }
}