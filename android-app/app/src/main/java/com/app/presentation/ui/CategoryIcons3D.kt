package com.app.presentation.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Autorenew
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Celebration
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.Devices
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.ElectricBolt
import androidx.compose.material.icons.filled.FamilyRestroom
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Flight
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Hotel
import androidx.compose.material.icons.filled.LocalCafe
import androidx.compose.material.icons.filled.LocalDrink
import androidx.compose.material.icons.filled.LocalGasStation
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.LocalTaxi
import androidx.compose.material.icons.filled.Luggage
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Smartphone
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material.icons.filled.Work
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.app.presentation.ui.theme.LocalIsDarkTheme
import kotlin.math.abs

/**
 * Physical 3D glass-ceramic visual specification for every spending, income, and space category.
 */
@Immutable
data class CategoryVisualSpec(
    val id: String,
    val label: String,
    val icon: ImageVector,
    val primaryColor: Color,
    val depthColor: Color,
    val highlightColor: Color,
    val group: String
)

private val FALLBACK_PALETTES = listOf(
    Triple(Color(0xFF0284C7), Color(0xFF074E78), Color(0xFF7DD3FC)),
    Triple(Color(0xFF0D9488), Color(0xFF06524C), Color(0xFF5EEAD4)),
    Triple(Color(0xFF4F46E5), Color(0xFF2B2582), Color(0xFFA5B4FC)),
    Triple(Color(0xFFD97706), Color(0xFF854006), Color(0xFFFCD34D)),
    Triple(Color(0xFFDB2777), Color(0xFF831843), Color(0xFFF9A8D4)),
    Triple(Color(0xFF2563EB), Color(0xFF173A8C), Color(0xFF93C5FD)),
    Triple(Color(0xFF059669), Color(0xFF06523C), Color(0xFF6EE7B7)),
    Triple(Color(0xFFE07A5F), Color(0xFF8C3B28), Color(0xFFF6B7A4))
)

val ADVANCED_CATEGORY_SPECS: List<CategoryVisualSpec> = listOf(
    // Food & Daily
    CategoryVisualSpec(
        id = "food_dining",
        label = "Food & Dining",
        icon = Icons.Default.Restaurant,
        primaryColor = Color(0xFFE06D4F),
        depthColor = Color(0xFF8C311F),
        highlightColor = Color(0xFFFFBBA4),
        group = "Food & Daily"
    ),
    CategoryVisualSpec(
        id = "coffee_cafes",
        label = "Coffee & Cafes",
        icon = Icons.Default.LocalCafe,
        primaryColor = Color(0xFFB46936),
        depthColor = Color(0xFF5C2F12),
        highlightColor = Color(0xFFEAC19D),
        group = "Food & Daily"
    ),
    CategoryVisualSpec(
        id = "groceries",
        label = "Groceries",
        icon = Icons.Default.ShoppingCart,
        primaryColor = Color(0xFF2DA468),
        depthColor = Color(0xFF145B38),
        highlightColor = Color(0xFF8EE7B8),
        group = "Food & Daily"
    ),
    CategoryVisualSpec(
        id = "vegetables_mandi",
        label = "Vegetables & Mandi",
        icon = Icons.Default.Eco,
        primaryColor = Color(0xFF3E9E47),
        depthColor = Color(0xFF1D5A24),
        highlightColor = Color(0xFFA7E89F),
        group = "Food & Daily"
    ),
    CategoryVisualSpec(
        id = "dairy_milk",
        label = "Dairy & Milk",
        icon = Icons.Default.LocalDrink,
        primaryColor = Color(0xFF2396A6),
        depthColor = Color(0xFF0E535D),
        highlightColor = Color(0xFF8BE5EF),
        group = "Food & Daily"
    ),

    // Mobility & Travel
    CategoryVisualSpec(
        id = "transport",
        label = "Transport",
        icon = Icons.Default.DirectionsCar,
        primaryColor = Color(0xFF3B82D6),
        depthColor = Color(0xFF1A4278),
        highlightColor = Color(0xFF9EC9FF),
        group = "Mobility"
    ),
    CategoryVisualSpec(
        id = "cab_auto",
        label = "Cab & Auto",
        icon = Icons.Default.LocalTaxi,
        primaryColor = Color(0xFFD99316),
        depthColor = Color(0xFF7D4E07),
        highlightColor = Color(0xFFFFDC85),
        group = "Mobility"
    ),
    CategoryVisualSpec(
        id = "fuel",
        label = "Fuel",
        icon = Icons.Default.LocalGasStation,
        primaryColor = Color(0xFFCE5B3E),
        depthColor = Color(0xFF732815),
        highlightColor = Color(0xFFFFAD97),
        group = "Mobility"
    ),
    CategoryVisualSpec(
        id = "flight_travel",
        label = "Flight & Travel",
        icon = Icons.Default.Flight,
        primaryColor = Color(0xFF2196BA),
        depthColor = Color(0xFF0E5168),
        highlightColor = Color(0xFF8CE2FF),
        group = "Mobility"
    ),
    CategoryVisualSpec(
        id = "hotel_stay",
        label = "Hotel & Stay",
        icon = Icons.Default.Hotel,
        primaryColor = Color(0xFF4B6CB7),
        depthColor = Color(0xFF223564),
        highlightColor = Color(0xFFA8C1F5),
        group = "Mobility"
    ),

    // Shopping & Lifestyle
    CategoryVisualSpec(
        id = "shopping",
        label = "Shopping",
        icon = Icons.Default.ShoppingBag,
        primaryColor = Color(0xFF0284C7),
        depthColor = Color(0xFF07466E),
        highlightColor = Color(0xFF7DD3FC),
        group = "Lifestyle"
    ),
    CategoryVisualSpec(
        id = "electronics",
        label = "Electronics",
        icon = Icons.Default.Devices,
        primaryColor = Color(0xFF475569),
        depthColor = Color(0xFF1E293B),
        highlightColor = Color(0xFFCBD5E1),
        group = "Lifestyle"
    ),
    CategoryVisualSpec(
        id = "entertainment",
        label = "Entertainment",
        icon = Icons.Default.Movie,
        primaryColor = Color(0xFFD64C6D),
        depthColor = Color(0xFF761E35),
        highlightColor = Color(0xFFFFA9BF),
        group = "Lifestyle"
    ),
    CategoryVisualSpec(
        id = "gaming",
        label = "Gaming",
        icon = Icons.Default.SportsEsports,
        primaryColor = Color(0xFF0D9488),
        depthColor = Color(0xFF06514A),
        highlightColor = Color(0xFF7AECE1),
        group = "Lifestyle"
    ),
    CategoryVisualSpec(
        id = "personal_care",
        label = "Personal Care & Salon",
        icon = Icons.Default.Spa,
        primaryColor = Color(0xFFC95C82),
        depthColor = Color(0xFF6F2442),
        highlightColor = Color(0xFFFBB3CD),
        group = "Lifestyle"
    ),
    CategoryVisualSpec(
        id = "gifts_charity",
        label = "Gifts & Charity",
        icon = Icons.Default.CardGiftcard,
        primaryColor = Color(0xFFD14B59),
        depthColor = Color(0xFF741F28),
        highlightColor = Color(0xFFFFACB5),
        group = "Lifestyle"
    ),
    CategoryVisualSpec(
        id = "pets",
        label = "Pets",
        icon = Icons.Default.Pets,
        primaryColor = Color(0xFFCC7E24),
        depthColor = Color(0xFF703E09),
        highlightColor = Color(0xFFFAD09A),
        group = "Lifestyle"
    ),
    CategoryVisualSpec(
        id = "events_wedding",
        label = "Wedding & Events",
        icon = Icons.Default.Celebration,
        primaryColor = Color(0xFFB85478),
        depthColor = Color(0xFF61213B),
        highlightColor = Color(0xFFF5B6CD),
        group = "Lifestyle"
    ),

    // Home, Bills & Services
    CategoryVisualSpec(
        id = "rent_housing",
        label = "Rent",
        icon = Icons.Default.Home,
        primaryColor = Color(0xFFD97706),
        depthColor = Color(0xFF7B3E04),
        highlightColor = Color(0xFFFCD08D),
        group = "Home & Bills"
    ),
    CategoryVisualSpec(
        id = "utilities_bills",
        label = "Utilities & Bills",
        icon = Icons.AutoMirrored.Filled.ReceiptLong,
        primaryColor = Color(0xFF4F6D8A),
        depthColor = Color(0xFF243749),
        highlightColor = Color(0xFFAEC7DF),
        group = "Home & Bills"
    ),
    CategoryVisualSpec(
        id = "electricity",
        label = "Electricity",
        icon = Icons.Default.ElectricBolt,
        primaryColor = Color(0xFFCA8A04),
        depthColor = Color(0xFF714903),
        highlightColor = Color(0xFFFDE083),
        group = "Home & Bills"
    ),
    CategoryVisualSpec(
        id = "internet_wifi",
        label = "Internet & Wi-Fi",
        icon = Icons.Default.Wifi,
        primaryColor = Color(0xFF0E87C2),
        depthColor = Color(0xFF07486B),
        highlightColor = Color(0xFF81D4FA),
        group = "Home & Bills"
    ),
    CategoryVisualSpec(
        id = "recharge",
        label = "Recharge",
        icon = Icons.Default.Smartphone,
        primaryColor = Color(0xFF1A969C),
        depthColor = Color(0xFF0B5156),
        highlightColor = Color(0xFF7FE1E6),
        group = "Home & Bills"
    ),
    CategoryVisualSpec(
        id = "subscriptions",
        label = "Subscriptions",
        icon = Icons.Default.Autorenew,
        primaryColor = Color(0xFF5665A8),
        depthColor = Color(0xFF2A335C),
        highlightColor = Color(0xFFB4C0F2),
        group = "Home & Bills"
    ),
    CategoryVisualSpec(
        id = "domestic_services",
        label = "Domestic & Services",
        icon = Icons.Default.CleaningServices,
        primaryColor = Color(0xFF7C63A8),
        depthColor = Color(0xFF3E2E5E),
        highlightColor = Color(0xFFCBB8EE),
        group = "Home & Bills"
    ),
    CategoryVisualSpec(
        id = "maintenance",
        label = "Home Maintenance",
        icon = Icons.Default.Build,
        primaryColor = Color(0xFF6B7280),
        depthColor = Color(0xFF323741),
        highlightColor = Color(0xFFCBD0D8),
        group = "Home & Bills"
    ),
    CategoryVisualSpec(
        id = "devotion",
        label = "Pooja & Devotion",
        icon = Icons.Default.SelfImprovement,
        primaryColor = Color(0xFFD96D2B),
        depthColor = Color(0xFF7A330B),
        highlightColor = Color(0xFFFFC194),
        group = "Home & Bills"
    ),

    // Health & Growth
    CategoryVisualSpec(
        id = "health",
        label = "Health & Wellness",
        icon = Icons.Default.LocalHospital,
        primaryColor = Color(0xFF20998C),
        depthColor = Color(0xFF0D524A),
        highlightColor = Color(0xFF84E6DC),
        group = "Health & Growth"
    ),
    CategoryVisualSpec(
        id = "fitness",
        label = "Fitness & Gym",
        icon = Icons.Default.FitnessCenter,
        primaryColor = Color(0xFF2B9C6B),
        depthColor = Color(0xFF135437),
        highlightColor = Color(0xFF8AE6BE),
        group = "Health & Growth"
    ),
    CategoryVisualSpec(
        id = "education",
        label = "Education",
        icon = Icons.Default.School,
        primaryColor = Color(0xFF2B63D9),
        depthColor = Color(0xFF13337A),
        highlightColor = Color(0xFF96BAFF),
        group = "Health & Growth"
    ),

    // Wealth & Finance
    CategoryVisualSpec(
        id = "investment",
        label = "Investment",
        icon = Icons.AutoMirrored.Filled.TrendingUp,
        primaryColor = Color(0xFF1E845E),
        depthColor = Color(0xFF0B4631),
        highlightColor = Color(0xFF76E0B8),
        group = "Wealth"
    ),
    CategoryVisualSpec(
        id = "income",
        label = "Income",
        icon = Icons.Default.AccountBalanceWallet,
        primaryColor = Color(0xFF1DBF81),
        depthColor = Color(0xFF0B6945),
        highlightColor = Color(0xFF8FF5CC),
        group = "Wealth"
    ),
    CategoryVisualSpec(
        id = "refund",
        label = "Refund & Cashback",
        icon = Icons.Default.Savings,
        primaryColor = Color(0xFF23A189),
        depthColor = Color(0xFF0E5749),
        highlightColor = Color(0xFF8CEAD8),
        group = "Wealth"
    ),
    CategoryVisualSpec(
        id = "insurance",
        label = "Insurance",
        icon = Icons.Default.Shield,
        primaryColor = Color(0xFF366996),
        depthColor = Color(0xFF183652),
        highlightColor = Color(0xFF9AC5EB),
        group = "Wealth"
    ),
    CategoryVisualSpec(
        id = "taxes_fees",
        label = "Taxes & Fees",
        icon = Icons.Default.AccountBalance,
        primaryColor = Color(0xFF56667A),
        depthColor = Color(0xFF27313D),
        highlightColor = Color(0xFFB3C2D4),
        group = "Wealth"
    ),
    CategoryVisualSpec(
        id = "work_business",
        label = "Work & Business",
        icon = Icons.Default.Work,
        primaryColor = Color(0xFF3C5A78),
        depthColor = Color(0xFF1B2D3F),
        highlightColor = Color(0xFF9BB8D4),
        group = "Wealth"
    ),
    CategoryVisualSpec(
        id = "transfer",
        label = "Transfer",
        icon = Icons.Default.SwapHoriz,
        primaryColor = Color(0xFF4D6FA8),
        depthColor = Color(0xFF23385E),
        highlightColor = Color(0xFFA7C4F5),
        group = "Wealth"
    ),
    CategoryVisualSpec(
        id = "settlement",
        label = "Settlement",
        icon = Icons.Default.CheckCircle,
        primaryColor = Color(0xFF1DBF81),
        depthColor = Color(0xFF0B6644),
        highlightColor = Color(0xFF8EF4CD),
        group = "Wealth"
    ),
    CategoryVisualSpec(
        id = "others",
        label = "Others",
        icon = Icons.Default.Category,
        primaryColor = Color(0xFF64748B),
        depthColor = Color(0xFF334155),
        highlightColor = Color(0xFFCBD5E1),
        group = "Wealth"
    )
)

val DEFAULT_ADVANCED_CATEGORIES: List<String> = ADVANCED_CATEGORY_SPECS
    .filter { it.id != "settlement" }
    .map { it.label }

private val SPEC_BY_ID = ADVANCED_CATEGORY_SPECS.associateBy { it.id }

fun resolveCategorySpec(category: String): CategoryVisualSpec {
    val n = category.trim().lowercase()
    val matchedId = when {
        n.isEmpty() -> "others"
        n == "settlement" || n.contains("settle") -> "settlement"
        n.contains("coffee") || n.contains("cafe") || n.contains("chai") || n.contains("tea") || n.contains("starbucks") || n.contains("bakery") -> "coffee_cafes"
        n.contains("vegetable") || n.contains("sabzi") || n.contains("mandi") || n.contains("fruit") || n.contains("produce") -> "vegetables_mandi"
        n.contains("dairy") || n.contains("milk") || n.contains("doodh") || n.contains("amul") || n.contains("paneer") -> "dairy_milk"
        n.contains("grocer") || n.contains("kirana") || n.contains("supermarket") || n.contains("blinkit") || n.contains("zepto") || n.contains("instamart") || n.contains("dmart") || n.contains("bigbasket") -> "groceries"
        n.contains("food") || n.contains("dining") || n.contains("restaurant") || n.contains("swiggy") || n.contains("zomato") || n.contains("dinner") || n.contains("lunch") || n.contains("snack") || n.contains("meal") -> "food_dining"
        n.contains("cab") || n.contains("auto") || n.contains("uber") || n.contains("ola") || n.contains("rapido") || n.contains("taxi") || n.contains("rickshaw") -> "cab_auto"
        n.contains("fuel") || n.contains("petrol") || n.contains("diesel") || n.contains("gas station") || n.contains("cng") || n.contains("hpcl") || n.contains("bpcl") || n.contains("iocl") -> "fuel"
        n.contains("flight") || n.contains("air") || n.contains("indigo") || n.contains("makemytrip") || n.contains("vacation") || n.contains("trip") || n.contains("travel") -> "flight_travel"
        n.contains("hotel") || n.contains("stay") || n.contains("airbnb") || n.contains("oyo") || n.contains("resort") -> "hotel_stay"
        n.contains("transport") || n.contains("transit") || n.contains("commute") || n.contains("metro") || n.contains("train") || n.contains("irctc") || n.contains("bus") || n.contains("car") || n.contains("parking") -> "transport"
        n.contains("electronic") || n.contains("gadget") || n.contains("laptop") || n.contains("phone") && !n.contains("recharge") || n.contains("apple") || n.contains("croma") -> "electronics"
        n.contains("shop") || n.contains("amazon") || n.contains("flipkart") || n.contains("myntra") || n.contains("ajio") || n.contains("meesho") || n.contains("cloth") || n.contains("fashion") || n.contains("mall") -> "shopping"
        n.contains("electric") || n.contains("power") || n.contains("bescom") || n.contains("tata power") -> "electricity"
        n.contains("wifi") || n.contains("internet") || n.contains("broadband") || n.contains("fiber") -> "internet_wifi"
        n.contains("recharge") || n.contains("mobile") || n.contains("jio") || n.contains("airtel") || n.contains("vodafone") || n.contains("telecom") -> "recharge"
        n.contains("subscription") || n.contains("netflix") || n.contains("spotify") || n.contains("prime") || n.contains("youtube") || n.contains("hotstar") || n.contains("icloud") || n.contains("saas") -> "subscriptions"
        n.contains("domestic") || n.contains("maid") || n.contains("cook") || n.contains("driver") || n.contains("helper") || n.contains("laundry") || n.contains("service") -> "domestic_services"
        n.contains("maintenance") || n.contains("repair") || n.contains("plumb") || n.contains("hardware") || n.contains("society") -> "maintenance"
        n.contains("pooja") || n.contains("devot") || n.contains("temple") || n.contains("mandir") || n.contains("puja") || n.contains("religious") -> "devotion"
        n.contains("rent") || n.contains("hous") || n.contains("pg ") || n == "pg" || n.contains("flat") || n.contains("home") || n.contains("lease") -> "rent_housing"
        n.contains("bill") || n.contains("utilit") || n.contains("water") || n.contains("gas") -> "utilities_bills"
        n.contains("gam") || n.contains("steam") || n.contains("playstation") || n.contains("xbox") -> "gaming"
        n.contains("entertain") || n.contains("movie") || n.contains("cinema") || n.contains("bookmyshow") || n.contains("concert") || n.contains("music") -> "entertainment"
        n.contains("salon") || n.contains("spa") || n.contains("groom") || n.contains("beauty") || n.contains("personal") || n.contains("nykaa") || n.contains("skin") -> "personal_care"
        n.contains("pet") || n.contains("vet") || n.contains("dog") || n.contains("cat") -> "pets"
        n.contains("wedding") || n.contains("event") || n.contains("party") || n.contains("celebrat") -> "events_wedding"
        n.contains("gift") || n.contains("charit") || n.contains("donat") -> "gifts_charity"
        n.contains("gym") || n.contains("fit") || n.contains("cult") || n.contains("sport") || n.contains("yoga") || n.contains("workout") -> "fitness"
        n.contains("health") || n.contains("med") || n.contains("doctor") || n.contains("pharma") || n.contains("hospital") || n.contains("clinic") || n.contains("apollo") || n.contains("wellness") -> "health"
        n.contains("educat") || n.contains("school") || n.contains("tuition") || n.contains("course") || n.contains("book") || n.contains("udemy") || n.contains("college") || n.contains("fee") && n.contains("exam") -> "education"
        n.contains("invest") || n.contains("sip") || n.contains("mutual") || n.contains("stock") || n.contains("zerodha") || n.contains("groww") || n.contains("ppf") || n.contains("nps") || n.contains("crypto") || n.contains("gold") -> "investment"
        n.contains("refund") || n.contains("cashback") || n.contains("reward") || n.contains("saving") || n.contains("goal") -> "refund"
        n.contains("salary") || n.contains("income") || n.contains("payroll") || n.contains("dividend") || n.contains("stipend") || n.contains("bonus") -> "income"
        n.contains("insur") || n.contains("lic") || n.contains("policy") -> "insurance"
        n.contains("tax") || n.contains("gst") || n.contains("emi") || n.contains("loan") || n.contains("bank") || n.contains("atm") || n.contains("interest") -> "taxes_fees"
        n.contains("work") || n.contains("business") || n.contains("office") || n.contains("client") -> "work_business"
        n.contains("transfer") || n.contains("upi") || n.contains("self") -> "transfer"
        n.contains("other") || n.contains("general") || n.contains("misc") -> "others"
        else -> null
    }

    if (matchedId != null) {
        return SPEC_BY_ID[matchedId] ?: ADVANCED_CATEGORY_SPECS.last()
    }

    // Deterministic rich jewel-ceramic palette for user-created custom categories
    val palette = FALLBACK_PALETTES[abs(n.hashCode()) % FALLBACK_PALETTES.size]
    return CategoryVisualSpec(
        id = "custom_$n",
        label = category.trim().ifBlank { "Others" },
        icon = Icons.Default.Category,
        primaryColor = palette.first,
        depthColor = palette.second,
        highlightColor = palette.third,
        group = "Custom"
    )
}

/**
 * Tactile 3D glass-ceramic category medallion with multi-layer depth, subsurface radial tint,
 * curved specular dome lens, beveled optical rim, extruded icon drop shadow, and living spring motion.
 */
@Composable
fun CategoryBadge3D(
    category: String,
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
    iconSize: Dp = size * 0.48f,
    shape: Shape = RoundedCornerShape(size * 0.30f),
    isSelected: Boolean = false,
    animateEntry: Boolean = false,
    animateChanges: Boolean = false,
    showShadow: Boolean = true
) {
    val reducedMotion = isReducedMotionEnabled()
    val isDark = LocalIsDarkTheme.current

    var appeared by remember { mutableStateOf(!animateEntry || reducedMotion) }
    LaunchedEffect(Unit) {
        if (animateEntry && !reducedMotion) appeared = true
    }

    val entryScale by animateFloatAsState(
        targetValue = when {
            !appeared -> 0.80f
            isSelected -> 1.07f
            else -> 1f
        },
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "badge3d_scale"
    )

    val elevationDp by animateDpAsState(
        targetValue = when {
            !showShadow -> 0.dp
            isSelected -> 10.dp
            else -> 5.dp
        },
        animationSpec = tween(180),
        label = "badge3d_elev"
    )

    val spec = remember(category) { resolveCategorySpec(category) }

    Box(
        modifier = modifier
            .size(size)
            .graphicsLayer {
                scaleX = entryScale
                scaleY = entryScale
            }
            .then(
                if (showShadow && elevationDp > 0.dp) {
                    Modifier.shadow(
                        elevation = elevationDp,
                        shape = shape,
                        ambientColor = spec.depthColor.copy(alpha = if (isDark) 0.55f else 0.35f),
                        spotColor = spec.primaryColor.copy(alpha = if (isDark) 0.55f else 0.42f),
                        clip = false
                    )
                } else Modifier
            )
            .clip(shape),
        contentAlignment = Alignment.Center
    ) {
        if (animateChanges && !reducedMotion) {
            AnimatedContent(
                targetState = spec,
                transitionSpec = {
                    (fadeIn(tween(180)) + scaleIn(
                        initialScale = 0.72f,
                        animationSpec = spring(dampingRatio = 0.62f, stiffness = 420f)
                    )) togetherWith (fadeOut(tween(120)) + scaleOut(targetScale = 0.78f))
                },
                label = "badge3d_swap"
            ) { currentSpec ->
                CeramicMedallionFace(
                    spec = currentSpec,
                    iconSize = iconSize,
                    shape = shape,
                    isSelected = isSelected,
                    isDark = isDark
                )
            }
        } else {
            CeramicMedallionFace(
                spec = spec,
                iconSize = iconSize,
                shape = shape,
                isSelected = isSelected,
                isDark = isDark
            )
        }
    }
}

@Composable
private fun CeramicMedallionFace(
    spec: CategoryVisualSpec,
    iconSize: Dp,
    shape: Shape,
    isSelected: Boolean,
    isDark: Boolean
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .drawWithCache {
                val outline = shape.createOutline(size, layoutDirection, this)
                val outlinePath = when (outline) {
                    is Outline.Rounded -> Path().apply { addRoundRect(outline.roundRect) }
                    is Outline.Rectangle -> Path().apply { addRect(outline.rect) }
                    is Outline.Generic -> outline.path
                }

                // 1. Subsurface convex ceramic gradient body
                val bodyBrush = Brush.radialGradient(
                    colors = listOf(
                        lerp(spec.highlightColor, spec.primaryColor, 0.25f),
                        spec.primaryColor,
                        spec.depthColor
                    ),
                    center = Offset(size.width * 0.28f, size.height * 0.22f),
                    radius = size.maxDimension * 1.15f
                )

                // 2. Subtle warm bounce / lower ambient occlusion crescent
                val lowerDepthBrush = Brush.verticalGradient(
                    colorStops = arrayOf(
                        0.0f to Color.Transparent,
                        0.58f to Color.Transparent,
                        1.0f to Color.Black.copy(alpha = if (isDark) 0.34f else 0.24f)
                    ),
                    startY = 0f,
                    endY = size.height
                )

                // 3. Convex optical glass dome lens (upper specular highlight)
                val domeBrush = Brush.verticalGradient(
                    colorStops = arrayOf(
                        0.0f to Color.White.copy(alpha = 0.56f),
                        0.65f to Color.White.copy(alpha = 0.14f),
                        1.0f to Color.Transparent
                    ),
                    startY = 0f,
                    endY = size.height * 0.52f
                )

                // 4. Lower internal caustic gleam
                val causticBrush = Brush.radialGradient(
                    colors = listOf(
                        spec.highlightColor.copy(alpha = 0.42f),
                        Color.Transparent
                    ),
                    center = Offset(size.width * 0.72f, size.height * 0.90f),
                    radius = size.maxDimension * 0.52f
                )

                // 5. Cut-glass bevel rim
                val rimStrokePx = (if (isSelected) 1.6.dp else 1.0.dp).toPx()
                val rimBrush = Brush.linearGradient(
                    colorStops = arrayOf(
                        0.0f to Color.White.copy(alpha = if (isSelected) 0.92f else 0.68f),
                        0.38f to spec.highlightColor.copy(alpha = if (isSelected) 0.62f else 0.28f),
                        0.72f to spec.depthColor.copy(alpha = 0.45f),
                        1.0f to Color.White.copy(alpha = if (isSelected) 0.48f else 0.22f)
                    ),
                    start = Offset.Zero,
                    end = Offset(size.width, size.height)
                )

                onDrawBehind {
                    drawPath(path = outlinePath, brush = bodyBrush)
                    drawPath(path = outlinePath, brush = causticBrush)
                    drawPath(path = outlinePath, brush = lowerDepthBrush)

                    // Glossy dome reflection clipped tightly inside the medallion
                    clipPath(outlinePath) {
                        drawOval(
                            brush = domeBrush,
                            topLeft = Offset(size.width * 0.10f, -size.height * 0.18f),
                            size = Size(size.width * 0.80f, size.height * 0.64f)
                        )
                    }

                    // Crisp outer bevel stroke
                    val half = rimStrokePx / 2f
                    when (outline) {
                        is Outline.Rounded -> {
                            val rr = outline.roundRect
                            drawRoundRect(
                                brush = rimBrush,
                                topLeft = Offset(rr.left + half, rr.top + half),
                                size = Size(
                                    (rr.width - rimStrokePx).coerceAtLeast(0f),
                                    (rr.height - rimStrokePx).coerceAtLeast(0f)
                                ),
                                cornerRadius = CornerRadius(
                                    (rr.topLeftCornerRadius.x - half).coerceAtLeast(0f),
                                    (rr.topLeftCornerRadius.y - half).coerceAtLeast(0f)
                                ),
                                style = Stroke(width = rimStrokePx)
                            )
                        }
                        else -> drawPath(path = outlinePath, brush = rimBrush, style = Stroke(width = rimStrokePx))
                    }
                }
            },
        contentAlignment = Alignment.Center
    ) {
        // Subtle extruded contact shadow behind vector glyph for true 3D relief
        Icon(
            imageVector = spec.icon,
            contentDescription = null,
            tint = Color.Black.copy(alpha = 0.30f),
            modifier = Modifier
                .size(iconSize)
                .offset(x = 0.8.dp, y = 1.4.dp)
        )
        // Primary illuminated glyph
        Icon(
            imageVector = spec.icon,
            contentDescription = spec.label,
            tint = Color.White,
            modifier = Modifier.size(iconSize)
        )
    }
}

/**
 * Matching 3D optical medallion for Collaborative Space types.
 */
fun resolveSpaceTypeSpec(spaceType: String): CategoryVisualSpec = when (spaceType.trim().uppercase()) {
    "COUPLE" -> CategoryVisualSpec(
        id = "space_couple",
        label = "Couple",
        icon = Icons.Default.Favorite,
        primaryColor = Color(0xFFD65178),
        depthColor = Color(0xFF771E3A),
        highlightColor = Color(0xFFFFB2C9),
        group = "Space"
    )
    "ROOMMATES" -> CategoryVisualSpec(
        id = "space_roommates",
        label = "Roommates",
        icon = Icons.Default.Home,
        primaryColor = Color(0xFF0284C7),
        depthColor = Color(0xFF07466E),
        highlightColor = Color(0xFF7DD3FC),
        group = "Space"
    )
    "FAMILY" -> CategoryVisualSpec(
        id = "space_family",
        label = "Family",
        icon = Icons.Default.FamilyRestroom,
        primaryColor = Color(0xFF1DBF81),
        depthColor = Color(0xFF0B6644),
        highlightColor = Color(0xFF8FF5CD),
        group = "Space"
    )
    "TRIP" -> CategoryVisualSpec(
        id = "space_trip",
        label = "Trip",
        icon = Icons.Default.Luggage,
        primaryColor = Color(0xFFD97706),
        depthColor = Color(0xFF783B04),
        highlightColor = Color(0xFFFCD088),
        group = "Space"
    )
    else -> CategoryVisualSpec(
        id = "space_custom",
        label = "Custom",
        icon = Icons.Default.Groups,
        primaryColor = Color(0xFF0E949E),
        depthColor = Color(0xFF074E56),
        highlightColor = Color(0xFF82E7EF),
        group = "Space"
    )
}

@Composable
fun SpaceTypeBadge3D(
    spaceType: String,
    modifier: Modifier = Modifier,
    size: Dp = 48.dp,
    iconSize: Dp = size * 0.48f,
    shape: Shape = RoundedCornerShape(size * 0.30f),
    isSelected: Boolean = false,
    animateEntry: Boolean = false,
    showShadow: Boolean = true
) {
    val spec = remember(spaceType) { resolveSpaceTypeSpec(spaceType) }
    val reducedMotion = isReducedMotionEnabled()
    val isDark = LocalIsDarkTheme.current

    var appeared by remember { mutableStateOf(!animateEntry || reducedMotion) }
    LaunchedEffect(Unit) {
        if (animateEntry && !reducedMotion) appeared = true
    }

    val entryScale by animateFloatAsState(
        targetValue = when {
            !appeared -> 0.80f
            isSelected -> 1.07f
            else -> 1f
        },
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "space_badge3d_scale"
    )

    Box(
        modifier = modifier
            .size(size)
            .graphicsLayer {
                scaleX = entryScale
                scaleY = entryScale
            }
            .then(
                if (showShadow) {
                    Modifier.shadow(
                        elevation = if (isSelected) 10.dp else 5.dp,
                        shape = shape,
                        ambientColor = spec.depthColor.copy(alpha = if (isDark) 0.55f else 0.32f),
                        spotColor = spec.primaryColor.copy(alpha = if (isDark) 0.55f else 0.40f),
                        clip = false
                    )
                } else Modifier
            )
            .clip(shape),
        contentAlignment = Alignment.Center
    ) {
        CeramicMedallionFace(
            spec = spec,
            iconSize = iconSize,
            shape = shape,
            isSelected = isSelected,
            isDark = isDark
        )
    }
}

/**
 * Reusable 3D glass-ceramic medallion for arbitrary vector icons (Goals, Notifications,
 * Reports, Copilot action cards, and Settings) matching CategoryBadge3D pixel-for-pixel.
 */
@Composable
fun IconBadge3D(
    icon: ImageVector,
    primaryColor: Color,
    modifier: Modifier = Modifier,
    depthColor: Color = lerp(primaryColor, Color.Black, 0.44f),
    highlightColor: Color = lerp(primaryColor, Color.White, 0.48f),
    contentDescription: String? = null,
    size: Dp = 44.dp,
    iconSize: Dp = size * 0.48f,
    shape: Shape = RoundedCornerShape(size * 0.30f),
    isSelected: Boolean = false,
    animateEntry: Boolean = false,
    showShadow: Boolean = true
) {
    val spec = remember(icon, primaryColor, depthColor, highlightColor, contentDescription) {
        CategoryVisualSpec(
            id = contentDescription ?: "icon_3d",
            label = contentDescription ?: "",
            icon = icon,
            primaryColor = primaryColor,
            depthColor = depthColor,
            highlightColor = highlightColor,
            group = "UI"
        )
    }
    val reducedMotion = isReducedMotionEnabled()
    val isDark = LocalIsDarkTheme.current
    var appeared by remember { mutableStateOf(!animateEntry || reducedMotion) }
    LaunchedEffect(Unit) {
        if (animateEntry && !reducedMotion) appeared = true
    }
    val entryScale by animateFloatAsState(
        targetValue = when {
            !appeared -> 0.80f
            isSelected -> 1.07f
            else -> 1f
        },
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "icon_badge3d_scale"
    )

    Box(
        modifier = modifier
            .size(size)
            .graphicsLayer {
                scaleX = entryScale
                scaleY = entryScale
            }
            .then(
                if (showShadow) {
                    Modifier.shadow(
                        elevation = if (isSelected) 9.dp else 4.dp,
                        shape = shape,
                        ambientColor = depthColor.copy(alpha = if (isDark) 0.50f else 0.30f),
                        spotColor = primaryColor.copy(alpha = if (isDark) 0.50f else 0.38f),
                        clip = false
                    )
                } else Modifier
            )
            .clip(shape),
        contentAlignment = Alignment.Center
    ) {
        CeramicMedallionFace(
            spec = spec,
            iconSize = iconSize,
            shape = shape,
            isSelected = isSelected,
            isDark = isDark
        )
    }
}

/**
 * Tiny luminous 3D glass dot indicator used cleanly on headers / legend rows (zero emoji).
 */
@Composable
fun GlassAccentDot(color: Color, size: Dp = 8.dp, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(size)) {
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(lerp(color, Color.White, 0.55f), color, lerp(color, Color.Black, 0.25f)),
                center = Offset(this.size.width * 0.32f, this.size.height * 0.28f),
                radius = this.size.minDimension * 0.78f
            )
        )
    }
}
