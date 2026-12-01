package org.sjhstudio.diary.core.weather

import io.ktor.client.HttpClient
import io.ktor.client.engine.darwin.Darwin

actual fun weatherHttpClient(): HttpClient = HttpClient(Darwin) { expectSuccess = false }
