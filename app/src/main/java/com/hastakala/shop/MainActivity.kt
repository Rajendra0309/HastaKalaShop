package com.hastakala.shop

import android.os.Build
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.activity.compose.setContent
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.fragment.app.FragmentActivity
import com.hastakala.shop.ui.theme.HastaKalaShopTheme
import com.hastakala.shop.utils.HastaKalaBiometricManager
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkRequest
import android.content.Context
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class MainActivity : FragmentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        enableEdgeToEdge()
        
        setupConnectivityListener()
        
        // High refresh rate support
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            window.attributes.preferredDisplayModeId = 
                display?.supportedModes
                    ?.maxByOrNull { it.refreshRate }
                    ?.modeId ?: 0
        }

        super.onCreate(savedInstanceState)
        
        setContent {
            val prefManager = com.hastakala.shop.utils.PreferenceManager.getInstance(this)
            val themeMode by prefManager.themeMode.collectAsState()
            val language by prefManager.language.collectAsState()
            
            val isBiometricEnabled by prefManager.isBiometricEnabled.collectAsState()
            var isAuthenticated by remember { mutableStateOf(false) }
            val biometricManager = remember { HastaKalaBiometricManager(this) }

            LaunchedEffect(isBiometricEnabled) {
                if (isBiometricEnabled && biometricManager.isBiometricAvailable()) {
                    biometricManager.authenticate(
                        onSuccess = { isAuthenticated = true },
                        onError = { 
                            // Stay locked if auth fails and it's enabled
                        }
                    )
                } else {
                    isAuthenticated = true
                }
            }

            // Apply Locale
            val context = androidx.compose.ui.platform.LocalContext.current
            LaunchedEffect(language) {
                val locale = java.util.Locale(language)
                java.util.Locale.setDefault(locale)
                val config = context.resources.configuration
                config.setLocale(locale)
                context.resources.updateConfiguration(config, context.resources.displayMetrics)
            }

            HastaKalaShopTheme(themeMode = themeMode) {
                if (isAuthenticated) {
                    MainApp()
                } else {
                    androidx.compose.foundation.layout.Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(MaterialTheme.colorScheme.background),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (language == "kn") "ಸುರಕ್ಷಿತವಾಗಿ ಲೋಡ್ ಆಗುತ್ತಿದೆ..." else "Securely Loading...",
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }
                }
            }
        }
    }

    private fun setupConnectivityListener() {
        val connectivityManager = getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val networkRequest = NetworkRequest.Builder()
            .addCapability(android.net.NetworkCapabilities.NET_CAPABILITY_INTERNET)
            .build()

        connectivityManager.registerNetworkCallback(networkRequest, object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) {
                super.onAvailable(network)
                CoroutineScope(Dispatchers.IO).launch {
                    try {
                        HastaKalaApp.repository.syncAll()
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }
            }
        })
    }
}