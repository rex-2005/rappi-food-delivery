package com.example.rappi

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun CartScreen(state: RappiStateHolder) {
  val t = state.cartTotals()
  val pct = (t.subtotal / 12.0).coerceIn(0.0, 1.0).toFloat()
  Column(modifier = Modifier.fillMaxSize().background(Color.White)) {
    RappiTopBar("Your Cart", state, subtitle = "${state.cartCount()} items", backTarget = "home")
    if (state.cart.isEmpty()) {
      Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(28.dp)) {
          Text("Your cart is empty", fontSize = 18.sp, fontWeight = FontWeight.Black)
          Spacer(Modifier.height(6.dp))
          Text("Add food, groceries, or pharmacy items to get started.", fontSize = 13.sp, color = RappiText2, textAlign = TextAlign.Center)
          Spacer(Modifier.height(14.dp))
          Button(onClick = { state.go("home") }, colors = ButtonDefaults.buttonColors(containerColor = RappiOrange)) { Text("Start Exploring") }
        }
      }
      return
    }
    LazyColumn(modifier = Modifier.weight(1f), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
      item {
        Surface(color = RappiSurface, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
          Column(modifier = Modifier.padding(12.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
              Text(
                if (state.primeActive) "Prime Free Delivery unlocked!"
                else if (t.subtotal >= 12.0) "Free delivery threshold reached!"
                else "Add ${formatMoney(12.0 - t.subtotal)} for Prime \$0 delivery",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
              )
              Text("Prime", fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, color = RappiOrange, modifier = Modifier.clickable { state.go("prime") })
            }
            Spacer(Modifier.height(6.dp))
            LinearProgressIndicator(progress = { pct }, color = RappiOrange, trackColor = RappiBorder, modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(99.dp)))
          }
        }
      }
      items(state.cart, key = { it.uid }) { it ->
        Surface(shape = RoundedCornerShape(14.dp), border = BorderStroke(1.dp, RappiBorder), modifier = Modifier.fillMaxWidth()) {
          Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            RappiImage(it.img, it.name, modifier = Modifier.size(58.dp).clip(RoundedCornerShape(12.dp)))
            Column(modifier = Modifier.weight(1f)) {
              Text(it.storeName, fontSize = 10.sp, color = RappiText3)
              Text(it.name, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
              if (it.options.isNotBlank()) Text(it.options, fontSize = 11.sp, color = RappiText2, maxLines = 1, overflow = TextOverflow.Ellipsis)
              Text(formatMoney(it.price * it.qty), fontWeight = FontWeight.Black, fontSize = 13.sp)
            }
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.clip(RoundedCornerShape(99.dp)).background(RappiSurface)) {
              IconButton(onClick = { state.updateCartQty(it.uid, -1) }) { Text("−", fontSize = 18.sp, fontWeight = FontWeight.Bold) }
              Text("${it.qty}", fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
              IconButton(onClick = { state.updateCartQty(it.uid, 1) }) { Text("+", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = RappiOrange) }
            }
          }
        }
      }
      item {
        Surface(
          color = RappiOrangeSoft,
          shape = RoundedCornerShape(14.dp),
          border = BorderStroke(1.dp, Color(0xFFF3B4A4)),
          modifier = Modifier.fillMaxWidth().clickable { state.showCouponSheet = true },
        ) {
          Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Icon(Icons.Default.LocalOffer, contentDescription = null, tint = RappiOrange)
            Column(modifier = Modifier.weight(1f)) {
              Text(state.appliedCoupon?.let { "Coupon $it applied" } ?: "Apply a Coupon", fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
              Text(if (t.discount > 0) "Saving ${formatMoney(t.discount)} on this order" else "Tap to open Coupon Drawer", fontSize = 11.sp, color = RappiText2)
            }
            Text(if (state.appliedCoupon != null) "Change" else "View", fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, color = RappiOrange)
          }
        }
      }
      item {
        Text("Tip your courier", fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          listOf(0, 5, 10, 15).forEach { p ->
            FilterChip(selected = state.tipPct == p, onClick = { state.tipPct = p; state.save() }, label = { Text(if (p == 0) "Other" else "$p%") }, modifier = Modifier.weight(1f))
          }
        }
      }
      item {
        Surface(color = RappiSurface, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
          Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            SummaryRow("Subtotal", formatMoney(t.subtotal))
            SummaryRow("Delivery fee", if (t.deliveryFee == 0.0) "Free" else formatMoney(t.deliveryFee), valueColor = if (t.deliveryFee == 0.0) RappiGreen else RappiText)
            SummaryRow("Service fee", formatMoney(t.serviceFee))
            SummaryRow("Courier tip (${state.tipPct}%)", formatMoney(t.tip))
            if (t.discount > 0) SummaryRow("Coupon (${state.appliedCoupon})", "−${formatMoney(t.discount)}", valueColor = RappiGreen)
            HorizontalDivider(color = RappiBorder, modifier = Modifier.padding(vertical = 4.dp))
            SummaryRow("Total", formatMoney(t.total), bold = true)
          }
        }
      }
    }
    Surface(color = Color.White, shadowElevation = 8.dp) {
      Button(
        onClick = { state.go("checkout") },
        colors = ButtonDefaults.buttonColors(containerColor = RappiOrange),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth().padding(14.dp).height(50.dp),
      ) { Text("Continue to Checkout · ${formatMoney(t.total)}", fontWeight = FontWeight.ExtraBold) }
    }
  }
}

@Composable
private fun SummaryRow(label: String, value: String, valueColor: Color = RappiText, bold: Boolean = false) {
  Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
    Text(label, fontSize = if (bold) 16.sp else 13.sp, fontWeight = if (bold) FontWeight.Black else FontWeight.Normal, color = if (bold) RappiText else RappiText2)
    Text(value, fontSize = if (bold) 16.sp else 13.sp, fontWeight = if (bold) FontWeight.Black else FontWeight.Bold, color = valueColor)
  }
}

@Composable
fun CheckoutScreen(state: RappiStateHolder) {
  val addr = state.selectedAddress()
  val t = state.cartTotals()
  val pm = state.paymentMethods.firstOrNull { it.id == state.selectedPaymentId } ?: state.paymentMethods.first()
  Column(modifier = Modifier.fillMaxSize().background(Color.White)) {
    RappiTopBar("Checkout & Slot", state, backTarget = "cart")
    LazyColumn(modifier = Modifier.weight(1f), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
      item {
        Surface(shape = RoundedCornerShape(14.dp), border = BorderStroke(1.dp, RappiBorder), modifier = Modifier.fillMaxWidth().clickable { state.go("addresses") }) {
          Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Icon(Icons.Default.LocationOn, contentDescription = null, tint = RappiOrange)
            Column(modifier = Modifier.weight(1f)) {
              Text(addr.label, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
              Text(addr.street, fontSize = 12.sp, color = RappiText2)
            }
            Text("Edit", color = RappiOrange, fontWeight = FontWeight.Bold, fontSize = 12.sp)
          }
        }
      }
      item { Text("Delivery Slot", fontWeight = FontWeight.ExtraBold, fontSize = 14.sp) }
      items(
        listOf(
          Triple("priority", "Priority Express", "15–25 min · Direct route · \$3.49"),
          Triple("standard", "Standard Delivery", "28–38 min · Eco route · \$1.99"),
          Triple("scheduled", "Scheduled Window", "Today 12:30–1:00 PM · \$0.99"),
        )
      ) { (id, title, sub) ->
        val sel = state.deliverySlot == id
        Surface(shape = RoundedCornerShape(14.dp), color = if (sel) RappiOrangeSoft else Color.White, border = BorderStroke(1.dp, if (sel) RappiOrange else RappiBorder), modifier = Modifier.fillMaxWidth().clickable { state.deliverySlot = id; state.save() }) {
          Row(modifier = Modifier.padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Column { Text(title, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp); Text(sub, fontSize = 11.sp, color = RappiText2) }
            if (sel) StatusPill("Selected")
          }
        }
      }
      item {
        Surface(shape = RoundedCornerShape(14.dp), border = BorderStroke(1.dp, RappiBorder), modifier = Modifier.fillMaxWidth().clickable { state.go("payments") }) {
          Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Icon(Icons.Default.CreditCard, contentDescription = null, tint = RappiText)
            Column(modifier = Modifier.weight(1f)) {
              Text("${pm.brand} ${pm.label}", fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
              Text(pm.sub, fontSize = 11.sp, color = RappiText2)
            }
            Text("Switch", color = RappiOrange, fontWeight = FontWeight.Bold, fontSize = 12.sp)
          }
        }
      }
      item {
        Surface(color = RappiSurface, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
          Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
            Column {
              Text("Use Rappi Wallet Credits", fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
              Text("Available: ${formatMoney(state.walletBalance)}", fontSize = 11.sp, color = RappiText2)
            }
            Switch(checked = state.useWalletCredits, onCheckedChange = { state.useWalletCredits = it; state.save() }, colors = SwitchDefaults.colors(checkedTrackColor = RappiGreen))
          }
        }
      }
    }
    Surface(color = Color.White, shadowElevation = 8.dp) {
      Button(onClick = { state.placeOrder() }, colors = ButtonDefaults.buttonColors(containerColor = RappiOrange), shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth().padding(14.dp).height(50.dp)) {
        Text("Place Order · ${formatMoney(t.total)}", fontWeight = FontWeight.ExtraBold)
      }
    }
  }
}

@Composable
fun PaymentsScreen(state: RappiStateHolder) {
  Column(modifier = Modifier.fillMaxSize().background(Color.White)) {
    RappiTopBar("Payment Methods", state, backTarget = "checkout")
    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
      items(state.paymentMethods) { pm ->
        val sel = state.selectedPaymentId == pm.id
        Surface(shape = RoundedCornerShape(14.dp), color = if (sel) RappiOrangeSoft else Color.White, border = BorderStroke(1.dp, if (sel) RappiOrange else RappiBorder), modifier = Modifier.fillMaxWidth().clickable { state.selectedPaymentId = pm.id; state.save(); state.toast("Selected ${pm.brand}") }) {
          Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Icon(Icons.Default.CreditCard, contentDescription = null, tint = if (sel) RappiOrange else RappiText2)
            Column(modifier = Modifier.weight(1f)) {
              Text("${pm.brand} ${pm.label}", fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
              Text(pm.sub, fontSize = 12.sp, color = RappiText2)
            }
            if (sel) StatusPill("Active")
          }
        }
      }
      item {
        OutlinedButton(onClick = { state.showAddCardSheet = true }, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth().height(48.dp)) {
          Text("+ Add Credit or Debit Card")
        }
      }
    }
  }
}

@Composable
fun PrimeScreen(state: RappiStateHolder) {
  Column(modifier = Modifier.fillMaxSize().background(Color.White)) {
    RappiTopBar("Rappi Prime", state, subtitle = "Delivery Saver Plan", backTarget = "home")
    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
      item {
        Box(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(Brush.linearGradient(listOf(RappiText, Color(0xFF362018)))).padding(20.dp)) {
          Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
              RappiMustacheLogo(color = RappiOrange, width = 42.dp)
              StatusPill(if (state.primeActive) "ACTIVE MEMBER" else "30-DAY FREE TRIAL", bg = if (state.primeActive) RappiGreen else RappiOrange, fg = Color.White)
            }
            Text("\$0 Delivery Fees.\nUnlimited Orders.", color = Color.White, fontSize = 23.sp, fontWeight = FontWeight.Black)
            Text("Members save an average of \$42.60/month.", color = Color.White.copy(alpha = 0.82f), fontSize = 12.sp)
          }
        }
      }
      item {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
          listOf(Triple("monthly", "MONTHLY", "\$6.99/mo"), Triple("annual", "ANNUAL · -30%", "\$4.89/mo")).forEach { (id, lbl, pr) ->
            val sel = state.primePlan == id
            Surface(shape = RoundedCornerShape(14.dp), color = if (sel) RappiOrangeSoft else Color.White, border = BorderStroke(1.dp, if (sel) RappiOrange else RappiBorder), modifier = Modifier.weight(1f).clickable { state.primePlan = id; state.save() }) {
              Column(modifier = Modifier.padding(14.dp)) {
                Text(lbl, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, color = if (id == "annual") RappiOrange else RappiText3)
                Text(pr, fontSize = 18.sp, fontWeight = FontWeight.Black, modifier = Modifier.padding(top = 4.dp))
              }
            }
          }
        }
      }
      item {
        Surface(color = RappiSurface, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
          Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(
              "Free delivery on orders \$12+ from restaurants & markets",
              "Priority insulated bag dispatch during peak hours",
              "Extra 5% cashback credited to Rappi Wallet",
              "Exclusive member coupons every Friday",
            ).forEach { perk ->
              Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("✓", color = RappiGreen, fontWeight = FontWeight.Black)
                Text(perk, fontSize = 13.sp, color = RappiText)
              }
            }
          }
        }
      }
      item {
        Button(
          onClick = { state.primeActive = !state.primeActive; state.save(); state.toast(if (state.primeActive) "Rappi Prime activated!" else "Prime paused") },
          colors = ButtonDefaults.buttonColors(containerColor = if (state.primeActive) RappiText else RappiOrange),
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier.fillMaxWidth().height(50.dp),
        ) { Text(if (state.primeActive) "Pause / Cancel Membership" else "Start Free Trial & Unlock \$0 Fees", fontWeight = FontWeight.ExtraBold) }
      }
    }
  }
}

@Composable
fun OrderConfirmedScreen(state: RappiStateHolder) {
  val o = state.activeOrder
  Column(modifier = Modifier.fillMaxSize().background(Color.White).padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
    Surface(color = RappiGreen, shape = CircleShape, modifier = Modifier.size(76.dp)) {
      Box(contentAlignment = Alignment.Center) { Icon(Icons.Default.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(40.dp)) }
    }
    Spacer(Modifier.height(14.dp))
    StatusPill("ORDER CONFIRMED", RappiGreenSoft, RappiGreenDark)
    Text("We’ve got your order!", fontSize = 24.sp, fontWeight = FontWeight.Black, modifier = Modifier.padding(top = 8.dp))
    Text("${o.id} · ${o.storeName} · ETA ${o.etaMins}–${o.etaMins + 5} min", fontSize = 13.sp, color = RappiText2, textAlign = TextAlign.Center)
    Spacer(Modifier.height(18.dp))
    Surface(color = RappiSurface, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
      Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
          Text("Handover PIN", fontWeight = FontWeight.Bold)
          StatusPill(o.pin)
        }
        Text("${o.items.size} items packed · Total paid ${formatMoney(o.total)}", fontSize = 12.sp, color = RappiText2)
      }
    }
    Spacer(Modifier.height(18.dp))
    Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
      Button(onClick = { state.go("live_tracking") }, colors = ButtonDefaults.buttonColors(containerColor = RappiOrange), shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth().height(48.dp)) { Text("Track Live on GPS Map", fontWeight = FontWeight.ExtraBold) }
      OutlinedButton(onClick = { state.go("checklist") }, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth().height(46.dp)) { Text("Open Digital Order Checklist") }
      OutlinedButton(onClick = { state.go("qr_handover") }, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth().height(46.dp)) { Text("Show QR Verification Code") }
      TextButton(onClick = { state.go("home") }) { Text("Back to Home Feed", color = RappiOrange, fontWeight = FontWeight.Bold) }
    }
  }
}

@Composable
fun LiveTrackingScreen(state: RappiStateHolder) {
  val o = state.activeOrder
  val labels = listOf("Order Confirmed", "Kitchen Preparing", "Picked Up · Sealed", "On the Way", "Arriving Now")
  val stepIdx = when { o.progress < 25 -> 0; o.progress < 50 -> 1; o.progress < 80 -> 2; o.progress < 98 -> 3; else -> 4 }
  Column(modifier = Modifier.fillMaxSize().background(Color.White)) {
    RappiTopBar("Live Tracking · ${o.id}", state, subtitle = "${labels[stepIdx]} · ${o.etaMins} min", backTarget = "home")
    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
      item {
        Surface(shape = RoundedCornerShape(18.dp), border = BorderStroke(1.dp, RappiBorder), modifier = Modifier.fillMaxWidth().height(230.dp)) {
          Box {
            AnimatedGpsMap(progress = o.progress, modifier = Modifier.fillMaxSize())
            Surface(color = Color.White, shape = RoundedCornerShape(10.dp), shadowElevation = 2.dp, modifier = Modifier.padding(10.dp)) {
              Text(if (o.etaMins <= 1) "Arriving outside!" else "ETA ${o.etaMins} min · Smart route", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp))
            }
            Button(onClick = { state.advanceRoute() }, colors = ButtonDefaults.buttonColors(containerColor = RappiText), modifier = Modifier.align(Alignment.BottomEnd).padding(10.dp)) {
              Text("Advance +18%", fontSize = 11.sp)
            }
          }
        }
      }
      item {
        Surface(shape = RoundedCornerShape(14.dp), border = BorderStroke(1.dp, RappiBorder), modifier = Modifier.fillMaxWidth()) {
          Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Surface(color = RappiOrangeSoft, shape = CircleShape, modifier = Modifier.size(44.dp)) {
              Box(contentAlignment = Alignment.Center) { Text("MS", fontWeight = FontWeight.Black, color = RappiOrangeDark) }
            }
            Column(modifier = Modifier.weight(1f)) {
              Text(o.rider.name, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
              Text("${o.rider.vehicle} · ★ ${o.rider.rating}", fontSize = 11.sp, color = RappiText2)
            }
            Button(onClick = { state.go("rider_chat") }, colors = ButtonDefaults.buttonColors(containerColor = RappiOrangeSoft, contentColor = RappiOrangeDark)) { Text("Chat", fontSize = 12.sp) }
          }
        }
      }
      item {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = { state.go("checklist") }, modifier = Modifier.weight(1f)) { Text("✓ Checklist (${state.checklistStates.values.count { it }}/${o.items.size})", fontSize = 11.sp) }
            OutlinedButton(onClick = { state.go("qr_handover") }, modifier = Modifier.weight(1f)) { Text("QR Handover", fontSize = 11.sp) }
          }
          Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = { state.go("temp_log") }, modifier = Modifier.weight(1f)) { Text("Temp: ${state.hotArrival}°C", fontSize = 11.sp) }
            OutlinedButton(onClick = { state.go("rate_order") }, modifier = Modifier.weight(1f)) { Text("Rate Order", fontSize = 11.sp) }
          }
        }
      }
      item {
        Surface(color = RappiSurface, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
          Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            labels.forEachIndexed { i, lb ->
              Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Box(
                  modifier = Modifier.size(20.dp).clip(CircleShape).background(if (i < stepIdx) RappiGreen else if (i == stepIdx) RappiOrange else RappiBorder),
                  contentAlignment = Alignment.Center,
                ) { if (i < stepIdx) Text("✓", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Black) }
                Text(lb, fontSize = 13.sp, fontWeight = if (i == stepIdx) FontWeight.ExtraBold else FontWeight.Medium, color = if (i <= stepIdx) RappiText else RappiText3)
              }
            }
          }
        }
      }
    }
  }
}

@Composable
fun ChatScreenBase(
  title: String,
  subtitle: String,
  backTarget: String,
  messages: List<ChatMsg>,
  quickReplies: List<String>,
  state: RappiStateHolder,
  onSend: (String) -> Unit,
  bannerContent: (@Composable () -> Unit)? = null,
) {
  var input by remember { mutableStateOf("") }
  Column(modifier = Modifier.fillMaxSize().background(Color.White)) {
    RappiTopBar(title, state, subtitle = subtitle, backTarget = backTarget)
    bannerContent?.invoke()
    LazyColumn(modifier = Modifier.weight(1f), contentPadding = PaddingValues(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
      items(messages) { m ->
        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = if (m.fromMe) Alignment.CenterEnd else Alignment.CenterStart) {
          Surface(color = if (m.fromMe) RappiOrange else RappiSurface, shape = RoundedCornerShape(16.dp), border = if (m.fromMe) null else BorderStroke(1.dp, RappiBorder), modifier = Modifier.widthIn(max = 280.dp)) {
            Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)) {
              Text(m.text, color = if (m.fromMe) Color.White else RappiText, fontSize = 13.sp)
              Text(m.time, color = (if (m.fromMe) Color.White else RappiText3).copy(alpha = 0.72f), fontSize = 10.sp, modifier = Modifier.padding(top = 3.dp))
            }
          }
        }
      }
      item {
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.padding(top = 6.dp)) {
          items(quickReplies) { q -> AssistChip(onClick = { onSend(q) }, label = { Text(q, fontSize = 11.sp) }) }
        }
      }
    }
    Surface(color = Color.White, shadowElevation = 6.dp) {
      Row(modifier = Modifier.fillMaxWidth().padding(10.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(value = input, onValueChange = { input = it }, placeholder = { Text("Type a message...") }, singleLine = true, modifier = Modifier.weight(1f))
        IconButton(onClick = { onSend(input); input = "" }, modifier = Modifier.clip(CircleShape).background(RappiOrange)) {
          Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send", tint = Color.White)
        }
      }
    }
  }
}

@Composable
fun DigitalChecklistScreen(state: RappiStateHolder) {
  val items = state.activeOrder.items
  val done = items.count { state.checklistStates[it.id] == true }
  val pct = if (items.isEmpty()) 0 else (done * 100 / items.size)
  Column(modifier = Modifier.fillMaxSize().background(Color.White)) {
    RappiTopBar("Digital Order Checklist", state, subtitle = "$done of ${items.size} verified", backTarget = "live_tracking")
    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
      item {
        Surface(color = RappiSurface, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
          Column(modifier = Modifier.padding(12.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
              Text("Handover Verification Progress", fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
              StatusPill("$pct%", if (pct == 100) RappiGreenSoft else RappiOrangeSoft, if (pct == 100) RappiGreenDark else RappiOrangeDark)
            }
            Spacer(Modifier.height(6.dp))
            LinearProgressIndicator(progress = { pct / 100f }, color = if (pct == 100) RappiGreen else RappiOrange, trackColor = RappiBorder, modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(99.dp)))
          }
        }
      }
      items(items) { item ->
        val ok = state.checklistStates[item.id] == true
        Surface(
          shape = RoundedCornerShape(14.dp),
          color = if (ok) RappiGreenSoft else Color.White,
          border = BorderStroke(1.dp, if (ok) RappiGreen else RappiBorder),
          modifier = Modifier.fillMaxWidth().clickable { state.checklistStates = state.checklistStates + (item.id to !ok) },
        ) {
          Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            RappiImage(item.img, item.name, modifier = Modifier.size(52.dp).clip(RoundedCornerShape(10.dp)))
            Column(modifier = Modifier.weight(1f)) {
              Text("${item.qty}× ${item.name}", fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
              Text(item.note, fontSize = 11.sp, color = RappiText2)
            }
            Checkbox(checked = ok, onCheckedChange = { checked -> state.checklistStates = state.checklistStates + (item.id to checked) }, colors = CheckboxDefaults.colors(checkedColor = RappiGreen))
          }
        }
      }
      item {
        Button(onClick = { state.verifyAllChecklist() }, colors = ButtonDefaults.buttonColors(containerColor = RappiGreen), shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth().height(48.dp)) {
          Text(if (pct == 100) "All Items Verified · Show QR →" else "Mark All Verified & Continue", fontWeight = FontWeight.ExtraBold)
        }
        Spacer(Modifier.height(8.dp))
        OutlinedButton(onClick = { state.refundDraftOrderId = state.activeOrder.id; state.go("refund_request") }, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
          Text("Report Missing / Damaged Item")
        }
      }
    }
  }
}

@Composable
fun QrHandoverScreen(state: RappiStateHolder) {
  val o = state.activeOrder
  Column(modifier = Modifier.fillMaxSize().background(Color.White)) {
    RappiTopBar("QR Handover", state, subtitle = "Order ${o.id}", backTarget = "live_tracking")
    Column(modifier = Modifier.fillMaxSize().padding(18.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(14.dp)) {
      Surface(shape = RoundedCornerShape(20.dp), border = BorderStroke(1.dp, RappiBorder), color = Color.White, shadowElevation = 2.dp, modifier = Modifier.fillMaxWidth()) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(22.dp)) {
          StatusPill(if (state.qrVerified) "HANDOVER VERIFIED ✓" else "READY TO SCAN", if (state.qrVerified) RappiGreenSoft else RappiOrangeSoft, if (state.qrVerified) RappiGreenDark else RappiOrangeDark)
          Text(if (state.qrVerified) "Delivery confirmed safely" else "Show this QR to your rider", fontSize = 19.sp, fontWeight = FontWeight.Black, modifier = Modifier.padding(top = 8.dp))
          Text(state.qrVerifiedAt?.let { "Verified at $it" } ?: "Protects every order until confirmed in person.", fontSize = 12.sp, color = RappiText2)
          Spacer(Modifier.height(14.dp))
          Surface(shape = RoundedCornerShape(18.dp), border = BorderStroke(2.dp, if (state.qrVerified) RappiGreen else RappiBorder), color = Color.White) {
            QrCodeCanvas(code = "${o.id}-${o.pin}", modifier = Modifier.size(190.dp).padding(8.dp))
          }
          Spacer(Modifier.height(12.dp))
          Text("BACKUP 4-DIGIT PIN", fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, color = RappiText3)
          Text(o.pin, fontSize = 28.sp, fontWeight = FontWeight.Black, letterSpacing = 6.sp)
        }
      }
      Button(onClick = { state.toggleQrVerified() }, colors = ButtonDefaults.buttonColors(containerColor = if (state.qrVerified) RappiText else RappiOrange), shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth().height(48.dp)) {
        Text(if (state.qrVerified) "Reset Verification State" else "Simulate Rider Scan & Verify", fontWeight = FontWeight.ExtraBold)
      }
      Button(onClick = { state.go("rate_order") }, colors = ButtonDefaults.buttonColors(containerColor = RappiGreen), shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth().height(48.dp)) {
        Text("Continue to Rate Order", fontWeight = FontWeight.ExtraBold)
      }
    }
  }
}

@Composable
fun TempLogScreen(state: RappiStateHolder) {
  Column(modifier = Modifier.fillMaxSize().background(Color.White)) {
    RappiTopBar("Quality & Temp Log", state, subtitle = "Bag THERM-B14", backTarget = "live_tracking")
    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
      item {
        Surface(color = if (state.sealIntact) RappiGreenSoft else RappiRedSoft, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
          Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
            Column(modifier = Modifier.weight(1f)) {
              Text(if (state.sealIntact) "Insulated Thermal Seal Intact" else "Seal Flagged for Review", fontWeight = FontWeight.Black, fontSize = 14.sp, color = if (state.sealIntact) RappiGreenDark else RappiRed)
              Text("Dual-zone hot & cold liner", fontSize = 11.sp, color = RappiText2)
            }
            OutlinedButton(onClick = { state.sealIntact = !state.sealIntact; state.save() }) { Text("Toggle", fontSize = 12.sp) }
          }
        }
      }
      item {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
          Surface(shape = RoundedCornerShape(14.dp), border = BorderStroke(1.dp, RappiBorder), modifier = Modifier.weight(1f)) {
            Column(modifier = Modifier.padding(14.dp)) {
              Text("HOT ZONE", fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, color = RappiOrange)
              Text("${state.hotArrival}°C", fontSize = 26.sp, fontWeight = FontWeight.Black)
              Text("Dispatch ${state.hotDispatch}°C", fontSize = 11.sp, color = RappiText3)
            }
          }
          Surface(shape = RoundedCornerShape(14.dp), border = BorderStroke(1.dp, RappiBorder), modifier = Modifier.weight(1f)) {
            Column(modifier = Modifier.padding(14.dp)) {
              Text("COLD ZONE", fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, color = RappiBlue)
              Text("${state.coldArrival}°C", fontSize = 26.sp, fontWeight = FontWeight.Black)
              Text("Dispatch ${state.coldDispatch}°C", fontSize = 11.sp, color = RappiText3)
            }
          }
        }
      }
      item {
        Surface(color = RappiSurface, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
          Column(modifier = Modifier.padding(14.dp)) {
            Text("Route Thermal Trend", fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
            TempTrendChart(state.tempHistory, modifier = Modifier.padding(vertical = 8.dp))
            state.tempHistory.forEach { r ->
              Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("${r.label} · ${r.time}", fontSize = 12.sp, color = RappiText2)
                Text("${r.hot}°C / ${r.cold}°C", fontSize = 12.sp, fontWeight = FontWeight.Bold)
              }
            }
          }
        }
      }
      item {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          Button(onClick = { state.logArrivalTemp() }, colors = ButtonDefaults.buttonColors(containerColor = RappiOrange), modifier = Modifier.weight(1f)) { Text("Log Arrival Check") }
          OutlinedButton(onClick = { state.go("refund_request") }) { Text("Issue?") }
        }
      }
    }
  }
}

@Composable
fun RateOrderScreen(state: RappiStateHolder) {
  val rt = state.orderRating
  val tags = listOf("Hot & Fresh", "Seal Intact", "Accurate Items", "Polite Handover", "Fast Arrival", "Sturdy Packaging")
  Column(modifier = Modifier.fillMaxSize().background(Color.White)) {
    RappiTopBar("Rate Order & Packaging", state, backTarget = "live_tracking")
    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
      item {
        Surface(shape = RoundedCornerShape(16.dp), border = BorderStroke(1.dp, RappiBorder), modifier = Modifier.fillMaxWidth()) {
          Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(18.dp)) {
            RappiImage(state.activeOrder.storeImg, state.activeOrder.storeName, modifier = Modifier.size(64.dp).clip(RoundedCornerShape(14.dp)))
            Text(state.activeOrder.storeName, fontWeight = FontWeight.Black, fontSize = 17.sp, modifier = Modifier.padding(top = 8.dp))
            Text("How was your order and packaging?", fontSize = 12.sp, color = RappiText2)
            Spacer(Modifier.height(10.dp))
            Row {
              (1..5).forEach { star ->
                IconButton(onClick = { state.orderRating = rt.copy(stars = star) }) {
                  Icon(Icons.Default.Star, contentDescription = "$star stars", tint = if (star <= rt.stars) Color(0xFFF4A100) else Color(0xFFDDD8D2), modifier = Modifier.size(34.dp))
                }
              }
            }
          }
        }
      }
      item {
        Text("Packaging & Quality Highlights", fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
        Column(verticalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.padding(top = 6.dp)) {
          tags.chunked(2).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              row.forEach { tg ->
                val sel = rt.tags.contains(tg)
                FilterChip(selected = sel, onClick = { state.orderRating = rt.copy(tags = if (sel) rt.tags - tg else rt.tags + tg) }, label = { Text(tg, fontSize = 12.sp) }, modifier = Modifier.weight(1f))
              }
            }
          }
        }
      }
      item {
        OutlinedTextField(value = rt.comment, onValueChange = { state.orderRating = rt.copy(comment = it) }, label = { Text("Share feedback...") }, modifier = Modifier.fillMaxWidth().height(96.dp))
      }
      item {
        Button(
          onClick = { state.orderRating = rt.copy(submitted = true, stars = if (rt.stars == 0) 5 else rt.stars); state.toast("Thanks for rating your delivery!") },
          colors = ButtonDefaults.buttonColors(containerColor = RappiOrange),
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier.fillMaxWidth().height(48.dp),
        ) { Text(if (rt.submitted) "Update Rating ✓" else "Submit Feedback", fontWeight = FontWeight.ExtraBold) }
      }
    }
  }
}

@Composable
fun HelpCenterScreen(state: RappiStateHolder) {
  Column(modifier = Modifier.fillMaxSize().background(Color.White)) {
    RappiTopBar("24/7 Help Center", state, subtitle = "Avg reply under 45 sec", backTarget = "home")
    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
      item {
        Surface(color = RappiText, shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
          Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
              Surface(color = RappiOrange, shape = RoundedCornerShape(12.dp), modifier = Modifier.size(44.dp)) {
                Box(contentAlignment = Alignment.Center) { Icon(Icons.Default.SupportAgent, contentDescription = null, tint = Color.White) }
              }
              Column {
                Text("Need instant help?", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
                Text("Order #${state.activeOrder.id} · ${state.activeOrder.storeName}", color = Color.White.copy(alpha = 0.8f), fontSize = 12.sp)
              }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              Button(onClick = { state.go("chatbot") }, colors = ButtonDefaults.buttonColors(containerColor = RappiOrange), modifier = Modifier.weight(1f)) { Text("Instant Chat", fontSize = 12.sp) }
              Button(onClick = { state.go("live_agent") }, colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.16f)), modifier = Modifier.weight(1f)) { Text("Live Agent", fontSize = 12.sp) }
            }
          }
        }
      }
      items(
        listOf(
          Triple("One-Tap Refund Request", "Missing item, damaged seal, or delay", "refund_request"),
          Triple("Track Refund Status", "${state.refundRequests.size} refund record(s)", "refund_tracker"),
          Triple("Check Food Temp Log", "Inspect insulated bag readings", "temp_log"),
          Triple("Handover QR Code Help", "View backup 4-digit PIN", "qr_handover"),
        )
      ) { (title, sub, target) ->
        Surface(shape = RoundedCornerShape(14.dp), border = BorderStroke(1.dp, RappiBorder), modifier = Modifier.fillMaxWidth().clickable { state.go(target) }) {
          Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
              Text(title, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
              Text(sub, fontSize = 12.sp, color = RappiText2)
            }
            Icon(Icons.Default.ChevronRight, contentDescription = null, tint = RappiText3)
          }
        }
      }
    }
  }
}

@Composable
fun OrderHistoryScreen(state: RappiStateHolder, bottomPad: androidx.compose.ui.unit.Dp) {
  Column(modifier = Modifier.fillMaxSize().background(Color.White)) {
    RappiTopBar("Order History", state, subtitle = "${state.orderHistory.size + 1} orders", backTarget = "home")
    LazyColumn(contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = bottomPad + 16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
      item {
        val o = state.activeOrder
        Surface(color = RappiOrangeSoft, shape = RoundedCornerShape(16.dp), border = BorderStroke(1.dp, RappiOrange), modifier = Modifier.fillMaxWidth()) {
          Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
              StatusPill("LIVE ORDER · ${o.etaMins} MIN", Color.White, RappiOrangeDark)
              Text(formatMoney(o.total), fontWeight = FontWeight.Black)
            }
            Text(o.storeName, fontWeight = FontWeight.Black, fontSize = 15.sp)
            Text("${o.id} · ${o.status}", fontSize = 11.sp, color = RappiText2)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              Button(onClick = { state.go("live_tracking") }, colors = ButtonDefaults.buttonColors(containerColor = RappiOrange), modifier = Modifier.weight(1f)) { Text("Track Live", fontSize = 12.sp) }
              OutlinedButton(onClick = { state.go("checklist") }) { Text("Checklist", fontSize = 12.sp) }
              OutlinedButton(onClick = { state.go("qr_handover") }) { Text("QR", fontSize = 12.sp) }
            }
          }
        }
      }
      items(state.orderHistory) { oh ->
        Surface(shape = RoundedCornerShape(14.dp), border = BorderStroke(1.dp, RappiBorder), modifier = Modifier.fillMaxWidth()) {
          Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
              RappiImage(oh.img, oh.storeName, modifier = Modifier.size(56.dp).clip(RoundedCornerShape(12.dp)))
              Column(modifier = Modifier.weight(1f)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                  Text(oh.storeName, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
                  StatusPill(oh.status, if (oh.status == "Refunded") RappiBlueSoft else RappiGreenSoft, if (oh.status == "Refunded") RappiBlue else RappiGreenDark)
                }
                Text("${oh.id} · ${oh.date}", fontSize = 11.sp, color = RappiText3)
                Text("${formatMoney(oh.total)} · ${oh.items.size} item(s)", fontWeight = FontWeight.Bold, fontSize = 12.sp)
              }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              Button(onClick = { state.reorderPast(oh.id) }, colors = ButtonDefaults.buttonColors(containerColor = RappiOrangeSoft, contentColor = RappiOrangeDark), modifier = Modifier.weight(1f)) { Text("Reorder", fontSize = 12.sp) }
              OutlinedButton(onClick = { state.refundDraftOrderId = oh.id; state.go("refund_request") }) { Text("Help / Refund", fontSize = 12.sp) }
            }
          }
        }
      }
    }
  }
}

@Composable
fun RefundRequestScreen(state: RappiStateHolder) {
  val target = if (state.refundDraftOrderId == state.activeOrder.id) {
    Triple(state.activeOrder.id, state.activeOrder.storeName, state.activeOrder.total)
  } else {
    val p = state.orderHistory.firstOrNull { it.id == state.refundDraftOrderId } ?: state.orderHistory.first()
    Triple(p.id, p.storeName, p.total)
  }
  val est = (target.third * 0.4).coerceIn(4.5, target.third)
  var reason by remember { mutableStateOf("Missing item from bag") }
  var instant by remember { mutableStateOf(true) }
  Column(modifier = Modifier.fillMaxSize().background(Color.White)) {
    RappiTopBar("One-Tap Refund", state, subtitle = "Order ${target.first}", backTarget = "help_center")
    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
      item {
        Surface(color = RappiSurface, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
          Column(modifier = Modifier.padding(14.dp)) {
            Text("SELECTED ORDER", fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, color = RappiText3)
            Text(target.second, fontSize = 16.sp, fontWeight = FontWeight.Black)
            Text("${target.first} · Total ${formatMoney(target.third)}", fontSize = 12.sp, color = RappiText2)
          }
        }
      }
      item {
        Text("What happened?", fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
        listOf("Missing item from bag", "Arrived damaged or spilled", "Wrong temperature / seal broken", "Significant delivery delay").forEach { r ->
          Row(modifier = Modifier.fillMaxWidth().clickable { reason = r }, verticalAlignment = Alignment.CenterVertically) {
            RadioButton(selected = reason == r, onClick = { reason = r }, colors = RadioButtonDefaults.colors(selectedColor = RappiOrange))
            Text(r, fontSize = 13.sp)
          }
        }
      }
      item {
        Text("Refund Destination", fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
        Surface(shape = RoundedCornerShape(14.dp), color = if (instant) RappiGreenSoft else Color.White, border = BorderStroke(1.dp, if (instant) RappiGreen else RappiBorder), modifier = Modifier.fillMaxWidth().clickable { instant = true }) {
          Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            RadioButton(selected = instant, onClick = { instant = true }, colors = RadioButtonDefaults.colors(selectedColor = RappiGreen))
            Column { Text("Instant Rappi Wallet Credit", fontWeight = FontWeight.Bold, fontSize = 13.sp); Text("Credited immediately · Zero wait", fontSize = 11.sp, color = RappiText2) }
          }
        }
        Spacer(Modifier.height(6.dp))
        Surface(shape = RoundedCornerShape(14.dp), color = if (!instant) RappiOrangeSoft else Color.White, border = BorderStroke(1.dp, if (!instant) RappiOrange else RappiBorder), modifier = Modifier.fillMaxWidth().clickable { instant = false }) {
          Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            RadioButton(selected = !instant, onClick = { instant = false }, colors = RadioButtonDefaults.colors(selectedColor = RappiOrange))
            Column { Text("Original Payment Method", fontWeight = FontWeight.Bold, fontSize = 13.sp); Text("3–5 business days", fontSize = 11.sp, color = RappiText2) }
          }
        }
      }
      item {
        Surface(color = RappiSurface, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
          Row(modifier = Modifier.padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("Estimated Refund", fontWeight = FontWeight.Bold)
            Text(formatMoney(est), fontSize = 18.sp, fontWeight = FontWeight.Black, color = RappiGreen)
          }
        }
      }
      item {
        Button(onClick = { state.submitRefund(target.first, target.second, reason, instant, est) }, colors = ButtonDefaults.buttonColors(containerColor = RappiOrange), shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth().height(50.dp)) {
          Text("Submit One-Tap Refund", fontWeight = FontWeight.ExtraBold)
        }
      }
    }
  }
}

@Composable
fun RefundTrackerScreen(state: RappiStateHolder) {
  val steps = listOf("Request Submitted", "Smart Verification", "Approved", "Credited to Wallet")
  Column(modifier = Modifier.fillMaxSize().background(Color.White)) {
    RappiTopBar("Refund Tracker", state, subtitle = "${state.refundRequests.size} record(s)", backTarget = "help_center")
    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
      items(state.refundRequests) { r ->
        Surface(shape = RoundedCornerShape(16.dp), border = BorderStroke(1.dp, RappiBorder), modifier = Modifier.fillMaxWidth()) {
          Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
              Column { Text("${r.id} · ${r.storeName}", fontWeight = FontWeight.ExtraBold, fontSize = 14.sp); Text("${r.orderId} · ${r.reason} · ${r.date}", fontSize = 11.sp, color = RappiText3) }
              Text(formatMoney(r.amount), fontWeight = FontWeight.Black, color = RappiGreen)
            }
            steps.forEachIndexed { idx, lbl ->
              Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(modifier = Modifier.size(18.dp).clip(CircleShape).background(if (idx < r.step) RappiGreen else if (idx == r.step) RappiOrange else RappiBorder), contentAlignment = Alignment.Center) {
                  if (idx < r.step) Text("✓", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Black)
                }
                Text(lbl, fontSize = 12.sp, fontWeight = if (idx == r.step) FontWeight.Bold else FontWeight.Normal, color = if (idx <= r.step) RappiText else RappiText3)
              }
            }
            if (r.step < 3) {
              Button(onClick = { state.advanceRefund(r.id) }, colors = ButtonDefaults.buttonColors(containerColor = RappiOrangeSoft, contentColor = RappiOrangeDark), modifier = Modifier.fillMaxWidth()) {
                Text("Simulate Next Refund Step →", fontSize = 12.sp)
              }
            } else {
              StatusPill("Completed · ${r.method}", RappiGreenSoft, RappiGreenDark)
            }
          }
        }
      }
      item { OutlinedButton(onClick = { state.go("wallet") }, modifier = Modifier.fillMaxWidth()) { Text("View Rappi Wallet Balance") } }
    }
  }
}

@Composable
fun WalletScreen(state: RappiStateHolder, bottomPad: androidx.compose.ui.unit.Dp) {
  Column(modifier = Modifier.fillMaxSize().background(Color.White)) {
    RappiTopBar("Rappi Wallet", state, subtitle = "Credits & Cashback", backTarget = "home")
    LazyColumn(contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = bottomPad + 16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
      item {
        Box(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(Brush.linearGradient(listOf(RappiOrange, Color(0xFFB92308)))).padding(20.dp)) {
          Column {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
              Text("Available Balance", color = Color.White.copy(alpha = 0.9f), fontSize = 12.sp, fontWeight = FontWeight.Bold)
              RappiMustacheLogo(color = Color.White, width = 34.dp)
            }
            Text(formatMoney(state.walletBalance), color = Color.White, fontSize = 34.sp, fontWeight = FontWeight.Black, modifier = Modifier.padding(vertical = 8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              Button(onClick = { state.showTopUpSheet = true }, colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = RappiOrange), modifier = Modifier.weight(1f)) { Text("+ Add Funds", fontSize = 12.sp, fontWeight = FontWeight.ExtraBold) }
              Button(onClick = { state.go("refund_tracker") }, colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.2f)), modifier = Modifier.weight(1f)) { Text("Refunds", fontSize = 12.sp) }
            }
          }
        }
      }
      item { Text("Recent Activity", fontWeight = FontWeight.Black, fontSize = 14.sp) }
      items(state.walletTransactions) { tx ->
        Surface(shape = RoundedCornerShape(14.dp), border = BorderStroke(1.dp, RappiBorder), modifier = Modifier.fillMaxWidth()) {
          Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Surface(color = if (tx.isCredit) RappiGreenSoft else RappiSurface2, shape = RoundedCornerShape(10.dp), modifier = Modifier.size(38.dp)) {
              Box(contentAlignment = Alignment.Center) { Text(if (tx.isCredit) "+" else "−", fontWeight = FontWeight.Black, color = if (tx.isCredit) RappiGreen else RappiText2) }
            }
            Column(modifier = Modifier.weight(1f)) {
              Text(tx.title, fontWeight = FontWeight.Bold, fontSize = 13.sp)
              Text(tx.date, fontSize = 11.sp, color = RappiText3)
            }
            Text("${if (tx.isCredit) "+" else ""}${formatMoney(tx.amount)}", fontWeight = FontWeight.Black, color = if (tx.isCredit) RappiGreen else RappiText)
          }
        }
      }
    }
  }
}

@Composable
fun ProfileScreen(state: RappiStateHolder, bottomPad: androidx.compose.ui.unit.Dp) {
  Column(modifier = Modifier.fillMaxSize().background(Color.White)) {
    RappiTopBar("Profile & Settings", state, backTarget = "home")
    LazyColumn(contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = bottomPad + 16.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
      item {
        Surface(shape = RoundedCornerShape(16.dp), border = BorderStroke(1.dp, RappiBorder), modifier = Modifier.fillMaxWidth()) {
          Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Surface(color = RappiOrange, shape = CircleShape, modifier = Modifier.size(52.dp)) {
              Box(contentAlignment = Alignment.Center) { Text("SM", color = Color.White, fontWeight = FontWeight.Black, fontSize = 18.sp) }
            }
            Column(modifier = Modifier.weight(1f)) {
              Text(state.userName, fontWeight = FontWeight.Black, fontSize = 16.sp)
              Text(state.userEmail, fontSize = 11.sp, color = RappiText3)
              Text(state.userPhone, fontSize = 11.sp, color = RappiText3)
            }
            StatusPill(if (state.primeActive) "PRIME" else "Join Prime", if (state.primeActive) RappiOrangeSoft else RappiText, if (state.primeActive) RappiOrangeDark else Color.White)
          }
        }
      }
      items(
        listOf(
          Triple("Saved Addresses", "${state.savedAddresses.size} places saved", "addresses"),
          Triple("Payment Methods", "${state.paymentMethods.size} cards & wallets", "payments"),
          Triple("Favorites", "${state.favorites.size} saved stores", "favorites"),
          Triple("Orders & Reorder", "View live & past receipts", "order_history"),
          Triple("24/7 Help Center", "Instant chatbot, live agent & refunds", "help_center"),
        )
      ) { (title, sub, target) ->
        Surface(shape = RoundedCornerShape(14.dp), border = BorderStroke(1.dp, RappiBorder), modifier = Modifier.fillMaxWidth().clickable { state.go(target) }) {
          Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) { Text(title, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp); Text(sub, fontSize = 11.sp, color = RappiText2) }
            Icon(Icons.Default.ChevronRight, contentDescription = null, tint = RappiText3)
          }
        }
      }
      item {
        Surface(color = RappiSurface, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
          Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
              Text("Order & Promo Notifications", fontWeight = FontWeight.Bold, fontSize = 13.sp)
              Switch(checked = state.prefNotifications, onCheckedChange = { state.prefNotifications = it }, colors = SwitchDefaults.colors(checkedTrackColor = RappiOrange))
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
              Text("Live Location Sharing", fontWeight = FontWeight.Bold, fontSize = 13.sp)
              Switch(checked = state.prefLocationSharing, onCheckedChange = { state.prefLocationSharing = it }, colors = SwitchDefaults.colors(checkedTrackColor = RappiOrange))
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
              Text("Biometric Wallet Lock", fontWeight = FontWeight.Bold, fontSize = 13.sp)
              Switch(checked = state.prefBiometric, onCheckedChange = { state.prefBiometric = it }, colors = SwitchDefaults.colors(checkedTrackColor = RappiOrange))
            }
          }
        }
      }
      item {
        OutlinedButton(onClick = { state.resetAll() }, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth().height(46.dp)) {
          Text("Reset Demo Data")
        }
      }
    }
  }
}
