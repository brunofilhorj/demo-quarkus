plugins {
    kotlin("jvm") version "1.9.24"
    kotlin("plugin.allopen") version "1.9.24"
    id("io.quarkus") version "3.10.0"
}

repositories {
    val artifactoryRepository: String by project
    val artifactoryUser: String by project
    val artifactoryPassword: String by project

    mavenLocal()
    maven {
        setUrl(artifactoryRepository)
        credentials {
            username = artifactoryUser
            password = artifactoryPassword
        }
    }
}

val awsSdkVersion = "2.35.0"

dependencies {
    // Quarkus
    implementation(enforcedPlatform("io.quarkus:quarkus-bom:3.10.0"))
    implementation("io.quarkus:quarkus-kotlin")
    implementation("io.quarkus:quarkus-arc")
    implementation("io.quarkus:quarkus-rest")
    implementation("io.quarkus:quarkus-rest-jackson")
    implementation("io.quarkus:quarkus-config-yaml")
    implementation("io.quarkus:quarkus-scheduler")
    implementation("io.quarkus:quarkus-smallrye-context-propagation")
    implementation("io.quarkus:quarkus-smallrye-health")

    // Jackson
    implementation("com.fasterxml.jackson.module:jackson-module-kotlin:2.15.2")

    // AWS SDK v2 - SQS
    implementation("software.amazon.awssdk:sqs:$awsSdkVersion")
    implementation("software.amazon.awssdk:sts:$awsSdkVersion")

    // Kafka
    implementation("org.apache.kafka:kafka-clients:3.9.1")
    implementation("io.quarkus:quarkus-kafka-client")

    testImplementation(kotlin("test"))
    testImplementation("io.quarkus:quarkus-junit5")
    testImplementation("io.rest-assured:rest-assured")
}

group = "org.testes"
version = "1.0-SNAPSHOT"

kotlin {
    jvmToolchain(21)
}

java {
    sourceCompatibility = JavaVersion.VERSION_21
    targetCompatibility = JavaVersion.VERSION_21
}

tasks.test {
    useJUnitPlatform()
}

tasks.register<JavaExec>("quarkusDevDebug") {
    group = "quarkus"
    description = "Run Quarkus in dev mode with debugger"
    classpath = sourceSets["main"].runtimeClasspath
    mainClass.set("io.quarkus.dev.DevModeMain")
    jvmArgs = listOf("-agentlib:jdwp=transport=dt_socket,server=y,suspend=y,address=5005")
}