import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals

class WeatherModelsTest {

    private val json = Json { ignoreUnknownKeys = true }

    @Test
    fun `deserialize valid JSON into WeatherResponse`() {
        val jsonString = """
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
        val response = json.decodeFromString<WeatherResponse>(jsonString)
        assertEquals(35.6762, response.latitude)
        assertEquals(139.6503, response.longitude)
        assertEquals(8.5, response.current.temperature)
        assertEquals(0, response.current.weatherCode)
        assertEquals(12.3, response.current.windSpeed)
        assertEquals("2025-01-15T12:00", response.current.time)
    }

    @Test
    fun `SerialName maps temperature_2m to temperature`() {
        val jsonString = """
            {
                "latitude": 0.0,
                "longitude": 0.0,
                "current": {
                    "time": "2025-01-01T00:00",
                    "temperature_2m": 25.0,
                    "weather_code": 1,
                    "wind_speed_10m": 5.0
                }
            }
        """.trimIndent()
        val response = json.decodeFromString<WeatherResponse>(jsonString)
        assertEquals(25.0, response.current.temperature)
        assertEquals(5.0, response.current.windSpeed)
    }

    @Test
    fun `weatherDescription returns Clear sky for code 0`() {
        assertEquals("Clear sky", weatherDescription(0))
    }

    @Test
    fun `weatherDescription returns Partly cloudy for codes 1-3`() {
        assertEquals("Partly cloudy", weatherDescription(1))
        assertEquals("Partly cloudy", weatherDescription(2))
        assertEquals("Partly cloudy", weatherDescription(3))
    }

    @Test
    fun `weatherDescription returns correct descriptions for precipitation`() {
        assertEquals("Rainy", weatherDescription(61))
        assertEquals("Snowy", weatherDescription(75))
        assertEquals("Thunderstorm", weatherDescription(95))
    }

    @Test
    fun `weatherDescription returns Unknown for unrecognized code`() {
        assertEquals("Unknown", weatherDescription(999))
    }

    @Test
    fun `cities list has 3 entries with valid coordinates`() {
        assertEquals(3, cities.size)
        assertEquals("Tokyo", cities[0].name)
        assertEquals("London", cities[1].name)
        assertEquals("New York", cities[2].name)
        cities.forEach { city ->
            assert(city.latitude in -90.0..90.0) { "${city.name} latitude out of range" }
            assert(city.longitude in -180.0..180.0) { "${city.name} longitude out of range" }
        }
    }
}
