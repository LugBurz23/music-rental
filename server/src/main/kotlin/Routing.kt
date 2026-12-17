package com.example

import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import io.ktor.server.routing.openapi.describe

fun Application.configureRouting() {
    routing {
        get("/") {
            call.respondText("Music Rental API is running")
        }

        route("/instruments") {
            get {
                val category = call.request.queryParameters["category"]
                val availableParam = call.request.queryParameters["available"]?.toBooleanStrictOrNull()
                val list = RentalStorage.getInstruments(category, availableParam)
                call.respond(list)
            }.describe {
                summary = "Get all instruments"
                description = "Returns list of musical instruments, optional filtering by category and available"
            }

            get("/{id}") {
                val id = call.parameters["id"]?.toIntOrNull()
                if (id == null) {
                    call.respond(HttpStatusCode.BadRequest, ErrorResponse("Invalid instrument id"))
                    return@get
                }
                val instrument = RentalStorage.getInstrument(id)
                if (instrument == null) {
                    call.respond(HttpStatusCode.NotFound, ErrorResponse("Instrument not found"))
                } else {
                    call.respond(instrument)
                }
            }.describe {
                summary = "Get instrument by ID"
                description = "Returns a single musical instrument by its ID"
            }

            post {
                val request = call.receive<CreateInstrumentRequest>()
                if (request.name.isBlank() || request.category.isBlank() || request.pricePerDay <= 0) {
                    call.respond(HttpStatusCode.BadRequest, ErrorResponse("Invalid instrument data"))
                    return@post
                }
                val created = RentalStorage.addInstrument(request)
                call.respond(HttpStatusCode.Created, created)
            }.describe {
                summary = "Add a new instrument"
                description = "Creates a new musical instrument in catalog"
            }

            delete("/{id}") {
                val id = call.parameters["id"]?.toIntOrNull()
                if (id == null) {
                    call.respond(HttpStatusCode.BadRequest, ErrorResponse("Invalid instrument id"))
                    return@delete
                }
                if (RentalStorage.deleteInstrument(id)) {
                    call.respond(HttpStatusCode.NoContent)
                } else {
                    call.respond(HttpStatusCode.NotFound, ErrorResponse("Instrument not found"))
                }
            }.describe {
                summary = "Delete instrument"
                description = "Removes instrument from catalog by ID"
            }
        }

        route("/rentals") {
            get {
                call.respond(RentalStorage.getRentals())
            }.describe {
                summary = "Get all rentals"
                description = "Returns list of all rental records"
            }

            post {
                val request = call.receive<CreateRentalRequest>()
                val (rental, error) = RentalStorage.createRental(request)
                if (error != null) {
                    val status = when {
                        error.contains("not found") -> HttpStatusCode.NotFound
                        error.contains("already rented") -> HttpStatusCode.Conflict
                        else -> HttpStatusCode.BadRequest
                    }
                    call.respond(status, ErrorResponse(error))
                } else {
                    call.respond(HttpStatusCode.Created, rental!!)
                }
            }.describe {
                summary = "Create a rental"
                description = "Rents an available instrument for a customer for specified days"
            }

            post("/{id}/return") {
                val id = call.parameters["id"]?.toIntOrNull()
                if (id == null) {
                    call.respond(HttpStatusCode.BadRequest, ErrorResponse("Invalid rental id"))
                    return@post
                }
                val (rental, error) = RentalStorage.returnRental(id)
                if (error != null) {
                    val status = if (error.contains("not found")) HttpStatusCode.NotFound else HttpStatusCode.BadRequest
                    call.respond(status, ErrorResponse(error))
                } else {
                    call.respond(HttpStatusCode.OK, rental!!)
                }
            }.describe {
                summary = "Return a rented instrument"
                description = "Closes active rental and marks instrument as available"
            }
        }
    }
}