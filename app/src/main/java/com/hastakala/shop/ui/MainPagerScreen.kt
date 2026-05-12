package com.hastakala.shop.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.List
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.IntOffset
import kotlin.math.roundToInt
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import com.hastakala.shop.ui.theme.screenTitle
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import com.hastakala.shop.data.local.database.HastaKalaDatabase
import androidx.compose.runtime.getValue
import androidx.compose.foundation.layout.offset
import androidx.compose.material3.IconButton
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.TextButton
import androidx.compose.ui.text.font.FontWeight
import androidx.lifecycle.viewmodel.compose.viewModel
import com.hastakala.shop.ui.incomelog.IncomeLogViewModel
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.foundation.layout.WindowInsets
import androidx.navigation.NavController
import com.hastakala.shop.ui.home.HomeScreen
import com.hastakala.shop.ui.logsale.LogSaleScreen
import com.hastakala.shop.ui.bestseller.BestSellerScreen
import com.hastakala.shop.ui.incomelog.IncomeLogScreen
import com.hastakala.shop.ui.stockalert.StockAlertScreen
import com.hastakala.shop.ui.components.HastaKalaBottomNav
import com.hastakala.shop.ui.components.HastaKalaSnackbarHost
import com.hastakala.shop.ui.theme.PrimaryTerracotta
import com.hastakala.shop.ui.theme.BackgroundLinen
import com.hastakala.shop.ui.settings.SettingsScreen
import com.hastakala.shop.HastaKalaApp
import kotlinx.coroutines.launch
import com.google.firebase.auth.FirebaseAuth
import com.hastakala.shop.R

@OptIn(ExperimentalFoundationApi::class, ExperimentalMaterial3Api::class)
@Composable
fun MainPagerScreen(navController: NavController) {
    val pagerState = rememberPagerState(pageCount = { 5 })
    val snackbarHostState = remember { SnackbarHostState() }
    val context = androidx.compose.ui.platform.LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val incomeViewModel: IncomeLogViewModel = viewModel()
    val prefManager = remember { com.hastakala.shop.utils.PreferenceManager.getInstance(context) }
    val language by prefManager.language.collectAsState()
    
    // Hide/Show Bottom Nav on scroll
    val bottomNavVisible = remember { mutableStateOf(true) }
    val nestedScrollConnection = remember {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                if (available.y < -10) {
                    bottomNavVisible.value = false
                } else if (available.y > 10) {
                    bottomNavVisible.value = true
                }
                return Offset.Zero
            }
        }
    }

    LaunchedEffect(Unit) {
        // Full Sync from Firestore once at startup
        try {
            HastaKalaApp.repository.syncAll()
        } catch (e: Exception) {
            e.printStackTrace()
        }

        // Low stock notification
        val dao = HastaKalaDatabase.getInstance(context).stockDao()
        val userId = FirebaseAuth.getInstance().currentUser?.uid ?: "default"
        val lowStockCount = dao.getLowStockCountSync(userId)
        if (lowStockCount > 0) {
            snackbarHostState.showSnackbar(if (language == "kn") "⚠️ ನಿಮ್ಮಲ್ಲಿ $lowStockCount ಐಟಂಗಳು ದಾಸ್ತಾನು ಕಡಿಮೆಯಿವೆ!" else "⚠️ You have $lowStockCount items low in stock!")
        }
    }

    Scaffold(
        modifier = Modifier.nestedScroll(nestedScrollConnection),
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { HastaKalaSnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    val title = when (pagerState.currentPage) {
                        0 -> stringResource(R.string.app_name_header)
                        1 -> stringResource(R.string.label_income_log)
                        2 -> stringResource(R.string.label_best_seller)
                        3 -> stringResource(R.string.label_stock_alert)
                        else -> stringResource(R.string.label_artisan_profile)
                    }
                    Text(title, style = screenTitle)
                },
                actions = {
                    if (pagerState.currentPage == 1) {
                        IconButton(onClick = { incomeViewModel.shareSummary(context) }) {
                            Icon(Icons.Default.Share, contentDescription = "Share", tint = Color.White)
                        }
                    } else if (pagerState.currentPage == 3) {
                        IconButton(onClick = { navController.navigate("product_management") }) {
                            Icon(Icons.Default.List, contentDescription = "Manage", tint = Color.White)
                        }
                        TextButton(onClick = {
                            navController.navigate("add_product")
                        }) {
                            Text("+ ${stringResource(R.string.label_add_product)}", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = PrimaryTerracotta)
            )
        },
        bottomBar = {
            val offsetY by animateFloatAsState(
                targetValue = if (bottomNavVisible.value) 0f else 300f,
                animationSpec = tween(durationMillis = 300, easing = FastOutSlowInEasing)
            )
            Box(modifier = Modifier.offset { IntOffset(0, offsetY.roundToInt()) }) {
                HastaKalaBottomNav(
                    selectedIndex = pagerState.currentPage,
                    onItemSelected = { index ->
                        coroutineScope.launch {
                            pagerState.animateScrollToPage(index)
                        }
                    }
                )
            }
        },
        floatingActionButton = {
            if (pagerState.currentPage < 4) { // Don't show FAB on settings
                AnimatedVisibility(
                    visible = bottomNavVisible.value,
                    enter = scaleIn(),
                    exit = scaleOut()
                ) {
                    FloatingActionButton(
                        onClick = { 
                            navController.navigate("log_sale")
                        },
                        containerColor = PrimaryTerracotta,
                        contentColor = Color.White,
                        shape = CircleShape
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = "Record Sale", modifier = Modifier.size(28.dp))
                    }
                }
            }
        }
    ) { paddingValues ->
        androidx.compose.runtime.key(language) {
            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = paddingValues.calculateTopPadding())
                    .background(androidx.compose.material3.MaterialTheme.colorScheme.background)
            ) { page ->
                when (page) {
                    0 -> HomeScreen(onProfileClick = {
                        coroutineScope.launch {
                            pagerState.animateScrollToPage(4)
                        }
                    })
                    1 -> IncomeLogScreen(navController = navController, bottomNavVisible = bottomNavVisible.value)
                    2 -> BestSellerScreen(navController = navController)
                    3 -> StockAlertScreen(navController = navController)
                    4 -> SettingsScreen(navController = navController)
                }
            }
        }
    }
}
