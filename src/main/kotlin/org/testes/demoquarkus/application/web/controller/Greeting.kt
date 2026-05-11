package org.testes.org.testes.demoquarkus.application.web.controller

import jakarta.ws.rs.GET
import jakarta.ws.rs.Path
import jakarta.ws.rs.POST
import jakarta.ws.rs.Produces
import jakarta.ws.rs.core.MediaType

@Path("/greeting")
class Greeting {

    @GET
    @Produces(MediaType.TEXT_PLAIN)
    fun hello(): String {
        return "Hello, World!"
    }

    @POST
    @Produces(MediaType.APPLICATION_JSON)
    fun greet(name: String): GreetingResponse {
        return GreetingResponse("Hello, $name!")
    }
}

data class GreetingResponse(val message: String)
