package com.isep.walletsaver.data

import com.isep.walletsaver.data.remote.ExchangeRateApiClient
import java.util.Locale
import kotlin.math.roundToInt

data class ConvertedAmount(
    val originalAmount: Double,
    val sourceCurrency: String,
    val convertedAmount: Double,
    val targetCurrency: String,
    val isFromCacheOrFallback: Boolean
) {
    fun formattedConvertedAmount(): String {
        val cents = (convertedAmount * 100.0).roundToInt()
        val whole = cents / 100
        val fraction = kotlin.math.abs(cents % 100).toString().padStart(2, '0')
        return "$whole.$fraction $targetCurrency"
    }
}

class CurrencyConversionService(
    private val apiClient: ExchangeRateApiClient = ExchangeRateApiClient()
) {
    suspend fun convertAmount(
        amount: Double,
        sourceCurrency: String = "EUR",
        targetCurrency: String = "EUR"
    ): ConvertedAmount {
        val normalizedSource = sourceCurrency.trim().uppercase(Locale.ROOT).ifBlank { "EUR" }
        val normalizedTarget = targetCurrency.trim().uppercase(Locale.ROOT).ifBlank { "EUR" }

        if (normalizedSource == normalizedTarget) {
            return ConvertedAmount(
                originalAmount = amount,
                sourceCurrency = normalizedSource,
                convertedAmount = amount,
                targetCurrency = normalizedTarget,
                isFromCacheOrFallback = false
            )
        }

        val amountInEur = when (normalizedSource) {
            "EUR" -> amount
            else -> {
                val ratesResult = apiClient.getRatesFromEur(listOf(normalizedSource))
                val sourceRateFromEur = ratesResult.rates[normalizedSource]
                if (sourceRateFromEur != null && sourceRateFromEur > 0.0) {
                    amount / sourceRateFromEur
                } else {
                    amount
                }
            }
        }

        val (converted, usedFallback) = apiClient.convertFromEur(
            amountInEur = amountInEur,
            targetCurrency = normalizedTarget
        )

        return ConvertedAmount(
            originalAmount = amount,
            sourceCurrency = normalizedSource,
            convertedAmount = converted,
            targetCurrency = normalizedTarget,
            isFromCacheOrFallback = usedFallback
        )
    }
}
