import io.ktor.client.*
import io.ktor.client.engine.mock.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.http.*
import io.ktor.serialization.kotlinx.json.*
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

class WeatherApiTest {

    private val sampleJson = """
        {
            "latitude": 35.6762,
            "longitude": 139.6503,
            "current": {
                "time": "2025-01-15T12:00",
                "temperature_2m": 8.5,
                "weather_code": 0,
                "wind_speed_10m": 12.3
            }
        }
    """.trimIndent()

    private fun createMockClient(handler: MockRequestHandler): HttpClient {
        return HttpClient(MockEngine(handler)) {
            install(ContentNegotiation) {
                json(Json { ignoreUnknownKeys = true })
            }
        }
    }

    @Test
    fun `fetchWeather with MockEngine returns deserialized data`() = runTest {
        val client = createMockClient { request ->
            respond(
                content = sampleJson,
                headers = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString()),
            )
        }
        val result = fetchWeather(client, cities[0])
        assertEquals(8.5, result.current.temperature)
        assertEquals(0, result.current.weatherCode)
        assertEquals(12.3, result.current.windSpeed)
    }

    @Test
    fun `fetchWeather with server error throws exception`() = runTest {
        val client = createMockClient { request ->
            respondError(HttpStatusCode.InternalServerError)
        }
        assertFailsWith<Exception> {
            fetchWeather(client, cities[0])
        }
    }

    @Test
    fun `request URL contains correct latitude and longitude`() = runTest {
        var capturedUrl = ""
        val client = createMockClient { request ->
            capturedUrl = request.url.toString()
            respond(
                content = sampleJson,
                headers = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString()),
            )
        }
        val tokyo = cities[0]
        fetchWeather(client, tokyo)
        assertTrue(capturedUrl.contains("latitude=${tokyo.latitude}"))
        assertTrue(capturedUrl.contains("longitude=${tokyo.longitude}"))
    }
}
