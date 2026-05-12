package com.hastakala.shop.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.hastakala.shop.ui.theme.*
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight

@Composable
fun HastaKalaBottomNav(selectedIndex: Int, onItemSelected: (Int) -> Unit) {
    data class NavItem(
        val title: String, 
        val filledIcon: androidx.compose.ui.graphics.vector.ImageVector, 
        val outlinedIcon: androidx.compose.ui.graphics.vector.ImageVector
    )
    
    val items = listOf(
        NavItem("Home", Icons.Filled.Home, Icons.Outlined.Home),
        NavItem("Earnings", Icons.Filled.ShowChart, Icons.Outlined.ShowChart),
        NavItem("Bestseller", Icons.Filled.Star, Icons.Outlined.StarBorder),
        NavItem("Alerts", Icons.Filled.Notifications, Icons.Outlined.Notifications),
        NavItem("Profile", Icons.Filled.Person, Icons.Outlined.Person)
    )

    Surface(
        color = BackgroundLinen.copy(alpha = 0.85f), // Glassmorphic base
        tonalElevation = 8.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        NavigationBar(
            containerColor = Color.Transparent, // Let Surface handle color
            contentColor = PrimaryTerracotta,
            modifier = Modifier.height(80.dp)
        ) {
            items.forEachIndexed { index, item ->
                val selected = selectedIndex == index
                NavigationBarItem(
                    icon = { 
                        Icon(
                            imageVector = if (selected) item.filledIcon else item.outlinedIcon, 
                            contentDescription = item.title,
                            modifier = Modifier.graphicsLayer {
                                scaleX = if (selected) 1.1f else 1f
                                scaleY = if (selected) 1.1f else 1f
                            }
                        ) 
                    },
                    label = { 
                        Text(
                            text = item.title,
                            style = Typography.labelSmall,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                        ) 
                    },
                    selected = selected,
                    onClick = { onItemSelected(index) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = PrimaryTerracotta,
                        selectedTextColor = PrimaryTerracotta,
                        indicatorColor = PrimaryTerracottaSurface,
                        unselectedIconColor = TextSecondary,
                        unselectedTextColor = TextSecondary
                    )
                )
            }
        }
    }
}
