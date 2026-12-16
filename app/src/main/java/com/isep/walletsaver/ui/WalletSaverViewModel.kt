package com.isep.walletsaver.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.isep.walletsaver.data.ConvertedAmount
import com.isep.walletsaver.data.CurrencyConversionService
import com.isep.walletsaver.data.local.entity.PendingSyncActionEntity
import com.isep.walletsaver.data.local.entity.PurchasePostEntity
import com.isep.walletsaver.data.repository.OfflineFirstPostRepository
import com.isep.walletsaver.domain.model.PostOutcome
import com.isep.walletsaver.domain.model.PostVisibility
import com.isep.walletsaver.domain.model.VoteChoice
import java.util.Locale
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * UI state exposed by WalletSaverViewModel for Jetpack Compose screens.
 */
data class WalletSaverUiState(
    val posts: List<PurchasePostEntity> = emptyList(),
    val totalSaved: Double = 0.0,
    val pendingSyncCount: Int = 0,
    val isLoading: Boolean = false,
    val isSyncing: Boolean = false,
    val isOffline: Boolean = false,
    val errorMessage: String? = null,
    val statusBannerMessage: String? = null,
    val selectedCurrency: String = "EUR",
    val lastConversion: ConvertedAmount? = null,
    val isConvertingCurrency: Boolean = false
)

/**
 * Integration ViewModel bridging OfflineFirstPostRepository and CurrencyConversionService
 * with Jetpack Compose screens using canonical domain enums.
 */
class WalletSaverViewModel(
    private val postRepository: OfflineFirstPostRepository,
    private val currencyConversionService: CurrencyConversionService = CurrencyConversionService(),
    private val currentUserId: String = "current_user",
    private val defaultAuthorNickname: String = "User",
    private val sendRemoteAction: suspend (PendingSyncActionEntity) -> Boolean = { false }
) : ViewModel() {

    private val _uiState = MutableStateFlow(WalletSaverUiState(isLoading = true))
    val uiState: StateFlow<WalletSaverUiState> = _uiState.asStateFlow()

    private var observeJob: Job? = null

    init {
        startObservingData()
    }

    fun startObservingData() {
        observeJob?.cancel()
        observeJob = viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            combine(
                postRepository.observeDiscoverPosts(),
                postRepository.observeTotalSaved(currentUserId),
                postRepository.observePendingSyncCount()
            ) { posts, savedTotal, pendingCount ->
                Triple(posts, savedTotal, pendingCount)
            }
                .catch { throwable ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = throwable.message ?: "Failed to observe local data."
                        )
                    }
                }
                .collect { (posts, savedTotal, pendingCount) ->
                    _uiState.update {
                        it.copy(
                            posts = posts,
                            totalSaved = savedTotal,
                            pendingSyncCount = pendingCount,
                            isLoading = false,
                            errorMessage = null
                        )
                    }
                }
        }
    }

    fun createPost(
        title: String,
        price: Double,
        purchaseReason: String,
        category: String,
        currency: String = _uiState.value.selectedCurrency,
        visibility: PostVisibility = PostVisibility.PUBLIC,
        deadlineMillis: Long = System.currentTimeMillis() + 86_400_000L,
        draftIdToRemove: String? = null
    ) {
        if (title.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Title cannot be empty.") }
            return
        }
        if (price <= 0.0) {
            _uiState.update { it.copy(errorMessage = "Price must be greater than zero.") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSyncing = true, errorMessage = null, statusBannerMessage = null) }
            try {
                postRepository.createPostOfflineFirst(
                    authorId = currentUserId,
                    authorNickname = defaultAuthorNickname,
                    title = title.trim(),
                    price = price,
                    currency = currency.trim().uppercase(Locale.ROOT),
                    purchaseReason = purchaseReason.trim(),
                    category = category.trim(),
                    visibility = visibility.name,
                    deadlineAt = deadlineMillis,
                    draftIdToRemove = draftIdToRemove
                )
                _uiState.update {
                    it.copy(
                        isSyncing = false,
                        statusBannerMessage = "Saved locally and queued for sync."
                    )
                }
            } catch (throwable: Throwable) {
                _uiState.update {
                    it.copy(
                        isSyncing = false,
                        isOffline = true,
                        errorMessage = throwable.message ?: "Could not create post offline."
                    )
                }
            }
        }
    }

    fun castVote(post: PurchasePostEntity, choice: VoteChoice) {
        viewModelScope.launch {
            _uiState.update { it.copy(errorMessage = null) }
            try {
                postRepository.castVoteOfflineFirst(
                    post = post,
                    newVote = choice.name
                )
            } catch (throwable: Throwable) {
                _uiState.update {
                    it.copy(
                        isOffline = true,
                        errorMessage = throwable.message ?: "Could not register vote."
                    )
                }
            }
        }
    }

    fun updateOutcome(post: PurchasePostEntity, outcome: PostOutcome) {
        if (outcome == PostOutcome.PENDING) return
        viewModelScope.launch {
            _uiState.update { it.copy(errorMessage = null) }
            try {
                postRepository.updateOutcomeOfflineFirst(
                    post = post,
                    outcome = outcome.name
                )
            } catch (throwable: Throwable) {
                _uiState.update {
                    it.copy(
                        isOffline = true,
                        errorMessage = throwable.message ?: "Could not update post outcome."
                    )
                }
            }
        }
    }

    fun convertCurrency(
        amount: Double,
        sourceCurrency: String = "EUR",
        targetCurrency: String = _uiState.value.selectedCurrency
    ) {
        val normalizedTarget = targetCurrency.trim().uppercase(Locale.ROOT)
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isConvertingCurrency = true,
                    selectedCurrency = normalizedTarget,
                    errorMessage = null
                )
            }
            try {
                val converted = currencyConversionService.convertAmount(
                    amount = amount,
                    sourceCurrency = sourceCurrency,
                    targetCurrency = normalizedTarget
                )
                _uiState.update {
                    it.copy(
                        lastConversion = converted,
                        isConvertingCurrency = false,
                        isOffline = it.isOffline || converted.isFromCacheOrFallback
                    )
                }
            } catch (throwable: Throwable) {
                _uiState.update {
                    it.copy(
                        isConvertingCurrency = false,
                        errorMessage = throwable.message ?: "Currency conversion failed."
                    )
                }
            }
        }
    }

    fun flushPendingQueue() {
        viewModelScope.launch {
            _uiState.update { it.copy(isSyncing = true, errorMessage = null, statusBannerMessage = null) }
            try {
                val syncedCount = postRepository.flushPendingQueue(sendRemoteAction)
                _uiState.update {
                    it.copy(
                        isSyncing = false,
                        isOffline = false,
                        statusBannerMessage = "Synced $syncedCount pending action(s)."
                    )
                }
            } catch (throwable: Throwable) {
                _uiState.update {
                    it.copy(
                        isSyncing = false,
                        isOffline = true,
                        errorMessage = throwable.message ?: "Sync failed; pending actions kept in queue."
                    )
                }
            }
        }
    }

    fun clearMessages() {
        _uiState.update { it.copy(errorMessage = null, statusBannerMessage = null) }
    }
}
