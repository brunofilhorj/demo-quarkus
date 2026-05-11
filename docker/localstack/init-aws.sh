#!/bin/bash
set -e

echo "Criando filas SQS..."

awslocal sqs create-queue --queue-name orders-created-queue-dlq --attributes "{\"VisibilityTimeout\": \"5\", \"MessageRetentionPeriod\": \"1209600\"}"
awslocal sqs create-queue --queue-name orders-created-queue --attributes "{\"VisibilityTimeout\": \"60\", \"MessageRetentionPeriod\": \"60\", \"RedrivePolicy\": \"{\\\"deadLetterTargetArn\\\": \\\"arn:aws:sqs:us-east-1:000000000000:orders-created-queue-dlq\\\", \\\"maxReceiveCount\\\": \\\"5\\\"}\"}"

awslocal sqs create-queue --queue-name orders-updated-queue-dlq --attributes "{\"VisibilityTimeout\": \"5\", \"MessageRetentionPeriod\": \"1209600\"}"
awslocal sqs create-queue --queue-name orders-updated-queue --attributes "{\"VisibilityTimeout\": \"60\", \"MessageRetentionPeriod\": \"60\", \"RedrivePolicy\": \"{\\\"deadLetterTargetArn\\\": \\\"arn:aws:sqs:us-east-1:000000000000:orders-updated-queue-dlq\\\", \\\"maxReceiveCount\\\": \\\"5\\\"}\"}"

awslocal sqs create-queue --queue-name orders-deleted-queue-dlq --attributes "{\"VisibilityTimeout\": \"5\", \"MessageRetentionPeriod\": \"1209600\"}"
awslocal sqs create-queue --queue-name orders-deleted-queue --attributes "{\"VisibilityTimeout\": \"60\", \"MessageRetentionPeriod\": \"60\", \"RedrivePolicy\": \"{\\\"deadLetterTargetArn\\\": \\\"arn:aws:sqs:us-east-1:000000000000:orders-deleted-queue-dlq\\\", \\\"maxReceiveCount\\\": \\\"5\\\"}\"}"

echo "Filas criadas com sucesso!"