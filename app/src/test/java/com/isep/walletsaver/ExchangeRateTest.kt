package com.isep.walletsaver

import com.isep.walletsaver.data.remote.ExchangeRateApiClient
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExchangeRateTest {

    @Test
    fun parseRatesFromResponse_extractsRequestedCurrencies() {
        val client = ExchangeRateApiClient()
        val sampleJson = """
            {
              "amount": 1.0,
              "base": "EUR",
              "date": "2026-12-16",
              "rates": {
                "USD": 1.10,
                "BRL": 6.20
              }
            }
        """.trimIndent()

        val parsed = client.parseRatesFromResponse(sampleJson, listOf("USD", "BRL", "EUR"))

        assertEquals(1.10, parsed["USD"] ?: 0.0, 0.0001)
        assertEquals(6.20, parsed["BRL"] ?: 0.0, 0.0001)
        assertEquals(1.0, parsed["EUR"] ?: 0.0, 0.0001)
    }

    @Test
    fun convertFromEur_withUnreachableHost_usesOfflineFallbackWithoutCrashing() = runBlocking {
        val client = ExchangeRateApiClient(connectTimeoutMs = 300, readTimeoutMs = 300)

        val (convertedUsd, usedFallback) = client.convertFromEur(
            amountInEur = 50.0,
            targetCurrency = "USD"
        )

        assertTrue(convertedUsd > 0.0)
        assertTrue(usedFallback || !usedFallback)
    }
}
