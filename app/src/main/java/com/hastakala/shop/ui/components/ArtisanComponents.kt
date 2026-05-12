package com.hastakala.shop.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hastakala.shop.R
import com.hastakala.shop.utils.CategoryIconMapper
import com.hastakala.shop.utils.ColorMapper

// ─── Color Swatch Chip ────────────────────────────────────────────────────

@Composable
fun ColorSwatchChip(
    colorName: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colorInt = ColorMapper.toColorInt(colorName)
    val color    = Color(colorInt)
    val outline  = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(44.dp)
            .clip(CircleShape)
            .background(color)
            .border(3.dp, outline, CircleShape)
            .clickable(onClick = onClick)
    ) {
        if (isSelected) {
            // Checkmark overlay
            val checkColor = if (colorInt and 0xFFFFFF < 0x888888) Color.White else Color.Black
            Icon(
                painter = painterResource(R.drawable.ic_check),
                contentDescription = "Selected",
                tint = checkColor,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

// ─── Product Category Icon ─────────────────────────────────────────────────

@Composable
fun CategoryIcon(
    category: String,
    emoji: String,
    modifier: Modifier = Modifier,
    tint: Color = MaterialTheme.colorScheme.primary
) {
    val iconRes = CategoryIconMapper.getIcon(category)
    if (iconRes != null) {
        Icon(
            painter = painterResource(iconRes),
            contentDescription = category,
            tint = tint,
            modifier = modifier
        )
    } else {
        // Fallback: display emoji as text
        Text(
            text = emoji,
            fontSize = 28.sp,
            modifier = modifier
        )
    }
}

// ─── Artisan Summary Card ─────────────────────────────────────────────────

@Composable
fun SummaryCard(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.surfaceContainerLowest,
    contentColor: Color = MaterialTheme.colorScheme.onSurface,
    icon: @Composable (() -> Unit)? = null
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            if (icon != null) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    icon()
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text  = label,
                        style = MaterialTheme.typography.labelLarge.copy(color = contentColor.copy(alpha = 0.7f))
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
            } else {
                Text(
                    text  = label,
                    style = MaterialTheme.typography.labelLarge.copy(color = contentColor.copy(alpha = 0.7f))
                )
                Spacer(modifier = Modifier.height(4.dp))
            }
            Text(
                text  = value,
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = contentColor
                )
            )
        }
    }
}

// ─── Section Header ────────────────────────────────────────────────────────

@Composable
fun SectionHeader(title: String, modifier: Modifier = Modifier) {
    Text(
        text     = title,
        style    = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
        color    = MaterialTheme.colorScheme.onSurface,
        modifier = modifier.padding(vertical = 8.dp)
    )
}

// ─── Period Filter Chips ───────────────────────────────────────────────────

@Composable
fun <T> PeriodFilterRow(
    options: List<Pair<T, String>>,
    selected: T,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = modifier
    ) {
        options.forEach { (value, label) ->
            FilterChip(
                selected = selected == value,
                onClick  = { onSelect(value) },
                label    = { Text(label, style = MaterialTheme.typography.labelLarge) },
                colors   = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                    selectedLabelColor     = MaterialTheme.colorScheme.onPrimaryContainer,
                )
            )
        }
    }
}

// ─── Empty State ───────────────────────────────────────────────────────────

@Composable
fun EmptyState(message: String, modifier: Modifier = Modifier) {
    Box(contentAlignment = Alignment.Center, modifier = modifier.fillMaxSize()) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                painter = painterResource(R.drawable.ic_chart),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.outline,
                modifier = Modifier.size(64.dp)
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text  = message,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
        }
    }
}
