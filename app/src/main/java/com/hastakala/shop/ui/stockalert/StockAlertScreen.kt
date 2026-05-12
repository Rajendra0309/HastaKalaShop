package com.hastakala.shop.ui.stockalert

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import kotlinx.coroutines.launch
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.hastakala.shop.R
import com.hastakala.shop.data.local.entity.Stock
import com.hastakala.shop.ui.theme.*
import com.hastakala.shop.ui.components.HastaKalaCard
import com.hastakala.shop.ui.components.HastaKalaButton
import com.hastakala.shop.utils.ColorMapper

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StockAlertScreen(
    navController: NavController,
    viewModel: StockAlertViewModel = viewModel()
) {
    val selectedFilter by viewModel.selectedFilter.observeAsState("All Stock")
    val stockItems by viewModel.stockItems.observeAsState(emptyList())
    val lowStockCount by viewModel.lowStockCount.observeAsState(0)
    val showThresholdDialog by viewModel.showThresholdDialog.observeAsState(false)
    val selectedStockForThreshold by viewModel.selectedStockForThreshold.observeAsState()

    var isRefreshing by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    Scaffold(
        containerColor = androidx.compose.material3.MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        floatingActionButton = {
            FloatingActionButton(
                onClick = { navController.navigate("product_management") },
                containerColor = PrimaryTerracotta,
                contentColor = Color.White,
                shape = CircleShape,
                modifier = Modifier.padding(bottom = 80.dp) // Space for bottom nav
            ) {
                Icon(Icons.Default.Add, contentDescription = "Manage Items")
            }
        }
    ) { paddingValues ->
        PullToRefreshBox(
            isRefreshing = isRefreshing,
            onRefresh = {
                isRefreshing = true
                scope.launch {
                    try {
                        viewModel.refresh()
                    } catch (e: Exception) {
                        e.printStackTrace()
                    } finally {
                        isRefreshing = false
                    }
                }
            },
            modifier = Modifier.padding(paddingValues)
        ) {
            Column(
                modifier = Modifier.fillMaxSize()
            ) {
                // 2. LOW STOCK WARNING BANNER
                if (lowStockCount > 0) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(SecondarySage)
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.Warning,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "⚠️ $lowStockCount ${stringResource(R.string.label_low_stock)}",
                            color = Color.White,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                // 3. FILTER TABS
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterTab(
                        text = stringResource(R.string.label_all_stock),
                        isSelected = selectedFilter == "All Stock",
                        onClick = { viewModel.setFilter("All Stock") },
                        modifier = Modifier.weight(1f)
                    )
                    FilterTab(
                        text = stringResource(R.string.label_low_stock_filter),
                        isSelected = selectedFilter == "Low Stock",
                        onClick = { viewModel.setFilter("Low Stock") },
                        modifier = Modifier.weight(1f)
                    )
                }

                // 4. STOCK LIST
                val items = stockItems ?: emptyList()
                
                if (items.isEmpty()) {
                    Column(
                        modifier = Modifier.fillMaxSize().padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            "No stock found.",
                            color = TextSecondary,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(onClick = {
                            isRefreshing = true
                            scope.launch {
                                try {
                                    viewModel.refresh()
                                } catch (e: Exception) { e.printStackTrace() }
                                finally { isRefreshing = false }
                            }
                        }, colors = ButtonDefaults.buttonColors(containerColor = PrimaryTerracotta)) {
                            Text("Sync Now")
                        }
                    }
                } else {
                    val groupedStock = items.groupBy { it.productName }

                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(bottom = 90.dp)
                    ) {
                        groupedStock.forEach { (productName, items) ->
                            item {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = productName,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = PrimaryTerracotta
                                    )
                                    IconButton(
                                        onClick = {
                                            val pid = items.firstOrNull()?.productId
                                            if (pid != null) {
                                                navController.navigate("add_product?productId=$pid")
                                            }
                                        },
                                        modifier = Modifier.size(24.dp)
                                    ) {
                                        Icon(Icons.Default.Edit, contentDescription = "Edit Product", tint = PrimaryTerracotta, modifier = Modifier.size(16.dp))
                                    }
                                }
                            }
                            items(items) { stock ->
                                StockCard(stock = stock, onSetMin = { viewModel.showThresholdDialog(stock) })
                            }
                        }
                    }
                }
            }
        }
    }

    if (showThresholdDialog) {
        StockEditDialog(
            stock = selectedStockForThreshold,
            viewModel = viewModel
        )
    }
}

@Composable
fun FilterTab(text: String, isSelected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier
            .height(36.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(50.dp),
        color = if (isSelected) PrimaryTerracotta else androidx.compose.material3.MaterialTheme.colorScheme.surface,
        shadowElevation = if (isSelected) 2.dp else 0.dp,
        border = if (isSelected) null else androidx.compose.foundation.BorderStroke(1.dp, DividerCarbon)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = text,
                color = if (isSelected) Color.White else TextPrimary,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
fun StockCard(stock: Stock, onSetMin: () -> Unit) {
    val isLow = stock.isLowStock
    val backgroundColor = if (isLow) AlertBrickSurface else androidx.compose.material3.MaterialTheme.colorScheme.surface
    val borderColor = if (isLow) AlertBrick else PrimaryTerracotta

    val mappedColor = Color(ColorMapper.toColorInt(stock.color))

    HastaKalaCard(
        modifier = Modifier
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .fillMaxWidth(),
        containerColor = backgroundColor
    ) {
        Row(
            modifier = Modifier
                .height(IntrinsicSize.Min)
                .fillMaxWidth()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .width(4.dp)
                    .background(borderColor)
            )

            Row(
                modifier = Modifier
                    .padding(14.dp)
                    .fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Color Square
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(mappedColor)
                        .border(1.dp, Color.LightGray.copy(alpha = 0.3f), RoundedCornerShape(8.dp))
                )

                // Info
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = 12.dp)
                ) {
                    Text(
                        text = stock.color,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = androidx.compose.material3.MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = if (isLow) "Only ${stock.currentStock} left — make more!" else "${stock.currentStock} in stock — good supply 👍",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isLow) AlertBrick else PrimaryTerracotta
                    )
                    Text(
                        text = "Min threshold: ${stock.minimumThreshold}",
                        fontSize = 12.sp,
                        color = TextSecondary
                    )
                }

                // Progress Indicator
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.size(52.dp)) {
                        val progress = if (stock.minimumThreshold > 0) {
                            (stock.currentStock.toFloat() / stock.minimumThreshold.toFloat()).coerceIn(0f, 1f)
                        } else 1f

                        val color = if (isLow) AlertBrick else PrimaryTerracotta

                        Canvas(modifier = Modifier.fillMaxSize()) {
                            drawCircle(
                                color = Color(0xFFE0E0E0),
                                style = Stroke(width = 5.dp.toPx())
                            )
                            drawArc(
                                color = color,
                                startAngle = -90f,
                                sweepAngle = 360f * progress,
                                useCenter = false,
                                style = Stroke(width = 5.dp.toPx())
                            )
                        }
                        Text(
                            text = "${(progress * 100).toInt()}%",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = color
                        )
                    }
                    TextButton(
                        onClick = onSetMin,
                        contentPadding = PaddingValues(0.dp),
                        modifier = Modifier.height(30.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.label_set_alert),
                            fontSize = 12.sp,
                            color = PrimaryTerracotta,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun StockEditDialog(
    stock: Stock?,
    viewModel: StockAlertViewModel
) {
    val currentThreshold by viewModel.currentThresholdValue.observeAsState(5)
    val currentStock by viewModel.currentStockValue.observeAsState(0)

    AlertDialog(
        onDismissRequest = { viewModel.dismissDialog() },
        title = {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Update Stock Info",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "${stock?.productName} (${stock?.color})",
                    fontSize = 13.sp,
                    color = TextSecondary,
                    fontWeight = FontWeight.Normal,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Current Stock Section
                Text("Current Stock", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    IconButton(
                        onClick = { viewModel.decrementStockValue() },
                        modifier = Modifier.size(36.dp).background(PrimaryTerracottaSurface, CircleShape)
                    ) {
                        Text("-", fontSize = 20.sp, color = PrimaryTerracotta, fontWeight = FontWeight.Bold)
                    }

                    Text(
                        text = "$currentStock",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryTerracotta,
                        modifier = Modifier.padding(horizontal = 24.dp)
                    )

                    IconButton(
                        onClick = { viewModel.incrementStock() },
                        modifier = Modifier.size(36.dp).background(PrimaryTerracottaSurface, CircleShape)
                    ) {
                        Text("+", fontSize = 20.sp, color = PrimaryTerracotta, fontWeight = FontWeight.Bold)
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Threshold Section
                Text("Low Stock Alert at", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    IconButton(
                        onClick = { viewModel.decrementThreshold() },
                        modifier = Modifier.size(36.dp).background(SecondarySageSurface, CircleShape)
                    ) {
                        Text("-", fontSize = 20.sp, color = SecondarySage, fontWeight = FontWeight.Bold)
                    }

                    Text(
                        text = "$currentThreshold",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        color = SecondarySage,
                        modifier = Modifier.padding(horizontal = 24.dp)
                    )

                    IconButton(
                        onClick = { viewModel.incrementThreshold() },
                        modifier = Modifier.size(36.dp).background(SecondarySageSurface, CircleShape)
                    ) {
                        Text("+", fontSize = 20.sp, color = SecondarySage, fontWeight = FontWeight.Bold)
                    }
                }
            }
        },
        confirmButton = {
            HastaKalaButton(
                text = stringResource(R.string.label_save),
                onClick = { viewModel.saveStockUpdate() },
                modifier = Modifier.width(100.dp).height(48.dp)
            )
        },
        dismissButton = {
            OutlinedButton(
                onClick = { viewModel.dismissDialog() },
                border = androidx.compose.foundation.BorderStroke(1.dp, PrimaryTerracotta),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.height(48.dp)
            ) {
                Text(stringResource(R.string.label_cancel), color = PrimaryTerracotta, fontWeight = FontWeight.Bold)
            }
        },
        shape = RoundedCornerShape(20.dp),
        containerColor = androidx.compose.material3.MaterialTheme.colorScheme.surface
    )
}
