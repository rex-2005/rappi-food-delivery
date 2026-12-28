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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun SplashScreen(state: RappiStateHolder) {
  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(Brush.verticalGradient(listOf(Color(0xFFFF5C38), RappiOrange, Color(0xFFD92C0C))))
      .padding(horizontal = 28.dp, vertical = 28.dp),
  ) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
      MapChipButton(onClick = { state.showScreenMap = true }, dark = false)
    }
    Column(
      modifier = Modifier.align(Alignment.Center),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      RappiMustacheLogo(color = Color.White, width = 112.dp)
      Spacer(Modifier.height(14.dp))
      Text("Rappi", fontSize = 44.sp, fontWeight = FontWeight.Black, color = Color.White)
      Spacer(Modifier.height(8.dp))
      Text(
        "Food, groceries & essentials delivered in minutes",
        fontSize = 15.sp,
        color = Color.White.copy(alpha = 0.92f),
        textAlign = TextAlign.Center,
      )
    }
    Column(
      modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth(),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Button(
        onClick = { state.go("onboarding") },
        colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = RappiOrange),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth().height(50.dp),
      ) { Text("Get Started", fontWeight = FontWeight.ExtraBold, fontSize = 15.sp) }
      Button(
        onClick = { state.go("home") },
        colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.2f), contentColor = Color.White),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth().height(48.dp),
      ) { Text("Jump to Home Feed", fontWeight = FontWeight.Bold) }
    }
  }
}

@Composable
fun OnboardingScreen(state: RappiStateHolder) {
  val slides = listOf(
    Triple(RappiImages.BURGER, "Fast Delivery", "Cravings at your door in 20 minutes"),
    Triple(RappiImages.PRODUCE, "Live Stock", "Groceries with real-time aisle status"),
    Triple(RappiImages.PHARMACY, "Verified Care", "QR handover & 24/7 instant support"),
  )
  val descs = listOf(
    "Order from top local restaurants with insulated thermal bags and live GPS route tracking.",
    "Check In Stock and Low Stock tags live, or tap once to swap an out-of-stock pick with a match.",
    "Confirm items with a digital checklist, verify delivery by QR code, and resolve issues in seconds.",
  )
  val idx = state.onboardingStep.coerceIn(0, 2)
  Column(modifier = Modifier.fillMaxSize().background(Color.White).padding(16.dp)) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
      RappiMustacheLogo(color = RappiOrange, width = 46.dp)
      Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        TextButton(onClick = { state.go("home") }) { Text("Skip", color = RappiOrange, fontWeight = FontWeight.Bold) }
        MapChipButton(onClick = { state.showScreenMap = true })
      }
    }
    Spacer(Modifier.weight(1f))
    RappiImage(slides[idx].first, slides[idx].second, modifier = Modifier.fillMaxWidth().height(280.dp).clip(RoundedCornerShape(24.dp)))
    Spacer(Modifier.height(22.dp))
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
      StatusPill(slides[idx].second)
      Spacer(Modifier.height(10.dp))
      Text(slides[idx].third, fontSize = 23.sp, fontWeight = FontWeight.Black, color = RappiText, textAlign = TextAlign.Center)
      Spacer(Modifier.height(8.dp))
      Text(descs[idx], fontSize = 13.sp, color = RappiText2, textAlign = TextAlign.Center, modifier = Modifier.padding(horizontal = 8.dp))
      Spacer(Modifier.height(18.dp))
      Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        repeat(3) { i ->
          Box(
            modifier = Modifier
              .height(7.dp)
              .width(if (i == idx) 28.dp else 8.dp)
              .clip(RoundedCornerShape(99.dp))
              .background(if (i == idx) RappiOrange else RappiBorder)
              .clickable { state.onboardingStep = i }
          )
        }
      }
    }
    Spacer(Modifier.weight(1f))
    Button(
      onClick = { if (idx < 2) state.onboardingStep = idx + 1 else state.go("login") },
      colors = ButtonDefaults.buttonColors(containerColor = RappiOrange),
      shape = RoundedCornerShape(14.dp),
      modifier = Modifier.fillMaxWidth().height(50.dp),
    ) { Text(if (idx < 2) "Continue" else "Create Account / Sign In", fontWeight = FontWeight.ExtraBold) }
  }
}

@Composable
fun LoginScreen(state: RappiStateHolder) {
  var phone by remember { mutableStateOf(state.userPhone.removePrefix("+1 ").trim()) }
  Column(modifier = Modifier.fillMaxSize().background(Color.White)) {
    RappiTopBar("Sign In", state, backTarget = "onboarding")
    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
      RappiMustacheLogo(color = RappiOrange, width = 48.dp)
      Text("Enter your phone", fontSize = 24.sp, fontWeight = FontWeight.Black, color = RappiText)
      Text("We’ll send a 4-digit verification code to secure your deliveries.", fontSize = 13.sp, color = RappiText2)
      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(value = "+1", onValueChange = {}, readOnly = true, modifier = Modifier.width(68.dp), singleLine = true)
        OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Mobile number") }, modifier = Modifier.weight(1f), singleLine = true)
      }
      Surface(color = RappiSurface, shape = RoundedCornerShape(16.dp), border = BorderStroke(1.dp, RappiBorder), modifier = Modifier.fillMaxWidth()) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(16.dp)) {
          Text("VERIFICATION CODE", fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, color = RappiText3)
          Spacer(Modifier.height(10.dp))
          Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            listOf("4", "8", "2", "1").forEach { d ->
              Surface(color = Color.White, shape = RoundedCornerShape(12.dp), border = BorderStroke(1.5.dp, RappiOrange), modifier = Modifier.size(52.dp)) {
                Box(contentAlignment = Alignment.Center) { Text(d, fontSize = 22.sp, fontWeight = FontWeight.Black, color = RappiText) }
              }
            }
          }
          Spacer(Modifier.height(8.dp))
          Text("Demo code auto-filled · Resend in 0:24", fontSize = 11.sp, color = RappiText3)
        }
      }
      Button(
        onClick = { state.userPhone = "+1 $phone"; state.toast("Phone verified!"); state.go("location") },
        colors = ButtonDefaults.buttonColors(containerColor = RappiOrange),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth().height(50.dp),
      ) { Text("Verify & Continue", fontWeight = FontWeight.ExtraBold) }
      OutlinedButton(onClick = { state.go("home") }, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth().height(48.dp)) {
        Text("Continue as Guest (${state.userName})")
      }
    }
  }
}

@Composable
fun LocationPickerScreen(state: RappiStateHolder) {
  val addr = state.selectedAddress()
  Column(modifier = Modifier.fillMaxSize().background(Color.White)) {
    RappiTopBar("Choose Delivery Spot", state, subtitle = "GPS locked", backTarget = "login")
    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
      item {
        Surface(shape = RoundedCornerShape(18.dp), border = BorderStroke(1.dp, RappiBorder), modifier = Modifier.fillMaxWidth().height(210.dp)) {
          Box {
            AnimatedGpsMap(progress = 52, modifier = Modifier.fillMaxSize())
            Surface(color = Color.White, shape = RoundedCornerShape(12.dp), shadowElevation = 3.dp, modifier = Modifier.align(Alignment.BottomCenter).padding(10.dp).fillMaxWidth()) {
              Row(modifier = Modifier.padding(10.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                  Text("${addr.label} · ${addr.city}", fontWeight = FontWeight.ExtraBold, fontSize = 12.sp)
                  Text(addr.street, fontSize = 11.sp, color = RappiText2, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                StatusPill("GPS Locked", bg = RappiGreenSoft, fg = RappiGreenDark)
              }
            }
          }
        }
      }
      item { Text("Quick Select Saved Places", fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, color = RappiText2) }
      items(state.savedAddresses) { a ->
        val sel = a.id == state.selectedAddressId
        Surface(
          shape = RoundedCornerShape(14.dp),
          color = if (sel) RappiOrangeSoft else Color.White,
          border = BorderStroke(1.dp, if (sel) RappiOrange else RappiBorder),
          modifier = Modifier.fillMaxWidth().clickable { state.selectedAddressId = a.id; state.save(); state.toast("Location set to ${a.label}") },
        ) {
          Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Icon(Icons.Default.LocationOn, contentDescription = null, tint = RappiOrange)
            Column(modifier = Modifier.weight(1f)) {
              Text(a.label, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
              Text(a.street, fontSize = 12.sp, color = RappiText2)
            }
            if (sel) StatusPill("Selected")
          }
        }
      }
      item {
        Button(onClick = { state.go("home") }, colors = ButtonDefaults.buttonColors(containerColor = RappiOrange), shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth().height(50.dp)) {
          Text("Confirm Location & Browse", fontWeight = FontWeight.ExtraBold)
        }
      }
    }
  }
}

@Composable
fun SavedAddressesScreen(state: RappiStateHolder) {
  Column(modifier = Modifier.fillMaxSize().background(Color.White)) {
    RappiTopBar("Saved Addresses", state, subtitle = "${state.savedAddresses.size} places", backTarget = "profile")
    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
      items(state.savedAddresses) { a ->
        val sel = a.id == state.selectedAddressId
        Surface(
          shape = RoundedCornerShape(14.dp),
          color = if (sel) RappiOrangeSoft else Color.White,
          border = BorderStroke(1.dp, if (sel) RappiOrange else RappiBorder),
          modifier = Modifier.fillMaxWidth().clickable { state.selectedAddressId = a.id; state.save(); state.toast("Active address: ${a.label}") },
        ) {
          Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Icon(Icons.Default.LocationOn, contentDescription = null, tint = RappiOrange)
            Column(modifier = Modifier.weight(1f)) {
              Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(a.label, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
                if (sel) StatusPill("Default")
              }
              Text(a.street, fontSize = 12.sp, color = RappiText2)
              Text("${a.city}${if (a.note.isNotBlank()) " · ${a.note}" else ""}", fontSize = 11.sp, color = RappiText3)
            }
            if (state.savedAddresses.size > 1) {
              IconButton(onClick = { state.deleteAddress(a.id) }) {
                Icon(Icons.Default.Close, contentDescription = "Delete", tint = RappiText3, modifier = Modifier.size(18.dp))
              }
            }
          }
        }
      }
      item {
        Button(onClick = { state.showAddAddressSheet = true }, colors = ButtonDefaults.buttonColors(containerColor = RappiOrange), shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth().height(50.dp)) {
          Text("+ Add New Address", fontWeight = FontWeight.ExtraBold)
        }
      }
    }
  }
}

@Composable
fun HomeFeedScreen(state: RappiStateHolder, bottomPad: androidx.compose.ui.unit.Dp) {
  val addr = state.selectedAddress()
  Column(modifier = Modifier.fillMaxSize().background(Color.White)) {
    Surface(color = Color.White, shadowElevation = 1.dp) {
      Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Row(modifier = Modifier.weight(1f).clickable { state.go("location") }, verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          Surface(color = RappiOrangeSoft, shape = RoundedCornerShape(11.dp), modifier = Modifier.size(36.dp)) {
            Box(contentAlignment = Alignment.Center) { RappiMustacheLogo(color = RappiOrange, width = 24.dp) }
          }
          Column(modifier = Modifier.weight(1f)) {
            Text("Deliver to ▾", fontSize = 10.sp, color = RappiText3, fontWeight = FontWeight.Bold)
            Text("${addr.label} · ${addr.street}", fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, color = RappiText, maxLines = 1, overflow = TextOverflow.Ellipsis)
          }
        }
        Surface(
          color = if (state.primeActive) RappiOrangeSoft else RappiText,
          shape = RoundedCornerShape(99.dp),
          modifier = Modifier.clickable { state.go("prime") },
        ) {
          Text(if (state.primeActive) "PRIME" else "Try Prime", color = if (state.primeActive) RappiOrangeDark else Color.White, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp))
        }
        MapChipButton(onClick = { state.showScreenMap = true })
      }
    }

    LazyColumn(contentPadding = PaddingValues(bottom = bottomPad + 16.dp)) {
      item {
        Surface(
          color = RappiSurface,
          shape = RoundedCornerShape(14.dp),
          border = BorderStroke(1.dp, RappiBorder),
          modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp).clickable { state.go("search") },
        ) {
          Row(modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Icon(Icons.Default.Search, contentDescription = null, tint = RappiText3, modifier = Modifier.size(20.dp))
            Text("Search burgers, groceries, pharmacy...", fontSize = 13.sp, color = RappiText3)
          }
        }
      }

      item {
        val o = state.activeOrder
        Surface(
          color = RappiText,
          shape = RoundedCornerShape(16.dp),
          modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).clickable { state.go("live_tracking") },
        ) {
          Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            RappiImage(o.storeImg, o.storeName, modifier = Modifier.size(44.dp).clip(RoundedCornerShape(11.dp)))
            Column(modifier = Modifier.weight(1f)) {
              Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                Box(modifier = Modifier.size(7.dp).clip(CircleShape).background(RappiGreen))
                Text("${o.status} · ${o.etaMins} min", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
              }
              Text("${o.storeName} · Tap to track live", color = Color.White.copy(alpha = 0.78f), fontSize = 11.sp, maxLines = 1)
            }
            StatusPill("Track", bg = RappiOrange, fg = Color.White)
          }
        }
      }

      item {
        val tiles = listOf(
          Triple("Food", RappiImages.BURGER) { state.go("cat_food") },
          Triple("Turbo", RappiImages.GROCERY) { state.go("cat_grocery") },
          Triple("Pharmacy", RappiImages.PHARMACY) { state.go("cat_pharmacy") },
          Triple("Deals", RappiImages.TACOS) { state.go("deals") },
          Triple("Produce", RappiImages.PRODUCE) { state.go("grocery_aisle") },
          Triple("Coffee", RappiImages.COFFEE) { state.selectedStoreId = "st_cafe"; state.go("restaurant") },
          Triple("Healthy", RappiImages.SALAD) { state.selectedStoreId = "st_green"; state.go("restaurant") },
          Triple("Favorites", RappiImages.PIZZA) { state.go("favorites") },
        )
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
          tiles.chunked(4).forEach { row ->
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              row.forEach { (label, img, onTap) ->
                Surface(color = RappiSurface, shape = RoundedCornerShape(14.dp), modifier = Modifier.weight(1f).clickable(onClick = onTap)) {
                  Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp)) {
                    RappiImage(img, label, modifier = Modifier.size(46.dp).clip(RoundedCornerShape(12.dp)))
                    Spacer(Modifier.height(5.dp))
                    Text(label, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = RappiText, maxLines = 1)
                  }
                }
              }
            }
          }
        }
      }

      item {
        LazyRow(contentPadding = PaddingValues(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
          item {
            Box(modifier = Modifier.width(292.dp).height(138.dp).clip(RoundedCornerShape(20.dp)).clickable { state.go("spotlight") }) {
              RappiImage(RappiImages.BURGER, "Burger Week", modifier = Modifier.fillMaxSize())
              Box(modifier = Modifier.fillMaxSize().background(Brush.horizontalGradient(listOf(Color(0xE018181B), Color(0x4518181B)))))
              Column(modifier = Modifier.fillMaxSize().padding(15.dp), verticalArrangement = Arrangement.SpaceBetween) {
                StatusPill("BURGER WEEK · 40% OFF", bg = RappiOrange, fg = Color.White)
                Column {
                  Text("Smash combos under \$15", color = Color.White, fontWeight = FontWeight.Black, fontSize = 18.sp)
                  Text("Use code BURGER10 · Ends tonight", color = Color.White.copy(alpha = 0.9f), fontSize = 11.sp)
                }
              }
            }
          }
          item {
            Box(modifier = Modifier.width(268.dp).height(138.dp).clip(RoundedCornerShape(20.dp)).clickable { state.go("grocery_aisle") }) {
              RappiImage(RappiImages.PRODUCE, "Turbo Market", modifier = Modifier.fillMaxSize())
              Box(modifier = Modifier.fillMaxSize().background(Brush.horizontalGradient(listOf(Color(0xE00F5230), Color(0x350F5230)))))
              Column(modifier = Modifier.fillMaxSize().padding(15.dp), verticalArrangement = Arrangement.SpaceBetween) {
                StatusPill("10-MIN GROCERY", bg = Color.White, fg = Color(0xFF0F5230))
                Column {
                  Text("Live aisle stock & swaps", color = Color.White, fontWeight = FontWeight.Black, fontSize = 18.sp)
                  Text("Fresh produce, bakery & dairy", color = Color.White.copy(alpha = 0.9f), fontSize = 11.sp)
                }
              }
            }
          }
        }
      }

      item {
        LazyRow(contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          val tools = listOf(
            "✓ Checklist" to "checklist",
            "QR Handover" to "qr_handover",
            "Temp Check" to "temp_log",
            "Coupons" to "deals",
            "Refunds" to "refund_tracker",
          )
          items(tools) { (lbl, target) ->
            AssistChip(onClick = { state.go(target) }, label = { Text(lbl, fontSize = 12.sp, fontWeight = FontWeight.Bold) })
          }
        }
      }

      item {
        Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
          Text("Popular Near You", fontSize = 17.sp, fontWeight = FontWeight.Black, color = RappiText)
          Text("See all", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = RappiOrange, modifier = Modifier.clickable { state.go("cat_food") })
        }
      }
      item {
        LazyRow(contentPadding = PaddingValues(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
          items(STORES.filter { it.type == "food" }.take(4)) { s ->
            StoreCard(s, state, modifier = Modifier.width(248.dp))
          }
        }
      }

      item {
        Row(modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 8.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
          Text("Express Groceries & Care", fontSize = 17.sp, fontWeight = FontWeight.Black, color = RappiText)
          Text("Explore", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = RappiOrange, modifier = Modifier.clickable { state.go("cat_grocery") })
        }
      }
      items(STORES.filter { it.type != "food" }) { s ->
        Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)) { StoreCard(s, state) }
      }
    }
  }
}

@Composable
fun SearchScreen(state: RappiStateHolder, bottomPad: androidx.compose.ui.unit.Dp) {
  val q = state.searchQuery.trim().lowercase()
  val allItems = remember { STORES.flatMap { s -> s.items.map { s to it } } }
  val matchedStores = if (q.isEmpty()) STORES.take(4) else STORES.filter { (it.name + " " + it.cuisine).lowercase().contains(q) }
  val matchedItems = if (q.isEmpty()) allItems.take(5) else allItems.filter { (it.second.name + " " + it.second.desc).lowercase().contains(q) }

  Column(modifier = Modifier.fillMaxSize().background(Color.White)) {
    Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      OutlinedTextField(
        value = state.searchQuery,
        onValueChange = { state.searchQuery = it },
        placeholder = { Text("Search dishes, stores, meds...") },
        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
        trailingIcon = {
          if (state.searchQuery.isNotEmpty()) {
            IconButton(onClick = { state.searchQuery = "" }) { Icon(Icons.Default.Close, contentDescription = "Clear") }
          }
        },
        singleLine = true,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.weight(1f),
      )
      MapChipButton(onClick = { state.showScreenMap = true })
    }
    LazyColumn(contentPadding = PaddingValues(bottom = bottomPad + 16.dp)) {
      item {
        LazyRow(contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          items(listOf("Burger", "Pizza", "Sushi", "Tacos", "Avocado", "Sourdough", "Coffee", "Vitamin")) { tag ->
            FilterChip(selected = q == tag.lowercase(), onClick = { state.searchQuery = tag }, label = { Text(tag) })
          }
        }
      }
      item { Text(if (q.isEmpty()) "Trending Stores" else "Matching Stores", fontWeight = FontWeight.Black, fontSize = 16.sp, modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) }
      items(matchedStores) { s ->
        Surface(shape = RoundedCornerShape(14.dp), border = BorderStroke(1.dp, RappiBorder), modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp).clickable { state.selectedStoreId = s.id; state.go(if (s.type == "grocery") "grocery_aisle" else "restaurant") }) {
          Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            RappiImage(s.img, s.name, modifier = Modifier.size(52.dp).clip(RoundedCornerShape(12.dp)))
            Column(modifier = Modifier.weight(1f)) {
              Text(s.name, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
              Text("${s.cuisine} · ${s.eta} · ★ ${s.rating}", fontSize = 12.sp, color = RappiText2)
            }
            Icon(Icons.Default.ChevronRight, contentDescription = null, tint = RappiText3)
          }
        }
      }
      item { Text(if (q.isEmpty()) "Popular Picks" else "Matching Items", fontWeight = FontWeight.Black, fontSize = 16.sp, modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) }
      items(matchedItems) { (s, it) ->
        Surface(shape = RoundedCornerShape(14.dp), border = BorderStroke(1.dp, RappiBorder), modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp).clickable { state.addToCart(s.id, it.id) }) {
          Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            RappiImage(it.img, it.name, modifier = Modifier.size(50.dp).clip(RoundedCornerShape(12.dp)))
            Column(modifier = Modifier.weight(1f)) {
              Text(it.name, fontWeight = FontWeight.Bold, fontSize = 13.sp)
              Text("${s.name} · ${formatMoney(it.price)}", fontSize = 11.sp, color = RappiText2)
            }
            StatusPill("+ Add")
          }
        }
      }
    }
  }
}

@Composable
fun FoodCategoryScreen(state: RappiStateHolder, bottomPad: androidx.compose.ui.unit.Dp) {
  val cuisines = listOf("All", "Burgers", "Pizza", "Sushi", "Tacos", "Healthy", "Coffee")
  val list = STORES.filter { it.type == "food" && (state.selectedCategory == "All" || it.cuisine == state.selectedCategory) }
  Column(modifier = Modifier.fillMaxSize().background(Color.White)) {
    RappiTopBar("Food & Restaurants", state, subtitle = "${list.size} open now", backTarget = "home")
    LazyRow(contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      items(cuisines) { c -> FilterChip(selected = state.selectedCategory == c, onClick = { state.selectedCategory = c }, label = { Text(c) }) }
    }
    LazyColumn(contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = bottomPad + 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
      items(list) { s -> StoreCard(s, state) }
    }
  }
}

@Composable
fun GroceryCategoryScreen(state: RappiStateHolder, bottomPad: androidx.compose.ui.unit.Dp) {
  Column(modifier = Modifier.fillMaxSize().background(Color.White)) {
    RappiTopBar("Grocery & Supermarket", state, subtitle = "Turbo 10–15 min", backTarget = "home")
    LazyColumn(contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = bottomPad + 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
      item {
        Box(modifier = Modifier.fillMaxWidth().height(152.dp).clip(RoundedCornerShape(20.dp)).clickable { state.go("grocery_aisle") }) {
          RappiImage(RappiImages.GROCERY, "Turbo Market", modifier = Modifier.fillMaxSize())
          Box(modifier = Modifier.fillMaxSize().background(Brush.horizontalGradient(listOf(Color(0xE00F5230), Color(0x300F5230)))))
          Column(modifier = Modifier.padding(18.dp).align(Alignment.CenterStart)) {
            StatusPill("LIVE AISLE STOCK", bg = Color.White, fg = Color(0xFF0F5230))
            Spacer(Modifier.height(8.dp))
            Text("Rappi Turbo Market", color = Color.White, fontWeight = FontWeight.Black, fontSize = 21.sp)
            Text("Smart swap alerts when items run low · 10 min ETA", color = Color.White.copy(alpha = 0.92f), fontSize = 12.sp)
          }
        }
      }
      item {
        val aisles = listOf(
          Triple("Fresh Produce", RappiImages.PRODUCE, "Produce"),
          Triple("Artisan Bakery", RappiImages.BAKERY, "Bakery"),
          Triple("Dairy & Eggs", RappiImages.GROCERY, "Dairy"),
          Triple("Cold Drinks", RappiImages.COFFEE, "Drinks"),
        )
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          aisles.chunked(2).forEach { row ->
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
              row.forEach { (title, img, aisle) ->
                Surface(shape = RoundedCornerShape(16.dp), border = BorderStroke(1.dp, RappiBorder), modifier = Modifier.weight(1f).clickable { state.selectedAisle = aisle; state.go("grocery_aisle") }) {
                  Column {
                    RappiImage(img, title, modifier = Modifier.fillMaxWidth().height(92.dp))
                    Column(modifier = Modifier.padding(10.dp)) {
                      Text(title, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
                      Text("Live stock sync", fontSize = 11.sp, color = RappiText3)
                    }
                  }
                }
              }
            }
          }
        }
      }
    }
  }
}

@Composable
fun PharmacyCategoryScreen(state: RappiStateHolder, bottomPad: androidx.compose.ui.unit.Dp) {
  val ph = state.storeById("st_pharmacy")
  Column(modifier = Modifier.fillMaxSize().background(Color.White)) {
    RappiTopBar("Pharmacy & Essentials", state, subtitle = "24/7 Open · Sealed Bags", backTarget = "home")
    LazyColumn(contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = bottomPad + 16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
      item {
        Box(modifier = Modifier.fillMaxWidth().height(132.dp).clip(RoundedCornerShape(20.dp))) {
          RappiImage(RappiImages.PHARMACY, ph.name, modifier = Modifier.fillMaxSize())
          Box(modifier = Modifier.fillMaxSize().background(Brush.horizontalGradient(listOf(Color(0xE01D6FEB), Color(0x401D6FEB)))))
          Column(modifier = Modifier.padding(16.dp).align(Alignment.CenterStart)) {
            StatusPill("TAMPER-SEALED", bg = Color.White, fg = RappiBlue)
            Text(ph.name, color = Color.White, fontWeight = FontWeight.Black, fontSize = 20.sp, modifier = Modifier.padding(top = 6.dp))
            Text("${ph.eta} · Verified handover", color = Color.White.copy(alpha = 0.92f), fontSize = 12.sp)
          }
        }
      }
      items(ph.items) { it ->
        Surface(shape = RoundedCornerShape(14.dp), border = BorderStroke(1.dp, RappiBorder), modifier = Modifier.fillMaxWidth()) {
          Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            RappiImage(it.img, it.name, modifier = Modifier.size(60.dp).clip(RoundedCornerShape(12.dp)))
            Column(modifier = Modifier.weight(1f)) {
              StatusPill(it.tag, bg = RappiBlueSoft, fg = RappiBlue)
              Text(it.name, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp, modifier = Modifier.padding(top = 3.dp))
              Text(formatMoney(it.price), fontWeight = FontWeight.Black, fontSize = 13.sp)
            }
            Button(onClick = { state.addToCart(ph.id, it.id) }, colors = ButtonDefaults.buttonColors(containerColor = RappiOrange), contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)) { Text("+ Add", fontSize = 12.sp) }
          }
        }
      }
    }
  }
}

@Composable
fun DealsHubScreen(state: RappiStateHolder, bottomPad: androidx.compose.ui.unit.Dp) {
  Column(modifier = Modifier.fillMaxSize().background(Color.White)) {
    RappiTopBar("Deals & Coupons Hub", state, subtitle = "Tap to apply to cart", backTarget = "home")
    LazyColumn(contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = bottomPad + 16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
      item {
        Surface(shape = RoundedCornerShape(18.dp), color = RappiOrange, modifier = Modifier.fillMaxWidth()) {
          Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
              StatusPill("FLASH DROP", bg = Color.White.copy(alpha = 0.22f), fg = Color.White)
              Text("Save up to 40% today", color = Color.White, fontWeight = FontWeight.Black, fontSize = 20.sp, modifier = Modifier.padding(top = 6.dp))
              Text("Stackable with Prime \$0 delivery", color = Color.White.copy(alpha = 0.9f), fontSize = 12.sp)
            }
            Button(onClick = { state.go("spotlight") }, colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = RappiOrange)) { Text("View", fontSize = 12.sp, fontWeight = FontWeight.Bold) }
          }
        }
      }
      items(COUPONS) { c ->
        val active = state.appliedCoupon == c.code
        Surface(shape = RoundedCornerShape(14.dp), color = if (active) RappiGreenSoft else RappiOrangeSoft, border = BorderStroke(1.dp, if (active) RappiGreen else Color(0xFFF3B4A4)), modifier = Modifier.fillMaxWidth()) {
          Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
              StatusPill(c.code, bg = Color.White, fg = if (active) RappiGreenDark else RappiOrangeDark)
              Text(c.title, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp, modifier = Modifier.padding(top = 4.dp))
              Text(c.desc, fontSize = 11.sp, color = RappiText2)
            }
            Button(onClick = { state.applyCoupon(c.code) }, colors = ButtonDefaults.buttonColors(containerColor = if (active) RappiGreen else RappiOrange)) {
              Text(if (active) "Applied ✓" else "Apply", fontSize = 12.sp)
            }
          }
        }
      }
      items(STORES.take(3)) { s -> StoreCard(s, state) }
    }
  }
}

@Composable
fun RestaurantPageScreen(state: RappiStateHolder, bottomPad: androidx.compose.ui.unit.Dp) {
  val s = state.storeById(state.selectedStoreId)
  val isFav = state.favorites.contains(s.id)
  LazyColumn(modifier = Modifier.fillMaxSize().background(Color.White), contentPadding = PaddingValues(bottom = bottomPad + 16.dp)) {
    item {
      Box(modifier = Modifier.fillMaxWidth().height(210.dp)) {
        RappiImage(s.img, s.name, modifier = Modifier.fillMaxSize())
        Row(modifier = Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
          Surface(color = Color.White.copy(alpha = 0.94f), shape = CircleShape, modifier = Modifier.size(40.dp).clickable { state.goBack() }) {
            Box(contentAlignment = Alignment.Center) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = RappiText) }
          }
          Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            Surface(color = Color.White.copy(alpha = 0.94f), shape = CircleShape, modifier = Modifier.size(40.dp).clickable { state.toggleFavorite(s.id) }) {
              Box(contentAlignment = Alignment.Center) { Icon(if (isFav) Icons.Default.Favorite else Icons.Outlined.FavoriteBorder, contentDescription = "Favorite", tint = if (isFav) RappiOrange else RappiText) }
            }
            MapChipButton(onClick = { state.showScreenMap = true })
          }
        }
      }
    }
    item {
      Column(modifier = Modifier.padding(16.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
          Text(s.name, fontSize = 21.sp, fontWeight = FontWeight.Black, modifier = Modifier.weight(1f))
          StatusPill(s.promo)
        }
        Text("★ ${s.rating} (${s.reviews})  •  ${s.eta}  •  ${if (state.primeActive) "Prime \$0 fee" else "${formatMoney(s.fee)} fee"}", fontSize = 12.sp, color = RappiText2, modifier = Modifier.padding(top = 4.dp))
        HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = RappiBorder)
        Text("Popular Menu Items", fontSize = 16.sp, fontWeight = FontWeight.Black)
      }
    }
    items(s.items) { it ->
      Surface(
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, RappiBorder),
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 5.dp).clickable { state.selectedStoreId = s.id; state.selectedItemId = it.id; state.go("customize") },
      ) {
        Row(modifier = Modifier.padding(12.dp), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
          Column(modifier = Modifier.weight(1f)) {
            if (it.tag.isNotBlank()) { StatusPill(it.tag); Spacer(Modifier.height(4.dp)) }
            Text(it.name, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
            Text(it.desc.ifBlank { it.unit }, fontSize = 12.sp, color = RappiText2, maxLines = 2, overflow = TextOverflow.Ellipsis)
            Spacer(Modifier.height(6.dp))
            Text(formatMoney(it.price), fontWeight = FontWeight.Black, fontSize = 14.sp)
          }
          Box(modifier = Modifier.size(88.dp)) {
            RappiImage(it.img, it.name, modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(12.dp)))
            Surface(color = RappiOrange, shape = RoundedCornerShape(99.dp), modifier = Modifier.align(Alignment.BottomEnd).padding(5.dp).clickable { state.addToCart(s.id, it.id) }) {
              Text("+ Add", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp))
            }
          }
        }
      }
    }
  }
}

@Composable
fun ItemCustomizeScreen(state: RappiStateHolder) {
  val s = state.storeById(state.selectedStoreId)
  val item = s.items.firstOrNull { it.id == state.selectedItemId } ?: s.items.first()
  var prep by remember { mutableStateOf("Standard Signature Prep") }
  var extras by remember { mutableStateOf(emptySet<String>()) }
  var note by remember { mutableStateOf("") }
  var qty by remember { mutableStateOf(1) }

  Column(modifier = Modifier.fillMaxSize().background(Color.White)) {
    LazyColumn(modifier = Modifier.weight(1f)) {
      item {
        Box(modifier = Modifier.fillMaxWidth().height(210.dp)) {
          RappiImage(item.img, item.name, modifier = Modifier.fillMaxSize())
          Row(modifier = Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween) {
            Surface(color = Color.White.copy(alpha = 0.94f), shape = CircleShape, modifier = Modifier.size(40.dp).clickable { state.goBack() }) {
              Box(contentAlignment = Alignment.Center) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = RappiText) }
            }
            MapChipButton(onClick = { state.showScreenMap = true })
          }
        }
      }
      item {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
          StatusPill(s.name)
          Text(item.name, fontSize = 21.sp, fontWeight = FontWeight.Black)
          Text(item.desc.ifBlank { "Freshly prepared to order and packed in an insulated thermal bag." }, fontSize = 13.sp, color = RappiText2)
          Text("Preparation Style", fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
          listOf("Standard Signature Prep", "Light Sauce / Less Salt", "Extra Crispy / Well Done").forEach { opt ->
            Row(modifier = Modifier.fillMaxWidth().clickable { prep = opt }.padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
              RadioButton(selected = prep == opt, onClick = { prep = opt }, colors = RadioButtonDefaults.colors(selectedColor = RappiOrange))
              Text(opt, fontSize = 13.sp)
            }
          }
          Text("Add Extras", fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
          listOf("Extra Cheese (+\$1.50)", "Avocado Slices (+\$2.00)", "House Garlic Aioli (+\$0.95)").forEach { ex ->
            val checked = extras.contains(ex)
            Row(modifier = Modifier.fillMaxWidth().clickable { extras = if (checked) extras - ex else extras + ex }.padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
              Checkbox(checked = checked, onCheckedChange = { extras = if (checked) extras - ex else extras + ex }, colors = CheckboxDefaults.colors(checkedColor = RappiOrange))
              Text(ex, fontSize = 13.sp)
            }
          }
          OutlinedTextField(value = note, onValueChange = { note = it }, label = { Text("Kitchen note (allergies, sauces on side...)") }, modifier = Modifier.fillMaxWidth())
        }
      }
    }
    Surface(color = Color.White, shadowElevation = 8.dp) {
      Row(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.clip(RoundedCornerShape(99.dp)).background(RappiSurface).padding(4.dp)) {
          IconButton(onClick = { if (qty > 1) qty-- }) { Text("−", fontSize = 18.sp, fontWeight = FontWeight.Bold) }
          Text("$qty", fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
          IconButton(onClick = { qty++ }) { Text("+", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = RappiOrange) }
        }
        Button(
          onClick = {
            val optText = (listOf(prep) + extras.toList() + listOfNotNull(note.takeIf { it.isNotBlank() })).joinToString(" · ")
            state.addToCart(s.id, item.id, qty, optText)
            state.go("cart")
          },
          colors = ButtonDefaults.buttonColors(containerColor = RappiOrange),
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier.weight(1f).height(48.dp),
        ) { Text("Add · ${formatMoney(item.price * qty)}", fontWeight = FontWeight.ExtraBold) }
      }
    }
  }
}

@Composable
fun GroceryAisleScreen(state: RappiStateHolder, bottomPad: androidx.compose.ui.unit.Dp) {
  val m = state.storeById("st_market")
  val aisles = listOf("All", "Produce", "Bakery", "Dairy", "Drinks")
  val items = m.items.filter { state.selectedAisle == "All" || it.aisle == state.selectedAisle }
  Column(modifier = Modifier.fillMaxSize().background(Color.White)) {
    RappiTopBar("Rappi Turbo Aisle", state, subtitle = "Live inventory updates", backTarget = "cat_grocery")
    LazyRow(contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      items(aisles) { a -> FilterChip(selected = state.selectedAisle == a, onClick = { state.selectedAisle = a }, label = { Text(a) }) }
    }
    LazyColumn(contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = bottomPad + 16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
      item {
        Surface(color = RappiSurface, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
          Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(modifier = Modifier.size(9.dp).clip(CircleShape).background(RappiGreen))
            Text("Live shelf sync active: Tap Swap with Similar Item on any out-of-stock pick.", fontSize = 12.sp, color = RappiText)
          }
        }
      }
      items(items) { it ->
        val swappedId = state.grocerySwaps[it.id]
        val swappedItem = swappedId?.let { id -> m.items.firstOrNull { x -> x.id == id } }
        Surface(shape = RoundedCornerShape(16.dp), border = BorderStroke(1.dp, RappiBorder), modifier = Modifier.fillMaxWidth()) {
          Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
              RappiImage(it.img, it.name, modifier = Modifier.size(64.dp).clip(RoundedCornerShape(12.dp)))
              Column(modifier = Modifier.weight(1f)) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                  when (it.stock) {
                    "in" -> StatusPill("In Stock", RappiGreenSoft, RappiGreenDark)
                    "low" -> StatusPill("Low Stock · ${it.stockNote}", RappiAmberSoft, RappiAmber)
                    else -> StatusPill("Out of Stock", RappiRedSoft, RappiRed)
                  }
                  StatusPill(it.aisle, RappiSurface2, RappiText2)
                }
                Text(it.name, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp, modifier = Modifier.padding(top = 4.dp))
                Text("${it.unit} · ${formatMoney(it.price)}", fontSize = 12.sp, color = RappiText2)
              }
            }
            if (it.stock == "out") {
              if (swappedItem != null) {
                Surface(color = RappiGreenSoft, shape = RoundedCornerShape(10.dp), modifier = Modifier.fillMaxWidth()) {
                  Row(modifier = Modifier.padding(10.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Swapped: ${swappedItem.name}", color = RappiGreenDark, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                    Text("Change", color = RappiGreenDark, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.clickable { state.swapTargetItemId = it.id })
                  }
                }
              } else {
                Button(onClick = { state.swapTargetItemId = it.id }, colors = ButtonDefaults.buttonColors(containerColor = RappiOrangeSoft, contentColor = RappiOrangeDark), modifier = Modifier.fillMaxWidth()) {
                  Text("↻ Swap with Similar Item", fontWeight = FontWeight.ExtraBold, fontSize = 12.sp)
                }
              }
            } else {
              Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                Button(onClick = { state.addToCart(m.id, it.id) }, colors = ButtonDefaults.buttonColors(containerColor = RappiOrange)) {
                  Text("+ Add to Basket", fontSize = 12.sp)
                }
              }
            }
          }
        }
      }
    }
  }
}

@Composable
fun FavoritesScreen(state: RappiStateHolder, bottomPad: androidx.compose.ui.unit.Dp) {
  val favs = STORES.filter { state.favorites.contains(it.id) }
  Column(modifier = Modifier.fillMaxSize().background(Color.White)) {
    RappiTopBar("Favorites", state, subtitle = "${favs.size} saved stores", backTarget = "home")
    LazyColumn(contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = bottomPad + 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
      if (favs.isEmpty()) {
        item {
          Surface(color = RappiSurface, shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(28.dp)) {
              Text("No favorites yet", fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
              Spacer(Modifier.height(6.dp))
              Text("Tap the heart on any store to save it here.", fontSize = 13.sp, color = RappiText2)
              Spacer(Modifier.height(12.dp))
              Button(onClick = { state.go("cat_food") }, colors = ButtonDefaults.buttonColors(containerColor = RappiOrange)) { Text("Browse Restaurants") }
            }
          }
        }
      } else {
        items(favs) { s -> StoreCard(s, state) }
      }
    }
  }
}

@Composable
fun SpotlightScreen(state: RappiStateHolder) {
  val burgerStore = state.storeById("st_burger")
  LazyColumn(modifier = Modifier.fillMaxSize().background(Color.White), contentPadding = PaddingValues(bottom = 24.dp)) {
    item {
      Box(modifier = Modifier.fillMaxWidth().height(226.dp)) {
        RappiImage(RappiImages.BURGER, "Burger Week", modifier = Modifier.fillMaxSize())
        Box(modifier = Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0x40000000), Color(0xEB18181B)))))
        Row(modifier = Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween) {
          Surface(color = Color.White.copy(alpha = 0.94f), shape = CircleShape, modifier = Modifier.size(40.dp).clickable { state.goBack() }) {
            Box(contentAlignment = Alignment.Center) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = RappiText) }
          }
          MapChipButton(onClick = { state.showScreenMap = true })
        }
        Column(modifier = Modifier.align(Alignment.BottomStart).padding(18.dp)) {
          StatusPill("LIMITED SPOTLIGHT", bg = RappiOrange, fg = Color.White)
          Text("Burger Week:\nUp to 40% Off", color = Color.White, fontWeight = FontWeight.Black, fontSize = 25.sp, modifier = Modifier.padding(top = 6.dp))
          Text("Hand-picked smash combos, fries & cold brew bundles", color = Color.White.copy(alpha = 0.9f), fontSize = 12.sp)
        }
      }
    }
    item {
      Surface(color = RappiOrangeSoft, shape = RoundedCornerShape(14.dp), border = BorderStroke(1.dp, Color(0xFFF3B4A4)), modifier = Modifier.fillMaxWidth().padding(16.dp)) {
        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
          Column(modifier = Modifier.weight(1f)) {
            StatusPill("BURGER10", Color.White, RappiOrangeDark)
            Text("\$10 off orders over \$24", fontWeight = FontWeight.ExtraBold, fontSize = 14.sp, modifier = Modifier.padding(top = 4.dp))
          }
          Button(onClick = { state.applyCoupon("BURGER10") }, colors = ButtonDefaults.buttonColors(containerColor = RappiOrange)) { Text("Apply") }
        }
      }
    }
    items(burgerStore.items) { it ->
      Surface(shape = RoundedCornerShape(14.dp), border = BorderStroke(1.dp, RappiBorder), modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 5.dp)) {
        Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
          RappiImage(it.img, it.name, modifier = Modifier.size(60.dp).clip(RoundedCornerShape(12.dp)))
          Column(modifier = Modifier.weight(1f)) {
            Text(it.name, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
              Text(formatMoney(it.price * 1.25), textDecoration = TextDecoration.LineThrough, fontSize = 11.sp, color = RappiText3)
              Text(formatMoney(it.price), fontWeight = FontWeight.Black, fontSize = 13.sp, color = RappiOrange)
            }
          }
          Button(onClick = { state.addToCart("st_burger", it.id, 1, "Burger Week Deal") }, colors = ButtonDefaults.buttonColors(containerColor = RappiOrangeSoft, contentColor = RappiOrangeDark)) { Text("+ Add", fontSize = 12.sp) }
        }
      }
    }
  }
}
