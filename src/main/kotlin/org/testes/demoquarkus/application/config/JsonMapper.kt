package org.testes.demoquarkus.application.config

import com.fasterxml.jackson.databind.ObjectMapper
import com.fasterxml.jackson.module.kotlin.KotlinModule
import com.fasterxml.jackson.module.kotlin.readValue
import jakarta.enterprise.context.ApplicationScoped

@ApplicationScoped
class JsonMapper {
    val mapper: ObjectMapper = ObjectMapper().registerModule(KotlinModule.Builder().build())

    inline fun <reified T> fromJson(json: String): T = mapper.readValue(json)

    fun toJson(obj: Any): String = mapper.writeValueAsString(obj)
}