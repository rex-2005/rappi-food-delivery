package com.example.rappi

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.random.Random

data class CartTotals(
  val subtotal: Double,
  val deliveryFee: Double,
  val serviceFee: Double,
  val discount: Double,
  val tip: Double,
  val walletUsed: Double,
  val total: Double,
)

class RappiStateHolder(context: Context) {
  private val prefs = context.getSharedPreferences("rappi_consumer_state_v1", Context.MODE_PRIVATE)

  var screen by mutableStateOf("splash")
  var history by mutableStateOf(listOf("splash"))
  var histIdx by mutableStateOf(0)
  var showScreenMap by mutableStateOf(false)
  var toastMessage by mutableStateOf<String?>(null)

  var onboardingStep by mutableStateOf(0)
  var userName by mutableStateOf("Sofia Mendoza")
  var userEmail by mutableStateOf("sofia.mendoza@email.com")
  var userPhone by mutableStateOf("+1 (555) 284-9102")
  var prefNotifications by mutableStateOf(true)
  var prefLocationSharing by mutableStateOf(true)
  var prefBiometric by mutableStateOf(false)

  var selectedAddressId by mutableStateOf("addr_home")
  var savedAddresses by mutableStateOf(defaultAddresses())

  var selectedStoreId by mutableStateOf("st_burger")
  var selectedItemId by mutableStateOf("m_b1")
  var selectedCategory by mutableStateOf("All")
  var selectedAisle by mutableStateOf("All")
  var searchQuery by mutableStateOf("")

  var favorites by mutableStateOf(setOf("st_burger", "st_pizza", "st_market"))
  var grocerySwaps by mutableStateOf(emptyMap<String, String>())
  var cart by mutableStateOf(defaultCart())
  var appliedCoupon by mutableStateOf<String?>("RAPPI20")
  var tipPct by mutableStateOf(10)
  var deliverySlot by mutableStateOf("priority")
  var handoverNote by mutableStateOf("Meet at door · QR Verification")

  var paymentMethods by mutableStateOf(defaultPaymentMethods())
  var selectedPaymentId by mutableStateOf("pm_visa")
  var useWalletCredits by mutableStateOf(false)

  var primeActive by mutableStateOf(false)
  var primePlan by mutableStateOf("monthly")

  var activeOrder by mutableStateOf(defaultActiveOrder())
  var checklistStates by mutableStateOf(mapOf("chk_1" to true, "chk_2" to true, "chk_3" to false))
  var qrVerified by mutableStateOf(false)
  var qrVerifiedAt by mutableStateOf<String?>(null)

  var sealIntact by mutableStateOf(true)
  var hotDispatch by mutableStateOf(68.4)
  var hotArrival by mutableStateOf(64.2)
  var coldDispatch by mutableStateOf(4.1)
  var coldArrival by mutableStateOf(5.3)
  var tempHistory by mutableStateOf(
    listOf(
      TempReading("9:26 AM", "Kitchen Seal Check", 68.4, 4.1),
      TempReading("9:33 AM", "Mid-Route Sensor", 66.1, 4.8),
      TempReading("9:39 AM", "Near Arrival Check", 64.2, 5.3),
    )
  )

  var orderRating by mutableStateOf(OrderRatingState())
  var riderChat by mutableStateOf(defaultRiderChat())
  var chatbotMessages by mutableStateOf(
    listOf(ChatMsg(false, "Hi Sofia! I’m Rappi Instant Care. Need help with active order #RP-84291 or something else?", "Now"))
  )
  var liveAgentMessages by mutableStateOf(
    listOf(ChatMsg(false, "Hello Sofia, this is Camila R. from Senior Support. I’ve pulled up order #RP-84291 and your latest check logs. How can I make this right?", "Now"))
  )

  var orderHistory by mutableStateOf(defaultOrderHistory())
  var refundRequests by mutableStateOf(defaultRefunds())
  var refundDraftOrderId by mutableStateOf("RP-84291")
  var walletBalance by mutableStateOf(24.50)
  var walletTransactions by mutableStateOf(defaultWalletTx())

  // Interactive modal states
  var showCouponSheet by mutableStateOf(false)
  var swapTargetItemId by mutableStateOf<String?>(null)
  var showAddAddressSheet by mutableStateOf(false)
  var showAddCardSheet by mutableStateOf(false)
  var showTopUpSheet by mutableStateOf(false)

  init {
    load()
  }

  private fun nowTime(): String = SimpleDateFormat("h:mm a", Locale.US).format(Date())

  fun toast(msg: String) {
    toastMessage = msg
  }

  fun go(id: String) {
    if (ALL_SCREENS.none { it.id == id }) return
    showScreenMap = false
    if (screen != id) {
      val trimmed = history.take(histIdx + 1).toMutableList()
      if (trimmed.lastOrNull() != id) {
        trimmed.add(id)
        if (trimmed.size > 60) trimmed.removeAt(0)
      }
      history = trimmed
      histIdx = trimmed.lastIndex
      screen = id
      save()
    }
  }

  fun goBack(): Boolean {
    if (showScreenMap) { showScreenMap = false; return true }
    if (showCouponSheet || swapTargetItemId != null || showAddAddressSheet || showAddCardSheet || showTopUpSheet) {
      showCouponSheet = false; swapTargetItemId = null; showAddAddressSheet = false; showAddCardSheet = false; showTopUpSheet = false
      return true
    }
    if (histIdx > 0) {
      histIdx -= 1
      screen = history[histIdx]
      save()
      return true
    }
    if (screen != "home" && screen != "splash") {
      go("home")
      return true
    }
    return false
  }

  fun goForward() {
    if (histIdx < history.lastIndex) {
      histIdx += 1
      screen = history[histIdx]
      save()
    }
  }

  fun selectedAddress(): SavedAddress =
    savedAddresses.firstOrNull { it.id == selectedAddressId } ?: savedAddresses.first()

  fun storeById(id: String): Store = STORES.firstOrNull { it.id == id } ?: STORES.first()

  fun cartCount(): Int = cart.sumOf { it.qty }

  fun cartTotals(): CartTotals {
    val subtotal = cart.sumOf { it.price * it.qty }
    val baseDelivery = if (subtotal > 0) when (deliverySlot) {
      "priority" -> 3.49
      "standard" -> 1.99
      else -> 0.99
    } else 0.0
    val serviceFee = if (subtotal > 0) min(2.99, (subtotal * 0.06 * 100).roundToInt() / 100.0) else 0.0
    val deliveryFee = if (primeActive && subtotal >= 12.0) 0.0 else baseDelivery
    val coupon = COUPONS.firstOrNull { it.code == appliedCoupon }
    var discount = 0.0
    if (coupon != null && subtotal >= coupon.min && subtotal > 0) {
      discount = when (coupon.type) {
        "percent" -> min(coupon.max, subtotal * coupon.value / 100.0)
        "flat" -> min(subtotal, coupon.value)
        "delivery" -> min(deliveryFee, coupon.value)
        else -> 0.0
      }
    }
    val tip = if (subtotal > 0) ((subtotal * tipPct / 100.0) * 100).roundToInt() / 100.0 else 0.0
    val preWallet = (subtotal + deliveryFee + serviceFee + tip - discount).coerceAtLeast(0.0)
    val walletUsed = if (useWalletCredits) min(walletBalance, preWallet) else 0.0
    val total = (preWallet - walletUsed).coerceAtLeast(0.0)
    return CartTotals(subtotal, deliveryFee, serviceFee, discount, tip, walletUsed, total)
  }

  fun addToCart(storeId: String, itemId: String, qty: Int = 1, options: String = "") {
    val store = storeById(storeId)
    val item = store.items.firstOrNull { it.id == itemId } ?: return
    val idx = cart.indexOfFirst { it.itemId == itemId && it.options == options }
    cart = if (idx >= 0) {
      cart.toMutableList().also { it[idx] = it[idx].copy(qty = it[idx].qty + qty) }
    } else {
      cart + CartItem("u_${System.currentTimeMillis()}_${Random.nextInt(999)}", store.id, store.name, item.id, item.name, item.price, qty, item.img, options)
    }
    save()
    toast("Added ${item.name} to cart")
  }

  fun updateCartQty(uid: String, delta: Int) {
    cart = cart.mapNotNull {
      if (it.uid == uid) {
        val next = it.qty + delta
        if (next <= 0) null else it.copy(qty = next)
      } else it
    }
    save()
  }

  fun toggleFavorite(storeId: String) {
    favorites = if (favorites.contains(storeId)) {
      toast("Removed from Favorites"); favorites - storeId
    } else {
      toast("Saved to Favorites"); favorites + storeId
    }
    save()
  }

  fun applyCoupon(raw: String) {
    val code = raw.trim().uppercase(Locale.US)
    val found = COUPONS.firstOrNull { it.code == code }
    if (found == null) {
      toast("Code not recognized. Try RAPPI20 or SAVE5.")
      return
    }
    appliedCoupon = found.code
    showCouponSheet = false
    save()
    toast("Coupon ${found.code} applied!")
  }

  fun removeCoupon() {
    appliedCoupon = null
    showCouponSheet = false
    save()
    toast("Coupon removed")
  }

  fun confirmSwap(origId: String, altId: String) {
    grocerySwaps = grocerySwaps + (origId to altId)
    val market = storeById("st_market")
    val alt = market.items.firstOrNull { it.id == altId }
    if (alt != null) {
      addToCart("st_market", alt.id, 1, "Smart swap selection")
      toast("Swapped with ${alt.name}")
    }
    swapTargetItemId = null
    save()
  }

  fun addAddress(label: String, street: String, city: String, note: String) {
    if (label.isBlank() || street.isBlank()) {
      toast("Enter label and street address"); return
    }
    val id = "addr_${System.currentTimeMillis()}"
    savedAddresses = savedAddresses + SavedAddress(id, label.trim(), street.trim(), city.trim().ifBlank { "Downtown" }, note.trim())
    selectedAddressId = id
    showAddAddressSheet = false
    save()
    toast("Saved \"$label\"")
  }

  fun deleteAddress(id: String) {
    if (savedAddresses.size <= 1) return
    savedAddresses = savedAddresses.filterNot { it.id == id }
    if (selectedAddressId == id) selectedAddressId = savedAddresses.first().id
    save()
  }

  fun addCard(brand: String, last4Raw: String, exp: String) {
    val last4 = last4Raw.filter { it.isDigit() }.takeLast(4).ifBlank { "7391" }
    val id = "pm_${System.currentTimeMillis()}"
    paymentMethods = listOf(PaymentMethod(id, brand, "•••• $last4", "Expires ${exp.ifBlank { "11/29" }}")) + paymentMethods
    selectedPaymentId = id
    showAddCardSheet = false
    save()
    toast("$brand •••• $last4 added")
  }

  fun topUpWallet(amount: Double) {
    walletBalance = ((walletBalance + amount) * 100).roundToInt() / 100.0
    walletTransactions = listOf(WalletTx("tx_${System.currentTimeMillis()}", "Wallet Top-Up", "Just now", amount, true)) + walletTransactions
    showTopUpSheet = false
    save()
    toast("+${formatMoney(amount)} added to Rappi Wallet")
  }

  fun placeOrder() {
    if (cart.isEmpty()) { toast("Your cart is empty"); return }
    val totals = cartTotals()
    val orderId = "RP-${Random.nextInt(85000, 99000)}"
    val first = cart.first()
    if (totals.walletUsed > 0) {
      walletBalance = (walletBalance - totals.walletUsed).coerceAtLeast(0.0)
      walletTransactions = listOf(WalletTx("tx_${System.currentTimeMillis()}", "Order Payment · $orderId", "Just now", -totals.walletUsed, false)) + walletTransactions
    }
    activeOrder = ActiveOrder(
      id = orderId,
      storeName = first.storeName,
      storeImg = first.img,
      status = "Order Confirmed",
      etaMins = if (deliverySlot == "priority") 18 else 29,
      progress = 18,
      total = totals.total,
      pin = Random.nextInt(1000, 9999).toString(),
      rider = RiderInfo("Mateo Silva", 4.94, 3480, "E-Bike · #EB-204", "+1 (555) 901-4420"),
      items = cart.mapIndexed { idx, c -> OrderCheckItem("chk_${idx}_${System.currentTimeMillis()}", c.name, c.qty, c.img, c.options.ifBlank { "Standard packed" }) },
    )
    checklistStates = emptyMap()
    qrVerified = false
    qrVerifiedAt = null
    orderRating = OrderRatingState()
    cart = emptyList()
    save()
    go("order_confirmed")
  }

  fun advanceRoute() {
    val next = if (activeOrder.progress >= 100) 18 else min(100, activeOrder.progress + 18)
    val eta = ((100 - next) / 6).coerceAtLeast(1)
    val status = when {
      next < 30 -> "Preparing"
      next < 55 -> "Picked Up"
      next < 90 -> "On the Way"
      else -> "Arriving Now"
    }
    activeOrder = activeOrder.copy(progress = next, etaMins = eta, status = status)
    save()
  }

  fun sendRiderMsg(text: String) {
    val t = text.trim(); if (t.isEmpty()) return
    riderChat = riderChat + ChatMsg(true, t, nowTime()) +
      ChatMsg(false, "Got it! I’ll follow that right away and see you very shortly.", nowTime())
    save()
  }

  fun verifyAllChecklist() {
    checklistStates = activeOrder.items.associate { it.id to true }
    save()
    toast("All items verified!")
    go("qr_handover")
  }

  fun toggleQrVerified() {
    qrVerified = !qrVerified
    qrVerifiedAt = if (qrVerified) nowTime() else null
    save()
    toast(if (qrVerified) "QR Handover verified!" else "Reset to unverified")
  }

  fun logArrivalTemp() {
    val hot = ((63.0 + Random.nextDouble() * 2.5) * 10).roundToInt() / 10.0
    val cold = ((4.2 + Random.nextDouble() * 1.4) * 10).roundToInt() / 10.0
    hotArrival = hot
    coldArrival = cold
    tempHistory = tempHistory + TempReading(nowTime(), "Arrival Door Check", hot, cold)
    save()
    toast("Logged: Hot ${hot}°C / Cold ${cold}°C")
  }

  fun sendBotMsg(text: String) {
    val t = text.trim(); if (t.isEmpty()) return
    val low = t.lowercase(Locale.US)
    val reply = when {
      "missing" in low -> "Sorry about the missing item! Tap Escalate to Live Agent below or submit a One-Tap Refund directly to your Rappi Wallet."
      "delay" in low -> "I checked GPS tracking: Mateo is currently ${activeOrder.etaMins} min away. I can keep watching or connect you to Camila R."
      "cold" in low -> "I’ve attached your thermal log (${hotArrival}°C arrival) so a live agent can process an instant wallet credit."
      "coupon" in low -> "You can apply RAPPI20, SAVE5, or FREEDEL anytime inside the Cart Coupon Drawer."
      else -> "I’ve logged that with your active order details. Want me to escalate to a live specialist or start a one-tap refund?"
    }
    chatbotMessages = chatbotMessages + ChatMsg(true, t, nowTime()) + ChatMsg(false, reply, nowTime())
    save()
  }

  fun escalateToAgent() {
    liveAgentMessages = liveAgentMessages + ChatMsg(false, "Hi Sofia, I reviewed your chatbot summary for order #${activeOrder.id}. I can issue an instant wallet credit right now if needed.", nowTime())
    save()
    go("live_agent")
  }

  fun sendAgentMsg(text: String) {
    val t = text.trim(); if (t.isEmpty()) return
    liveAgentMessages = liveAgentMessages + ChatMsg(true, t, nowTime()) +
      ChatMsg(false, "Thank you for confirming! Everything has been updated on your order record. You can also tap Claim \$5 Gesture Credit above anytime.", nowTime())
    save()
  }

  fun grantAgentCredit() {
    walletBalance = ((walletBalance + 5.0) * 100).roundToInt() / 100.0
    walletTransactions = listOf(WalletTx("tx_${System.currentTimeMillis()}", "Support Gesture Credit · Camila R.", "Just now", 5.0, true)) + walletTransactions
    liveAgentMessages = liveAgentMessages + ChatMsg(false, "Done! I added \$5.00 straight to your Rappi Wallet.", nowTime())
    save()
    toast("+\$5.00 credited to Rappi Wallet!")
  }

  fun reorderPast(orderId: String) {
    val order = orderHistory.firstOrNull { it.id == orderId } ?: return
    order.items.forEach { addToCart(order.storeId, it.itemId, it.qty) }
    go("cart")
  }

  fun submitRefund(orderId: String, storeName: String, reason: String, instantWallet: Boolean, amount: Double) {
    val id = "REF-${Random.nextInt(1100, 9900)}"
    val method = if (instantWallet) "Rappi Wallet Credit" else "Original Card"
    val rec = RefundRecord(id, orderId, storeName, reason, method, amount, if (instantWallet) 3 else 1, "Just now", credited = instantWallet)
    refundRequests = listOf(rec) + refundRequests
    if (instantWallet) {
      walletBalance = ((walletBalance + amount) * 100).roundToInt() / 100.0
      walletTransactions = listOf(WalletTx("tx_${System.currentTimeMillis()}", "Instant Refund · $id", "Just now", amount, true)) + walletTransactions
      toast("${formatMoney(amount)} instantly credited to Wallet!")
    } else {
      toast("Refund $id submitted")
    }
    save()
    go("refund_tracker")
  }

  fun advanceRefund(id: String) {
    refundRequests = refundRequests.map { r ->
      if (r.id == id && r.step < 3) {
        val next = r.step + 1
        var credited = r.credited
        if (next == 3 && !credited) {
          credited = true
          walletBalance = ((walletBalance + r.amount) * 100).roundToInt() / 100.0
          walletTransactions = listOf(WalletTx("tx_${System.currentTimeMillis()}", "Refund Credited · ${r.id}", "Just now", r.amount, true)) + walletTransactions
          toast("${formatMoney(r.amount)} credited to Wallet!")
        }
        r.copy(step = next, credited = credited)
      } else r
    }
    save()
  }

  fun resetAll() {
    prefs.edit().clear().apply()
    savedAddresses = defaultAddresses()
    selectedAddressId = "addr_home"
    favorites = setOf("st_burger", "st_pizza", "st_market")
    grocerySwaps = emptyMap()
    cart = defaultCart()
    appliedCoupon = "RAPPI20"
    primeActive = false
    activeOrder = defaultActiveOrder()
    checklistStates = mapOf("chk_1" to true, "chk_2" to true, "chk_3" to false)
    qrVerified = false
    qrVerifiedAt = null
    sealIntact = true
    orderRating = OrderRatingState()
    riderChat = defaultRiderChat()
    orderHistory = defaultOrderHistory()
    refundRequests = defaultRefunds()
    walletBalance = 24.50
    walletTransactions = defaultWalletTx()
    toast("Demo data reset")
    go("home")
  }

  fun save() {
    try {
      val root = JSONObject()
        .put("walletBalance", walletBalance)
        .put("primeActive", primeActive)
        .put("primePlan", primePlan)
        .put("appliedCoupon", appliedCoupon ?: "")
        .put("selectedAddressId", selectedAddressId)
        .put("qrVerified", qrVerified)
        .put("sealIntact", sealIntact)
        .put("favorites", JSONArray(favorites.toList()))
        .put("cart", JSONArray().apply {
          cart.forEach {
            put(JSONObject().put("uid", it.uid).put("storeId", it.storeId).put("storeName", it.storeName).put("itemId", it.itemId).put("name", it.name).put("price", it.price).put("qty", it.qty).put("img", it.img).put("options", it.options))
          }
        })
      prefs.edit().putString("state", root.toString()).apply()
    } catch (_: Exception) {}
  }

  private fun load() {
    try {
      val raw = prefs.getString("state", null) ?: return
      val root = JSONObject(raw)
      walletBalance = root.optDouble("walletBalance", walletBalance)
      primeActive = root.optBoolean("primeActive", primeActive)
      primePlan = root.optString("primePlan", primePlan)
      val c = root.optString("appliedCoupon", "RAPPI20")
      appliedCoupon = c.ifBlank { null }
      selectedAddressId = root.optString("selectedAddressId", selectedAddressId)
      qrVerified = root.optBoolean("qrVerified", qrVerified)
      sealIntact = root.optBoolean("sealIntact", sealIntact)
      root.optJSONArray("favorites")?.let { arr ->
        favorites = (0 until arr.length()).map { arr.getString(it) }.toSet()
      }
      root.optJSONArray("cart")?.let { arr ->
        cart = (0 until arr.length()).map { i ->
          val o = arr.getJSONObject(i)
          CartItem(o.getString("uid"), o.getString("storeId"), o.getString("storeName"), o.getString("itemId"), o.getString("name"), o.getDouble("price"), o.getInt("qty"), o.getString("img"), o.optString("options", ""))
        }
      }
    } catch (_: Exception) {}
  }
}

private fun defaultAddresses() = listOf(
  SavedAddress("addr_home", "Home", "742 Evergreen Terrace, Apt 4B", "Downtown", "Call lobby buzzer #04"),
  SavedAddress("addr_work", "Work Studio", "210 Market Street, Fl 6", "Financial District", "Drop at reception desk"),
  SavedAddress("addr_mom", "Parents House", "118 Oakridge Ave", "Westside", "Leave at side porch"),
)

private fun defaultCart() = listOf(
  CartItem("c1", "st_burger", "Smash Bros Burger Co.", "m_b1", "Double Smash Classic", 12.90, 1, RappiImages.BURGER, "Medium Well · Extra Cheddar"),
  CartItem("c2", "st_burger", "Smash Bros Burger Co.", "m_b3", "Crispy Truffle Fries", 5.40, 1, RappiImages.BURGER, "Garlic Aioli Dip"),
)

private fun defaultPaymentMethods() = listOf(
  PaymentMethod("pm_visa", "Visa", "•••• 4821", "Expires 09/28"),
  PaymentMethod("pm_mc", "Mastercard", "•••• 9104", "Expires 03/27"),
  PaymentMethod("pm_apple", "Apple Pay", "Express Touch", "Default mobile wallet"),
  PaymentMethod("pm_cash", "Cash on Delivery", "Pay rider", "Exact change appreciated"),
)

private fun defaultActiveOrder() = ActiveOrder(
  id = "RP-84291",
  storeName = "Smash Bros Burger Co.",
  storeImg = RappiImages.BURGER,
  status = "On the Way",
  etaMins = 8,
  progress = 68,
  total = 22.84,
  pin = "4729",
  rider = RiderInfo("Mateo Silva", 4.94, 3480, "E-Bike · #EB-204", "+1 (555) 901-4420"),
  items = listOf(
    OrderCheckItem("chk_1", "Double Smash Classic", 1, RappiImages.BURGER, "No raw onion · Extra cheddar"),
    OrderCheckItem("chk_2", "Crispy Truffle Fries", 1, RappiImages.BURGER, "Garlic aioli on side"),
    OrderCheckItem("chk_3", "Iced Vanilla Cold Brew", 1, RappiImages.COFFEE, "Sealed cold cup lid"),
  ),
)

private fun defaultRiderChat() = listOf(
  ChatMsg(false, "Hi Sofia! Just picked up your sealed order from Smash Bros. Everything is inside the thermal bag.", "9:27 AM"),
  ChatMsg(false, "I am 8 minutes away on Market St. Please keep your QR code ready for handover!", "9:38 AM"),
)

private fun defaultOrderHistory() = listOf(
  PastOrder("RP-83904", "Napoli Wood Oven", "st_pizza", "Dec 26 · 7:45 PM", 31.20, "Delivered", RappiImages.PIZZA, listOf(PastOrderItem("Margherita Verace", 1, 15.20, RappiImages.PIZZA, "m_p1"), PastOrderItem("Spicy Diavola Honey", 1, 17.80, RappiImages.PIZZA, "m_p2"))),
  PastOrder("RP-83412", "Rappi Turbo Market", "st_market", "Dec 23 · 11:10 AM", 18.96, "Delivered", RappiImages.GROCERY, listOf(PastOrderItem("Organic Hass Avocados (4pk)", 2, 4.99, RappiImages.PRODUCE, "g_1"), PastOrderItem("Whole Grain Country Loaf", 1, 5.29, RappiImages.BAKERY, "g_4"))),
  PastOrder("RP-82877", "La Calle Taquería", "st_tacos", "Dec 19 · 8:18 PM", 21.40, "Refunded", RappiImages.TACOS, listOf(PastOrderItem("Al Pastor Street Tacos (4)", 1, 11.50, RappiImages.TACOS, "m_t1"))),
)

private fun defaultRefunds() = listOf(
  RefundRecord("REF-1042", "RP-82877", "La Calle Taquería", "Missing side item", "Rappi Wallet Credit", 6.50, 3, "Dec 19 · 8:32 PM", credited = true)
)

private fun defaultWalletTx() = listOf(
  WalletTx("tx_1", "Cashback · Napoli Wood Oven", "Dec 26", 1.56, true),
  WalletTx("tx_2", "Refund · REF-1042", "Dec 19", 6.50, true),
  WalletTx("tx_3", "Wallet Top-Up · Visa ••4821", "Dec 15", 25.00, true),
  WalletTx("tx_4", "Order Payment · RP-82100", "Dec 12", -8.56, false),
)
