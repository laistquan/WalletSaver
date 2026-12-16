package com.isep.walletsaver.data.remote

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.doubleOrNull
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import java.net.HttpURLConnection
import java.net.URL
import java.util.Locale

data class ExchangeRateResult(
    val baseCurrency: String,
    val rates: Map<String, Double>,
    val isFromCacheOrFallback: Boolean
)

class ExchangeRateApiClient(
    private val jsonParser: Json = Json { ignoreUnknownKeys = true },
    private val connectTimeoutMs: Int = 5_000,
    private val readTimeoutMs: Int = 5_000
) {
    // Taxas de referência usadas quando não há conexão ou a API falha
    private val fallbackRatesFromEur: Map<String, Double> = mapOf(
        "EUR" to 1.0,
        "USD" to 1.08,
        "BRL" to 6.10,
        "GBP" to 0.84
    )

    private var cachedRatesFromEur: Map<String, Double>? = null

    suspend fun getRatesFromEur(
        targetCurrencies: List<String> = listOf("USD", "BRL", "GBP")
    ): ExchangeRateResult = withContext(Dispatchers.IO) {
        val normalizedTargets = targetCurrencies
            .map { it.trim().uppercase(Locale.ROOT) }
            .filter { it.isNotBlank() }
            .distinct()

        try {
            val queryTargets = normalizedTargets.filter { it != "EUR" }
            val urlString = if (queryTargets.isEmpty()) {
                "https://api.frankfurter.app/latest?from=EUR"
            } else {
                "https://api.frankfurter.app/latest?from=EUR&to=${queryTargets.joinToString(",")}"
            }

            val connection = (URL(urlString).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = connectTimeoutMs
                readTimeout = readTimeoutMs
                setRequestProperty("Accept", "application/json")
            }

            try {
                val responseCode = connection.responseCode
                if (responseCode != HttpURLConnection.HTTP_OK) {
                    return@withContext offlineFallbackResult(normalizedTargets)
                }

                val body = connection.inputStream.bufferedReader().use { it.readText() }
                val parsedRates = parseRatesFromResponse(body, normalizedTargets)

                if (parsedRates.isEmpty()) {
                    return@withContext offlineFallbackResult(normalizedTargets)
                }

                val updatedCache = (cachedRatesFromEur ?: fallbackRatesFromEur) + parsedRates + ("EUR" to 1.0)
                cachedRatesFromEur = updatedCache

                ExchangeRateResult(
                    baseCurrency = "EUR",
                    rates = buildFilteredMap(updatedCache, normalizedTargets),
                    isFromCacheOrFallback = false
                )
            } finally {
                connection.disconnect()
            }
        } catch (_: Exception) {
            offlineFallbackResult(normalizedTargets)
        }
    }

    suspend fun convertFromEur(
        amountInEur: Double,
        targetCurrency: String
    ): Pair<Double, Boolean> {
        val code = targetCurrency.trim().uppercase(Locale.ROOT)
        if (code == "EUR") {
            return amountInEur to false
        }
        val result = getRatesFromEur(listOf(code))
        val rate = result.rates[code] ?: fallbackRatesFromEur[code] ?: 1.0
        return (amountInEur * rate) to result.isFromCacheOrFallback
    }

    internal fun parseRatesFromResponse(
        jsonBody: String,
        targetCurrencies: List<String>
    ): Map<String, Double> {
        val root = jsonParser.parseToJsonElement(jsonBody).jsonObject
        val ratesObj = root["rates"]?.jsonObject ?: return emptyMap()

        val result = mutableMapOf<String, Double>()
        for (currency in targetCurrencies) {
            if (currency == "EUR") {
                result["EUR"] = 1.0
                continue
            }
            val value = ratesObj[currency]?.jsonPrimitive?.doubleOrNull
            if (value != null && value > 0.0) {
                result[currency] = value
            }
        }
        return result
    }

    private fun offlineFallbackResult(targets: List<String>): ExchangeRateResult {
        val source = cachedRatesFromEur ?: fallbackRatesFromEur
        return ExchangeRateResult(
            baseCurrency = "EUR",
            rates = buildFilteredMap(source, targets),
            isFromCacheOrFallback = true
        )
    }

    private fun buildFilteredMap(source: Map<String, Double>, targets: List<String>): Map<String, Double> {
        if (targets.isEmpty()) return source
        return targets.associateWith { code ->
            source[code] ?: fallbackRatesFromEur[code] ?: 1.0
        }
    }
}
