package com.isep.walletsaver

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import com.isep.walletsaver.data.local.AppDatabase
import com.isep.walletsaver.data.repository.OfflineFirstPostRepository
import com.isep.walletsaver.ui.WalletSaverViewModel
import com.isep.walletsaver.ui.screens.SplashScreen
import com.isep.walletsaver.ui.theme.WalletSaverTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val appContext = applicationContext
        val viewModelFactory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                if (modelClass.isAssignableFrom(WalletSaverViewModel::class.java)) {
                    return createWalletSaverViewModel(appContext) as T
                }
                throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
            }
        }

        setContent {
            WalletSaverTheme {
                val walletSaverViewModel: WalletSaverViewModel = viewModel(factory = viewModelFactory)
                val uiState by walletSaverViewModel.uiState.collectAsState()

                // Substitua por NavHost raiz quando as rotas da Piste B receberem uiState e callbacks.
                SplashScreen()
            }
        }
    }

    private fun createWalletSaverViewModel(appContext: android.content.Context): WalletSaverViewModel {
        val database = AppDatabase.getInstance(appContext)
        // Se OfflineFirstPostRepository exigir DAOs ou CurrencyConversionService,
        // ajuste os argumentos abaixo conforme o construtor real da classe.
        val repository = OfflineFirstPostRepository(
            postDao = database.postDao()
        )
        return WalletSaverViewModel(postRepository = repository)
    }
}
