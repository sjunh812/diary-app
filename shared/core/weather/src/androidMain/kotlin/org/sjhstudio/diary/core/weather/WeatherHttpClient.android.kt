package org.sjhstudio.diary.core.weather

import io.ktor.client.HttpClient
import io.ktor.client.engine.okhttp.OkHttp

actual fun weatherHttpClient(): HttpClient = HttpClient(OkHttp) { expectSuccess = false }
