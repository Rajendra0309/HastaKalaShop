package com.hastakala.shop.ui.saledetail

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.hastakala.shop.data.local.entity.Sale
import com.hastakala.shop.ui.theme.*
import com.hastakala.shop.ui.components.HastaKalaCard
import com.hastakala.shop.ui.components.HastaKalaButton
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SaleDetailScreen(
    navController: NavController,
    saleId: Long,
    viewModel: SaleDetailViewModel = viewModel()
) {
    val sale by viewModel.sale.observeAsState()
    val showDeleteDialog by viewModel.showDeleteDialog.observeAsState(false)
    val isDeleting by viewModel.isDeleting.observeAsState(false)
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val rupeeFormat = remember {
        NumberFormat.getCurrencyInstance(Locale("en", "IN")).apply { maximumFractionDigits = 0 }
    }

    LaunchedEffect(saleId) {
        viewModel.loadSale(saleId)
    }

    Scaffold(
        containerColor = BackgroundCream,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text("Sale Record", style = screenTitle) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = PrimaryGreen)
            )
        }
    ) { paddingValues ->
        sale?.let { currentSale ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // 2. PRODUCT HERO SECTION
                Spacer(modifier = Modifier.height(24.dp))
                Text(text = currentSale.productEmoji, fontSize = 68.sp)
                Text(
                    text = currentSale.productName,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary,
                    modifier = Modifier.padding(top = 8.dp)
                )

                val mappedColor = getMappedColor(currentSale.color)
                Surface(
                    color = mappedColor.copy(alpha = 0.2f),
                    shape = RoundedCornerShape(50.dp),
                    modifier = Modifier.padding(top = 12.dp)
                ) {
                    Text(
                        text = currentSale.color,
                        color = if (currentSale.color.lowercase() == "white") TextPrimary else mappedColor,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp)
                    )
                }

                // 3. DETAILS CARD
                HastaKalaCard(
                    modifier = Modifier
                        .padding(horizontal = 16.dp, vertical = 20.dp)
                        .fillMaxWidth()
                ) {
                    Column {
                        DetailRow(
                            icon = Icons.Default.Palette,
                            label = "Color",
                            value = currentSale.color,
                            showDot = true,
                            dotColor = mappedColor
                        )
                        HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = DividerColor)
                        DetailRow(
                            icon = Icons.Default.Tag,
                            label = "Quantity",
                            value = "${currentSale.quantity} items"
                        )
                        HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = DividerColor)
                        DetailRow(
                            icon = Icons.Default.Payments,
                            label = "Selling price (₹)",
                            value = rupeeFormat.format(currentSale.pricePerItem)
                        )
                        HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = DividerColor)
                        DetailRow(
                            icon = Icons.Default.Receipt,
                            label = "Total Amount",
                            value = rupeeFormat.format(currentSale.totalAmount),
                            valueColor = PrimaryGreen,
                            valueSize = 18.sp
                        )
                        HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = DividerColor)
                        DetailRow(
                            icon = Icons.Default.CalendarToday,
                            label = "Date & Time",
                            value = formatDate(currentSale.saleDate)
                        )
                    }
                }

                // 4. ACTION BUTTONS
                Column(
                    modifier = Modifier
                        .padding(horizontal = 16.dp)
                        .padding(top = 20.dp, bottom = 90.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    OutlinedButton(
                        onClick = { navController.navigate("log_sale?saleId=${currentSale.id}") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, PrimaryGreen)
                    ) {
                        Text("Edit This Sale", color = PrimaryGreen, fontWeight = FontWeight.Bold)
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    TextButton(
                        onClick = { viewModel.showDeleteConfirmation() },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Delete, contentDescription = null, tint = AlertRed, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Remove This Sale", color = AlertRed, fontWeight = FontWeight.Medium, fontSize = 15.sp)
                        }
                    }
                }
            }
        } ?: run {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = PrimaryGreen)
            }
        }
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { viewModel.dismissDialog() },
            title = { Text("Remove this sale?") },
            text = { Text("This sale record will be deleted permanently.") },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteSale {
                            navController.popBackStack()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AlertRed),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Delete", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.dismissDialog() }) {
                    Text("Cancel", color = TextSecondary)
                }
            },
            shape = RoundedCornerShape(16.dp),
            containerColor = Color.White
        )
    }
}

@Composable
fun DetailRow(
    icon: ImageVector,
    label: String,
    value: String,
    valueColor: Color = TextPrimary,
    valueSize: androidx.compose.ui.unit.TextUnit = 14.sp,
    showDot: Boolean = false,
    dotColor: Color = Color.Transparent
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(20.dp))
            Text(
                text = label,
                fontSize = 14.sp,
                color = TextSecondary,
                modifier = Modifier.padding(start = 10.dp)
            )
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (showDot) {
                Box(
                    modifier = Modifier
                        .padding(end = 8.dp)
                        .size(12.dp)
                        .clip(CircleShape)
                        .background(dotColor)
                        .then(if (dotColor == Color(0xFFF5F5F5)) Modifier.border(0.5.dp, Color.LightGray, CircleShape) else Modifier)
                )
            }
            Text(
                text = value,
                fontSize = valueSize,
                fontWeight = FontWeight.Bold,
                color = valueColor
            )
        }
    }
}

private fun getMappedColor(colorName: String): Color {
    return when (colorName.lowercase().trim()) {
        "red" -> Color(0xFFE53935)
        "blue" -> Color(0xFF1E88E5)
        "green" -> Color(0xFF43A047)
        "yellow" -> Color(0xFFFDD835)
        "pink" -> Color(0xFFEC407A)
        "orange" -> Color(0xFFFB8C00)
        "purple" -> Color(0xFF8E24AA)
        "brown" -> Color(0xFF795548)
        "teal" -> Color(0xFF00ACC1)
        "white" -> Color(0xFFF5F5F5)
        else -> Color.Gray
    }
}

private fun formatDate(timestamp: Long): String {
    val sdf = SimpleDateFormat("dd MMM, hh:mm aa", Locale.getDefault())
    return sdf.format(Date(timestamp))
}
