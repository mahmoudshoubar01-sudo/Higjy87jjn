package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.text.NumberFormat
import java.util.Locale

enum class StoreCategory(val label: String) {
    ALL("All"),
    AUDIO("Audio"),
    HOME("Home"),
    CARRY("Carry"),
    DESK("Desk"),
}

enum class SortOption(val label: String) {
    FEATURED("Featured"),
    PRICE_ASC("Price: Low to High"),
    PRICE_DESC("Price: High to Low"),
    TOP_RATED("Top Rated"),
}

enum class DeliveryMethod(
    val title: String,
    val eta: String,
    val baseCostCents: Int,
) {
    STANDARD("Standard Courier", "3–5 business days", 1200),
    EXPRESS("Express Air", "1–2 business days", 2400),
}

enum class PaymentOption(
    val title: String,
    val subtitle: String,
    val badgeLast4: String,
) {
    CARD("Saved Card", "Visa ending in 4242", "4242"),
    WALLET("Digital Wallet", "Instant express confirmation", "WALLET"),
    COD("Pay on Delivery", "Card or cash at your door", "COD"),
}

data class ColorOption(
    val name: String,
    val hex: Long,
)

@Entity(tableName = "products")
data class ProductEntity(
    @PrimaryKey val id: String,
    val name: String,
    val subtitle: String,
    val description: String,
    val category: String,
    val priceCents: Int,
    val originalPriceCents: Int? = null,
    val rating: Double,
    val reviewCount: Int,
    val badge: String? = null,
    val imageKey: String,
    val colorOptionsEncoded: String,
    val specs: String,
    val careNote: String,
    val inStockCount: Int,
    val isFeatured: Boolean,
) {
    fun parsedColors(): List<ColorOption> =
        colorOptionsEncoded.split("|").mapNotNull { entry ->
            val parts = entry.split(":")
            if (parts.size == 2) {
                val hexValue = parts[1].removePrefix("#").toLongOrNull(16)?.let { 0xFF000000L or it }
                if (hexValue != null) ColorOption(parts[0], hexValue) else null
            } else {
                null
            }
        }
}

@Entity(tableName = "cart_items")
data class CartItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val productId: String,
    val selectedColor: String,
    val quantity: Int,
    val addedAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "wishlist_items")
data class WishlistItemEntity(
    @PrimaryKey val productId: String,
    val addedAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "orders")
data class OrderEntity(
    @PrimaryKey(autoGenerate = true) val orderId: Long = 0,
    val orderNumber: String,
    val itemsEncoded: String,
    val itemCount: Int,
    val subtotalCents: Int,
    val shippingCents: Int,
    val discountCents: Int,
    val totalCents: Int,
    val promoCode: String?,
    val recipientName: String,
    val shippingAddress: String,
    val deliveryMethod: String,
    val paymentLabel: String,
    val status: String,
    val createdAt: Long = System.currentTimeMillis(),
) {
    fun parsedLineItems(): List<OrderLineSummary> =
        itemsEncoded.split(";;").mapNotNull { token ->
            val parts = token.split("|")
            if (parts.size >= 5) {
                OrderLineSummary(
                    productId = parts[0],
                    productName = parts[1],
                    color = parts[2],
                    quantity = parts[3].toIntOrNull() ?: 1,
                    unitPriceCents = parts[4].toIntOrNull() ?: 0,
                )
            } else {
                null
            }
        }
}

data class OrderLineSummary(
    val productId: String,
    val productName: String,
    val color: String,
    val quantity: Int,
    val unitPriceCents: Int,
)

data class CartItemWithProduct(
    val cartItem: CartItemEntity,
    val product: ProductEntity,
) {
    val lineTotalCents: Int get() = product.priceCents * cartItem.quantity
}

data class PromoApplication(
    val code: String,
    val description: String,
    val percentOff: Int = 0,
    val freeShipping: Boolean = false,
)

fun formatCents(cents: Int): String {
    val formatter = NumberFormat.getCurrencyInstance(Locale.US)
    if (cents % 100 == 0) {
        formatter.maximumFractionDigits = 0
    } else {
        formatter.maximumFractionDigits = 2
    }
    return formatter.format(cents / 100.0)
}

object CatalogSeed {
    val initialProducts: List<ProductEntity> = listOf(
        ProductEntity(
            id = "aether_headphones",
            name = "Aether Studio Headphones",
            subtitle = "Anodized aluminum & lambskin ANC wireless",
            description = "Engineered for unhurried listening sessions with 40mm custom beryllium-coated drivers, adaptive hybrid noise cancellation, and 45-hour USB-C battery endurance.",
            category = StoreCategory.AUDIO.label,
            priceCents = 28900,
            originalPriceCents = 34000,
            rating = 4.9,
            reviewCount = 142,
            badge = "Bestseller",
            imageKey = "photo_headphones",
            colorOptionsEncoded = "Warm Sand:#CBB79E|Obsidian:#252422|Sage Mist:#7A8B7E",
            specs = "40mm dynamic drivers • Bluetooth 5.4 & Lossless USB-C • 295g weight • Memory foam ear cushions",
            careNote = "Wipe aluminum yokes with a dry microfiber cloth. Store flat in included woven linen case.",
            inStockCount = 14,
            isFeatured = true,
        ),
        ProductEntity(
            id = "kuro_pourover",
            name = "Kuro Speckled Pour-Over Set",
            subtitle = "Wheel-thrown stoneware dripper, carafe & mug",
            description = "Small-batch stoneware fired in a reduction kiln for subtle iron flecking. The spiral internal ribs regulate extraction pace while the braided cord collar protects hands from heat.",
            category = StoreCategory.HOME.label,
            priceCents = 7400,
            originalPriceCents = null,
            rating = 4.8,
            reviewCount = 89,
            badge = "Handcrafted",
            imageKey = "photo_ceramics",
            colorOptionsEncoded = "Oat Speckle:#E2DACB|Slate Ash:#4E4C47",
            specs = "600ml server capacity • Uses standard 02 cone filters • Matte raw clay foot • Dishwasher safe",
            careNote = "Remove braided handle wrap before placing carafe in the dishwasher.",
            inStockCount = 9,
            isFeatured = true,
        ),
        ProductEntity(
            id = "field_canvas_tote",
            name = "Field Waxed Canvas Tote",
            subtitle = "18oz weatherproof Martexin canvas & bridle leather",
            description = "Built to stand upright on its own with a reinforced double-layer base, solid brass rivets, and a padded internal sleeve sized for up to a 16-inch laptop.",
            category = StoreCategory.CARRY.label,
            priceCents = 13800,
            originalPriceCents = null,
            rating = 4.9,
            reviewCount = 116,
            badge = "New",
            imageKey = "photo_tote",
            colorOptionsEncoded = "Olive Moss:#66684E|Espresso:#4B3728|Warm Sand:#CFC5B4",
            specs = "18oz waxed duck canvas • Vegetable-tanned leather straps • 22L capacity • Interior zip pocket",
            careNote = "Spot clean canvas with cold water and a soft brush. Condition leather straps annually.",
            inStockCount = 11,
            isFeatured = true,
        ),
        ProductEntity(
            id = "solis_desk_lamp",
            name = "Solis Brass Task Lamp",
            subtitle = "Warm-dimming 2700K architectural desk light",
            description = "Machined from solid spun brass with a weighted base and rotary stepless dimmer. Designed to cast a glare-free pool of warm ambient light across evening workspaces.",
            category = StoreCategory.DESK.label,
            priceCents = 16500,
            originalPriceCents = 19500,
            rating = 4.7,
            reviewCount = 54,
            badge = "Save 15%",
            imageKey = "art_lamp",
            colorOptionsEncoded = "Brushed Brass:#B99453|Matte Ink:#232220",
            specs = "CRI 95+ integrated LED • 2200K–3000K warm dim • Braided linen cord (2m) • 38cm height",
            careNote = "Unlacquered brass naturally develops a warm patina over time.",
            inStockCount = 6,
            isFeatured = true,
        ),
        ProductEntity(
            id = "mono_dac_speaker",
            name = "Mono Tabletop Speaker",
            subtitle = "Compact hi-fi bookshelf & portable acoustic cube",
            description = "Precision-milled enclosure housing a bespoke neodymium woofer and silk-dome tweeter for room-filling warmth at low listening volumes.",
            category = StoreCategory.AUDIO.label,
            priceCents = 14500,
            originalPriceCents = 17500,
            rating = 4.8,
            reviewCount = 67,
            badge = "Save 17%",
            imageKey = "art_speaker",
            colorOptionsEncoded = "Terracotta:#C85A32|Silver Mist:#B7B5AF|Charcoal:#272624",
            specs = "30W Class-D bi-amp • 18h battery • Tactile aluminum volume dial • Stereo pair capable",
            careNote = "Keep speaker grille free of dust with a soft brush.",
            inStockCount = 8,
            isFeatured = false,
        ),
        ProductEntity(
            id = "kanso_walnut_tray",
            name = "Kanso Walnut Catchall Tray",
            subtitle = "CNC-carved American black walnut valet tray",
            description = "Hand-finished with natural tung oil to showcase rich wood grain. Sized for keys, watches, eyewear, and everyday pocket essentials.",
            category = StoreCategory.DESK.label,
            priceCents = 5200,
            originalPriceCents = null,
            rating = 4.9,
            reviewCount = 93,
            badge = null,
            imageKey = "art_tray",
            colorOptionsEncoded = "Black Walnut:#6C4931|Smoked Oak:#3C3028",
            specs = "24cm × 14cm × 2.2cm • Cork anti-slip base pad • Satin natural oil finish",
            careNote = "Refresh annually with food-safe beeswax or tung oil.",
            inStockCount = 24,
            isFeatured = false,
        ),
        ProductEntity(
            id = "loom_merino_throw",
            name = "Loom Merino Throw Blanket",
            subtitle = "Herringbone 100% Australian extrafine wool",
            description = "Breathable, cloud-soft merino wool woven on shuttle looms with hand-twisted fringe ends for reading nooks and sofa layering.",
            category = StoreCategory.HOME.label,
            priceCents = 11800,
            originalPriceCents = null,
            rating = 4.8,
            reviewCount = 41,
            badge = "Seasonal",
            imageKey = "art_blanket",
            colorOptionsEncoded = "Rust Clay:#B5583B|Oat Cream:#DDD4C5|Forest Moss:#586E5C",
            specs = "140cm × 200cm • 100% extrafine merino • 520g total weight • Woven in Portugal",
            careNote = "Air out regularly or gentle dry clean only.",
            inStockCount = 7,
            isFeatured = false,
        ),
        ProductEntity(
            id = "atelier_brass_pen",
            name = "Atelier Brass Pen & Folio",
            subtitle = "Machined hexagonal rollerball & Smyth-sewn notebook",
            description = "Balanced solid brass pen paired with a 160-page lay-flat Japanese fountain-friendly paper notebook.",
            category = StoreCategory.DESK.label,
            priceCents = 4600,
            originalPriceCents = null,
            rating = 4.7,
            reviewCount = 128,
            badge = null,
            imageKey = "art_notebook",
            colorOptionsEncoded = "Raw Brass:#BA9B58|Charcoal:#2A2927",
            specs = "0.5mm Schmidt ceramic roller refill • 100gsm acid-free dotted paper • A5 format",
            careNote = "Standard Euro-style rollerball refills supported.",
            inStockCount = 30,
            isFeatured = false,
        ),
        ProductEntity(
            id = "nomad_tech_folio",
            name = "Nomad Leather Tech Organizer",
            subtitle = "Full-grain Italian leather cable & passport case",
            description = "Structured zip-around travel organizer with elastic cable loops, SD card slots, and a scratch-free suede divider.",
            category = StoreCategory.CARRY.label,
            priceCents = 9600,
            originalPriceCents = 11200,
            rating = 4.9,
            reviewCount = 77,
            badge = "Bestseller",
            imageKey = "art_folio",
            colorOptionsEncoded = "Cognac:#8F4B2A|Pitch Black:#1E1D1B",
            specs = "YKK Excella brass zipper • Full-grain vegetable-tanned leather • 21cm × 13cm × 4cm",
            careNote = "Keep away from prolonged moisture; buff gently with a soft cotton cloth.",
            inStockCount = 15,
            isFeatured = false,
        ),
        ProductEntity(
            id = "hana_espresso_duo",
            name = "Hana Espresso Cup Duo",
            subtitle = "Double-walled matte porcelain tasting cups (Set of 2)",
            description = "Handleless tactile cups with an unglazed satin exterior and glossy interior glaze that preserves crema and keeps fingers cool.",
            category = StoreCategory.HOME.label,
            priceCents = 4200,
            originalPriceCents = null,
            rating = 4.8,
            reviewCount = 63,
            badge = null,
            imageKey = "art_cups",
            colorOptionsEncoded = "Warm Ivory:#EFEAE1|Terracotta Rim:#C85A32",
            specs = "90ml capacity each • Set of 2 cups • Microwave & dishwasher safe",
            careNote = "Stackable profile; safe for daily espresso machines.",
            inStockCount = 19,
            isFeatured = false,
        ),
    )
}
