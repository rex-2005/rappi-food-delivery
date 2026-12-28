package com.example.rappi

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import kotlin.math.abs
import kotlin.math.floor
import kotlin.math.sin

@Composable
fun RappiMustacheLogo(color: Color = RappiOrange, width: Dp = 44.dp) {
  Canvas(modifier = Modifier.width(width).height(width * 0.44f)) {
    val sx = size.width / 120f
    val sy = size.height / 52f
    val p = Path().apply {
      moveTo(60f * sx, 22.5f * sy)
      cubicTo(56.2f * sx, 14.5f * sy, 47.4f * sx, 9.5f * sy, 38.2f * sx, 11.2f * sy)
      cubicTo(28.5f * sx, 13f * sy, 24.4f * sx, 22.6f * sy, 15.8f * sx, 25.1f * sy)
      cubicTo(11.4f * sx, 26.4f * sy, 7.7f * sx, 23.2f * sy, 8.7f * sx, 18.8f * sy)
      cubicTo(9.3f * sx, 16.2f * sy, 12.1f * sx, 14.7f * sy, 14.4f * sx, 16.1f * sy)
      cubicTo(15.9f * sx, 17f * sy, 17.8f * sx, 15.8f * sy, 17.3f * sx, 14.1f * sy)
      cubicTo(16.2f * sx, 10.1f * sy, 11.4f * sx, 8.2f * sy, 7.4f * sx, 10.3f * sy)
      cubicTo(1.4f * sx, 13.5f * sy, -0.9f * sx, 21.8f * sy, 2.2f * sx, 28.4f * sy)
      cubicTo(6.5f * sx, 37.8f * sy, 18.6f * sx, 42.3f * sy, 31.2f * sx, 40.9f * sy)
      cubicTo(44.8f * sx, 39.4f * sy, 54.6f * sx, 32.8f * sy, 60f * sx, 26.2f * sy)
      cubicTo(65.4f * sx, 32.8f * sy, 75.2f * sx, 39.4f * sy, 88.8f * sx, 40.9f * sy)
      cubicTo(101.4f * sx, 42.3f * sy, 113.5f * sx, 37.8f * sy, 117.8f * sx, 28.4f * sy)
      cubicTo(120.9f * sx, 21.8f * sy, 118.6f * sx, 13.5f * sy, 112.6f * sx, 10.3f * sy)
      cubicTo(108.6f * sx, 8.2f * sy, 103.8f * sx, 10.1f * sy, 102.7f * sx, 14.1f * sy)
      cubicTo(102.2f * sx, 15.8f * sy, 104.1f * sx, 17f * sy, 105.6f * sx, 16.1f * sy)
      cubicTo(107.9f * sx, 14.7f * sy, 110.7f * sx, 16.2f * sy, 111.3f * sx, 18.8f * sy)
      cubicTo(112.3f * sx, 23.2f * sy, 108.6f * sx, 26.4f * sy, 104.2f * sx, 25.1f * sy)
      cubicTo(95.6f * sx, 22.6f * sy, 91.5f * sx, 13f * sy, 81.8f * sx, 11.2f * sy)
      cubicTo(72.6f * sx, 9.5f * sy, 63.8f * sx, 14.5f * sy, 60f * sx, 22.5f * sy)
      close()
    }
    drawPath(p, color = color)
  }
}

@Composable
fun RappiImage(url: String, contentDescription: String, modifier: Modifier = Modifier) {
  var currentUrl by remember(url) { mutableStateOf(url) }
  var failed by remember(url) { mutableStateOf(false) }
  Box(
    modifier = modifier.background(
      Brush.linearGradient(listOf(RappiOrangeSoft, Color(0xFFF4EAE3)))
    ),
    contentAlignment = Alignment.Center,
  ) {
    if (!failed) {
      AsyncImage(
        model = currentUrl,
        contentDescription = contentDescription,
        contentScale = ContentScale.Crop,
        modifier = Modifier.fillMaxSize(),
        onError = {
          if (currentUrl == RappiImages.SUSHI) {
            currentUrl = RappiImages.SUSHI_FALLBACK
          } else {
            failed = true
          }
        },
      )
    } else {
      RappiMustacheLogo(color = RappiOrange.copy(alpha = 0.25f), width = 34.dp)
    }
  }
}

@Composable
fun StatusPill(text: String, bg: Color = RappiOrangeSoft, fg: Color = RappiOrangeDark) {
  Surface(color = bg, shape = RoundedCornerShape(99.dp)) {
    Text(
      text = text,
      color = fg,
      fontSize = 10.sp,
      fontWeight = FontWeight.ExtraBold,
      modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
      maxLines = 1,
    )
  }
}

@Composable
fun MapChipButton(onClick: () -> Unit, dark: Boolean = true) {
  Surface(
    color = if (dark) RappiText else Color.Black.copy(alpha = 0.28f),
    shape = RoundedCornerShape(99.dp),
    modifier = Modifier
      .height(34.dp)
      .clickable(onClick = onClick),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 10.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      Icon(Icons.Default.GridView, contentDescription = "Screen Map", tint = Color.White, modifier = Modifier.size(14.dp))
      Text("35", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold)
    }
  }
}

@Composable
fun RappiTopBar(
  title: String,
  state: RappiStateHolder,
  subtitle: String? = null,
  backTarget: String? = null,
) {
  Surface(color = Color.White, shadowElevation = 1.dp) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 10.dp, vertical = 8.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      IconButton(onClick = { if (backTarget != null) state.go(backTarget) else state.goBack() }) {
        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = RappiText)
      }
      Column(modifier = Modifier.weight(1f).padding(horizontal = 4.dp)) {
        Text(title, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp, color = RappiText, maxLines = 1, overflow = TextOverflow.Ellipsis)
        if (!subtitle.isNullOrBlank()) {
          Text(subtitle, fontSize = 11.sp, color = RappiText3, fontWeight = FontWeight.SemiBold, maxLines = 1)
        }
      }
      MapChipButton(onClick = { state.showScreenMap = true })
    }
  }
}

@Composable
fun StoreCard(store: Store, state: RappiStateHolder, modifier: Modifier = Modifier) {
  val isFav = state.favorites.contains(store.id)
  Surface(
    shape = RoundedCornerShape(18.dp),
    color = Color.White,
    border = BorderStroke(1.dp, RappiBorder),
    shadowElevation = 2.dp,
    modifier = modifier
      .fillMaxWidth()
      .clickable {
        state.selectedStoreId = store.id
        state.go(if (store.type == "grocery") "grocery_aisle" else "restaurant")
      },
  ) {
    Column {
      Box(modifier = Modifier.fillMaxWidth().height(138.dp)) {
        RappiImage(store.img, store.name, modifier = Modifier.fillMaxSize())
        Row(
          modifier = Modifier.fillMaxWidth().padding(10.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.Top,
        ) {
          StatusPill(
            store.promo,
            bg = if (store.promo.contains("Free") || store.promo.contains("Live")) RappiGreenSoft else RappiText,
            fg = if (store.promo.contains("Free") || store.promo.contains("Live")) RappiGreenDark else Color.White,
          )
          Surface(
            color = Color.White.copy(alpha = 0.94f),
            shape = CircleShape,
            modifier = Modifier.minimumInteractiveComponentSize().size(36.dp).clickable { state.toggleFavorite(store.id) },
          ) {
            Box(contentAlignment = Alignment.Center) {
              Icon(
                if (isFav) Icons.Default.Favorite else Icons.Outlined.FavoriteBorder,
                contentDescription = "Favorite",
                tint = if (isFav) RappiOrange else RappiText,
                modifier = Modifier.size(18.dp),
              )
            }
          }
        }
      }
      Column(modifier = Modifier.padding(12.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(store.name, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold, color = RappiText, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
          Spacer(Modifier.width(6.dp))
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.Star, contentDescription = null, tint = Color(0xFFF4A100), modifier = Modifier.size(14.dp))
            Text("${store.rating}", fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, color = RappiText)
          }
        }
        Spacer(Modifier.height(3.dp))
        val fee = if (state.primeActive) "Prime \$0" else if (store.fee == 0.0) "Free" else formatMoney(store.fee)
        Text("${store.eta}  •  $fee  •  ${store.dist}", fontSize = 12.sp, color = RappiText2)
      }
    }
  }
}

@Composable
fun BottomTabBar(state: RappiStateHolder, modifier: Modifier = Modifier) {
  val tabs = listOf(
    Triple("home", "Home", Icons.Default.Home),
    Triple("search", "Search", Icons.Default.Search),
    Triple("order_history", "Orders", Icons.Default.ReceiptLong),
    Triple("wallet", "Wallet", Icons.Default.AccountBalanceWallet),
    Triple("profile", "Profile", Icons.Default.Person),
  )
  Surface(
    color = Color.White,
    shadowElevation = 8.dp,
    modifier = modifier.fillMaxWidth(),
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .border(width = 1.dp, color = RappiBorder)
        .padding(vertical = 6.dp),
      horizontalArrangement = Arrangement.SpaceAround,
    ) {
      tabs.forEach { (id, label, icon) ->
        val active = when (id) {
          "home" -> state.screen in setOf("home", "cat_food", "cat_grocery", "cat_pharmacy", "deals", "favorites")
          else -> state.screen == id
        }
        Column(
          horizontalAlignment = Alignment.CenterHorizontally,
          modifier = Modifier
            .minimumInteractiveComponentSize()
            .clickable { state.go(id) }
            .padding(horizontal = 10.dp, vertical = 4.dp),
        ) {
          Box {
            Icon(icon, contentDescription = label, tint = if (active) RappiOrange else RappiText3, modifier = Modifier.size(22.dp))
            if (id == "order_history") {
              Box(
                modifier = Modifier
                  .align(Alignment.TopEnd)
                  .offset(x = 5.dp, y = (-3).dp)
                  .size(9.dp)
                  .clip(CircleShape)
                  .background(RappiOrange)
              )
            }
          }
          Spacer(Modifier.height(2.dp))
          Text(label, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = if (active) RappiOrange else RappiText3)
        }
      }
    }
  }
}

@Composable
fun FloatingCartBar(state: RappiStateHolder, onClick: () -> Unit, modifier: Modifier = Modifier) {
  val count = state.cartCount()
  val totals = state.cartTotals()
  Surface(
    color = RappiOrange,
    shape = RoundedCornerShape(16.dp),
    shadowElevation = 8.dp,
    modifier = modifier
      .fillMaxWidth()
      .padding(horizontal = 14.dp)
      .clickable(onClick = onClick),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Surface(color = Color.White.copy(alpha = 0.22f), shape = RoundedCornerShape(9.dp)) {
        Text("$count", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp, modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp))
      }
      Column(modifier = Modifier.weight(1f)) {
        Text("View Cart", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
        Text(state.appliedCoupon?.let { "$it applied" } ?: "Ready to checkout", color = Color.White.copy(alpha = 0.9f), fontSize = 11.sp)
      }
      Text(formatMoney(totals.total), color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
    }
  }
}

@Composable
fun FloatingHelpButton(onClick: () -> Unit, modifier: Modifier = Modifier) {
  Surface(
    color = RappiText,
    shape = CircleShape,
    border = BorderStroke(2.dp, Color.White),
    shadowElevation = 6.dp,
    modifier = modifier.size(48.dp).clickable(onClick = onClick),
  ) {
    Box(contentAlignment = Alignment.Center) {
      Icon(Icons.Default.SupportAgent, contentDescription = "24/7 Help", tint = Color.White, modifier = Modifier.size(22.dp))
      Box(
        modifier = Modifier
          .align(Alignment.TopEnd)
          .offset(x = (-8).dp, y = 8.dp)
          .size(9.dp)
          .clip(CircleShape)
          .background(RappiGreen)
          .border(1.5.dp, RappiText, CircleShape)
      )
    }
  }
}

@Composable
fun QrCodeCanvas(code: String, modifier: Modifier = Modifier) {
  Canvas(modifier = modifier) {
    val n = 21
    val pad = 12f
    val cell = (size.width - pad * 2) / n
    var hash = 0
    for (ch in code) hash = ((hash shl 5) - hash) + ch.code
    drawRoundRect(Color.White, cornerRadius = CornerRadius(24f, 24f))
    fun finder(r: Int, c: Int, sr: Int, sc: Int): Boolean {
      val lr = r - sr; val lc = c - sc
      return lr == 0 || lr == 6 || lc == 0 || lc == 6 || (lr in 2..4 && lc in 2..4)
    }
    for (r in 0 until n) {
      for (c in 0 until n) {
        val dark = when {
          r < 7 && c < 7 -> finder(r, c, 0, 0)
          r < 7 && c >= n - 7 -> finder(r, c, 0, n - 7)
          r >= n - 7 && c < 7 -> finder(r, c, n - 7, 0)
          r == 6 || c == 6 -> (r + c) % 2 == 0
          else -> {
            val s = abs(sin((r * 31 + c * 17 + hash) * 12.9898) * 43758.5453)
            (s - floor(s)) > 0.48
          }
        }
        if (dark) {
          drawRoundRect(
            color = RappiText,
            topLeft = Offset(pad + c * cell, pad + r * cell),
            size = Size(cell * 0.92f, cell * 0.92f),
            cornerRadius = CornerRadius(2f, 2f),
          )
        }
      }
    }
    val boxSz = size.width * 0.18f
    drawRoundRect(
      color = RappiOrange,
      topLeft = Offset(size.width / 2f - boxSz / 2f, size.height / 2f - boxSz / 2f),
      size = Size(boxSz, boxSz),
      cornerRadius = CornerRadius(14f, 14f),
    )
  }
}

@Composable
fun AnimatedGpsMap(progress: Int, modifier: Modifier = Modifier) {
  Canvas(modifier = modifier.background(Color(0xFFF2EFEA))) {
    val w = size.width; val h = size.height
    val road = Stroke(width = 24f)
    drawLine(Color.White, Offset(0f, h * 0.25f), Offset(w, h * 0.25f), strokeWidth = 24f)
    drawLine(Color.White, Offset(0f, h * 0.54f), Offset(w, h * 0.54f), strokeWidth = 24f)
    drawLine(Color.White, Offset(0f, h * 0.80f), Offset(w, h * 0.80f), strokeWidth = 24f)
    drawLine(Color.White, Offset(w * 0.16f, 0f), Offset(w * 0.16f, h), strokeWidth = 24f)
    drawLine(Color.White, Offset(w * 0.42f, 0f), Offset(w * 0.42f, h), strokeWidth = 24f)
    drawLine(Color.White, Offset(w * 0.72f, 0f), Offset(w * 0.72f, h), strokeWidth = 24f)
    drawRoundRect(Color(0xFFE3F2E6), Offset(w * 0.20f, h * 0.30f), Size(w * 0.18f, h * 0.18f), CornerRadius(16f, 16f))
    drawRoundRect(Color(0xFFE8E3DC), Offset(w * 0.47f, h * 0.59f), Size(w * 0.20f, h * 0.16f), CornerRadius(16f, 16f))

    val p0 = Offset(w * 0.13f, h * 0.82f)
    val p1 = Offset(w * 0.40f, h * 0.18f)
    val p2 = Offset(w * 0.86f, h * 0.34f)
    val fullPath = Path().apply { moveTo(p0.x, p0.y); quadraticTo(p1.x, p1.y, p2.x, p2.y) }
    drawPath(fullPath, Color(0xFFD5D0C8), style = Stroke(width = 14f, cap = StrokeCap.Round))

    val activePath = Path()
    val steps = 40
    val maxStep = (steps * (progress / 100f)).toInt().coerceIn(1, steps)
    for (i in 0..maxStep) {
      val t = i / steps.toFloat()
      val x = (1 - t) * (1 - t) * p0.x + 2 * (1 - t) * t * p1.x + t * t * p2.x
      val y = (1 - t) * (1 - t) * p0.y + 2 * (1 - t) * t * p1.y + t * t * p2.y
      if (i == 0) activePath.moveTo(x, y) else activePath.lineTo(x, y)
    }
    drawPath(activePath, RappiOrange, style = Stroke(width = 12f, cap = StrokeCap.Round))

    val rt = (progress / 100f).coerceIn(0f, 1f)
    val rx = (1 - rt) * (1 - rt) * p0.x + 2 * (1 - rt) * rt * p1.x + rt * rt * p2.x
    val ry = (1 - rt) * (1 - rt) * p0.y + 2 * (1 - rt) * rt * p1.y + rt * rt * p2.y
    drawCircle(RappiText, radius = 14f, center = p0)
    drawCircle(Color.White, radius = 5f, center = p0)
    drawCircle(RappiGreen, radius = 14f, center = p2)
    drawCircle(Color.White, radius = 5f, center = p2)
    drawCircle(RappiOrange.copy(alpha = 0.25f), radius = 30f, center = Offset(rx, ry))
    drawCircle(RappiOrange, radius = 15f, center = Offset(rx, ry))
    drawCircle(Color.White, radius = 6f, center = Offset(rx, ry))
  }
}

@Composable
fun TempTrendChart(readings: List<TempReading>, modifier: Modifier = Modifier) {
  Canvas(modifier = modifier.fillMaxWidth().height(72.dp)) {
    if (readings.size < 2) return@Canvas
    val hotPath = Path()
    val coldPath = Path()
    val stepX = (size.width - 32f) / (readings.size - 1).coerceAtLeast(1)
    readings.forEachIndexed { idx, r ->
      val x = 16f + idx * stepX
      val hotY = (72f - ((r.hot - 60.0) / 10.0) * 32f).toFloat().coerceIn(8f, 38f)
      val coldY = (size.height - 10f - ((r.cold - 2.0) / 6.0) * 20f).toFloat().coerceIn(42f, size.height - 8f)
      if (idx == 0) { hotPath.moveTo(x, hotY); coldPath.moveTo(x, coldY) }
      else { hotPath.lineTo(x, hotY); coldPath.lineTo(x, coldY) }
      drawCircle(RappiOrange, radius = 6f, center = Offset(x, hotY))
      drawCircle(RappiBlue, radius = 6f, center = Offset(x, coldY))
    }
    drawPath(hotPath, RappiOrange, style = Stroke(width = 5f, cap = StrokeCap.Round))
    drawPath(coldPath, RappiBlue, style = Stroke(width = 5f, cap = StrokeCap.Round))
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScreenMapDrawer(state: RappiStateHolder) {
  val groups = remember { ALL_SCREENS.map { it.group }.distinct() }
  ModalBottomSheet(
    onDismissRequest = { state.showScreenMap = false },
    containerColor = Color.White,
  ) {
    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).padding(bottom = 24.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column {
          Text("Screen Map (35)", fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, color = RappiText)
          Text("Jump instantly to any screen", fontSize = 11.sp, color = RappiText3)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          OutlinedButton(
            onClick = { state.goBack() },
            enabled = state.histIdx > 0,
            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
            modifier = Modifier.height(34.dp),
          ) { Text("← Back", fontSize = 11.sp) }
          OutlinedButton(
            onClick = { state.goForward() },
            enabled = state.histIdx < state.history.lastIndex,
            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
            modifier = Modifier.height(34.dp),
          ) { Text("Fwd →", fontSize = 11.sp) }
        }
      }
      Spacer(Modifier.height(10.dp))
      LazyColumn(modifier = Modifier.heightIn(max = 460.dp)) {
        groups.forEach { grp ->
          item {
            Text(
              grp.uppercase(),
              fontSize = 10.sp,
              fontWeight = FontWeight.ExtraBold,
              color = RappiText3,
              modifier = Modifier.padding(top = 12.dp, bottom = 6.dp),
            )
          }
          val rows = ALL_SCREENS.filter { it.group == grp }.chunked(2)
          items(rows) { pair ->
            Row(modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
              pair.forEach { s ->
                val active = state.screen == s.id
                Surface(
                  shape = RoundedCornerShape(12.dp),
                  color = if (active) RappiOrangeSoft else Color.White,
                  border = BorderStroke(1.dp, if (active) RappiOrange else RappiBorder),
                  modifier = Modifier.weight(1f).clickable { state.go(s.id) },
                ) {
                  Row(
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(7.dp),
                  ) {
                    Surface(
                      color = if (active) RappiOrange else RappiSurface2,
                      shape = RoundedCornerShape(6.dp),
                      modifier = Modifier.size(22.dp),
                    ) {
                      Box(contentAlignment = Alignment.Center) {
                        Text("${s.num}", fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, color = if (active) Color.White else RappiText2)
                      }
                    }
                    Text(
                      s.name,
                      fontSize = 11.sp,
                      fontWeight = FontWeight.Bold,
                      color = if (active) RappiOrangeDark else RappiText,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                    )
                  }
                }
              }
              if (pair.size == 1) Spacer(Modifier.weight(1f))
            }
          }
        }
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RappiModalsHost(state: RappiStateHolder) {
  if (state.showScreenMap) ScreenMapDrawer(state)

  if (state.showCouponSheet) {
    var code by remember { mutableStateOf(state.appliedCoupon ?: "") }
    val sub = state.cartTotals().subtotal
    ModalBottomSheet(onDismissRequest = { state.showCouponSheet = false }, containerColor = Color.White) {
      Column(modifier = Modifier.padding(horizontal = 16.dp).padding(bottom = 26.dp)) {
        Text("Apply a Coupon", fontSize = 17.sp, fontWeight = FontWeight.ExtraBold, color = RappiText)
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
          OutlinedTextField(value = code, onValueChange = { code = it }, placeholder = { Text("RAPPI20") }, modifier = Modifier.weight(1f), singleLine = true)
          Button(onClick = { state.applyCoupon(code) }, colors = ButtonDefaults.buttonColors(containerColor = RappiOrange)) { Text("Apply") }
        }
        Spacer(Modifier.height(12.dp))
        COUPONS.forEach { c ->
          val active = state.appliedCoupon == c.code
          Surface(
            shape = RoundedCornerShape(14.dp),
            color = if (active) RappiGreenSoft else RappiOrangeSoft,
            border = BorderStroke(1.dp, if (active) RappiGreen else Color(0xFFF3B4A4)),
            modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
          ) {
            Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
              Column(modifier = Modifier.weight(1f)) {
                StatusPill(c.code, bg = if (active) RappiGreenSoft else Color.White, fg = if (active) RappiGreenDark else RappiOrangeDark)
                Text(c.title, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp, modifier = Modifier.padding(top = 4.dp))
                Text("${c.desc}${if (sub < c.min) " (add ${formatMoney(c.min - sub)})" else ""}", fontSize = 11.sp, color = RappiText2)
              }
              Button(
                onClick = { if (active) state.removeCoupon() else state.applyCoupon(c.code) },
                colors = ButtonDefaults.buttonColors(containerColor = if (active) RappiGreen else RappiOrange),
              ) { Text(if (active) "Remove" else "Apply", fontSize = 12.sp) }
            }
          }
        }
      }
    }
  }

  state.swapTargetItemId?.let { origId ->
    val market = state.storeById("st_market")
    val orig = market.items.firstOrNull { it.id == origId }
    val candidates = market.items.filter { it.stock == "in" && it.id != origId }.take(4)
    if (orig != null) {
      ModalBottomSheet(onDismissRequest = { state.swapTargetItemId = null }, containerColor = Color.White) {
        Column(modifier = Modifier.padding(horizontal = 16.dp).padding(bottom = 26.dp)) {
          Text("Swap with Similar Item", fontSize = 17.sp, fontWeight = FontWeight.ExtraBold)
          Spacer(Modifier.height(10.dp))
          Surface(color = RappiSurface, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
            Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
              RappiImage(orig.img, orig.name, modifier = Modifier.size(48.dp).clip(RoundedCornerShape(10.dp)))
              Column {
                StatusPill("OUT OF STOCK", bg = RappiRedSoft, fg = RappiRed)
                Text(orig.name, fontWeight = FontWeight.Bold, fontSize = 13.sp)
              }
            }
          }
          Spacer(Modifier.height(12.dp))
          candidates.forEach { alt ->
            Surface(
              shape = RoundedCornerShape(14.dp),
              border = BorderStroke(1.dp, RappiBorder),
              modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
            ) {
              Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                RappiImage(alt.img, alt.name, modifier = Modifier.size(52.dp).clip(RoundedCornerShape(12.dp)))
                Column(modifier = Modifier.weight(1f)) {
                  StatusPill(if (alt.id == orig.swapId) "BEST MATCH · IN STOCK" else "IN STOCK", bg = RappiGreenSoft, fg = RappiGreenDark)
                  Text(alt.name, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                  Text("${alt.unit} · ${formatMoney(alt.price)}", fontSize = 11.sp, color = RappiText2)
                }
                Button(onClick = { state.confirmSwap(origId, alt.id) }, colors = ButtonDefaults.buttonColors(containerColor = RappiOrange)) { Text("Swap", fontSize = 12.sp) }
              }
            }
          }
        }
      }
    }
  }

  if (state.showAddAddressSheet) {
    var label by remember { mutableStateOf("") }
    var street by remember { mutableStateOf("") }
    var city by remember { mutableStateOf("Midtown") }
    var note by remember { mutableStateOf("") }
    ModalBottomSheet(onDismissRequest = { state.showAddAddressSheet = false }, containerColor = Color.White) {
      Column(modifier = Modifier.padding(horizontal = 16.dp).padding(bottom = 26.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Add New Address", fontSize = 17.sp, fontWeight = FontWeight.ExtraBold)
        OutlinedTextField(value = label, onValueChange = { label = it }, label = { Text("Label (e.g. Gym)") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
        OutlinedTextField(value = street, onValueChange = { street = it }, label = { Text("Street Address") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
        OutlinedTextField(value = city, onValueChange = { city = it }, label = { Text("Neighborhood") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
        OutlinedTextField(value = note, onValueChange = { note = it }, label = { Text("Delivery Instructions") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
        Button(onClick = { state.addAddress(label, street, city, note) }, colors = ButtonDefaults.buttonColors(containerColor = RappiOrange), modifier = Modifier.fillMaxWidth()) { Text("Save Address") }
      }
    }
  }

  if (state.showAddCardSheet) {
    var brand by remember { mutableStateOf("Visa") }
    var last4 by remember { mutableStateOf("7391") }
    var exp by remember { mutableStateOf("11/29") }
    ModalBottomSheet(onDismissRequest = { state.showAddCardSheet = false }, containerColor = Color.White) {
      Column(modifier = Modifier.padding(horizontal = 16.dp).padding(bottom = 26.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Add Payment Card", fontSize = 17.sp, fontWeight = FontWeight.ExtraBold)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          listOf("Visa", "Mastercard", "Amex").forEach { b ->
            FilterChip(selected = brand == b, onClick = { brand = b }, label = { Text(b) })
          }
        }
        OutlinedTextField(value = last4, onValueChange = { last4 = it.take(4) }, label = { Text("Last 4 digits") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
        OutlinedTextField(value = exp, onValueChange = { exp = it }, label = { Text("Expiry (MM/YY)") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
        Button(onClick = { state.addCard(brand, last4, exp) }, colors = ButtonDefaults.buttonColors(containerColor = RappiOrange), modifier = Modifier.fillMaxWidth()) { Text("Save Card") }
      }
    }
  }

  if (state.showTopUpSheet) {
    ModalBottomSheet(onDismissRequest = { state.showTopUpSheet = false }, containerColor = Color.White) {
      Column(modifier = Modifier.padding(horizontal = 16.dp).padding(bottom = 26.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("Add Funds to Rappi Wallet", fontSize = 17.sp, fontWeight = FontWeight.ExtraBold)
        Text("Current balance: ${formatMoney(state.walletBalance)}", color = RappiText2, fontSize = 13.sp)
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          listOf(10.0, 25.0, 50.0, 100.0).forEach { amt ->
            OutlinedButton(onClick = { state.topUpWallet(amt) }, modifier = Modifier.weight(1f), contentPadding = PaddingValues(vertical = 10.dp)) {
              Text("+\$${amt.toInt()}", fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
          }
        }
        Button(onClick = { state.topUpWallet(15.0) }, colors = ButtonDefaults.buttonColors(containerColor = RappiOrange), modifier = Modifier.fillMaxWidth()) {
          Text("Apply Bonus Demo Credit (+\$15.00)")
        }
      }
    }
  }
}
