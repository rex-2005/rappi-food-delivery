package com.example

import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.rappi.*
import com.example.ui.theme.MyApplicationTheme
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge(
      statusBarStyle = SystemBarStyle.light(AndroidColor.WHITE, AndroidColor.WHITE),
      navigationBarStyle = SystemBarStyle.light(AndroidColor.WHITE, AndroidColor.WHITE),
    )
    setContent {
      MyApplicationTheme {
        RappiNativeApp(onExit = { finish() })
      }
    }
  }
}

@Composable
fun RappiNativeApp(onExit: () -> Unit) {
  val context = LocalContext.current
  val state = remember { RappiStateHolder(context) }

  LaunchedEffect(state.toastMessage) {
    if (state.toastMessage != null) {
      delay(2000)
      state.toastMessage = null
    }
  }

  BackHandler {
    if (!state.goBack()) onExit()
  }

  val hasTab = state.screen in setOf(
    "home", "search", "order_history", "wallet", "profile",
    "cat_food", "cat_grocery", "cat_pharmacy", "deals", "favorites",
  )
  val showCartBar = state.cartCount() > 0 && state.screen !in setOf(
    "splash", "onboarding", "login", "cart", "checkout",
    "order_confirmed", "qr_handover", "chatbot", "live_agent", "rider_chat",
  )
  val showHelp = state.screen !in setOf(
    "splash", "onboarding", "login", "help_center", "chatbot", "live_agent", "rider_chat",
  )
  val bottomPad = when {
    hasTab && showCartBar -> 144.dp
    hasTab -> 76.dp
    showCartBar -> 74.dp
    else -> 0.dp
  }

  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(if (state.screen == "splash") RappiOrange else Color.White)
      .windowInsetsPadding(WindowInsets.safeDrawing),
  ) {
    when (state.screen) {
      "splash" -> SplashScreen(state)
      "onboarding" -> OnboardingScreen(state)
      "login" -> LoginScreen(state)
      "location" -> LocationPickerScreen(state)
      "addresses" -> SavedAddressesScreen(state)
      "home" -> HomeFeedScreen(state, bottomPad)
      "search" -> SearchScreen(state, bottomPad)
      "cat_food" -> FoodCategoryScreen(state, bottomPad)
      "cat_grocery" -> GroceryCategoryScreen(state, bottomPad)
      "cat_pharmacy" -> PharmacyCategoryScreen(state, bottomPad)
      "deals" -> DealsHubScreen(state, bottomPad)
      "restaurant" -> RestaurantPageScreen(state, bottomPad)
      "customize" -> ItemCustomizeScreen(state)
      "grocery_aisle" -> GroceryAisleScreen(state, bottomPad)
      "favorites" -> FavoritesScreen(state, bottomPad)
      "spotlight" -> SpotlightScreen(state)
      "cart" -> CartScreen(state)
      "checkout" -> CheckoutScreen(state)
      "payments" -> PaymentsScreen(state)
      "prime" -> PrimeScreen(state)
      "order_confirmed" -> OrderConfirmedScreen(state)
      "live_tracking" -> LiveTrackingScreen(state)
      "rider_chat" -> ChatScreenBase(
        title = state.activeOrder.rider.name,
        subtitle = "${state.activeOrder.rider.vehicle} · ★ ${state.activeOrder.rider.rating}",
        backTarget = "live_tracking",
        messages = state.riderChat,
        quickReplies = listOf("Leave at lobby", "I have the QR ready", "Ring buzzer #04"),
        state = state,
        onSend = { state.sendRiderMsg(it) },
      )
      "checklist" -> DigitalChecklistScreen(state)
      "qr_handover" -> QrHandoverScreen(state)
      "temp_log" -> TempLogScreen(state)
      "rate_order" -> RateOrderScreen(state)
      "help_center" -> HelpCenterScreen(state)
      "chatbot" -> ChatScreenBase(
        title = "Rappi Instant Care",
        subtitle = "Automated + Live escalation",
        backTarget = "help_center",
        messages = state.chatbotMessages,
        quickReplies = listOf("Missing item", "Order is delayed", "Food arrived cold", "Apply missing coupon"),
        state = state,
        onSend = { state.sendBotMsg(it) },
        bannerContent = {
          Surface(color = RappiText, modifier = Modifier.fillMaxWidth().clickable { state.escalateToAgent() }) {
            Text("Escalate to Live Agent (Camila R.) →", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp))
          }
        },
      )
      "live_agent" -> ChatScreenBase(
        title = "Camila R. · Live Agent",
        subtitle = "● Online · Senior Support",
        backTarget = "help_center",
        messages = state.liveAgentMessages,
        quickReplies = listOf("Please check my missing drink", "Can I get Wallet credit?", "Thanks for helping!"),
        state = state,
        onSend = { state.sendAgentMsg(it) },
        bannerContent = {
          Surface(color = RappiGreenSoft, modifier = Modifier.fillMaxWidth()) {
            Row(modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
              Text("Case #${state.activeOrder.id}", color = RappiGreenDark, fontSize = 12.sp, fontWeight = FontWeight.Bold)
              Text("Claim \$5 Credit", color = RappiGreenDark, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.clickable { state.grantAgentCredit() })
            }
          }
        },
      )
      "order_history" -> OrderHistoryScreen(state, bottomPad)
      "refund_request" -> RefundRequestScreen(state)
      "refund_tracker" -> RefundTrackerScreen(state)
      "wallet" -> WalletScreen(state, bottomPad)
      "profile" -> ProfileScreen(state, bottomPad)
    }

    if (showCartBar) {
      FloatingCartBar(
        state = state,
        onClick = { state.go("cart") },
        modifier = Modifier
          .align(Alignment.BottomCenter)
          .padding(bottom = if (hasTab) 74.dp else 14.dp),
      )
    }

    if (showHelp) {
      FloatingHelpButton(
        onClick = { state.go("help_center") },
        modifier = Modifier
          .align(Alignment.BottomEnd)
          .padding(end = 14.dp, bottom = when {
            hasTab && showCartBar -> 142.dp
            hasTab -> 78.dp
            showCartBar -> 82.dp
            else -> 18.dp
          }),
      )
    }

    if (hasTab) {
      BottomTabBar(state = state, modifier = Modifier.align(Alignment.BottomCenter))
    }

    AnimatedVisibility(
      visible = state.toastMessage != null,
      enter = fadeIn(),
      exit = fadeOut(),
      modifier = Modifier.align(Alignment.TopCenter).padding(top = 58.dp),
    ) {
      Surface(color = RappiText, shape = RoundedCornerShape(99.dp), shadowElevation = 6.dp) {
        Text(
          state.toastMessage.orEmpty(),
          color = Color.White,
          fontSize = 12.sp,
          fontWeight = FontWeight.Bold,
          modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp),
        )
      }
    }

    RappiModalsHost(state)
  }
}
