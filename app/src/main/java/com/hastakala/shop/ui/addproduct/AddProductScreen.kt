package com.hastakala.shop.ui.addproduct

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.hastakala.shop.ui.components.HastaKalaSnackbarHost
import com.hastakala.shop.ui.theme.*
import com.hastakala.shop.ui.components.HastaKalaButton
import com.hastakala.shop.ui.components.HastaKalaCard
import com.hastakala.shop.ui.components.HastaKalaTextField
import com.hastakala.shop.ui.components.CustomColorPickerDialog
import com.hastakala.shop.utils.ColorMapper
import androidx.compose.ui.text.style.TextOverflow

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddProductScreen(
    navController: NavController,
    viewModel: AddProductViewModel = viewModel(),
    productId: Long? = null
) {
    var productName by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("") }
    var selectedEmoji by remember { mutableStateOf("🎨") }
    var defaultPrice by remember { mutableStateOf("") }
    var makingCost by remember { mutableStateOf("") }
    
    var selectedColors by remember { mutableStateOf(setOf<String>()) }
    val colorStockMap = remember { mutableStateMapOf<String, Pair<String, String>>() }

    val editingProduct by viewModel.editingProduct.observeAsState()

    LaunchedEffect(productId) {
        if (productId != null) {
            viewModel.loadProduct(productId)
        }
    }

    val editingStocks by viewModel.editingStocks.observeAsState(emptyList())
    
    LaunchedEffect(editingProduct) {
        editingProduct?.let {
            productName = it.name
            selectedCategory = it.category
            selectedEmoji = it.iconEmoji
            defaultPrice = it.pricePerUnit.toString()
            makingCost = it.costPrice.toString()
        }
    }

    LaunchedEffect(editingStocks) {
        if (editingStocks.isNotEmpty()) {
            selectedColors = editingStocks.map { it.color }.toSet()
            editingStocks.forEach { stock ->
                colorStockMap[stock.color] = stock.currentStock.toString() to stock.minimumThreshold.toString()
            }
        }
    }

    val saveSuccess by viewModel.saveSuccess.observeAsState(false)
    val errorMessage by viewModel.errorMessage.observeAsState()
    val isLoading by viewModel.isLoading.observeAsState(false)
    var showEmojiDialog by remember { mutableStateOf(false) }
    var showColorPicker by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }

    val categories = listOf("Bag", "Keychain", "Wallet", "Bracelet", "Notebook", "Accessory", "Other")
    val emojis = listOf("👜", "🔑", "👛", "📿", "📓", "🧺", "🎀", "🧣", "🪡", "🏺", "🧸", "🎭", "🪬", "🧤", "🛍️")
    val presetColors = listOf("Red", "Blue", "Green", "Yellow", "Pink", "Orange", "Purple", "Brown", "Teal", "White", "Black")

    LaunchedEffect(saveSuccess) {
        if (saveSuccess) {
            navController.popBackStack()
        }
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { HastaKalaSnackbarHost(snackbarHostState) },
        containerColor = BackgroundLinen,
        topBar = {
            TopAppBar(
                title = { Text(if (productId != null) "Edit Item" else "Add New Item", style = Typography.titleLarge, color = Color.White) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = PrimaryTerracotta)
            )
        }
    ) { paddingValues ->
        if (isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = PrimaryTerracotta)
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
            // 2. EMOJI PICKER
            Spacer(modifier = Modifier.height(28.dp))
            Box(
                modifier = Modifier
                    .size(100.dp)
                    .clickable { showEmojiDialog = true },
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawCircle(
                        color = PrimaryTerracotta,
                        style = Stroke(
                            width = 1.5.dp.toPx(),
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 4f), 0f)
                        )
                    )
                }
                Box(
                    modifier = Modifier
                        .size(100.dp)
                        .clip(CircleShape)
                        .background(PrimaryTerracottaSurface),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = selectedEmoji, fontSize = 52.sp)
                }
            }
            Text(
                text = "Tap to pick a picture",
                fontSize = 13.sp,
                color = TextSecondary,
                modifier = Modifier.padding(top = 8.dp)
            )

            // 3. FORM CARD
            HastaKalaCard(
                modifier = Modifier
                    .padding(horizontal = 16.dp, vertical = 24.dp)
                    .fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    HastaKalaTextField(
                        value = productName,
                        onValueChange = { productName = it },
                        label = "Name e.g. Banana Fiber Bag"
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Text("Type of item", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                    Spacer(modifier = Modifier.height(8.dp))
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(categories) { category ->
                            val isSelected = selectedCategory == category
                            Surface(
                                modifier = Modifier
                                    .height(36.dp)
                                    .clickable { selectedCategory = category },
                                shape = RoundedCornerShape(50.dp),
                                color = if (isSelected) PrimaryTerracotta else ChipUnselectedBg,
                                shadowElevation = if (isSelected) 2.dp else 0.dp,
                                border = if (isSelected) null else BorderStroke(1.dp, DividerColor)
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier.padding(horizontal = 16.dp)
                                ) {
                                    Text(
                                        text = category,
                                        color = if (isSelected) Color.White else TextPrimary,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    HastaKalaTextField(
                        value = defaultPrice,
                        onValueChange = { if (it.isEmpty() || it.toDoubleOrNull() != null) defaultPrice = it },
                        label = "Selling price (₹)",
                        leadingIcon = { Text("₹", color = PrimaryTerracotta, fontWeight = FontWeight.Bold) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    HastaKalaTextField(
                        value = makingCost,
                        onValueChange = { if (it.isEmpty() || it.toDoubleOrNull() != null) makingCost = it },
                        label = "Making cost (₹)",
                        leadingIcon = { Text("₹", color = SecondarySage, fontWeight = FontWeight.Bold) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                    )

                    Spacer(modifier = Modifier.height(20.dp))
                    Text("Select Colors & Set Stock", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                    Spacer(modifier = Modifier.height(10.dp))
                    
                    // Color selection bubbles
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        items(presetColors) { colorName ->
                            val colorHex = ColorMapper.toColorInt(colorName)
                            val isSelected = selectedColors.contains(colorName)
                            
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(Color(colorHex))
                                    .border(
                                        width = if (isSelected) 3.dp else 1.dp,
                                        color = if (isSelected) PrimaryTerracotta else DividerColor,
                                        shape = CircleShape
                                    )
                                    .clickable {
                                        if (isSelected) selectedColors = selectedColors - colorName
                                        else {
                                            selectedColors = selectedColors + colorName
                                            if (!colorStockMap.containsKey(colorName)) {
                                                colorStockMap[colorName] = "0" to "5"
                                            }
                                        }
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                if (isSelected) {
                                    Icon(Icons.Default.Check, contentDescription = null, tint = if (colorName == "White") Color.Black else Color.White, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                        
                        item {
                            var showCustomPicker by remember { mutableStateOf(false) }
                            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.clickable { showCustomPicker = true }) {
                                Box(
                                    modifier = Modifier.size(40.dp).clip(CircleShape).background(Brush.sweepGradient(listOf(Color.Red, Color.Yellow, Color.Green, Color.Cyan, Color.Blue, Color.Magenta, Color.Red))).border(1.dp, DividerColor, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) { Icon(Icons.Default.Add, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp)) }
                            }
                            
                            if (showCustomPicker) {
                                CustomColorPickerDialog(
                                    onColorSelected = { hex: String ->
                                        selectedColors = selectedColors + hex
                                        if (!colorStockMap.containsKey(hex)) {
                                            colorStockMap[hex] = "0" to "5"
                                        }
                                        showCustomPicker = false
                                    },
                                    onDismiss = { showCustomPicker = false }
                                )
                            }
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    // Stock/Threshold inputs for selected colors
                    selectedColors.forEach { color ->
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Color Preview Circle
                            val mappedColor = Color(ColorMapper.toColorInt(color))
                            Box(
                                modifier = Modifier
                                    .size(24.dp)
                                    .clip(CircleShape)
                                    .background(mappedColor)
                                    .border(1.dp, DividerColor, CircleShape)
                            )
                            
                            Spacer(modifier = Modifier.width(12.dp))
                            
                            Text(
                                text = color,
                                style = Typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.width(80.dp)
                            )
                            
                            HastaKalaTextField(
                                value = colorStockMap[color]?.first ?: "0",
                                onValueChange = { val pair = colorStockMap[color] ?: ("0" to "5"); colorStockMap[color] = it to pair.second },
                                label = "Stock",
                                modifier = Modifier.weight(1f),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                            )
                            
                            HastaKalaTextField(
                                value = colorStockMap[color]?.second ?: "5",
                                onValueChange = { val pair = colorStockMap[color] ?: ("0" to "5"); colorStockMap[color] = pair.first to it },
                                label = "Min Alert",
                                modifier = Modifier.weight(1f),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                            )
                            
                            IconButton(
                                onClick = { 
                                    selectedColors = selectedColors - color
                                    colorStockMap.remove(color)
                                },
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(Icons.Default.Delete, contentDescription = "Remove", tint = AlertBrick, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }

            // 4. SAVE BUTTON
            Column(
                modifier = Modifier
                    .padding(horizontal = 16.dp)
                    .padding(top = 24.dp, bottom = 90.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                HastaKalaButton(
                    text = if (productId != null) "UPDATE ITEM ✅" else "ADD THIS ITEM ✅",
                    onClick = {
                        val colorStocks = selectedColors.map { color ->
                            val pair = colorStockMap[color] ?: ("0" to "5")
                            ColorStock(color, pair.first.toIntOrNull() ?: 0, pair.second.toIntOrNull() ?: 5)
                        }
                        viewModel.saveProduct(productName, selectedCategory, defaultPrice, makingCost, selectedEmoji, colorStocks)
                    }
                )

                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Each color will have its own stock tracking",
                    fontSize = 12.sp,
                    color = TextSecondary,
                    textAlign = TextAlign.Center
                )

                errorMessage?.let {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(it, color = AlertBrick, fontSize = 14.sp)
                }
            }
            }
        }
    }

    if (showEmojiDialog) {
        AlertDialog(
            onDismissRequest = { showEmojiDialog = false },
            title = { Text("Choose an Emoji", fontSize = 18.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth()) },
            text = {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(5),
                    modifier = Modifier.height(240.dp),
                    contentPadding = PaddingValues(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(emojis) { emoji ->
                        Box(
                            modifier = Modifier
                                .size(52.dp)
                                .clip(CircleShape)
                                .background(PrimaryTerracottaSurface)
                                .border(if (selectedEmoji == emoji) 2.dp else 0.dp, PrimaryTerracotta, CircleShape)
                                .clickable {
                                    selectedEmoji = emoji
                                    showEmojiDialog = false
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(emoji, fontSize = 28.sp)
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { showEmojiDialog = false }) {
                    Text("Cancel")
                }
            },
            shape = RoundedCornerShape(16.dp),
            containerColor = Color.White
        )
    }
}
