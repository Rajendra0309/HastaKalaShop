package com.hastakala.shop.ui.logsale

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.hastakala.shop.ui.components.HastaKalaSnackbarHost
import androidx.navigation.NavController
import com.hastakala.shop.R
import com.hastakala.shop.data.local.entity.Product
import com.hastakala.shop.ui.theme.*
import com.hastakala.shop.ui.components.HastaKalaCard
import com.hastakala.shop.ui.components.HastaKalaButton
import com.hastakala.shop.ui.components.HastaKalaTextField
import com.hastakala.shop.ui.components.CustomColorPickerDialog
import com.hastakala.shop.utils.CategoryIconMapper
import com.hastakala.shop.utils.ColorMapper
import kotlinx.coroutines.delay
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.ui.geometry.Offset
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import java.text.NumberFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LogSaleScreen(
    navController: NavController,
    viewModel: LogSaleViewModel = viewModel(),
    saleId: Long? = null,
    onSaved: () -> Unit
) {
    val products by viewModel.products.observeAsState(emptyList())
    val selectedProduct by viewModel.selectedProduct.observeAsState()
    val variations by viewModel.variations.observeAsState(listOf(SaleVariation()))
    val totalAmount by viewModel.totalAmount.observeAsState(0.0)
    val availableColors by viewModel.availableColors.observeAsState(emptyList())
    val saveSuccess by viewModel.saveSuccess.observeAsState(false)
    val errorMessage by viewModel.errorMessage.observeAsState()
    val isSaving by viewModel.isSaving.observeAsState(false)

    val snackbarHostState = remember { SnackbarHostState() }
    val rupeeFormat = remember {
        NumberFormat.getCurrencyInstance(Locale("en", "IN")).apply { maximumFractionDigits = 0 }
    }

    LaunchedEffect(saleId) {
        saleId?.let { viewModel.loadSale(it) }
    }

    LaunchedEffect(errorMessage) {
        errorMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearError()
        }
    }

    LaunchedEffect(saveSuccess) {
        if (saveSuccess) {
            val message = if (saleId != null) "Sale updated successfully! ✨" else "Sale recorded! Great work 🎉"
            snackbarHostState.showSnackbar(message)
            delay(800)
            onSaved()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (saleId != null) "Edit Sale" else "Log a Sale", style = Typography.titleLarge, color = Color.White) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = PrimaryTerracotta)
            )
        },
        snackbarHost = { HastaKalaSnackbarHost(snackbarHostState) },
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        containerColor = BackgroundLinen
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(bottom = 90.dp)
        ) {
            // SECTION 1: SELECT PRODUCT
            item {
                Column(modifier = Modifier.padding(top = 16.dp)) {
                    Text("What did you sell?", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                    Text("Select a product below", fontSize = 13.sp, color = TextSecondary, modifier = Modifier.padding(top = 2.dp, bottom = 12.dp))
                }
            }

            item {
                ProductGrid(
                    products = products,
                    selectedProduct = selectedProduct,
                    onProductSelect = { viewModel.selectProduct(it) },
                    onAddNew = { navController.navigate("add_product?productId=") }
                )
            }

            // SECTION 2: VARIATIONS
            item {
                Column(modifier = Modifier.padding(top = 24.dp)) {
                    Text("Color Variations", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                    Text("Add colors, quantities and prices sold", fontSize = 13.sp, color = TextSecondary, modifier = Modifier.padding(top = 2.dp, bottom = 12.dp))
                }
            }

            items(variations.size) { index ->
                val variation = variations[index]
                // Get colors selected in other variations to prevent duplicates
                val selectedOtherColors = variations.filterIndexed { i, _ -> i != index }.map { it.color }
                
                VariationCard(
                    variation = variation,
                    availableColors = availableColors,
                    selectedOtherColors = selectedOtherColors,
                    onUpdate = { viewModel.updateVariation(index, it) },
                    onDelete = if (variations.size > 1) { { viewModel.removeVariation(index) } } else null
                )
            }

            item {
                OutlinedButton(
                    onClick = { viewModel.addVariation() },
                    modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
                    shape = RoundedCornerShape(12.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, PrimaryTerracotta)
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, tint = PrimaryTerracotta)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Add Another Color", color = PrimaryTerracotta, fontWeight = FontWeight.Bold)
                }
            }

            // SECTION 3: CUSTOMER DETAILS
            item {
                Column(modifier = Modifier.padding(top = 24.dp)) {
                    Text("Customer Details (Optional)", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                    Text("Track who bought your masterpiece", fontSize = 13.sp, color = TextSecondary, modifier = Modifier.padding(top = 2.dp, bottom = 12.dp))
                    
                    val cName by viewModel.customerName.observeAsState("")
                    val cPhone by viewModel.customerPhone.observeAsState("")

                    HastaKalaTextField(
                        value = cName,
                        onValueChange = { viewModel.customerName.value = it },
                        label = "Customer Name",
                        leadingIcon = { Icon(androidx.compose.material.icons.Icons.Default.Person, contentDescription = null, tint = PrimaryTerracotta) }
                    )
                    
                    Spacer(modifier = Modifier.height(14.dp))
                    
                    HastaKalaTextField(
                        value = cPhone,
                        onValueChange = { viewModel.customerPhone.value = it },
                        label = "Phone Number",
                        leadingIcon = { Icon(androidx.compose.material.icons.Icons.Default.Phone, contentDescription = null, tint = PrimaryTerracotta) },
                        keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = KeyboardType.Phone)
                    )
                }
            }

            // TOTAL ROW
            item {
                Column {
                    HorizontalDivider(modifier = Modifier.padding(top = 12.dp), color = DividerColor)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Grand Total", fontSize = 15.sp, color = TextSecondary)
                        Text(rupeeFormat.format(totalAmount), fontSize = 24.sp, fontWeight = FontWeight.Bold, color = PrimaryGreen)
                    }
                }
            }

            // SAVE BUTTON
            item {
                val isEnabled = selectedProduct != null && variations.all { it.color.isNotEmpty() && it.quantity > 0 }
                HastaKalaButton(
                    text = "SAVE SALES ✅",
                    onClick = { viewModel.saveSale() },
                    modifier = Modifier.padding(top = 12.dp),
                    enabled = isEnabled,
                    isLoading = isSaving
                )
            }
        }
    }
}

@Composable
fun VariationCard(
    variation: SaleVariation,
    availableColors: List<String>,
    selectedOtherColors: List<String>,
    onUpdate: (SaleVariation) -> Unit,
    onDelete: (() -> Unit)?
) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Item Variation", style = Typography.labelSmall, color = PrimaryTerracotta)
                if (onDelete != null) {
                    IconButton(onClick = onDelete, modifier = Modifier.size(24.dp)) {
                        Icon(Icons.Default.Delete, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(18.dp))
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(12.dp))

            // Color Picker
            Text("Select Color", style = Typography.bodySmall, color = TextSecondary)
            Spacer(modifier = Modifier.height(8.dp))
            
            // Filter out colors already selected in other variations
            val actualAvailableColors = availableColors.filter { it !in selectedOtherColors }

            if (actualAvailableColors.isEmpty() && variation.color.isEmpty()) {
                Text(
                    "⚠️ No more colors available or no stock found.",
                    fontSize = 12.sp,
                    color = AlertBrick,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            } else {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val presetColors = listOf(
                        "Red" to Color(0xFFE53935), "Blue" to Color(0xFF1E88E5), "Green" to Color(0xFF43A047),
                        "Yellow" to Color(0xFFFDD835), "Pink" to Color(0xFFEC407A), "Orange" to Color(0xFFFB8C00),
                        "Purple" to Color(0xFF8E24AA), "Brown" to Color(0xFF795548), "Teal" to Color(0xFF00ACC1),
                        "White" to Color(0xFFF5F5F5)
                    )

                    // Only show preset colors that are in actualAvailableColors (or currently selected in THIS variation)
                    val filteredPresets = presetColors.filter { 
                        actualAvailableColors.contains(it.first) || variation.color == it.first 
                    }

                    items(filteredPresets) { (name, color) ->
                        ColorItem(
                            name = name,
                            color = color,
                            isSelected = variation.color == name,
                            onClick = { onUpdate(variation.copy(color = name)) }
                        )
                    }
                    
                    // Also show custom colors (hex codes) that are in actualAvailableColors (or currently selected)
                    val customInStock = actualAvailableColors.filter { colorName -> 
                        presetColors.none { it.first == colorName } 
                    } + (if (variation.color.isNotBlank() && presetColors.none { it.first == variation.color } && variation.color !in actualAvailableColors) listOf(variation.color) else emptyList())
                    
                    items(customInStock) { colorHex ->
                        val colorInt = ColorMapper.toColorInt(colorHex)
                        ColorItem(
                            name = if (colorHex.startsWith("#")) colorHex else "Custom",
                            color = Color(colorInt),
                            isSelected = variation.color == colorHex,
                            onClick = { onUpdate(variation.copy(color = colorHex)) }
                        )
                    }
                }
            }


            Spacer(modifier = Modifier.height(20.dp))

            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                // Quantity
                Column(modifier = Modifier.weight(1f)) {
                    Text("Quantity", style = Typography.bodySmall, color = TextSecondary)
                    Row(
                        modifier = Modifier.padding(top = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        CircleButton("-", variation.quantity > 1, { onUpdate(variation.copy(quantity = variation.quantity - 1)) }, Color(0xFFF0F0F0))
                        Text(variation.quantity.toString(), fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        CircleButton("+", true, { onUpdate(variation.copy(quantity = variation.quantity + 1)) }, PrimaryTerracottaSurface)
                    }
                }

                // Price
                Column(modifier = Modifier.weight(1.2f)) {
                    Text("Unit Price (₹)", style = Typography.bodySmall, color = TextSecondary)
                    OutlinedTextField(
                        value = if (variation.pricePerItem == 0.0) "" else variation.pricePerItem.toString(),
                        onValueChange = { onUpdate(variation.copy(pricePerItem = it.toDoubleOrNull() ?: 0.0)) },
                        modifier = Modifier.padding(top = 4.dp).height(50.dp),
                        shape = RoundedCornerShape(10.dp),
                        textStyle = Typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                        keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PrimaryGreen)
                    )
                }
            }
        }
    }
}

@Composable
private fun ProductGrid(
    products: List<Product>,
    selectedProduct: Product?,
    onProductSelect: (Product) -> Unit,
    onAddNew: () -> Unit
) {
    val items = products + null
    val chunks = items.chunked(2)

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        chunks.forEach { rowItems ->
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                rowItems.forEach { product ->
                    Box(modifier = Modifier.weight(1f)) {
                        if (product != null) {
                            ProductCard(
                                product = product,
                                isSelected = selectedProduct?.id == product.id,
                                onClick = { onProductSelect(product) }
                            )
                        } else {
                            AddNewCard(onClick = onAddNew)
                        }
                    }
                }
                if (rowItems.size == 1) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun ProductCard(product: Product, isSelected: Boolean, onClick: () -> Unit) {
    val rupeeFormat = remember {
        NumberFormat.getCurrencyInstance(Locale("en", "IN")).apply { maximumFractionDigits = 0 }
    }
    val elevation by androidx.compose.animation.core.animateDpAsState(targetValue = if (isSelected) 6.dp else 2.dp)
    val borderColor by androidx.compose.animation.animateColorAsState(targetValue = if (isSelected) PrimaryTerracotta else Color(0xFFE8E8E8))
    val containerColor by androidx.compose.animation.animateColorAsState(targetValue = if (isSelected) PrimaryTerracottaSurface else CardWhite)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(115.dp)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(color = PrimaryTerracotta)
            ) { onClick() }
            .border(
                width = if (isSelected) 2.dp else 1.dp,
                color = borderColor,
                shape = RoundedCornerShape(14.dp)
            ),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = containerColor
        ),
        elevation = CardDefaults.cardElevation(elevation)
    ) {
        Box(modifier = Modifier.padding(12.dp)) {
            if (isSelected) {
                Surface(
                    modifier = Modifier
                        .size(20.dp)
                        .align(Alignment.TopEnd),
                    color = PrimaryTerracotta,
                    shape = CircleShape
                ) {
                    Icon(Icons.Default.Check, contentDescription = null, tint = Color.White, modifier = Modifier.padding(2.dp))
                }
            }

            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                val iconRes = CategoryIconMapper.getIcon(product.name) ?: R.drawable.ic_category_craft
                Icon(
                    painter = painterResource(id = iconRes),
                    contentDescription = null,
                    modifier = Modifier.size(44.dp),
                    tint = PrimaryTerracotta
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(product.name, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = TextPrimary, textAlign = TextAlign.Center)
                Text(rupeeFormat.format(product.pricePerUnit), fontSize = 12.sp, color = PrimaryTerracotta)
            }
        }
    }
}

@Composable
private fun AddNewCard(onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(110.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(Color(0xFFFAFAFA))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(color = PrimaryTerracotta)
            ) { onClick() }
            .drawBehind {
                drawRoundRect(
                    color = Color(0xFFBBBBBB),
                    style = Stroke(
                        width = 1.5f,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 4f), 0f)
                    )
                )
            },
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("+", fontSize = 28.sp, color = Color(0xFFAAAAAA))
            Text("Add New", fontSize = 12.sp, color = Color(0xFFAAAAAA))
        }
    }
}


@Composable
private fun ColorItem(name: String, color: Color, isSelected: Boolean, onClick: () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.clickable { onClick() }) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(color)
                .border(
                    width = if (isSelected) 3.dp else 1.dp,
                    color = if (isSelected) PrimaryTerracotta else DividerColor,
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            if (isSelected) {
                Icon(
                    Icons.Default.Check,
                    contentDescription = null,
                    tint = if (name.lowercase() == "white" || color.value == Color.White.value) Color.Black else Color.White,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
        Text(name, fontSize = 10.sp, color = TextSecondary, modifier = Modifier.padding(top = 4.dp))
    }
}

@Composable
private fun CircleButton(text: String, enabled: Boolean, onClick: () -> Unit, containerColor: Color) {
    Surface(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier.size(44.dp),
        shape = CircleShape,
        color = if (enabled) containerColor else Color.LightGray
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(text, fontSize = 20.sp, color = PrimaryTerracotta, fontWeight = FontWeight.Bold)
        }
    }
}
