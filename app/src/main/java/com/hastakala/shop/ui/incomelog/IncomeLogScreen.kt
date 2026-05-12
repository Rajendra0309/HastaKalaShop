package com.hastakala.shop.ui.incomelog

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.core.os.bundleOf
import com.hastakala.shop.R
import com.hastakala.shop.data.local.entity.Sale
import com.hastakala.shop.ui.theme.*
import com.hastakala.shop.ui.components.HastaKalaCard
import com.hastakala.shop.utils.PreferenceManager
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IncomeLogScreen(
    navController: NavController,
    viewModel: IncomeLogViewModel = viewModel(),
    bottomNavVisible: Boolean = true
) {
    val selectedFilter by viewModel.selectedFilter.observeAsState("This Week")
    val sales by viewModel.sales.observeAsState(emptyList())
    val totalIncome by viewModel.totalIncome.observeAsState(0.0)
    val totalSalesCount by viewModel.totalSalesCount.observeAsState(0)
    val context = LocalContext.current
    val prefManager = remember { PreferenceManager.getInstance(context) }
    val showProfit by prefManager.showProfit.collectAsState()
    
    val rupeeFormat = remember {
        NumberFormat.getCurrencyInstance(Locale("en", "IN")).apply { maximumFractionDigits = 0 }
    }
    val showIncomeAmount by prefManager.showIncomeAmount.collectAsState()
    val showNetProfit by prefManager.showNetProfit.collectAsState()

    fun formatAmount(amount: Double, show: Boolean): String {
        return if (show) rupeeFormat.format(amount) else "₹****"
    }

    val footerBottomPadding by androidx.compose.animation.core.animateDpAsState(
        targetValue = if (bottomNavVisible) 80.dp else 0.dp,
        animationSpec = androidx.compose.animation.core.tween(durationMillis = 300)
    )

    val scope = rememberCoroutineScope()
    var isRefreshing by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier.fillMaxSize()
    ) {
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
            modifier = Modifier.fillMaxSize()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = 70.dp + footerBottomPadding)
            ) {
            // 2. FILTER TABS ROW
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterTab(
                    text = stringResource(R.string.label_this_week),
                    isSelected = selectedFilter == "This Week",
                    onClick = { viewModel.setFilter("This Week") },
                    modifier = Modifier.weight(1f)
                )
                FilterTab(
                    text = stringResource(R.string.label_this_month),
                    isSelected = selectedFilter == "This Month",
                    onClick = { viewModel.setFilter("This Month") },
                    modifier = Modifier.weight(1f)
                )
            }

            // 3. SUMMARY CARDS ROW
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SummaryIncomeCard(
                    title = stringResource(R.string.label_total_income),
                    value = formatAmount(totalIncome, showIncomeAmount),
                    subtitle = "earned",
                    containerColor = PrimaryTerracotta,
                    contentColor = Color.White,
                    showIncome = showIncomeAmount,
                    onToggleIncome = { prefManager.setShowIncomeAmount(!showIncomeAmount) },
                    modifier = Modifier.weight(1f)
                )
                if (showProfit) {
                    val totalProfit = sales.sumOf { it.profit }
                    SummaryIncomeCard(
                        title = "Net Profit",
                        value = formatAmount(totalProfit, showNetProfit),
                        subtitle = "actual gain",
                        containerColor = SecondarySage,
                        contentColor = Color.White,
                        showIncome = showNetProfit,
                        onToggleIncome = { prefManager.setShowNetProfit(!showNetProfit) },
                        modifier = Modifier.weight(1f)
                    )
                } else {
                    SummaryIncomeCard(
                        title = "Total Sales",
                        value = "$totalSalesCount",
                        subtitle = "transactions",
                        containerColor = PrimaryTerracottaSurface,
                        contentColor = PrimaryTerracotta,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // 4. SALES LIST
            Text(
                text = stringResource(R.string.label_transactions),
                style = Typography.titleMedium,
                color = androidx.compose.material3.MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(16.dp)
            )

            if (sales.isEmpty()) {
                EmptySalesState()
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = 16.dp)
                ) {
                    items(sales) { sale ->
                        LongPressSaleItem(
                            sale = sale,
                            viewModel = viewModel,
                            rupeeFormat = rupeeFormat,
                            onDelete = { viewModel.deleteSale(sale) },
                            onClick = { navController.navigate("sale_detail/${sale.id}") },
                            onEdit = { navController.navigate("log_sale?saleId=${sale.id}") }
                        )
                    }
                }
            }
        }
    }
        
    // Static Footer at the bottom of the Box, above the parent navbar
    Box(
        modifier = Modifier
            .align(Alignment.BottomCenter)
            .padding(bottom = footerBottomPadding)
            .fillMaxWidth()
    ) {
        StickyTotalFooter(
            totalIncome = totalIncome,
            rupeeFormat = rupeeFormat,
            showIncome = showIncomeAmount,
            bottomNavVisible = bottomNavVisible
        )
    }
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
fun SummaryIncomeCard(
    title: String,
    value: String,
    subtitle: String,
    containerColor: Color,
    contentColor: Color,
    showIncome: Boolean = true,
    onToggleIncome: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    HastaKalaCard(
        modifier = modifier.height(85.dp),
        containerColor = containerColor
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(text = title, color = contentColor.copy(alpha = 0.8f), fontSize = 12.sp)
                Icon(
                    imageVector = if (showIncome) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                    contentDescription = null,
                    tint = contentColor.copy(alpha = 0.6f),
                    modifier = Modifier.size(16.dp).clickable { onToggleIncome() }
                )
            }
            Text(text = value, color = contentColor, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Text(text = subtitle, color = contentColor.copy(alpha = 0.7f), fontSize = 12.sp)
        }
    }
}

@Composable
fun EmptySalesState() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .height(300.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Default.Receipt,
            contentDescription = null,
            modifier = Modifier.size(64.dp),
            tint = Color(0xFFBDBDBD)
        )
        Text(text = "No earnings recorded yet\nRecord a sale to see it here", fontSize = 14.sp, color = TextSecondary, textAlign = TextAlign.Center)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LongPressSaleItem(
    sale: Sale,
    viewModel: IncomeLogViewModel,
    rupeeFormat: java.text.NumberFormat,
    onDelete: () -> Unit,
    onClick: () -> Unit,
    onEdit: () -> Unit
) {
    var showSheet by remember { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState()
    val scope = rememberCoroutineScope()

    Box {
        SaleEntryCard(
            sale = sale,
            viewModel = viewModel,
            rupeeFormat = rupeeFormat,
            onClick = onClick,
            onLongClick = { showSheet = true }
        )

        if (showSheet) {
            ModalBottomSheet(
                onDismissRequest = { showSheet = false },
                sheetState = sheetState,
                containerColor = androidx.compose.material3.MaterialTheme.colorScheme.surface,
                tonalElevation = 8.dp,
                dragHandle = { BottomSheetDefaults.DragHandle(color = PrimaryTerracotta.copy(alpha = 0.2f)) }
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 32.dp)
                ) {
                    Text(
                        text = "Sale Actions",
                        style = Typography.titleLarge,
                        color = PrimaryTerracotta,
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
                    )
                    
                    Text(
                        text = "${sale.productName} (${sale.color})",
                        fontSize = 14.sp,
                        color = TextSecondary,
                        modifier = Modifier.padding(start = 20.dp, end = 20.dp, bottom = 16.dp)
                    )

                    HorizontalDivider(color = DividerColor.copy(alpha = 0.5f))

                    BottomSheetActionItem(
                        icon = Icons.Default.Visibility,
                        title = "View details",
                        onClick = {
                            scope.launch { sheetState.hide() }.invokeOnCompletion {
                                showSheet = false
                                onClick()
                            }
                        }
                    )

                    BottomSheetActionItem(
                        icon = Icons.Default.Edit,
                        title = "Edit sale",
                        onClick = {
                            scope.launch { sheetState.hide() }.invokeOnCompletion {
                                showSheet = false
                                onEdit()
                            }
                        }
                    )

                    BottomSheetActionItem(
                        icon = Icons.Default.Delete,
                        title = "Delete sale",
                        titleColor = AlertBrick,
                        iconTint = AlertBrick,
                        onClick = {
                            scope.launch { sheetState.hide() }.invokeOnCompletion {
                                showSheet = false
                                onDelete()
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun BottomSheetActionItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    titleColor: Color = androidx.compose.material3.MaterialTheme.colorScheme.onSurface,
    iconTint: Color = androidx.compose.material3.MaterialTheme.colorScheme.onSurface,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = iconTint,
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.width(16.dp))
        Text(
            text = title,
            fontSize = 16.sp,
            color = titleColor,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
fun SaleEntryCard(sale: Sale, viewModel: IncomeLogViewModel, rupeeFormat: NumberFormat, onClick: () -> Unit, onLongClick: () -> Unit = {}) {
    val mappedColor = Color(com.hastakala.shop.utils.ColorMapper.toColorInt(sale.color))
    val dateFormat = remember { SimpleDateFormat("dd MMM, hh:mm aa", Locale.getDefault()) }

    HastaKalaCard(
        modifier = Modifier
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .fillMaxWidth(),
        onClick = onClick,
        onLongClick = onLongClick
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // LEFT: Colored circle
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(mappedColor),
                contentAlignment = Alignment.Center
            ) {
                Text(text = sale.productEmoji, fontSize = 22.sp)
            }

            // CENTER
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 12.dp)
            ) {
                Text(
                    text = sale.productName,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = androidx.compose.material3.MaterialTheme.colorScheme.onSurface
                )
                Row(modifier = Modifier.padding(top = 4.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Surface(
                        color = mappedColor.copy(alpha = 0.2f),
                        shape = RoundedCornerShape(4.dp)
                    ) {
                        Text(
                            text = sale.color,
                            fontSize = 11.sp,
                            color = if (sale.color.lowercase() == "white") TextPrimary else mappedColor,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                    Surface(
                        color = androidx.compose.material3.MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(4.dp)
                    ) {
                        Text(
                            text = "x${sale.quantity}",
                            fontSize = 11.sp,
                            color = TextSecondary,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
                Text(
                    text = "${rupeeFormat.format(sale.pricePerItem)} each",
                    fontSize = 12.sp,
                    color = TextSecondary,
                    modifier = Modifier.padding(top = 2.dp)
                )
            }

            // RIGHT
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = rupeeFormat.format(sale.totalAmount),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryTerracotta
                )
                Text(
                    text = dateFormat.format(Date(sale.saleDate)),
                    fontSize = 11.sp,
                    color = TextSecondary,
                    modifier = Modifier.padding(top = 2.dp)
                )
            }
        }
    }
}

@Composable
fun StickyTotalFooter(totalIncome: Double, rupeeFormat: NumberFormat, showIncome: Boolean, bottomNavVisible: Boolean) {
    Surface(
        color = androidx.compose.material3.MaterialTheme.colorScheme.surface,
        shadowElevation = 12.dp,
        shape = if (bottomNavVisible) RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp) else RoundedCornerShape(0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, top = 12.dp, bottom = 12.dp, end = 86.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = "Total Earned:", fontSize = 14.sp, color = TextSecondary)
            Text(
                text = if (showIncome) rupeeFormat.format(totalIncome) else "₹****",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = PrimaryTerracotta
            )
        }
    }
}
