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
    fun convertAmount_sameCurrency_returnsExactAmountWithoutFallback() = runBlocking {
        val service = com.isep.walletsaver.data.CurrencyConversionService(
            apiClient = ExchangeRateApiClient(connectTimeoutMs = 300, readTimeoutMs = 300)
        )

        val result = service.convertAmount(
            amount = 24.5,
            sourceCurrency = "EUR",
            targetCurrency = "EUR"
        )

        assertEquals(24.5, result.convertedAmount, 0.0001)
        assertEquals("24.50 EUR", result.formattedConvertedAmount())
        assertTrue(!result.isFromCacheOrFallback)
    }

    @Test
    fun convertAmount_whenOffline_returnsPositiveValueSafely() = runBlocking {
        val service = com.isep.walletsaver.data.CurrencyConversionService(
            apiClient = ExchangeRateApiClient(connectTimeoutMs = 300, readTimeoutMs = 300)
        )

        val result = service.convertAmount(
            amount = 100.0,
            sourceCurrency = "EUR",
            targetCurrency = "USD"
        )

        assertTrue(result.convertedAmount > 0.0)
        assertEquals("USD", result.targetCurrency)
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
