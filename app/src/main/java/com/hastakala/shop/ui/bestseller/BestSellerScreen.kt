package com.hastakala.shop.ui.bestseller

import android.graphics.Color as AndroidColor
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PieChart
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.github.mikephil.charting.animation.Easing
import com.github.mikephil.charting.charts.BarChart
import com.github.mikephil.charting.charts.PieChart
import com.github.mikephil.charting.components.Legend
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.*
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter
import com.hastakala.shop.data.local.dao.SaleGroupResult
import com.hastakala.shop.R
import com.hastakala.shop.ui.theme.*
import com.hastakala.shop.ui.components.HastaKalaCard
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.TrendingDown
import java.text.NumberFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BestSellerScreen(
    navController: NavController,
    viewModel: BestSellerViewModel = viewModel()
) {
    val selectedFilter by viewModel.selectedFilter.observeAsState("This Week")
    val salesGrouped by viewModel.salesGrouped.observeAsState(emptyList())
    val topRanked by viewModel.topRanked.observeAsState(emptyList())
    val totalSalesCount by viewModel.totalSalesCount.observeAsState(0)
    val monthlyComparison by viewModel.monthlyComparison.observeAsState()

    Scaffold(
        containerColor = androidx.compose.material3.MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0)
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(androidx.compose.material3.MaterialTheme.colorScheme.background)
                .padding(paddingValues),
            contentPadding = PaddingValues(bottom = 90.dp)
        ) {
            // 1. COMPARISON INSIGHT
            item {
                monthlyComparison?.let { comparison ->
                    ComparisonInsightCard(comparison)
                }
            }

            // 2. FILTER CHIPS ROW
            item {
                Row(
                    modifier = Modifier
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(
                        stringResource(R.string.label_this_week),
                        stringResource(R.string.label_this_month),
                        stringResource(R.string.label_all_time)
                    ).forEach { filterName ->
                        val isSelected = selectedFilter == filterName
                        Surface(
                            modifier = Modifier
                                .height(40.dp)
                                .clickable { viewModel.setFilter(filterName) },
                            shape = RoundedCornerShape(12.dp),
                            color = if (isSelected) PrimaryTerracotta else androidx.compose.material3.MaterialTheme.colorScheme.surface,
                            shadowElevation = if (isSelected) 4.dp else 0.dp,
                            border = if (isSelected) null else androidx.compose.foundation.BorderStroke(1.dp, DividerCarbon)
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(horizontal = 16.dp)
                            ) {
                                Text(
                                    text = filterName,
                                    color = if (isSelected) Color.White else TextPrimary,
                                    style = Typography.labelLarge
                                )
                            }
                        }
                    }
                }
            }

            // 3. PIE CHART CARD
            item {
                ChartCard(
                    title = stringResource(R.string.label_sales_breakdown),
                    secondaryText = "${stringResource(R.string.label_total)}: $totalSalesCount ${stringResource(R.string.units_sold_count)}",
                    modifier = Modifier.padding(top = 12.dp)
                ) {
                    if (salesGrouped.isEmpty()) {
                        EmptyChartState(
                            message = stringResource(R.string.label_no_data)
                        )
                    } else {
                        AndroidView(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(260.dp),
                            factory = { context ->
                                PieChart(context).apply {
                                    setUsePercentValues(false)
                                    description.isEnabled = false
                                    isDrawHoleEnabled = true
                                    holeRadius = 55f
                                    transparentCircleRadius = 60f
                                    setHoleColor(AndroidColor.TRANSPARENT)
                                    setCenterText("Total\n${totalSalesCount}\nSold")
                                    setCenterTextSize(16f)
                                    setCenterTextColor(AndroidColor.parseColor("#8D493A"))
                                    legend.isEnabled = true
                                    legend.orientation = Legend.LegendOrientation.VERTICAL
                                    legend.horizontalAlignment = Legend.LegendHorizontalAlignment.RIGHT
                                    legend.verticalAlignment = Legend.LegendVerticalAlignment.CENTER
                                    legend.textSize = 11f
                                    isRotationEnabled = true
                                    setEntryLabelTextSize(10f)
                                    animateY(1200, Easing.EaseInOutQuad)
                                }
                            },
                            update = { pieChart ->
                                val colors = listOf(
                                    "#8D493A", "#5D7B6F", "#D29D2B", "#6D6D6D",
                                    "#A67B5B", "#C0C0C0", "#E9EFEC", "#FAF4E6"
                                ).map { AndroidColor.parseColor(it) }

                                val entries = salesGrouped.map { item ->
                                    PieEntry(item.totalQuantity.toFloat(), item.productName)
                                }
                                val dataSet = PieDataSet(entries, "").apply {
                                    this.colors = colors
                                    valueTextSize = 12f
                                    valueTextColor = AndroidColor.WHITE
                                    sliceSpace = 2f
                                }
                                pieChart.data = PieData(dataSet)
                                pieChart.invalidate()
                            }
                        )
                    }
                }
            }

            // 4. BAR CHART CARD
            item {
                ChartCard(
                    title = stringResource(R.string.label_top_sellers),
                    modifier = Modifier.padding(top = 10.dp)
                ) {
                    if (salesGrouped.isEmpty()) {
                        EmptyChartState(
                            message = stringResource(R.string.label_no_data)
                        )
                    } else {
                        AndroidView(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(200.dp)
                                .padding(8.dp),
                            factory = { context ->
                                BarChart(context).apply {
                                    description.isEnabled = false
                                    setDrawGridBackground(false)
                                    setDrawBarShadow(false)
                                    setScaleEnabled(false)
                                    setPinchZoom(false)
                                    axisRight.isEnabled = false
                                    axisLeft.apply {
                                        granularity = 1f
                                        setDrawGridLines(true)
                                        gridColor = AndroidColor.parseColor("#E0E0E0")
                                    }
                                    xAxis.apply {
                                        position = XAxis.XAxisPosition.BOTTOM
                                        granularity = 1f
                                        setDrawGridLines(false)
                                        textSize = 11f
                                    }
                                    legend.isEnabled = false
                                    animateY(1000)
                                }
                            },
                            update = { barChart ->
                                val productTotals = salesGrouped
                                    .groupBy { it.productName }
                                    .map { (name, items) -> name to items.sumOf { it.totalQuantity } }
                                    .sortedByDescending { it.second }

                                val entries = productTotals.mapIndexed { i, (_, qty) ->
                                    BarEntry(i.toFloat(), qty.toFloat())
                                }
                                val labels = productTotals.map { it.first }

                                val dataSet = BarDataSet(entries, "Products").apply {
                                    colors = listOf(
                                        "#2E7D32", "#4CAF50", "#81C784", "#A5D6A7", "#C8E6C9"
                                    ).map { AndroidColor.parseColor(it) }
                                    valueTextSize = 12f
                                    valueTextColor = AndroidColor.parseColor("#1B1B1B")
                                }
                                barChart.xAxis.valueFormatter = IndexAxisValueFormatter(labels)
                                barChart.data = BarData(dataSet).apply { barWidth = 0.6f }
                                barChart.invalidate()
                            }
                        )
                    }
                }
            }

            // 5. TOP RANKING SECTION
            item {
                Text(
                    text = "🥇 ${stringResource(R.string.label_best_seller)}",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = androidx.compose.material3.MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp)
                )
            }

            if (topRanked.isEmpty()) {
                item {
                    EmptyChartState(
                        message = stringResource(R.string.label_no_data)
                    )
                }
            } else {
                items(topRanked.size) { index ->
                    val sale = topRanked[index]
                    RankingCard(
                        rank = index + 1,
                        sale = sale,
                        totalSales = totalSalesCount,
                        color = viewModel.getColorForName(sale.color)
                    )
                }
            }
        }
    }
}

@Composable
fun ChartCard(
    title: String,
    modifier: Modifier = Modifier,
    secondaryText: String? = null,
    content: @Composable () -> Unit
) {
    HastaKalaCard(
        modifier = modifier
            .padding(horizontal = 16.dp)
            .fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
            Text(text = title, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = androidx.compose.material3.MaterialTheme.colorScheme.onSurface)
            if (secondaryText != null) {
                Text(text = secondaryText, fontSize = 13.sp, color = TextSecondary)
            }
            }
            Spacer(modifier = Modifier.height(16.dp))
            content()
        }
    }
}

@Composable
fun EmptyChartState(message: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .height(200.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Default.PieChart,
            contentDescription = null,
            modifier = Modifier.size(64.dp),
            tint = Color(0xFFBDBDBD)
        )
        Text(
            text = message,
            color = TextSecondary,
            fontSize = 14.sp,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun ComparisonInsightCard(comparison: ComparisonResult) {
    val rupeeFormat =   remember {
        NumberFormat.getCurrencyInstance(Locale("en", "IN")).apply { maximumFractionDigits = 0 }
    }

    HastaKalaCard(
        modifier = Modifier
            .padding(16.dp)
            .fillMaxWidth(),
        containerColor = androidx.compose.material3.MaterialTheme.colorScheme.surface
    ) {
        Row(
            modifier = Modifier.padding(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(if (comparison.isIncrease) SecondarySageSurface else AlertBrickSurface),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (comparison.isIncrease) Icons.Default.TrendingUp else Icons.Default.TrendingDown,
                    contentDescription = null,
                    tint = if (comparison.isIncrease) SecondarySage else AlertBrick,
                    modifier = Modifier.size(28.dp)
                )
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text(
                    text = when {
                        comparison.isFirstMonth -> "First Month Success! ✨"
                        comparison.isIncrease -> "Growth Alert! 🚀"
                        else -> "Keep Going! 💪"
                    },
                    style = Typography.titleMedium,
                    color = androidx.compose.material3.MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = when {
                        comparison.isFirstMonth -> "Initial sales milestones"
                        else -> "${if (comparison.isIncrease) "+" else ""}${comparison.percentageChange}% vs last month"
                    },
                    style = Typography.bodyMedium,
                    color = if (comparison.isIncrease || comparison.isFirstMonth) SecondarySage else AlertBrick,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${stringResource(R.string.label_total_income)}: ${rupeeFormat.format(comparison.currentTotal)}",
                    style = Typography.bodySmall,
                    color = TextSecondary
                )
            }
        }
    }
}

@Composable
fun RankingCard(rank: Int, sale: SaleGroupResult, totalSales: Int, color: Color) {
    HastaKalaCard(
        modifier = Modifier
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val badgeColor = when (rank) {
                1 -> PrimaryTerracotta
                2 -> SecondarySage
                3 -> AntiqueGold
                else -> Color.Gray
            }
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(badgeColor),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "#$rank",
                    color = Color.White,
                    style = Typography.labelLarge
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(text = sale.productName, style = Typography.titleMedium, color = androidx.compose.material3.MaterialTheme.colorScheme.onSurface)
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 2.dp)) {
                    Surface(
                        modifier = Modifier.size(10.dp),
                        shape = CircleShape,
                        color = color
                    ) {}
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = sale.color, style = Typography.bodySmall, color = TextSecondary)
                }
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "${sale.totalQuantity} ${stringResource(R.string.units_sold_count)}",
                    style = Typography.labelLarge,
                    color = PrimaryTerracotta
                )
                val percent = if (totalSales > 0) (sale.totalQuantity.toFloat() / totalSales * 100).toInt() else 0
                Text(
                    text = "$percent% of total",
                    style = Typography.bodySmall,
                    color = TextSecondary
                )
            }
        }
    }
}
