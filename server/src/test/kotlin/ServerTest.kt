package com.example

import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.http.*
import io.ktor.server.config.MapApplicationConfig
import io.ktor.server.testing.*
import kotlin.test.*

class ApplicationTest {

    private fun testApp(block: suspend ApplicationTestBuilder.() -> Unit) = testApplication {
        environment {
            config = MapApplicationConfig()
        }
        application {
            configureHttp()
            configureSerialization()
            configureRouting()
        }
        block()
    }

    @BeforeTest
    fun setup() {
        RentalStorage.reset()
    }

    @Test
    fun testGetInstruments() = testApp {
        val response = client.get("/instruments")
        assertEquals(HttpStatusCode.OK, response.status)
        val body = response.bodyAsText()
        assertTrue(body.contains("Fender Stratocaster"))
        assertTrue(body.contains("Yamaha P-125"))
    }

    @Test
    fun testGetInstrumentById() = testApp {
        val response = client.get("/instruments/1")
        assertEquals(HttpStatusCode.OK, response.status)
        assertTrue(response.bodyAsText().contains("Fender Stratocaster"))

        val notFound = client.get("/instruments/999")
        assertEquals(HttpStatusCode.NotFound, notFound.status)
    }

    @Test
    fun testCreateAndDeleteInstrument() = testApp {
        val createResponse = client.post("/instruments") {
            contentType(ContentType.Application.Json)
            setBody("""{"name":"Gibson Les Paul","category":"guitar","pricePerDay":1500.0}""")
        }
        assertEquals(HttpStatusCode.Created, createResponse.status)
        assertTrue(createResponse.bodyAsText().contains("Gibson Les Paul"))

        val deleteResponse = client.delete("/instruments/4")
        assertEquals(HttpStatusCode.NoContent, deleteResponse.status)
    }

    @Test
    fun testRentAndReturnInstrument() = testApp {
        val rentResponse = client.post("/rentals") {
            contentType(ContentType.Application.Json)
            setBody("""{"instrumentId":1,"customerName":"Ivan","days":3}""")
        }
        assertEquals(HttpStatusCode.Created, rentResponse.status)
        assertTrue(rentResponse.bodyAsText().contains("3600.0"))

        val secondRent = client.post("/rentals") {
            contentType(ContentType.Application.Json)
            setBody("""{"instrumentId":1,"customerName":"Petr","days":2}""")
        }
        assertEquals(HttpStatusCode.Conflict, secondRent.status)

        val returnResponse = client.post("/rentals/1/return")
        assertEquals(HttpStatusCode.OK, returnResponse.status)

        val thirdRent = client.post("/rentals") {
            contentType(ContentType.Application.Json)
            setBody("""{"instrumentId":1,"customerName":"Petr","days":2}""")
        }
        assertEquals(HttpStatusCode.Created, thirdRent.status)
    }
}