package com.hastakala.shop.ui.productmanagement

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.hastakala.shop.data.local.entity.Product
import com.hastakala.shop.ui.theme.*
import com.hastakala.shop.ui.components.HastaKalaCard

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductManagementScreen(
    navController: NavController,
    viewModel: ProductManagementViewModel = viewModel()
) {
    val products by viewModel.allProducts.observeAsState(emptyList())
    var productToDelete by remember { mutableStateOf<Product?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Manage Items", style = screenTitle) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = PrimaryTerracotta)
            )
        },
        containerColor = BackgroundLinen
    ) { paddingValues ->
        Box(modifier = Modifier.fillMaxSize().padding(paddingValues)) {
            if (products.isEmpty()) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("No products found.", color = TextSecondary)
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = { navController.navigate("add_product") },
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryTerracotta)
                    ) {
                        Text("Add Your First Item")
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(products) { product ->
                        ProductItem(
                            product = product,
                            onEdit = { navController.navigate("add_product?productId=${product.id}") },
                            onDelete = { productToDelete = product }
                        )
                    }
                }
            }
        }

        if (productToDelete != null) {
            AlertDialog(
                onDismissRequest = { productToDelete = null },
                title = { Text("Delete Product?") },
                text = { Text("Are you sure you want to delete '${productToDelete?.name}'? This will also remove all its stock records. This action cannot be undone.") },
                confirmButton = {
                    Button(
                        onClick = {
                            productToDelete?.let { viewModel.deleteProduct(it) }
                            productToDelete = null
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = AlertBrick)
                    ) {
                        Text("DELETE")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { productToDelete = null }) {
                        Text("CANCEL")
                    }
                }
            )
        }
    }
}

@Composable
fun ProductItem(
    product: Product,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    HastaKalaCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Icon
            Surface(
                modifier = Modifier.size(50.dp),
                shape = androidx.compose.foundation.shape.CircleShape,
                color = PrimaryTerracottaSurface
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(product.iconEmoji.ifBlank { "🎨" }, fontSize = 24.sp)
                }
            }
            
            Spacer(modifier = Modifier.width(16.dp))
            
            Column(modifier = Modifier.weight(1f)) {
                Text(product.name, style = Typography.bodyLarge, fontWeight = FontWeight.Bold)
                Text(product.category, style = Typography.bodySmall, color = TextSecondary)
                Text("₹${product.pricePerUnit}", style = Typography.bodyMedium, color = PrimaryTerracotta, fontWeight = FontWeight.SemiBold)
            }
            
            Row {
                IconButton(onClick = onEdit) {
                    Icon(Icons.Default.Edit, contentDescription = "Edit", tint = PrimaryGreen)
                }
                IconButton(onClick = onDelete) {
                    Icon(Icons.Default.Delete, contentDescription = "Delete", tint = AlertBrick)
                }
            }
        }
    }
}
