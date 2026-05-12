package com.hastakala.shop.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.hastakala.shop.R
import androidx.compose.ui.text.googlefonts.GoogleFont
import androidx.compose.ui.text.googlefonts.Font
import androidx.compose.ui.graphics.Color

val provider = GoogleFont.Provider(
    "com.google.android.gms.fonts",
    "com.google.android.gms",
    R.array.com_google_android_gms_fonts_certs
)

val playfairName = GoogleFont("Playfair Display")
val outfitName = GoogleFont("Outfit")

val PlayfairDisplay = FontFamily(
    Font(googleFont = playfairName, fontProvider = provider, weight = FontWeight.Normal),
    Font(googleFont = playfairName, fontProvider = provider, weight = FontWeight.Medium),
    Font(googleFont = playfairName, fontProvider = provider, weight = FontWeight.SemiBold),
    Font(googleFont = playfairName, fontProvider = provider, weight = FontWeight.Bold)
)

val Outfit = FontFamily(
    Font(googleFont = outfitName, fontProvider = provider, weight = FontWeight.Normal),
    Font(googleFont = outfitName, fontProvider = provider, weight = FontWeight.Medium),
    Font(googleFont = outfitName, fontProvider = provider, weight = FontWeight.SemiBold),
    Font(googleFont = outfitName, fontProvider = provider, weight = FontWeight.Bold)
)

val Typography = Typography(
    displayLarge = TextStyle(
        fontFamily = PlayfairDisplay,
        fontWeight = FontWeight.Bold,
        fontSize = 32.sp,
        letterSpacing = 0.sp
    ),
    headlineMedium = TextStyle(
        fontFamily = PlayfairDisplay,
        fontWeight = FontWeight.Bold,
        fontSize = 24.sp,
        letterSpacing = 0.sp
    ),
    titleLarge = TextStyle(
        fontFamily = PlayfairDisplay,
        fontWeight = FontWeight.SemiBold,
        fontSize = 22.sp,
        letterSpacing = 0.sp
    ),
    titleMedium = TextStyle(
        fontFamily = PlayfairDisplay,
        fontWeight = FontWeight.Medium,
        fontSize = 20.sp,
        letterSpacing = 0.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = Outfit,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        letterSpacing = 0.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = Outfit,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        letterSpacing = 0.sp
    ),
    labelLarge = TextStyle(
        fontFamily = Outfit,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        letterSpacing = 0.sp
    ),
    labelSmall = TextStyle(
        fontFamily = Outfit,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        letterSpacing = 0.sp
    )
)

// Legacy / Custom Mappings
val screenTitle = TextStyle(
    fontFamily = PlayfairDisplay,
    fontWeight = FontWeight.Bold,
    fontSize = 24.sp,
    color = Color.White
)

val sectionTitle = TextStyle(
    fontFamily = PlayfairDisplay,
    fontWeight = FontWeight.Bold,
    fontSize = 20.sp,
    color = TextPrimary
)

val cardTitle = TextStyle(
    fontFamily = Outfit,
    fontWeight = FontWeight.SemiBold,
    fontSize = 17.sp,
    color = TextPrimary
)

val cardSubtitle = TextStyle(
    fontFamily = Outfit,
    fontWeight = FontWeight.Normal,
    fontSize = 13.sp,
    color = TextSecondary
)

val bodyText = TextStyle(
    fontFamily = Outfit,
    fontWeight = FontWeight.Normal,
    fontSize = 15.sp,
    color = TextPrimary
)

val captionText = TextStyle(
    fontFamily = Outfit,
    fontWeight = FontWeight.Normal,
    fontSize = 12.sp,
    color = TextSecondary
)

val amountLarge = TextStyle(
    fontFamily = Outfit,
    fontWeight = FontWeight.Bold,
    fontSize = 30.sp
)

val amountMedium = TextStyle(
    fontFamily = Outfit,
    fontWeight = FontWeight.Bold,
    fontSize = 22.sp
)

val chipText = TextStyle(
    fontFamily = Outfit,
    fontWeight = FontWeight.Medium,
    fontSize = 13.sp
)

val buttonText = TextStyle(
    fontFamily = Outfit,
    fontWeight = FontWeight.Bold,
    fontSize = 16.sp
)
