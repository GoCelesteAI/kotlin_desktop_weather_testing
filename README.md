# Weather App — Testing (Kotlin Desktop Lesson 15)

A Kotlin Compose Desktop weather app refactored for testability, with 16 tests covering unit tests, Ktor MockEngine API mocking, and Compose UI tests.

## Features

- Real-time weather data from Open-Meteo API
- 3 cities: Tokyo, London, New York
- Material 3 dark theme
- 16 tests across 3 test files:
  - **WeatherModelsTest** (7 tests) — JSON deserialization, `@SerialName` mapping, `weatherDescription()` pure function
  - **WeatherApiTest** (3 tests) — Ktor MockEngine for controlled HTTP responses, error handling, URL verification
  - **AppContentTest** (6 tests) — Compose UI tests with `createComposeRule()`, `testTag`, and semantic assertions

## Tech Stack

- Kotlin 2.1.0
- Compose Multiplatform 1.7.3
- Material 3
- Ktor 3.0.3 + MockEngine
- kotlinx-serialization 1.7.3
- JUnit4 + kotlinx-coroutines-test 1.9.0

## Run the App

```bash
./gradlew run
```

## Run the Tests

```bash
./gradlew test
```

## Tutorial

This project is part of the **Kotlin Desktop** tutorial series.

Taught by CelesteAI
