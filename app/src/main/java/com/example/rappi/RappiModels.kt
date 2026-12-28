package com.example.rappi

import androidx.compose.ui.graphics.Color

// Brand Palette
val RappiOrange = Color(0xFFFF441F)
val RappiOrangeDark = Color(0xFFD93212)
val RappiOrangeSoft = Color(0xFFFFF1ED)
val RappiSurface = Color(0xFFFAF7F4)
val RappiSurface2 = Color(0xFFF3EFEA)
val RappiText = Color(0xFF18181B)
val RappiText2 = Color(0xFF52525B)
val RappiText3 = Color(0xFF828691)
val RappiBorder = Color(0xFFECE7E2)
val RappiGreen = Color(0xFF0F9D58)
val RappiGreenSoft = Color(0xFFE6F6EE)
val RappiGreenDark = Color(0xFF0B7A43)
val RappiAmber = Color(0xFFE89600)
val RappiAmberSoft = Color(0xFFFFF6E0)
val RappiRed = Color(0xFFDC2626)
val RappiRedSoft = Color(0xFFFEEAEA)
val RappiBlue = Color(0xFF1D6FEB)
val RappiBlueSoft = Color(0xFFEAF2FF)

// Exact Image URLs (preserved verbatim)
object RappiImages {
  const val BURGER = "https://images.unsplash.com/photo-1568901346375-23c9450c58cd?auto=format&fit=crop&w=900&q=80"
  const val PIZZA = "https://images.unsplash.com/photo-1513104890138-7c749659a591?auto=format&fit=crop&w=900&q=80"
  const val SUSHI = "https://images.unsplash.com/photo-1579871494447-9667cp9f7e?auto=format&fit=crop&w=900&q=80"
  const val SUSHI_FALLBACK = "https://images.unsplash.com/photo-1553621042-f6e147245754?auto=format&fit=crop&w=900&q=80"
  const val TACOS = "https://images.unsplash.com/photo-1565299585323-38d6b0865b47?auto=format&fit=crop&w=900&q=80"
  const val GROCERY = "https://images.unsplash.com/photo-1542838132-92c53300491e?auto=format&fit=crop&w=900&q=80"
  const val PRODUCE = "https://images.unsplash.com/photo-1610832958506-aa56368176cf?auto=format&fit=crop&w=900&q=80"
  const val BAKERY = "https://images.unsplash.com/photo-1509440159596-0249088772ff?auto=format&fit=crop&w=900&q=80"
  const val SALAD = "https://images.unsplash.com/photo-1512621776951-a57141f2eefd?auto=format&fit=crop&w=900&q=80"
  const val COFFEE = "https://images.unsplash.com/photo-1509042239860-f550ce710b93?auto=format&fit=crop&w=900&q=80"
  const val PHARMACY = "https://images.unsplash.com/photo-1584308666744-24d5c474f2ae?auto=format&fit=crop&w=900&q=80"
}

data class ScreenDef(val id: String, val num: Int, val name: String, val group: String)

val ALL_SCREENS = listOf(
  ScreenDef("splash", 1, "Splash", "Welcome & Access"),
  ScreenDef("onboarding", 2, "Onboarding", "Welcome & Access"),
  ScreenDef("login", 3, "Login / Phone OTP", "Welcome & Access"),
  ScreenDef("location", 4, "Location Picker", "Welcome & Access"),
  ScreenDef("addresses", 5, "Saved Addresses", "Welcome & Access"),
  ScreenDef("home", 6, "Home Feed", "Discover & Browse"),
  ScreenDef("search", 7, "Global Search", "Discover & Browse"),
  ScreenDef("cat_food", 8, "Food & Restaurants", "Discover & Browse"),
  ScreenDef("cat_grocery", 9, "Grocery / Supermarket", "Discover & Browse"),
  ScreenDef("cat_pharmacy", 10, "Pharmacy & Essentials", "Discover & Browse"),
  ScreenDef("deals", 11, "Deals & Coupons Hub", "Discover & Browse"),
  ScreenDef("restaurant", 12, "Restaurant Page", "Store & Items"),
  ScreenDef("customize", 13, "Item Customization", "Store & Items"),
  ScreenDef("grocery_aisle", 14, "Grocery Aisle (Live Stock)", "Store & Items"),
  ScreenDef("favorites", 15, "Favorites / Saved Stores", "Store & Items"),
  ScreenDef("spotlight", 16, "Brand / Offer Spotlight", "Store & Items"),
  ScreenDef("cart", 17, "Cart & Coupon Drawer", "Checkout & Membership"),
  ScreenDef("checkout", 18, "Checkout & Delivery Slot", "Checkout & Membership"),
  ScreenDef("payments", 19, "Payment Methods", "Checkout & Membership"),
  ScreenDef("prime", 20, "Rappi Prime Saver Plan", "Checkout & Membership"),
  ScreenDef("order_confirmed", 21, "Order Confirmed", "Live Order & Handover"),
  ScreenDef("live_tracking", 22, "Live GPS Tracking Map", "Live Order & Handover"),
  ScreenDef("rider_chat", 23, "Rider Profile & Chat", "Live Order & Handover"),
  ScreenDef("checklist", 24, "Digital Order Checklist", "Live Order & Handover"),
  ScreenDef("qr_handover", 25, "QR Code Handover", "Live Order & Handover"),
  ScreenDef("temp_log", 26, "Food Quality & Temp Log", "Live Order & Handover"),
  ScreenDef("rate_order", 27, "Rate Order & Packaging", "Live Order & Handover"),
  ScreenDef("help_center", 28, "24/7 Help Center", "Support & Refunds"),
  ScreenDef("chatbot", 29, "Instant Support Chatbot", "Support & Refunds"),
  ScreenDef("live_agent", 30, "Live Agent Chat", "Support & Refunds"),
  ScreenDef("order_history", 31, "Order History", "Support & Refunds"),
  ScreenDef("refund_request", 32, "One-Tap Refund Request", "Support & Refunds"),
  ScreenDef("refund_tracker", 33, "Real-Time Refund Tracker", "Support & Refunds"),
  ScreenDef("wallet", 34, "Rappi Wallet & Credits", "Wallet & Account"),
  ScreenDef("profile", 35, "User Profile & Settings", "Wallet & Account"),
)

data class StoreItem(
  val id: String,
  val name: String,
  val desc: String = "",
  val price: Double,
  val img: String,
  val tag: String = "",
  val aisle: String = "",
  val unit: String = "",
  val stock: String = "in", // in, low, out
  val stockNote: String = "",
  val swapId: String = "",
)

data class Store(
  val id: String,
  val name: String,
  val type: String, // food, grocery, pharmacy
  val cuisine: String,
  val rating: Double,
  val reviews: String,
  val eta: String,
  val fee: Double,
  val dist: String,
  val promo: String,
  val img: String,
  val items: List<StoreItem>,
)

data class CouponDef(
  val code: String,
  val title: String,
  val desc: String,
  val type: String, // percent, flat, delivery
  val value: Double,
  val max: Double,
  val min: Double,
)

data class SavedAddress(val id: String, val label: String, val street: String, val city: String, val note: String)
data class CartItem(val uid: String, val storeId: String, val storeName: String, val itemId: String, val name: String, val price: Double, val qty: Int, val img: String, val options: String)
data class PaymentMethod(val id: String, val brand: String, val label: String, val sub: String)
data class RiderInfo(val name: String, val rating: Double, val deliveries: Int, val vehicle: String, val phone: String)
data class OrderCheckItem(val id: String, val name: String, val qty: Int, val img: String, val note: String)
data class ActiveOrder(val id: String, val storeName: String, val storeImg: String, val status: String, val etaMins: Int, val progress: Int, val total: Double, val pin: String, val rider: RiderInfo, val items: List<OrderCheckItem>)
data class TempReading(val time: String, val label: String, val hot: Double, val cold: Double)
data class ChatMsg(val fromMe: Boolean, val text: String, val time: String)
data class PastOrderItem(val name: String, val qty: Int, val price: Double, val img: String, val itemId: String)
data class PastOrder(val id: String, val storeName: String, val storeId: String, val date: String, val total: Double, val status: String, val img: String, val items: List<PastOrderItem>)
data class RefundRecord(val id: String, val orderId: String, val storeName: String, val reason: String, val method: String, val amount: Double, val step: Int, val date: String, val credited: Boolean = false)
data class WalletTx(val id: String, val title: String, val date: String, val amount: Double, val isCredit: Boolean)
data class OrderRatingState(val stars: Int = 0, val tags: Set<String> = emptySet(), val comment: String = "", val submitted: Boolean = false)

val COUPONS = listOf(
  CouponDef("RAPPI20", "20% off your order", "Max discount \$8.00 · Orders over \$15", "percent", 20.0, 8.0, 15.0),
  CouponDef("SAVE5", "\$5.00 instant off", "Valid on restaurants & grocery · Min \$18", "flat", 5.0, 5.0, 18.0),
  CouponDef("FREEDEL", "Free delivery fee", "Waives delivery fee up to \$3.99", "delivery", 3.99, 3.99, 0.0),
  CouponDef("BURGER10", "\$10 off Burger Week", "Featured combo orders over \$24", "flat", 10.0, 10.0, 24.0),
)

val STORES = listOf(
  Store(
    "st_burger", "Smash Bros Burger Co.", "food", "Burgers", 4.8, "2.4k", "18–26 min", 2.49, "1.2 km", "25% OFF", RappiImages.BURGER,
    listOf(
      StoreItem("m_b1", "Double Smash Classic", "Two seared Angus patties, aged cheddar, pickles, house sauce on brioche.", 12.90, RappiImages.BURGER, "Bestseller"),
      StoreItem("m_b2", "Truffle Mushroom Melt", "Swiss cheese, roasted cremini, caramelized onion, black truffle aioli.", 14.50, RappiImages.BURGER, "Chef Special"),
      StoreItem("m_b3", "Crispy Truffle Fries", "Hand-cut golden fries tossed in parmesan, herbs, and garlic dip.", 5.40, RappiImages.BURGER, "Side"),
      StoreItem("m_b4", "Iced Vanilla Cold Brew", "Small-batch arabica cold brew with sweet vanilla cream foam.", 4.75, RappiImages.COFFEE, "Drink"),
    )
  ),
  Store(
    "st_pizza", "Napoli Wood Oven", "food", "Pizza", 4.9, "1.9k", "22–32 min", 1.99, "1.6 km", "Free Drink", RappiImages.PIZZA,
    listOf(
      StoreItem("m_p1", "Margherita Verace", "San Marzano tomatoes, fior di latte mozzarella, fresh basil, EVOO.", 15.20, RappiImages.PIZZA, "Classic"),
      StoreItem("m_p2", "Spicy Diavola Honey", "Artisan pepperoni, Calabrian chili, hot wildflower honey drizzle.", 17.80, RappiImages.PIZZA, "Popular"),
      StoreItem("m_p3", "Garden Burrata Bowl", "Heirloom tomatoes, arugula, creamy burrata, balsamic glaze.", 11.90, RappiImages.SALAD, "Fresh"),
    )
  ),
  Store(
    "st_sushi", "Koi Sushi & Poke", "food", "Sushi", 4.7, "1.3k", "25–35 min", 2.99, "2.1 km", "2x1 Rolls", RappiImages.SUSHI,
    listOf(
      StoreItem("m_s1", "Salmon Avocado Roll (8pc)", "Line-caught salmon, Hass avocado, toasted sesame, yuzu soy.", 13.40, RappiImages.SUSHI, "Chilled"),
      StoreItem("m_s2", "Spicy Tuna Crispy Bowl", "Sushi rice, edamame, cucumber, mango, sriracha mayo crunch.", 15.90, RappiImages.SUSHI, "Bestseller"),
      StoreItem("m_s3", "Green Matcha Cooler", "Ceremonial oat latte served over crystal ice.", 5.20, RappiImages.COFFEE, "Drink"),
    )
  ),
  Store(
    "st_tacos", "La Calle Taquería", "food", "Tacos", 4.8, "3.1k", "15–22 min", 1.49, "0.9 km", "\$5 Off \$20", RappiImages.TACOS,
    listOf(
      StoreItem("m_t1", "Al Pastor Street Tacos (4)", "Char-grilled marinated pork, pineapple, cilantro, lime, corn tortilla.", 11.50, RappiImages.TACOS, "Hot Seller"),
      StoreItem("m_t2", "Birria Consomé Combo", "Slow-braised crispy cheese tacos with rich dipping broth.", 14.90, RappiImages.TACOS, "Favorite"),
      StoreItem("m_t3", "Fresh Guac & Chips", "Smashed Hass avocados, pico de gallo, sea-salt totopos.", 6.50, RappiImages.SALAD, "Share"),
    )
  ),
  Store(
    "st_green", "Verde Fresh Kitchen", "food", "Healthy", 4.9, "980", "16–24 min", 0.0, "1.1 km", "Free Delivery", RappiImages.SALAD,
    listOf(
      StoreItem("m_g1", "Mediterranean Harvest Bowl", "Farro, roasted chickpeas, cucumber, feta, herb tahini dressing.", 13.20, RappiImages.SALAD, "High Protein"),
      StoreItem("m_g2", "Avocado Sourdough Toast", "Artisan country loaf, poached egg, chili flakes, microgreens.", 9.80, RappiImages.BAKERY, "All-Day"),
      StoreItem("m_g3", "Oat Flat White", "Double espresso, silky steamed oat milk.", 4.60, RappiImages.COFFEE, "Cafe"),
    )
  ),
  Store(
    "st_cafe", "Roast & Crumb Bakery", "food", "Coffee", 4.8, "1.7k", "12–19 min", 1.29, "0.7 km", "Morning Bundle", RappiImages.COFFEE,
    listOf(
      StoreItem("m_c1", "Caramel Latte & Croissant", "Hot or iced double-shot latte paired with butter croissant.", 8.90, RappiImages.COFFEE, "Bundle"),
      StoreItem("m_c2", "Artisan Sourdough Boule", "Slow-fermented 36-hour crusted country loaf.", 6.80, RappiImages.BAKERY, "Warm"),
    )
  ),
  Store(
    "st_market", "Rappi Turbo Market", "grocery", "Grocery", 4.9, "5.2k", "10–15 min", 0.99, "0.6 km", "Live Stock", RappiImages.GROCERY,
    listOf(
      StoreItem("g_1", "Organic Hass Avocados (4pk)", price = 4.99, img = RappiImages.PRODUCE, aisle = "Produce", unit = "4 pcs · Ripe", stock = "in"),
      StoreItem("g_2", "Fresh Strawberries Basket", price = 3.99, img = RappiImages.PRODUCE, aisle = "Produce", unit = "450 g pack", stock = "low", stockNote = "Only 3 left"),
      StoreItem("g_3", "Artisan Sourdough Loaf", price = 5.49, img = RappiImages.BAKERY, aisle = "Bakery", unit = "600 g sliced", stock = "out", swapId = "g_4"),
      StoreItem("g_4", "Whole Grain Country Loaf", price = 5.29, img = RappiImages.BAKERY, aisle = "Bakery", unit = "580 g sliced", stock = "in"),
      StoreItem("g_5", "Cold-Pressed Orange Juice", price = 4.79, img = RappiImages.COFFEE, aisle = "Drinks", unit = "1 L bottle", stock = "in"),
      StoreItem("g_6", "Heirloom Salad Mix", price = 3.79, img = RappiImages.SALAD, aisle = "Produce", unit = "250 g tub", stock = "out", swapId = "g_7"),
      StoreItem("g_7", "Baby Spinach & Arugula Mix", price = 3.59, img = RappiImages.SALAD, aisle = "Produce", unit = "250 g tub", stock = "in"),
      StoreItem("g_8", "Free-Range Brown Eggs (12)", price = 5.19, img = RappiImages.GROCERY, aisle = "Dairy", unit = "Large · 12ct", stock = "low", stockNote = "4 cartons left"),
    )
  ),
  Store(
    "st_pharmacy", "VidaPlus 24/7 Pharmacy", "pharmacy", "Pharmacy", 4.9, "2.8k", "14–22 min", 1.49, "0.8 km", "24/7 Open", RappiImages.PHARMACY,
    listOf(
      StoreItem("ph_1", "Electrolyte Hydration Pack", "Citrus recovery sachets (10 count) with zinc & vitamin C.", 8.90, RappiImages.PHARMACY, "Wellness"),
      StoreItem("ph_2", "Daily Multivitamin Gummies", "60 chewables · immunity & energy support.", 14.50, RappiImages.PHARMACY, "Bestseller"),
      StoreItem("ph_3", "Gentle SPF 50+ Sunscreen", "Non-greasy broad-spectrum daily face lotion 100ml.", 16.20, RappiImages.PHARMACY, "Skincare"),
      StoreItem("ph_4", "First Aid Essentials Kit", "Bandages, antiseptic wipes, thermal pad, medical tape.", 12.40, RappiImages.PHARMACY, "Essentials"),
    )
  ),
)

fun formatMoney(v: Double): String = "\$" + String.format("%.2f", v)
