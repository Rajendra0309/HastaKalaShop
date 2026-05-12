package com.hastakala.shop.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.github.mikephil.charting.animation.Easing
import com.github.mikephil.charting.charts.PieChart
import com.github.mikephil.charting.components.Legend
import com.github.mikephil.charting.data.PieData
import com.github.mikephil.charting.data.PieDataSet
import com.github.mikephil.charting.data.PieEntry
import com.hastakala.shop.R
import com.hastakala.shop.data.local.dao.SaleGroupResult
import com.hastakala.shop.ui.theme.*
import com.hastakala.shop.ui.components.HastaKalaButton
import com.hastakala.shop.ui.components.HastaKalaCard
import com.hastakala.shop.utils.CategoryIconMapper
import com.hastakala.shop.utils.ColorMapper
import java.text.NumberFormat
import java.util.Locale
import java.util.Calendar
import com.hastakala.shop.utils.PreferenceManager

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: HomeViewModel = viewModel(),
    onProfileClick: () -> Unit = {}
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val userProfile by viewModel.userProfile.observeAsState()
    val prefManager = remember { PreferenceManager.getInstance(context) }
    val showTodayIncome by prefManager.showTodayIncome.collectAsState()
    val showWeeklyIncome by prefManager.showWeeklyIncome.collectAsState()
    
    val todayIncome by viewModel.todayIncome.observeAsState(0.0)
    val todayCount by viewModel.todaySalesCount.observeAsState(0)
    val weekIncome by viewModel.weekIncome.observeAsState(0.0)
    val weekCount by viewModel.weekSalesCount.observeAsState(0)
    val salesGrouped by viewModel.salesGrouped.observeAsState(emptyList())
    val topSellers by viewModel.topSellers.observeAsState(emptyList())
    val scrollState = rememberLazyListState()

    val rupeeFormat = remember {
        NumberFormat.getCurrencyInstance(Locale("en", "IN")).apply {
            maximumFractionDigits = 0
        }
    }

    fun formatAmount(amount: Double, show: Boolean): String {
        return if (show) rupeeFormat.format(amount) else "₹****"
    }

    // Prevent LazyRow overscroll from propagating to HorizontalPager
    val nestedScrollConnection = remember {
        object : NestedScrollConnection {
            override fun onPostScroll(consumed: Offset, available: Offset, source: NestedScrollSource): Offset {
                return available // Consume remaining scroll so parent pager ignores it
            }
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0)
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(padding),
            state = scrollState,
            contentPadding = PaddingValues(bottom = 90.dp)
        ) {
            // 1. TOP HEADER SECTION
            item {
                HeaderSection(
                    userName = userProfile?.fullName ?: "",
                    onProfileClick = onProfileClick,
                    prefManager = prefManager
                )
            }

            // 2. SUMMARY CARDS ROW
            item {
                SummaryCardsRow(
                    todayIncome = formatAmount(todayIncome ?: 0.0, showTodayIncome),
                    todayCount = todayCount,
                    weekIncome = formatAmount(weekIncome ?: 0.0, showWeeklyIncome),
                    weekCount = weekCount,
                    showToday = showTodayIncome,
                    onToggleToday = { prefManager.setShowTodayIncome(!showTodayIncome) },
                    showWeekly = showWeeklyIncome,
                    onToggleWeekly = { prefManager.setShowWeeklyIncome(!showWeeklyIncome) }
                )
            }

            item {
                Text(
                    text = stringResource(R.string.label_top_sellers),
                    style = Typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 28.dp, bottom = 8.dp)
                )
            }
            if (topSellers.isEmpty()) {
                item {
                    EmptyStateCard(
                        message = stringResource(R.string.label_no_sales_yet),
                        iconRes = R.drawable.ic_category_bag
                    )
                }
            } else {
                item {
                    LazyRow(
                        modifier = Modifier
                            .fillMaxWidth()
                            .nestedScroll(nestedScrollConnection),
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(topSellers) { item ->
                            TopSellerCard(item = item, rank = topSellers.indexOf(item) + 1)
                        }
                    }
                }
            }

            // 4. SALES BREAKDOWN SECTION
            item {
                Text(
                    text = stringResource(R.string.label_sales_breakdown),
                    style = Typography.titleLarge,
                    color = PrimaryTerracotta,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
            }
            item {
                SalesBreakdownCard(salesGrouped = salesGrouped)
            }

            // 5. FOOTER / CREDITS
            item {
                Spacer(modifier = Modifier.height(24.dp))
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Designed & Developed by",
                        style = Typography.labelSmall,
                        color = TextSecondary.copy(alpha = 0.6f)
                    )
                    Text(
                        text = "Rajendra Guttedar",
                        style = Typography.bodySmall,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryTerracotta.copy(alpha = 0.7f)
                    )
                }
            }
        }
    }
}

@Composable
private fun HeaderSection(
    userName: String,
    onProfileClick: () -> Unit,
    prefManager: PreferenceManager
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Brush.verticalGradient(listOf(PrimaryTerracotta, AlertBrick)))
            .padding(start = 24.dp, end = 24.dp, top = 32.dp, bottom = 48.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
                val greeting = when (hour) {
                    in 5..11 -> stringResource(R.string.greet_morning)
                    in 12..16 -> stringResource(R.string.greet_afternoon)
                    in 17..20 -> stringResource(R.string.greet_evening)
                    else -> stringResource(R.string.greet_night)
                }
                Text(
                    text = "$greeting, ${if (userName.isNotEmpty()) userName else "Artisan"}",
                    style = Typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.9f)
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                // Language Toggle
                val currentLang by prefManager.language.collectAsState()
                Text(
                    text = if (currentLang == "en") "ಕನ್ನಡ" else "English",
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .background(Color.White.copy(alpha = 0.15f), RoundedCornerShape(8.dp))
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                        .clickable { prefManager.setLanguage(if (currentLang == "en") "kn" else "en") }
                )
            }
        }
    }
}

@Composable
private fun SummaryCardsRow(
    todayIncome: String,
    todayCount: Int,
    weekIncome: String,
    weekCount: Int,
    showToday: Boolean,
    onToggleToday: () -> Unit,
    showWeekly: Boolean,
    onToggleWeekly: () -> Unit
) {
    Row(
        modifier = Modifier
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Today Card
        HastaKalaCard(
            modifier = Modifier
                .weight(1f)
                .height(100.dp),
            containerColor = PrimaryTerracotta
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.Center
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(stringResource(R.string.label_today_income), color = Color.White.copy(alpha = 0.8f), style = Typography.labelSmall)
                    Icon(
                        imageVector = if (showToday) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                        contentDescription = null,
                        tint = Color.White.copy(alpha = 0.6f),
                        modifier = Modifier.size(16.dp).clickable { onToggleToday() }
                    )
                }
                Text(todayIncome, color = Color.White, style = Typography.titleLarge, fontWeight = FontWeight.Bold)
                Text("$todayCount ${stringResource(R.string.units_sold_count)}", color = Color.White.copy(alpha = 0.7f), style = Typography.bodySmall)
            }
        }

        // Week Card
        HastaKalaCard(
            modifier = Modifier
                .weight(1f)
                .height(100.dp),
            containerColor = SecondarySage
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.Center
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(stringResource(R.string.label_weekly_income), color = Color.White.copy(alpha = 0.8f), style = Typography.labelSmall)
                    Icon(
                        imageVector = if (showWeekly) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                        contentDescription = null,
                        tint = Color.White.copy(alpha = 0.6f),
                        modifier = Modifier.size(16.dp).clickable { onToggleWeekly() }
                    )
                }
                Text(weekIncome, color = Color.White, style = Typography.titleLarge, fontWeight = FontWeight.Bold)
                Text("$weekCount ${stringResource(R.string.units_sold_count)}", color = Color.White.copy(alpha = 0.7f), style = Typography.bodySmall)
            }
        }
    }
}

@Composable
private fun TopSellerCard(item: SaleGroupResult, rank: Int) {
    Card(
        modifier = Modifier
            .width(140.dp)
            .height(200.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = androidx.compose.material3.MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(6.dp)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            val badgeColor = when (rank) {
                1 -> PrimaryTerracotta
                2 -> SecondarySage
                3 -> AntiqueGold
                else -> Color.LightGray
            }
            Surface(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(8.dp),
                color = badgeColor,
                shape = CircleShape
            ) {
                Box(
                    modifier = Modifier.size(28.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "#$rank",
                        color = Color.White,
                        style = Typography.labelSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                val iconRes = CategoryIconMapper.getIcon(item.productName) ?: R.drawable.ic_category_craft
                Icon(
                    painter = painterResource(id = iconRes),
                    contentDescription = null,
                    modifier = Modifier.size(48.dp),
                    tint = PrimaryTerracotta
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "${item.productName} ${item.color}",
                    style = Typography.titleSmall,
                    color = androidx.compose.material3.MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    textAlign = TextAlign.Center,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = "${item.totalQuantity} sold",
                    style = Typography.labelMedium,
                    color = SecondarySage,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }
    }
}

@Composable
private fun SalesBreakdownCard(salesGrouped: List<SaleGroupResult>) {
    val totalSales = salesGrouped.sumOf { it.totalQuantity }
    Card(
        modifier = Modifier
            .padding(horizontal = 16.dp)
            .fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = androidx.compose.material3.MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Sales Breakdown", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = androidx.compose.material3.MaterialTheme.colorScheme.onSurface)
                Text("$totalSales total", fontSize = 13.sp, color = TextSecondary)
            }
            Spacer(modifier = Modifier.height(12.dp))

            if (salesGrouped.isEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_chart),
                        contentDescription = null,
                        modifier = Modifier.size(48.dp),
                        tint = TextSecondary.copy(alpha = 0.5f)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "No sales yet!\nTap below to record your first sale 😊",
                        color = TextSecondary,
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                AndroidView(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp),
                    factory = { context ->
                        PieChart(context).apply {
                            setUsePercentValues(true)
                            description.isEnabled = false
                            isDrawHoleEnabled = true
                            holeRadius = 52f
                            transparentCircleRadius = 57f
                            setHoleColor(android.graphics.Color.WHITE)
                            centerText = "Sales"
                            setCenterTextSize(16f)
                            legend.isEnabled = true
                            legend.orientation = Legend.LegendOrientation.VERTICAL
                            isRotationEnabled = true
                            animateY(1000, Easing.EaseInOutQuad)
                        }
                    },
                    update = { chart ->
                        val entries = salesGrouped.map {
                            PieEntry(it.totalQuantity.toFloat(), "${it.productName} ${it.color}")
                        }
                        val dataSet = PieDataSet(entries, "").apply {
                            colors = listOf(
                                android.graphics.Color.parseColor("#E53935"),
                                android.graphics.Color.parseColor("#1E88E5"),
                                android.graphics.Color.parseColor("#43A047"),
                                android.graphics.Color.parseColor("#FB8C00"),
                                android.graphics.Color.parseColor("#8E24AA"),
                                android.graphics.Color.parseColor("#00ACC1")
                            )
                            valueTextSize = 10f
                            valueTextColor = android.graphics.Color.WHITE
                        }
                        chart.data = PieData(dataSet)
                        chart.invalidate()
                    }
                )
            }
        }
    }
}



@Composable
private fun SectionTitle(title: String) {
    Text(
        text = title,
        fontSize = 18.sp,
        fontWeight = FontWeight.Bold,
        color = TextPrimary,
        modifier = Modifier.padding(16.dp)
    )
}

@Composable
private fun EmptyStateCard(message: String, iconRes: Int) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            painter = painterResource(id = iconRes),
            contentDescription = null,
            modifier = Modifier.size(64.dp),
            tint = TextSecondary.copy(alpha = 0.5f)
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = message,
            color = TextSecondary,
            textAlign = TextAlign.Center
        )
    }
}

private fun Modifier.drawBehindLeftBorder(width: Dp, color: Color): Modifier =
    this.drawBehind {
        val strokeWidth = width.toPx()
        drawLine(
            color = color,
            start = Offset(strokeWidth / 2, 0f),
            end = Offset(strokeWidth / 2, size.height),
            strokeWidth = strokeWidth
        )
    }
