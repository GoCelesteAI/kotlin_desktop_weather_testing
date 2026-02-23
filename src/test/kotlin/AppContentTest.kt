import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import io.ktor.client.*
import io.ktor.client.engine.mock.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.http.*
import io.ktor.serialization.kotlinx.json.*
import kotlinx.serialization.json.Json
import org.junit.Rule
import kotlin.test.Test

class AppContentTest {

    @get:Rule
    val rule = createComposeRule()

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

    private fun createMockClient(): HttpClient {
        return HttpClient(MockEngine { request ->
            respond(
                content = sampleJson,
                headers = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString()),
            )
        }) {
            install(ContentNegotiation) {
                json(Json { ignoreUnknownKeys = true })
            }
        }
    }

    @Test
    fun `app title Weather App is displayed`() {
        rule.setContent {
            MaterialTheme(colorScheme = darkColorScheme()) {
                AppContent(client = createMockClient())
            }
        }
        rule.onNodeWithTag("title").assertTextEquals("Weather App")
    }

    @Test
    fun `all 3 city buttons render`() {
        rule.setContent {
            MaterialTheme(colorScheme = darkColorScheme()) {
                AppContent(client = createMockClient())
            }
        }
        rule.onNodeWithTag("city_Tokyo").assertExists()
        rule.onNodeWithTag("city_London").assertExists()
        rule.onNodeWithTag("city_New York").assertExists()
    }

    @Test
    fun `WeatherCard shows temperature and wind speed`() {
        rule.setContent {
            MaterialTheme(colorScheme = darkColorScheme()) {
                AppContent(client = createMockClient())
            }
        }
        rule.waitUntil(5000) {
            rule.onAllNodesWithTag("weather_card").fetchSemanticsNodes().isNotEmpty()
        }
        rule.onNodeWithTag("temperature").assertTextContains("8.5", substring = true)
        rule.onNodeWithTag("wind_speed").assertTextContains("12.3", substring = true)
    }

    @Test
    fun `WeatherCard shows weather description`() {
        rule.setContent {
            MaterialTheme(colorScheme = darkColorScheme()) {
                AppContent(client = createMockClient())
            }
        }
        rule.waitUntil(5000) {
            rule.onAllNodesWithTag("weather_card").fetchSemanticsNodes().isNotEmpty()
        }
        rule.onNodeWithTag("condition").assertTextContains("Clear sky", substring = true)
    }

    @Test
    fun `clicking a city button updates selection`() {
        rule.setContent {
            MaterialTheme(colorScheme = darkColorScheme()) {
                AppContent(client = createMockClient())
            }
        }
        rule.onNodeWithTag("city_London").performClick()
        rule.waitUntil(5000) {
            rule.onAllNodesWithTag("weather_card").fetchSemanticsNodes().isNotEmpty()
        }
        rule.onNodeWithTag("weather_card").assertExists()
    }

    @Test
    fun `error state shows error message`() {
        val errorClient = HttpClient(MockEngine { request ->
            respondError(HttpStatusCode.InternalServerError)
        }) {
            install(ContentNegotiation) {
                json(Json { ignoreUnknownKeys = true })
            }
        }
        rule.setContent {
            MaterialTheme(colorScheme = darkColorScheme()) {
                AppContent(client = errorClient)
            }
        }
        rule.waitUntil(5000) {
            rule.onAllNodesWithTag("error").fetchSemanticsNodes().isNotEmpty()
        }
        rule.onNodeWithTag("error").assertTextContains("Failed to fetch weather", substring = true)
    }
}
