package com.app.presentation.ui

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.*
import androidx.compose.runtime.*
import com.app.presentation.viewmodel.DateFilter
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.app.R
import com.app.domain.model.AutonomousActionProposal
import com.app.presentation.ui.theme.*

/**
 * Width-aware Frosted Glass Shimmer Effect.
 * Adapts sweep width to actual component bounds and respects reduced-motion settings.
 */
fun Modifier.shimmer(): Modifier = composed {
    val reducedMotion = isReducedMotionEnabled()
    val isDark = LocalIsDarkTheme.current
    val base = if (isDark) Color.White.copy(alpha = 0.05f) else Color(0xFF0F172A).copy(alpha = 0.05f)
    val peak = if (isDark) Color.White.copy(alpha = 0.14f) else Color.White.copy(alpha = 0.72f)

    if (reducedMotion) {
        background(base)
    } else {
        val transition = rememberInfiniteTransition(label = "shimmer_transition")
        val phase by transition.animateFloat(
            initialValue = -0.6f,
            targetValue = 1.6f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1350, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "shimmer_phase"
        )

        drawWithCache {
            val w = size.width.coerceAtLeast(1f)
            val h = size.height.coerceAtLeast(1f)
            val band = w * 0.45f
            onDrawBehind {
                val startX = phase * w - band
                drawRect(
                    brush = Brush.linearGradient(
                        colors = listOf(base, peak, base),
                        start = Offset(startX, 0f),
                        end = Offset(startX + band, h * 0.35f)
                    )
                )
            }
        }
    }
}

@Composable
fun SkeletonCard(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .liquidGlass(
                tier = GlassTier.Recessed,
                shape = RoundedCornerShape(BudgiRadius.Medium),
                shadowEnabled = false
            )
            .padding(BudgiSpace.SM),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(BudgiSpace.SM)
    ) {
        Box(
            modifier = Modifier
                .size(BudgiSpace.XL)
                .clip(RoundedCornerShape(BudgiRadius.Small))
                .shimmer()
        )
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(BudgiSpace.XS)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.58f)
                    .height(14.dp)
                    .clip(RoundedCornerShape(BudgiRadius.Small))
                    .shimmer()
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.36f)
                    .height(10.dp)
                    .clip(RoundedCornerShape(BudgiRadius.Small))
                    .shimmer()
            )
        }
        Box(
            modifier = Modifier
                .width(56.dp)
                .height(14.dp)
                .clip(RoundedCornerShape(BudgiRadius.Small))
                .shimmer()
        )
    }
}

@Composable
fun SkeletonList(count: Int = 3, modifier: Modifier = Modifier) {
    Column(verticalArrangement = Arrangement.spacedBy(BudgiSpace.XS), modifier = modifier) {
        repeat(count) {
            SkeletonCard()
        }
    }
}

fun getCategoryIcon(category: String): ImageVector {
    val normalized = category.lowercase()
    return when {
        normalized.contains("food") || normalized.contains("dining") || normalized.contains("restaurant") || 
        normalized.contains("swiggy") || normalized.contains("zomato") || normalized.contains("cafe") || 
        normalized.contains("coffee") || normalized.contains("eats") || normalized.contains("burger") || 
        normalized.contains("pizza") || normalized.contains("bakery") || normalized.contains("snack") -> Icons.Default.Restaurant

        normalized.contains("vegetable") || normalized.contains("mandi") || normalized.contains("sabzi") || 
        normalized.contains("sabji") || normalized.contains("fruits") -> Icons.Default.Eco

        normalized.contains("dairy") || normalized.contains("milk") || normalized.contains("doodh") -> Icons.Default.LocalDrink

        normalized.contains("grocery") || normalized.contains("groceries") || normalized.contains("blinkit") || 
        normalized.contains("zepto") || normalized.contains("instamart") || normalized.contains("bigbasket") || 
        normalized.contains("dmart") || normalized.contains("supermarket") || normalized.contains("kirana") -> Icons.Default.LocalGroceryStore

        normalized.contains("travel") || normalized.contains("transport") || normalized.contains("cab") || 
        normalized.contains("uber") || normalized.contains("ola") || normalized.contains("rapido") || 
        normalized.contains("metro") || normalized.contains("fuel") || normalized.contains("petrol") || 
        normalized.contains("diesel") || normalized.contains("auto") || normalized.contains("taxi") -> Icons.Default.DirectionsCar

        normalized.contains("flight") || normalized.contains("airline") || normalized.contains("indigo") || 
        normalized.contains("air india") || normalized.contains("makemytrip") || normalized.contains("hotel") || 
        normalized.contains("trip") || normalized.contains("vacation") || normalized.contains("tour") -> Icons.Default.Flight

        normalized.contains("shopping") || normalized.contains("amazon") || normalized.contains("flipkart") || 
        normalized.contains("myntra") || normalized.contains("ajio") || normalized.contains("clothing") || 
        normalized.contains("fashion") || normalized.contains("mall") || normalized.contains("store") -> Icons.Default.ShoppingBag

        normalized.contains("utilities") || normalized.contains("bill") || normalized.contains("recharge") || 
        normalized.contains("electricity") || normalized.contains("bolt") || normalized.contains("power") || 
        normalized.contains("bescom") || normalized.contains("water") || normalized.contains("gas") || 
        normalized.contains("broadband") || normalized.contains("wifi") || normalized.contains("airtel") || 
        normalized.contains("jio") -> Icons.Default.Bolt

        normalized.contains("home") || normalized.contains("house") || normalized.contains("rent") ||
        normalized.contains("flat") || normalized.contains("maintenance") || normalized.contains("apartment") -> Icons.Default.Home

        normalized.contains("health") || normalized.contains("medical") || normalized.contains("hospital") || 
        normalized.contains("pharmacy") || normalized.contains("apollo") || normalized.contains("1mg") || 
        normalized.contains("pharmeasy") || normalized.contains("doctor") || normalized.contains("clinic") -> Icons.Default.MedicalServices

        normalized.contains("fitness") || normalized.contains("gym") || normalized.contains("workout") || 
        normalized.contains("cult") || normalized.contains("sports") || normalized.contains("yoga") -> Icons.Default.FitnessCenter

        normalized.contains("gaming") || normalized.contains("game") || normalized.contains("steam") ||
        normalized.contains("playstation") || normalized.contains("xbox") -> Icons.Default.SportsEsports

        normalized.contains("entertainment") || normalized.contains("movie") || normalized.contains("netflix") || 
        normalized.contains("hotstar") || normalized.contains("prime") || normalized.contains("spotify") || 
        normalized.contains("pvr") || normalized.contains("inox") || normalized.contains("bookmyshow") ||
        normalized.contains("music") -> Icons.Default.Movie

        normalized.contains("education") || normalized.contains("course") || normalized.contains("udemy") || 
        normalized.contains("coursera") || normalized.contains("books") || normalized.contains("school") || 
        normalized.contains("college") || normalized.contains("tuition") || normalized.contains("exam") -> Icons.Default.School

        normalized.contains("investment") || normalized.contains("stocks") || normalized.contains("mutual fund") || 
        normalized.contains("groww") || normalized.contains("zerodha") || normalized.contains("sip") || 
        normalized.contains("crypto") || normalized.contains("gold") || normalized.contains("share") -> Icons.AutoMirrored.Filled.TrendingUp

        normalized.contains("salary") || normalized.contains("income") || normalized.contains("deposit") || 
        normalized.contains("dividend") || normalized.contains("cashback") || normalized.contains("refund") ||
        normalized.contains("bonus") -> Icons.Default.Payments

        normalized.contains("transfer") || normalized.contains("upi") || normalized.contains("sent") || 
        normalized.contains("received") || normalized.contains("p2p") || normalized.contains("gpay") || 
        normalized.contains("phonepe") || normalized.contains("paytm") -> Icons.Default.SwapHoriz

        normalized.contains("salon") || normalized.contains("beauty") || normalized.contains("spa") ||
        normalized.contains("grooming") || normalized.contains("haircut") || normalized.contains("barber") -> Icons.Default.Spa

        normalized.contains("domestic") || normalized.contains("maid") || normalized.contains("bai") || 
        normalized.contains("cook") || normalized.contains("laundry") || normalized.contains("dhobi") || 
        normalized.contains("wages") || normalized.contains("cleaner") -> Icons.Default.Handyman

        normalized.contains("pooja") || normalized.contains("puja") || normalized.contains("temple") || 
        normalized.contains("mandir") || normalized.contains("devotion") -> Icons.Default.VolunteerActivism

        normalized.contains("pet") || normalized.contains("vet") || normalized.contains("dog") ||
        normalized.contains("cat") -> Icons.Default.Pets

        normalized.contains("gift") || normalized.contains("donation") || normalized.contains("charity") ||
        normalized.contains("present") -> Icons.Default.CardGiftcard

        normalized.contains("bank") || normalized.contains("atm") || normalized.contains("interest") || 
        normalized.contains("penalty") || normalized.contains("fee") || normalized.contains("charges") ||
        normalized.contains("tax") || normalized.contains("gst") -> Icons.Default.AccountBalance

        else -> {
            val hash = kotlin.math.abs(category.trim().lowercase().hashCode())
            val fallbackIcons = listOf(
                Icons.Default.Category,
                Icons.Default.LocalOffer,
                Icons.Default.Stars,
                Icons.Default.BookmarkBorder,
                Icons.Default.TrackChanges
            )
            fallbackIcons[hash % fallbackIcons.size]
        }
    }
}

fun getCategoryColor(category: String): Color {
    val normalized = category.lowercase().trim()
    return when {
        normalized.contains("food") || normalized.contains("dining") || normalized.contains("swiggy") || 
        normalized.contains("zomato") || normalized.contains("restaurant") || normalized.contains("cafe") || 
        normalized.contains("pizza") || normalized.contains("burger") || normalized.contains("bakery") -> CategoryColors.Food

        normalized.contains("vegetable") || normalized.contains("mandi") || normalized.contains("sabzi") ||
        normalized.contains("sabji") || normalized.contains("fruits") -> CategoryColors.Vegetables

        normalized.contains("dairy") || normalized.contains("milk") || normalized.contains("doodh") -> CategoryColors.Dairy

        normalized.contains("grocery") || normalized.contains("groceries") || normalized.contains("blinkit") || 
        normalized.contains("zepto") || normalized.contains("instamart") || normalized.contains("bigbasket") || 
        normalized.contains("dmart") || normalized.contains("supermarket") || normalized.contains("kirana") -> CategoryColors.Groceries

        normalized.contains("transport") || normalized.contains("travel") || normalized.contains("cab") || 
        normalized.contains("uber") || normalized.contains("ola") || normalized.contains("rapido") || 
        normalized.contains("metro") || normalized.contains("fuel") || normalized.contains("petrol") || 
        normalized.contains("diesel") || normalized.contains("auto") -> CategoryColors.Transport

        normalized.contains("flight") || normalized.contains("hotel") || normalized.contains("trip") || 
        normalized.contains("airline") || normalized.contains("vacation") || normalized.contains("tour") -> CategoryColors.Flight

        normalized.contains("shopping") || normalized.contains("amazon") || normalized.contains("flipkart") || 
        normalized.contains("myntra") || normalized.contains("ajio") || normalized.contains("clothing") || 
        normalized.contains("fashion") -> CategoryColors.Shopping

        normalized.contains("entertainment") || normalized.contains("movie") || normalized.contains("netflix") || 
        normalized.contains("spotify") || normalized.contains("hotstar") || normalized.contains("prime") ||
        normalized.contains("music") -> CategoryColors.Entertainment

        normalized.contains("gaming") || normalized.contains("game") || normalized.contains("steam") ||
        normalized.contains("playstation") -> CategoryColors.Gaming

        normalized.contains("bill") || normalized.contains("utilities") || normalized.contains("recharge") || 
        normalized.contains("electricity") || normalized.contains("broadband") || normalized.contains("wifi") || 
        normalized.contains("water") || normalized.contains("gas") -> CategoryColors.Bills

        normalized.contains("home") || normalized.contains("house") || normalized.contains("rent") ||
        normalized.contains("flat") || normalized.contains("maintenance") -> CategoryColors.Housing

        normalized.contains("health") || normalized.contains("medical") || normalized.contains("pharmacy") || 
        normalized.contains("hospital") || normalized.contains("doctor") || normalized.contains("clinic") -> CategoryColors.Health

        normalized.contains("fitness") || normalized.contains("gym") || normalized.contains("workout") || 
        normalized.contains("cult") || normalized.contains("sports") -> CategoryColors.Fitness

        normalized.contains("education") || normalized.contains("school") || normalized.contains("course") || 
        normalized.contains("college") || normalized.contains("books") || normalized.contains("tuition") -> CategoryColors.Education

        normalized.contains("investment") || normalized.contains("stock") || normalized.contains("mutual fund") || 
        normalized.contains("groww") || normalized.contains("zerodha") || normalized.contains("crypto") || 
        normalized.contains("gold") -> CategoryColors.Investments

        normalized.contains("salary") || normalized.contains("income") || normalized.contains("deposit") || 
        normalized.contains("bonus") || normalized.contains("dividend") || normalized.contains("cashback") -> CategoryColors.Salary

        normalized.contains("transfer") || normalized.contains("upi") || normalized.contains("sent") || 
        normalized.contains("received") || normalized.contains("gpay") || normalized.contains("phonepe") -> CategoryColors.Transfer

        normalized.contains("salon") || normalized.contains("beauty") || normalized.contains("spa") ||
        normalized.contains("grooming") -> CategoryColors.PersonalCare

        normalized.contains("domestic") || normalized.contains("maid") || normalized.contains("bai") ||
        normalized.contains("cook") || normalized.contains("laundry") || normalized.contains("dhobi") ||
        normalized.contains("wages") -> CategoryColors.DomesticStaff

        normalized.contains("pooja") || normalized.contains("puja") || normalized.contains("temple") ||
        normalized.contains("mandir") || normalized.contains("devotion") -> CategoryColors.Devotion

        normalized.contains("pet") || normalized.contains("vet") || normalized.contains("dog") ||
        normalized.contains("cat") -> CategoryColors.Pets

        normalized.contains("subscription") || normalized.contains("membership") || normalized.contains("recurring") -> CategoryColors.Subscriptions

        else -> {
            val dynamicPalette = listOf(
                Color(0xFF5E72E4), // BudGi Slate Blue
                Color(0xFF38A169), // Calm Sage Green
                Color(0xFFE07A5F), // Calm Terracotta
                Color(0xFF4A90E2), // Slate Sky Blue
                Color(0xFF0284C7), // BudGi Calm Sky
                Color(0xFFD97706), // Warm Ochre Amber
                Color(0xFF2A9D8F), // Calming Seafoam Teal
                Color(0xFFD95D74), // Soft Dusty Rose
                Color(0xFF3A9AB7), // Tranquil Cyan
                Color(0xFF5C768D), // Subtle Steel Slate
                Color(0xFF0D9488), // Tranquil Deep Teal
                Color(0xFF2563EB)  // Crisp Slate Cobalt
            )
            val hash = kotlin.math.abs(category.trim().lowercase().hashCode())
            dynamicPalette[hash % dynamicPalette.size]
        }
    }
}

fun getCategoryEmoji(category: String): String {
    val normalized = category.lowercase().trim()
    return when {
        normalized.contains("food") || normalized.contains("dining") || normalized.contains("swiggy") || normalized.contains("zomato") || normalized.contains("restaurant") -> "🍕"
        normalized.contains("vegetable") || normalized.contains("mandi") || normalized.contains("sabzi") || normalized.contains("sabji") -> "🥦"
        normalized.contains("dairy") || normalized.contains("milk") || normalized.contains("doodh") -> "🥛"
        normalized.contains("grocery") || normalized.contains("groceries") || normalized.contains("blinkit") || normalized.contains("zepto") -> "🛒"
        normalized.contains("flight") || normalized.contains("air") || normalized.contains("trip") || normalized.contains("hotel") -> "✈️"
        normalized.contains("transport") || normalized.contains("cab") || normalized.contains("uber") || normalized.contains("ola") || normalized.contains("fuel") -> "🚗"
        normalized.contains("shopping") || normalized.contains("amazon") || normalized.contains("flipkart") || normalized.contains("myntra") -> "🛍️"
        normalized.contains("entertainment") || normalized.contains("movie") || normalized.contains("netflix") || normalized.contains("cinema") -> "🍿"
        normalized.contains("gaming") || normalized.contains("game") -> "🎮"
        normalized.contains("bill") || normalized.contains("electricity") || normalized.contains("recharge") || normalized.contains("wifi") -> "⚡"
        normalized.contains("home") || normalized.contains("rent") || normalized.contains("house") -> "🏡"
        normalized.contains("health") || normalized.contains("medical") || normalized.contains("pharmacy") || normalized.contains("doctor") -> "💊"
        normalized.contains("fitness") || normalized.contains("gym") || normalized.contains("workout") -> "💪"
        normalized.contains("education") || normalized.contains("school") || normalized.contains("course") || normalized.contains("college") -> "🎓"
        normalized.contains("investment") || normalized.contains("stock") || normalized.contains("mutual fund") || normalized.contains("crypto") -> "📈"
        normalized.contains("salary") || normalized.contains("income") || normalized.contains("bonus") -> "💰"
        normalized.contains("transfer") || normalized.contains("upi") || normalized.contains("sent") || normalized.contains("received") -> "🔄"
        normalized.contains("salon") || normalized.contains("beauty") || normalized.contains("spa") || normalized.contains("grooming") || normalized.contains("barber") -> "✂️"
        normalized.contains("domestic") || normalized.contains("maid") || normalized.contains("cook") || normalized.contains("laundry") || normalized.contains("dhobi") -> "🧹"
        normalized.contains("pooja") || normalized.contains("puja") || normalized.contains("temple") || normalized.contains("mandir") || normalized.contains("devotion") -> "🪔"
        normalized.contains("pet") || normalized.contains("vet") -> "🐾"
        normalized.contains("subscription") -> "🔁"
        normalized.contains("gift") || normalized.contains("donation") -> "🎁"
        normalized.contains("bank") || normalized.contains("atm") || normalized.contains("tax") -> "🏦"
        else -> "🏷️"
    }
}

/**
 * Minimal Sleek Category Avatar / Badge
 * BudGi signature category badge: subtle 12% tint background, hairline border, clean tactile interaction.
 */
@Composable
fun CategoryBadgeIcon(
    category: String,
    modifier: Modifier = Modifier,
    size: androidx.compose.ui.unit.Dp = BudgiSpace.XL,
    iconSize: androidx.compose.ui.unit.Dp = 20.dp,
    shape: androidx.compose.ui.graphics.Shape = RoundedCornerShape(BudgiRadius.Small)
) {
    val catColor = getCategoryColor(category)
    val icon = getCategoryIcon(category)

    Box(
        modifier = modifier
            .size(size)
            .liquidGlass(
                tier = GlassTier.Recessed,
                shape = shape,
                accentTint = catColor,
                shadowEnabled = false
            )
            .background(catColor.copy(alpha = 0.12f), shape),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = category,
            tint = catColor,
            modifier = Modifier.size(iconSize)
        )
    }
}

/**
 * Minimal Sleek Category Pill
 * Compact rounded pill badge with micro-icon and subtle category tint (12.sp Caption floor).
 */
@Composable
fun CategoryPill(
    category: String,
    modifier: Modifier = Modifier,
    isSelected: Boolean = false,
    onClick: (() -> Unit)? = null
) {
    val catColor = getCategoryColor(category)
    val icon = getCategoryIcon(category)
    val textColor = if (isSelected) catColor else MaterialTheme.colorScheme.onSurfaceVariant

    Row(
        modifier = modifier
            .liquidGlass(
                tier = if (isSelected) GlassTier.Elevated else GlassTier.Recessed,
                shape = CircleShape,
                accentTint = if (isSelected) catColor else null,
                shadowEnabled = false
            )
            .then(if (onClick != null) Modifier.clickable { onClick() } else Modifier)
            .padding(horizontal = BudgiSpace.XS + BudgiSpace.Micro, vertical = BudgiSpace.Micro),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(BudgiSpace.Micro)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (isSelected) catColor else textColor,
            modifier = Modifier.size(14.dp)
        )
        Text(
            text = category,
            style = if (isSelected) BudgiType.CaptionStrong else BudgiType.Caption,
            color = textColor,
            maxLines = 1
        )
    }
}

// ── App Background ─────────────────────────────────────────────

/**
 * Transparent pass-through container so child screens inherit the single root
 * [BudgiAmbientCanvas] lighting engine rendered by [FinanceAppRoot].
 */
@Composable
fun WalletoBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    CompositionLocalProvider(LocalContentColor provides MaterialTheme.colorScheme.onBackground) {
        Box(
            modifier = modifier.fillMaxSize(),
            content = content
        )
    }
}

// ── Frosted Layered Liquid Glass Card Modifier ───────────────────

/**
 * Delegates directly to [Modifier.liquidGlass] so every legacy call site
 * automatically inherits the 4-tier frosted optical glass system.
 */
fun Modifier.glassCard(
    cornerRadius: androidx.compose.ui.unit.Dp = Dimens.cardCornerRadius,
    @Suppress("UNUSED_PARAMETER") borderAlpha: Float = 0.14f
): Modifier = liquidGlass(
    tier = GlassTier.Base,
    shape = RoundedCornerShape(cornerRadius)
)

@Composable
fun LiquidProgressIndicator(
    progress: Float,
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.primary,
    trackColor: Color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
) {
    Box(
        modifier = modifier
            .clip(CircleShape)
            .background(trackColor)
    ) {
        val animatedProgress by animateFloatAsState(
            targetValue = progress.coerceIn(0f, 1f),
            animationSpec = tween(durationMillis = 500),
            label = "progress_anim"
        )

        Box(
            modifier = Modifier
                .fillMaxHeight()
                .fillMaxWidth(animatedProgress)
                .background(color, shape = CircleShape)
        )
    }
}

// ── BudGi Logo ───────────────────────────────────────────────────

@Composable
fun BudGiLogo(
    modifier: Modifier = Modifier,
    iconSize: androidx.compose.ui.unit.Dp = 40.dp,
    showText: Boolean = true
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Image(
            painter = painterResource(id = R.drawable.budgi_logo),
            contentDescription = "BudGi Logo",
            modifier = Modifier
                .size(iconSize)
                .clip(CircleShape)
        )
        if (showText) {
            Text(
                text = "BudGi",
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontFamily = com.app.presentation.ui.theme.BillabongFont,
                    fontWeight = FontWeight.Normal,
                    fontSize = (iconSize.value * 0.72f).coerceAtLeast(22f).sp,
                    letterSpacing = 0.6.sp,
                    color = MaterialTheme.colorScheme.onBackground
                )
            )
        }
    }
}

// ── EMV Chip & Contactless logo for realistic physical card feel ─────

@Composable
fun CardChip() {
    Box(
        modifier = Modifier
            .size(width = 38.dp, height = 28.dp)
            .clip(RoundedCornerShape(6.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        Color(0xFFE2D1A6), // Gold sheen highlights
                        Color(0xFFC5A059),
                        Color(0xFFF1E4C3),
                        Color(0xFFB38F4D)
                    )
                )
            )
            .border(0.8.dp, Color(0xFF8A6F37).copy(alpha = 0.4f), RoundedCornerShape(6.dp))
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            
            // Draw standard card chip divisions
            drawLine(
                color = Color(0xFF5A441A).copy(alpha = 0.35f),
                start = Offset(0f, h / 2),
                end = Offset(w, h / 2),
                strokeWidth = 1f
            )
            drawLine(
                color = Color(0xFF5A441A).copy(alpha = 0.35f),
                start = Offset(w * 0.32f, 0f),
                end = Offset(w * 0.32f, h),
                strokeWidth = 1f
            )
            drawLine(
                color = Color(0xFF5A441A).copy(alpha = 0.35f),
                start = Offset(w * 0.68f, 0f),
                end = Offset(w * 0.68f, h),
                strokeWidth = 1f
            )
            
            drawRoundRect(
                color = Color(0xFF5A441A).copy(alpha = 0.25f),
                topLeft = Offset(w * 0.32f, h * 0.25f),
                size = androidx.compose.ui.geometry.Size(w * 0.36f, h * 0.5f),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(2.dp.toPx(), 2.dp.toPx()),
                style = Stroke(width = 1f)
            )
        }
    }
}

@Composable
fun ContactlessLogo(modifier: Modifier = Modifier, tint: Color = Color.White.copy(alpha = 0.8f)) {
    Canvas(modifier = modifier.size(16.dp)) {
        val w = size.width
        val h = size.height
        
        drawArc(
            color = tint,
            startAngle = -45f,
            sweepAngle = 90f,
            useCenter = false,
            topLeft = Offset(-w * 0.3f, 0f),
            size = androidx.compose.ui.geometry.Size(w * 0.8f, h),
            style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
        )
        drawArc(
            color = tint,
            startAngle = -45f,
            sweepAngle = 90f,
            useCenter = false,
            topLeft = Offset(-w * 0.05f, h * 0.15f),
            size = androidx.compose.ui.geometry.Size(w * 0.8f, h * 0.7f),
            style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
        )
        drawArc(
            color = tint,
            startAngle = -45f,
            sweepAngle = 90f,
            useCenter = false,
            topLeft = Offset(w * 0.2f, h * 0.3f),
            size = androidx.compose.ui.geometry.Size(w * 0.8f, h * 0.4f),
            style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
        )
    }
}

@Composable
fun EmbossedText(
    text: String,
    style: androidx.compose.ui.text.TextStyle,
    color: Color,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier) {
        Text(
            text = text,
            style = style.copy(color = Color.Black.copy(alpha = 0.4f)),
            modifier = Modifier.offset(x = 1.dp, y = 1.dp)
        )
        Text(
            text = text,
            style = style.copy(color = Color.White.copy(alpha = 0.25f)),
            modifier = Modifier.offset(x = (-0.5).dp, y = (-0.5).dp)
        )
        Text(
            text = text,
            style = style.copy(color = color)
        )
    }
}

// ── Finance Card (3D Slate Sapphire Debit Card) ──────────────────────

@Composable
fun FinanceCard(
    balance: String,
    income: String,
    expense: String,
    modifier: Modifier = Modifier
) {
    val glass = LocalGlassColors.current
    val shape = RoundedCornerShape(BudgiRadius.Large)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(200.dp)
            .shadow(
                elevation = if (glass.isDark) 12.dp else 10.dp,
                shape = shape,
                spotColor = Color.Black.copy(alpha = if (glass.isDark) 0.55f else 0.22f),
                ambientColor = Color.Black.copy(alpha = if (glass.isDark) 0.35f else 0.12f)
            )
            .clip(shape)
            .background(
                Brush.linearGradient(
                    colors = listOf(glass.cardHeroTop, glass.cardHeroBottom),
                    start = Offset.Zero,
                    end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY)
                )
            )
            .drawBehind {
                // Static satin top-left catchlight (physically grounded, zero wobble loop)
                drawRoundRect(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.08f),
                            Color.White.copy(alpha = 0.02f),
                            Color.Transparent
                        ),
                        start = Offset.Zero,
                        end = Offset(size.width * 0.8f, size.height * 0.7f)
                    ),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(BudgiRadius.Large.toPx())
                )
            }
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.24f),
                        Color.White.copy(alpha = 0.08f),
                        Color.White.copy(alpha = 0.04f)
                    )
                ),
                shape = shape
            )
            .padding(BudgiSpace.MD)
            .semantics(mergeDescendants = true) {
                contentDescription = "Total Balance is $balance. Income is $income. Expense is $expense."
            }
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        "BudGi Platinum",
                        style = BudgiType.BodyStrong,
                        color = Color.White
                    )
                    Text(
                        "DEBIT",
                        style = BudgiType.Overline,
                        color = Color.White.copy(alpha = 0.6f)
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(BudgiSpace.XS)
                ) {
                    ContactlessLogo(tint = Color.White.copy(alpha = 0.7f))
                    CardChip()
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(BudgiSpace.Micro)) {
                Text(
                    "AVAILABLE BALANCE",
                    color = Color.White.copy(alpha = 0.6f),
                    style = BudgiType.Overline
                )
                Text(
                    balance,
                    color = Color.White,
                    style = BudgiType.DisplayNumeric,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Column {
                    Text(
                        "VALUED CUSTOMER",
                        style = BudgiType.Overline,
                        color = Color.White.copy(alpha = 0.8f)
                    )
                    Spacer(modifier = Modifier.height(BudgiSpace.Micro))
                    Text(
                        "EXP 09/31",
                        style = BudgiType.CaptionNumeric,
                        color = Color.White.copy(alpha = 0.6f)
                    )
                }
                EmbossedText(
                    text = "•••• •••• •••• 8820",
                    style = BudgiType.BodyNumeric.copy(
                        fontFamily = FontFamily.Monospace,
                        letterSpacing = 1.6.sp
                    ),
                    color = Color.White.copy(alpha = 0.9f)
                )
            }
        }
    }
}

@Composable
private fun FinanceStatItem(label: String, value: String, icon: ImageVector, iconColor: Color) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Dimens.spacingMedium)) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(iconColor.copy(alpha = 0.15f))
                .border(1.dp, iconColor.copy(alpha = 0.3f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = iconColor, modifier = Modifier.size(18.dp))
        }
        Column {
            Text(label, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.labelSmall)
            Text(value, color = MaterialTheme.colorScheme.onBackground, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }
    }
}

// ── Transaction Item (Glass) ─────────────────────────────────────

@Composable
fun TransactionItem(
    merchant: String,
    category: String,
    amount: String,
    date: String,
    type: String,
    splitDetails: List<com.app.domain.model.SplitDetail> = emptyList(),
    categorySource: String = "Default",
    isRecurring: Boolean = false,
    isAnomaly: Boolean = false,
    method: String = "",
    accountLast4: String? = null,
    source: String = "",
    onClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val isExpense = type.lowercase() == "debit" || type.lowercase() == "expense"
    val catColor = getCategoryColor(category)
    val positiveColor = if (LocalIsDarkTheme.current) DarkColors.Green else LightColors.Green

    Box(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = BudgiSpace.Header)
            .bouncyClick(scaleDown = 0.98f) { onClick() }
            .liquidGlass(
                tier = GlassTier.Base,
                shape = RoundedCornerShape(BudgiRadius.Medium)
            )
            .semantics(mergeDescendants = true) {
                contentDescription = "Transaction at $merchant for $amount on $date, category $category."
            }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = BudgiSpace.SM, vertical = BudgiSpace.XS + BudgiSpace.Micro),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(BudgiSpace.SM)
        ) {
            CategoryBadgeIcon(
                category = category,
                size = BudgiSpace.XL,
                iconSize = 20.dp,
                shape = RoundedCornerShape(BudgiRadius.Small)
            )

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(BudgiSpace.Micro)
            ) {
                Text(
                    text = merchant,
                    style = BudgiType.BodyStrong,
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                // Tier 3 metadata: clean category dot + label and at most ONE concise status tag (zero emojis, 12.sp floor)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(BudgiSpace.XS)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(BudgiSpace.Micro),
                        modifier = Modifier.weight(1f, fill = false)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(catColor)
                        )
                        Text(
                            text = category,
                            style = BudgiType.Caption,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (categorySource.equals("UserLearned", ignoreCase = true)) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = "Saved rule",
                                tint = catColor,
                                modifier = Modifier.size(12.dp)
                            )
                        }
                    }

                    // Single optional secondary tag (prioritize Anomaly > Split > Recurring > Account Last4)
                    val statusTag: Pair<String, Color>? = when {
                        isAnomaly -> "Unusual" to (if (LocalIsDarkTheme.current) DarkColors.Amber else LightColors.Amber)
                        splitDetails.isNotEmpty() -> {
                            val settled = splitDetails.count { it.settled }
                            val allSettled = settled == splitDetails.size
                            val color = if (allSettled) positiveColor else MaterialTheme.colorScheme.primary
                            (if (allSettled) "Settled" else "Split $settled/${splitDetails.size}") to color
                        }
                        isRecurring -> "Recurring" to MaterialTheme.colorScheme.tertiary
                        !accountLast4.isNullOrBlank() -> "••$accountLast4" to MaterialTheme.colorScheme.onSurfaceVariant
                        else -> null
                    }
                    if (statusTag != null) {
                        Text(
                            text = statusTag.first,
                            style = BudgiType.CaptionNumeric,
                            color = statusTag.second,
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(statusTag.second.copy(alpha = 0.12f))
                                .padding(horizontal = BudgiSpace.XS, vertical = 2.dp)
                        )
                    }
                }
            }

            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(BudgiSpace.Micro)
            ) {
                Text(
                    text = if (isExpense) "-₹$amount" else "+₹$amount",
                    style = BudgiType.BodyNumeric,
                    color = if (isExpense) MaterialTheme.colorScheme.onBackground else positiveColor,
                    maxLines = 1,
                    softWrap = false
                )
                Text(
                    text = date,
                    style = BudgiType.Caption,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    softWrap = false
                )
            }
        }
    }
}

// ── Section Header ───────────────────────────────────────────────

@Composable
fun SectionHeader(title: String, onSeeAllClick: () -> Unit = {}) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = BudgiSpace.XL),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = BudgiType.TitleBold,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.semantics { heading() }
        )
        TextButton(
            onClick = onSeeAllClick,
            contentPadding = PaddingValues(horizontal = BudgiSpace.XS, vertical = BudgiSpace.Micro)
        ) {
            Text(
                "See all",
                style = BudgiType.BodyStrong,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

// ── Insight Card (Clean Minimal) ─────────────────────────────────

enum class InsightLens { OVERVIEW, DRIVERS, ACTION }

@Composable
private fun ScoreMetricBar(label: String, value: Int) {
    Column(verticalArrangement = Arrangement.spacedBy(BudgiSpace.Micro)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = label,
                style = BudgiType.Caption,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "$value%",
                style = BudgiType.CaptionNumeric,
                color = MaterialTheme.colorScheme.onBackground
            )
        }
        LinearProgressIndicator(
            progress = { value / 100f },
            modifier = Modifier
                .fillMaxWidth()
                .height(BudgiSpace.Micro)
                .clip(RoundedCornerShape(BudgiRadius.Pill)),
            color = MaterialTheme.colorScheme.primary,
            trackColor = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.10f)
        )
    }
}

@Composable
fun AISmartInsightCard(
    insight: String,
    modifier: Modifier = Modifier,
    score: Int = 84,
    onCopilotClick: () -> Unit = {}
) {
    val haptic = LocalHapticFeedback.current
    val isDark = LocalIsDarkTheme.current
    val positiveColor = if (isDark) DarkColors.Green else LightColors.Green
    val amberColor = if (isDark) DarkColors.Amber else LightColors.Amber
    var selectedLens by remember { mutableStateOf(InsightLens.OVERVIEW) }
    var showScoreDetails by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .liquidGlass(
                tier = GlassTier.Elevated,
                shape = RoundedCornerShape(BudgiRadius.Large)
            )
            .padding(BudgiSpace.SM)
            .semantics(mergeDescendants = true) {
                contentDescription = "Financial Insight: $insight"
            }
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(BudgiSpace.SM)) {
            // Header Row: Icon + Title + Score Pill
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(BudgiSpace.XS)
                ) {
                    Box(
                        modifier = Modifier
                            .size(BudgiSpace.XL)
                            .liquidGlass(
                                tier = GlassTier.Recessed,
                                shape = RoundedCornerShape(BudgiRadius.Small),
                                shadowEnabled = false
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Analytics,
                            contentDescription = "Insight",
                            tint = MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Column {
                        Text(
                            text = "Financial Insight",
                            style = BudgiType.BodyStrong,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "Updated automatically",
                            style = BudgiType.Caption,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // Health Score Pill
                Row(
                    modifier = Modifier
                        .liquidGlass(
                            tier = GlassTier.Recessed,
                            shape = RoundedCornerShape(BudgiRadius.Pill),
                            shadowEnabled = false
                        )
                        .clickable {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            showScoreDetails = !showScoreDetails
                        }
                        .padding(horizontal = BudgiSpace.XS + BudgiSpace.Micro, vertical = BudgiSpace.XS),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(BudgiSpace.Micro)
                ) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(if (score >= 80) positiveColor else amberColor)
                    )
                    Text(
                        text = "Score $score",
                        style = BudgiType.CaptionNumeric,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }
            }

            // Expandable Health Breakdown
            androidx.compose.animation.AnimatedVisibility(
                visible = showScoreDetails,
                enter = androidx.compose.animation.fadeIn(tween(200)) + androidx.compose.animation.expandVertically(tween(240)),
                exit = androidx.compose.animation.fadeOut(tween(150)) + androidx.compose.animation.shrinkVertically(tween(200))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .liquidGlass(
                            tier = GlassTier.Recessed,
                            shape = RoundedCornerShape(BudgiRadius.Medium),
                            shadowEnabled = false
                        )
                        .padding(BudgiSpace.SM),
                    verticalArrangement = Arrangement.spacedBy(BudgiSpace.XS)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Score breakdown",
                            style = BudgiType.CaptionStrong,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = if (score >= 80) "Healthy" else "Needs pacing",
                            style = BudgiType.CaptionStrong,
                            color = if (score >= 80) positiveColor else amberColor
                        )
                    }

                    val discipline = (score * 1.05f).toInt().coerceIn(60, 98)
                    val savings = (score * 0.95f).toInt().coerceIn(55, 95)
                    val stability = score.coerceIn(50, 96)

                    Column(verticalArrangement = Arrangement.spacedBy(BudgiSpace.XS)) {
                        ScoreMetricBar(label = "Budget adherence", value = discipline)
                        ScoreMetricBar(label = "Savings cushion", value = savings)
                        ScoreMetricBar(label = "Outflow stability", value = stability)
                    }
                }
            }

            // Recessed Segmented Lens Control
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(BudgiSpace.XL)
                    .liquidGlass(
                        tier = GlassTier.Recessed,
                        shape = RoundedCornerShape(BudgiRadius.Pill),
                        shadowEnabled = false
                    )
                    .padding(BudgiSpace.Micro),
                horizontalArrangement = Arrangement.spacedBy(BudgiSpace.Micro)
            ) {
                InsightLens.values().forEach { lens ->
                    val isSelected = selectedLens == lens
                    val label = when (lens) {
                        InsightLens.OVERVIEW -> "Overview"
                        InsightLens.DRIVERS -> "Drivers"
                        InsightLens.ACTION -> "Focus"
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .then(
                                if (isSelected) {
                                    Modifier.liquidGlass(
                                        tier = GlassTier.Elevated,
                                        shape = RoundedCornerShape(BudgiRadius.Pill),
                                        shadowEnabled = false
                                    )
                                } else Modifier.clip(RoundedCornerShape(BudgiRadius.Pill))
                            )
                            .clickable {
                                if (selectedLens != lens) {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    selectedLens = lens
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            style = if (isSelected) BudgiType.CaptionStrong else BudgiType.Caption,
                            color = if (isSelected) MaterialTheme.colorScheme.onBackground else MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1
                        )
                    }
                }
            }

            // Content Body with Crossfade
            androidx.compose.animation.Crossfade(
                targetState = selectedLens,
                animationSpec = tween(220),
                label = "insight_lens_crossfade"
            ) { lens ->
                when (lens) {
                    InsightLens.OVERVIEW -> {
                        Column(verticalArrangement = Arrangement.spacedBy(BudgiSpace.XS)) {
                            Text(
                                text = insight,
                                style = BudgiType.Body,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(BudgiSpace.XS)
                            ) {
                                Text(
                                    text = if (score >= 80) "Runway: On track" else "Runway: Tight",
                                    style = BudgiType.CaptionStrong,
                                    color = if (score >= 80) positiveColor else amberColor,
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background((if (score >= 80) positiveColor else amberColor).copy(alpha = 0.12f))
                                        .padding(horizontal = BudgiSpace.XS, vertical = BudgiSpace.Micro)
                                )
                                Text(
                                    text = "Last 30 days",
                                    style = BudgiType.Caption,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.onBackground.copy(alpha = 0.06f))
                                        .padding(horizontal = BudgiSpace.XS, vertical = BudgiSpace.Micro)
                                )
                            }
                        }
                    }
                    InsightLens.DRIVERS -> {
                        Column(verticalArrangement = Arrangement.spacedBy(BudgiSpace.XS)) {
                            Text(
                                text = "Discretionary categories are driving most of your recent spending velocity.",
                                style = BudgiType.Body,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Column(verticalArrangement = Arrangement.spacedBy(BudgiSpace.Micro)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "Adherence index",
                                        style = BudgiType.Caption,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = "$score / 100",
                                        style = BudgiType.CaptionNumeric,
                                        color = MaterialTheme.colorScheme.onBackground
                                    )
                                }
                                LinearProgressIndicator(
                                    progress = { (score / 100f).coerceIn(0f, 1f) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(BudgiSpace.Micro)
                                        .clip(RoundedCornerShape(BudgiRadius.Pill)),
                                    color = MaterialTheme.colorScheme.primary,
                                    trackColor = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.10f)
                                )
                            }
                        }
                    }
                    InsightLens.ACTION -> {
                        Column(verticalArrangement = Arrangement.spacedBy(BudgiSpace.XS)) {
                            Text(
                                text = if (score >= 80)
                                    "Your safe allowance is steady. Keep weekend discretionary spend within target to finish with a net surplus."
                                else
                                    "Slow down dining and impulse spends for a few days to protect your runway for upcoming bills.",
                                style = BudgiType.Body,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(BudgiSpace.Micro)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircleOutline,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "Calibrated from your recorded transactions",
                                    style = BudgiType.Caption,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            // Footer Action Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (showScoreDetails) "30-day cashflow balance" else "Tap score for breakdown",
                    style = BudgiType.Caption,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Row(
                    modifier = Modifier
                        .liquidGlass(
                            tier = GlassTier.Base,
                            shape = RoundedCornerShape(BudgiRadius.Pill),
                            shadowEnabled = false
                        )
                        .clickable {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onCopilotClick()
                        }
                        .padding(horizontal = BudgiSpace.SM, vertical = BudgiSpace.XS),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(BudgiSpace.Micro)
                ) {
                    Text(
                        text = "Ask BudGi",
                        style = BudgiType.CaptionStrong,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }
    }
}

/**
 * Calm, grounded Suggested Action card for Dashboard.
 */
@Composable
fun CopilotDashboardActionCard(
    proposal: AutonomousActionProposal,
    onApply: (AutonomousActionProposal) -> Unit,
    onDiscuss: (AutonomousActionProposal) -> Unit,
    onDismiss: (AutonomousActionProposal) -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = LocalIsDarkTheme.current
    val haptic = LocalHapticFeedback.current
    val positiveColor = if (isDark) DarkColors.Green else LightColors.Green

    Box(
        modifier = modifier
            .fillMaxWidth()
            .liquidGlass(
                tier = GlassTier.Elevated,
                shape = RoundedCornerShape(BudgiRadius.Large),
                accentTint = MaterialTheme.colorScheme.primary
            )
            .padding(BudgiSpace.SM)
            .semantics(mergeDescendants = true) {
                contentDescription = "${proposal.title}: ${proposal.description}"
            }
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(BudgiSpace.SM)) {
            // Header Row: Clean semantic badge + subtitle + dismiss
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(BudgiSpace.XS),
                    modifier = Modifier.weight(1f)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(BudgiSpace.Micro),
                        modifier = Modifier
                            .clip(RoundedCornerShape(BudgiRadius.Small))
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f))
                            .padding(horizontal = BudgiSpace.XS, vertical = BudgiSpace.Micro)
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_agent_lightning),
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "Suggested action",
                            style = BudgiType.CaptionStrong,
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 1
                        )
                    }

                    Text(
                        text = proposal.subtitle,
                        style = BudgiType.Caption,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                IconButton(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onDismiss(proposal)
                    },
                    modifier = Modifier.size(BudgiSpace.XL)
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Dismiss suggestion",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            // Title & Description
            Column(verticalArrangement = Arrangement.spacedBy(BudgiSpace.Micro)) {
                Text(
                    text = proposal.title,
                    style = BudgiType.BodyStrong,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = proposal.description,
                    style = BudgiType.Body,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Recessed Metric Summary Box
            when (proposal) {
                is AutonomousActionProposal.BudgetRebalanceProposal -> {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .liquidGlass(
                                tier = GlassTier.Recessed,
                                shape = RoundedCornerShape(BudgiRadius.Medium),
                                shadowEnabled = false
                            )
                            .padding(horizontal = BudgiSpace.SM, vertical = BudgiSpace.XS + BudgiSpace.Micro),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${proposal.fromCategory}: -₹${"%,.0f".format(proposal.amount)}",
                            style = BudgiType.CaptionNumeric,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "${proposal.toCategory}: +₹${"%,.0f".format(proposal.amount)}",
                            style = BudgiType.CaptionNumeric,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }
                }
                is AutonomousActionProposal.SpaceDebtSettlementProposal -> {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .liquidGlass(
                                tier = GlassTier.Recessed,
                                shape = RoundedCornerShape(BudgiRadius.Medium),
                                shadowEnabled = false
                            )
                            .padding(horizontal = BudgiSpace.SM, vertical = BudgiSpace.XS + BudgiSpace.Micro),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Received from ${proposal.memberName}",
                            style = BudgiType.Caption,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "₹${"%,.0f".format(proposal.amount)}",
                            style = BudgiType.CaptionNumeric,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }
                }
                is AutonomousActionProposal.PaydayBlueprintProposal -> {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .liquidGlass(
                                tier = GlassTier.Recessed,
                                shape = RoundedCornerShape(BudgiRadius.Medium),
                                shadowEnabled = false
                            )
                            .padding(horizontal = BudgiSpace.SM, vertical = BudgiSpace.XS + BudgiSpace.Micro),
                        verticalArrangement = Arrangement.spacedBy(BudgiSpace.Micro)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Living budgets",
                                style = BudgiType.Caption,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "₹${"%,.0f".format(proposal.livingAmount)}",
                                style = BudgiType.CaptionNumeric,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Savings goals",
                                style = BudgiType.Caption,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "+₹${"%,.0f".format(proposal.goalsAmount)}",
                                style = BudgiType.CaptionNumeric,
                                color = positiveColor
                            )
                        }
                    }
                }
            }

            // Dual Action Row (48.dp touch target)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(BudgiSpace.XS),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onApply(proposal)
                    },
                    shape = RoundedCornerShape(BudgiRadius.Pill),
                    color = if (isDark) DarkColors.TextPrimary else LightColors.TextPrimary,
                    modifier = Modifier
                        .weight(1.3f)
                        .height(BudgiSpace.XXL)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = BudgiSpace.SM),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = proposal.actionButtonText,
                            style = BudgiType.BodyStrong,
                            color = if (isDark) DarkColors.BgBase else Color.White,
                            maxLines = 1
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(0.9f)
                        .height(BudgiSpace.XXL)
                        .liquidGlass(
                            tier = GlassTier.Base,
                            shape = RoundedCornerShape(BudgiRadius.Pill),
                            shadowEnabled = false
                        )
                        .clickable {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onDiscuss(proposal)
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(BudgiSpace.Micro)
                    ) {
                        Text(
                            text = "Discuss",
                            style = BudgiType.BodyMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }
        }
    }
}

/**
 * Calm Budget Rebalance Suggestion Banner for BudgetScreen.
 */
@Composable
fun SelfHealingBudgetCalibrationBanner(
    proposal: AutonomousActionProposal.BudgetRebalanceProposal,
    onApply: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = LocalIsDarkTheme.current
    val haptic = LocalHapticFeedback.current

    Column(
        modifier = modifier
            .fillMaxWidth()
            .liquidGlass(
                tier = GlassTier.Elevated,
                shape = RoundedCornerShape(BudgiRadius.Large),
                accentTint = MaterialTheme.colorScheme.primary
            )
            .padding(BudgiSpace.SM),
        verticalArrangement = Arrangement.spacedBy(BudgiSpace.SM)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(BudgiSpace.XS)
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_agent_rebalance),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = "Budget suggestion",
                    style = BudgiType.BodyStrong,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            IconButton(
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onDismiss()
                },
                modifier = Modifier.size(BudgiSpace.XL)
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Dismiss",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        Text(
            text = "${proposal.toCategory} is close to its limit. Shift ₹${"%,.0f".format(proposal.amount)} from ${proposal.fromCategory} to keep your monthly plan balanced?",
            style = BudgiType.Body,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .liquidGlass(
                    tier = GlassTier.Recessed,
                    shape = RoundedCornerShape(BudgiRadius.Medium),
                    shadowEnabled = false
                )
                .padding(horizontal = BudgiSpace.SM, vertical = BudgiSpace.XS + BudgiSpace.Micro),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "${proposal.fromCategory}: -₹${"%,.0f".format(proposal.amount)}",
                style = BudgiType.CaptionNumeric,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = "${proposal.toCategory}: +₹${"%,.0f".format(proposal.amount)}",
                style = BudgiType.CaptionNumeric,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        Surface(
            onClick = {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                onApply()
            },
            shape = RoundedCornerShape(BudgiRadius.Pill),
            color = if (isDark) DarkColors.TextPrimary else LightColors.TextPrimary,
            modifier = Modifier
                .fillMaxWidth()
                .height(BudgiSpace.XXL)
        ) {
            Row(
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Apply rebalance",
                    style = BudgiType.BodyStrong,
                    color = if (isDark) DarkColors.BgBase else Color.White
                )
            }
        }
    }
}

// ── Empty State (Static, Grounded Glass) ─────────────────────────

@Composable
fun EmptyState(message: String, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .liquidGlass(
                tier = GlassTier.Base,
                shape = RoundedCornerShape(BudgiRadius.Large)
            )
            .padding(BudgiSpace.MD),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(BudgiSpace.SM)
        ) {
            Box(
                modifier = Modifier
                    .size(BudgiSpace.Header)
                    .liquidGlass(
                        tier = GlassTier.Recessed,
                        shape = CircleShape,
                        shadowEnabled = false
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Inbox,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(BudgiSpace.LG)
                )
            }
            Text(
                text = message,
                style = BudgiType.Body,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}

// ── Date Filter Selector (Frosted Glass Pill) ────────────────────

@Composable
fun DateFilterSelector(
    currentFilter: DateFilter,
    onFilterSelected: (DateFilter) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }

    Box(
        modifier = modifier.wrapContentSize(Alignment.TopEnd)
    ) {
        Row(
            modifier = Modifier
                .height(BudgiSpace.XL)
                .liquidGlass(
                    tier = GlassTier.Base,
                    shape = RoundedCornerShape(BudgiRadius.Pill),
                    shadowEnabled = false
                )
                .clickable { expanded = true }
                .padding(horizontal = BudgiSpace.SM),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(BudgiSpace.Micro)
        ) {
            Text(
                text = currentFilter.displayName,
                style = BudgiType.CaptionStrong,
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1
            )
            Icon(
                imageVector = Icons.Default.ArrowDropDown,
                contentDescription = "Select date range",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp)
            )
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier.background(glassFillColor(GlassTier.Chrome))
        ) {
            DateFilter.entries.forEach { filter ->
                DropdownMenuItem(
                    text = {
                        Text(
                            filter.displayName,
                            style = if (filter == currentFilter) BudgiType.BodyStrong else BudgiType.Body,
                            color = if (filter == currentFilter) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onBackground
                        )
                    },
                    onClick = {
                        onFilterSelected(filter)
                        expanded = false
                    }
                )
            }
        }
    }
}

// ── Subscriptions Widget (Frosted Glass) ─────────────────────────

@Composable
fun SubscriptionsWidget(
    subscriptions: List<com.app.domain.model.Transaction>,
    modifier: Modifier = Modifier,
    onSyncClick: () -> Unit = {}
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .liquidGlass(
                tier = GlassTier.Base,
                shape = RoundedCornerShape(BudgiRadius.Large)
            )
            .padding(BudgiSpace.SM)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(BudgiSpace.SM)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(BudgiSpace.XS)
                ) {
                    Box(
                        modifier = Modifier
                            .size(BudgiSpace.XL)
                            .liquidGlass(
                                tier = GlassTier.Recessed,
                                shape = RoundedCornerShape(BudgiRadius.Small),
                                shadowEnabled = false
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Repeat,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Column {
                        Text(
                            text = "Subscriptions",
                            style = BudgiType.BodyStrong,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = if (subscriptions.isNotEmpty()) "${subscriptions.size} active recurring" else "Recurring bills & utilities",
                            style = BudgiType.Caption,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                GlassCircleButton(
                    onClick = onSyncClick,
                    tier = GlassTier.Recessed,
                    modifier = Modifier.size(BudgiSpace.XL)
                ) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = "Sync subscriptions",
                        tint = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            if (subscriptions.isEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .liquidGlass(
                            tier = GlassTier.Recessed,
                            shape = RoundedCornerShape(BudgiRadius.Medium),
                            shadowEnabled = false
                        )
                        .padding(BudgiSpace.SM),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(BudgiSpace.Micro)
                ) {
                    Text(
                        text = "No recurring bills detected yet",
                        style = BudgiType.BodyStrong,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Monthly charges from streaming, gym, or telecom appear automatically after SMS sync.",
                        style = BudgiType.Caption,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(BudgiSpace.XS)) {
                    subscriptions.forEach { sub ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .liquidGlass(
                                    tier = GlassTier.Recessed,
                                    shape = RoundedCornerShape(BudgiRadius.Medium),
                                    shadowEnabled = false
                                )
                                .padding(horizontal = BudgiSpace.SM, vertical = BudgiSpace.XS + BudgiSpace.Micro),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(BudgiSpace.SM)
                        ) {
                            val catColor = getCategoryColor(sub.category)
                            Box(
                                modifier = Modifier
                                    .size(BudgiSpace.XL)
                                    .clip(CircleShape)
                                    .background(catColor.copy(alpha = 0.14f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = sub.merchant?.take(1)?.uppercase() ?: "R",
                                    style = BudgiType.BodyStrong,
                                    color = catColor
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = sub.merchant ?: sub.description,
                                    style = BudgiType.BodyStrong,
                                    color = MaterialTheme.colorScheme.onBackground,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${sub.category} · Monthly",
                                    style = BudgiType.Caption,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Text(
                                text = "₹${"%,.0f".format(sub.amount)}",
                                style = BudgiType.BodyNumeric,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PremiumCreditCard(modifier: Modifier = Modifier) {
    val glass = LocalGlassColors.current
    val shape = RoundedCornerShape(BudgiRadius.Large)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(200.dp)
            .shadow(
                elevation = if (glass.isDark) 12.dp else 10.dp,
                shape = shape,
                spotColor = Color.Black.copy(alpha = if (glass.isDark) 0.55f else 0.22f),
                ambientColor = Color.Black.copy(alpha = if (glass.isDark) 0.35f else 0.12f)
            )
            .clip(shape)
            .background(
                Brush.linearGradient(
                    colors = listOf(glass.cardHeroTop, glass.cardHeroBottom)
                )
            )
            .drawBehind {
                // Static satin brushed diagonal finish (no wobbling glare loop)
                val h = size.height
                val spacing = 8.dp.toPx()
                for (i in -60..80) {
                    drawLine(
                        color = Color.White.copy(alpha = 0.025f),
                        start = Offset(i * spacing, 0f),
                        end = Offset(i * spacing + h, h),
                        strokeWidth = 0.8.dp.toPx()
                    )
                }
            }
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.24f),
                        Color.White.copy(alpha = 0.08f),
                        Color.White.copy(alpha = 0.03f)
                    )
                ),
                shape = shape
            )
            .padding(BudgiSpace.MD)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column {
                    Text(
                        "BudGi Black",
                        style = BudgiType.TitleBold,
                        color = Color.White
                    )
                    Text(
                        "PREMIUM CREDIT",
                        style = BudgiType.Overline,
                        color = Color.White.copy(alpha = 0.65f)
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(BudgiSpace.XS)
                ) {
                    ContactlessLogo(tint = Color.White.copy(alpha = 0.8f))
                    CardChip()
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Column {
                    EmbossedText(
                        text = "•••• •••• •••• 4092",
                        style = BudgiType.BodyNumeric.copy(
                            fontFamily = FontFamily.Monospace,
                            letterSpacing = 1.6.sp
                        ),
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(BudgiSpace.Micro))
                    Text(
                        "MEMBER SINCE 24  ·  EXP 12/29",
                        style = BudgiType.CaptionNumeric,
                        color = Color.White.copy(alpha = 0.6f)
                    )
                }
                Text(
                    "WORLD ELITE",
                    style = BudgiType.Overline,
                    color = Color.White.copy(alpha = 0.9f)
                )
            }
        }
    }
}

@Composable
fun BudGiStoryCard(modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(BudgiRadius.Large)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(200.dp)
            .liquidGlass(
                tier = GlassTier.Elevated,
                shape = shape,
                accentTint = MaterialTheme.colorScheme.primary
            )
            .padding(BudgiSpace.MD),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(BudgiSpace.XS)
        ) {
            Box(
                modifier = Modifier
                    .size(BudgiSpace.Bar)
                    .liquidGlass(
                        tier = GlassTier.Recessed,
                        shape = CircleShape,
                        accentTint = MaterialTheme.colorScheme.primary,
                        shadowEnabled = false
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Outlined.Insights,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(BudgiSpace.MD)
                )
            }
            Text(
                text = "BudGi Intelligence",
                style = BudgiType.TitleBold,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = "Private on-device spending insights",
                style = BudgiType.Caption,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}

/**
 * BudGi Signature Tactile Monochrome Pill Button.
 * Strict 8pt height (56.dp), true pill radius, crisp high-contrast ink.
 */
@Composable
fun BudgiPrimaryPillButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    isLoading: Boolean = false,
    icon: @Composable (() -> Unit)? = null
) {
    val haptic = LocalHapticFeedback.current
    val darkTheme = LocalIsDarkTheme.current

    Button(
        onClick = {
            if (!isLoading) {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                onClick()
            }
        },
        modifier = modifier
            .fillMaxWidth()
            .height(BudgiSpace.Bar),
        colors = ButtonDefaults.buttonColors(
            containerColor = if (darkTheme) DarkColors.TextPrimary else LightColors.TextPrimary,
            contentColor = if (darkTheme) DarkColors.BgBase else Color.White,
            disabledContainerColor = if (darkTheme) Color.White.copy(alpha = 0.22f) else LightColors.TextPrimary.copy(alpha = 0.18f),
            disabledContentColor = if (darkTheme) Color.White.copy(alpha = 0.40f) else LightColors.TextPrimary.copy(alpha = 0.40f)
        ),
        shape = RoundedCornerShape(BudgiRadius.Pill),
        elevation = ButtonDefaults.buttonElevation(0.dp),
        enabled = enabled && !isLoading
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                color = if (darkTheme) Color.White else LightColors.TextPrimary,
                strokeWidth = 2.dp,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(BudgiSpace.XS))
            Text(
                text = text,
                style = BudgiType.BodyStrong,
                color = if (darkTheme) Color.White.copy(alpha = 0.85f) else LightColors.TextPrimary.copy(alpha = 0.85f)
            )
        } else {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                if (icon != null) {
                    icon()
                    Spacer(modifier = Modifier.width(BudgiSpace.XS))
                }
                Text(
                    text = text,
                    style = BudgiType.BodyStrong,
                    color = if (enabled) (if (darkTheme) DarkColors.BgBase else Color.White) else (if (darkTheme) Color.White.copy(alpha = 0.40f) else LightColors.TextPrimary.copy(alpha = 0.40f))
                )
            }
        }
    }
}
