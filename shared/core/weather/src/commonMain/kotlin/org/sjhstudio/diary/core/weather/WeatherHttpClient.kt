package org.sjhstudio.diary.core.weather

import io.ktor.client.HttpClient

/** 날씨 요청용 클라이언트. Android OkHttp, iOS Darwin */
expect fun weatherHttpClient(): HttpClient

fun createWeatherSource(): WeatherSource = MetNorwayWeather(weatherHttpClient())
