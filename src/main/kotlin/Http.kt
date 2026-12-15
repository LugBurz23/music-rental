package com.example

import io.ktor.server.application.*
import io.ktor.server.plugins.openapi.*
import io.ktor.server.routing.*
import io.ktor.server.plugins.swagger.*

fun Application.configureHttp() {
    routing {
        openAPI(path = "openapi") {
        }
    }
    routing {
        swaggerUI(path = "swagger") {
        }
    }
}