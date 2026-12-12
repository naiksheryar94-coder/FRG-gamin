package com.frg.play

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.random.Random

private val Ink = Color(0xFF10182A)
private val Panel = Color(0xFF1B2740)
private val Gold = Color(0xFFFFC857)
private val Mint = Color(0xFF54D6B1)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { FRGApp() }
    }
}

@Composable
fun FRGApp() {
    var tab by rememberSaveable { mutableStateOf("Home") }
    var credits by rememberSaveable { mutableIntStateOf(1000) }
    var lastResult by rememberSaveable { mutableStateOf("Play a demo to see your result.") }
    var history by rememberSaveable { mutableStateOf(listOf("Welcome bonus +1,000 demo credits")) }

    MaterialTheme(colorScheme = darkColorScheme(
        primary = Gold, secondary = Mint, background = Ink, surface = Panel,
        onPrimary = Ink, onBackground = Color.White, onSurface = Color.White
    )) {
        Scaffold(
            containerColor = Ink,
            bottomBar = {
                NavigationBar(containerColor = Panel, contentColor = Color.White) {
                    listOf("Home", "Games", "Wallet", "Profile").forEach { item ->
                        NavigationBarItem(
                            selected = tab == item,
                            onClick = { tab = item },
                            icon = {
                                Icon(
                                    when (item) {
                                        "Games" -> Icons.Default.SportsEsports
                                        "Wallet" -> Icons.Default.AccountBalanceWallet
                                        "Profile" -> Icons.Default.Person
                                        else -> Icons.Default.Home
                                    }, contentDescription = item
                                )
                            },
                            label = { Text(item) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = Gold, selectedTextColor = Gold,
                                indicatorColor = Ink, unselectedIconColor = Color.LightGray,
                                unselectedTextColor = Color.LightGray
                            )
                        )
                    }
                }
            }
        ) { padding ->
            when (tab) {
                "Games" -> GamesScreen(Modifier.padding(padding), credits, lastResult) { title ->
                    val points = Random.nextInt(10, 101)
                    credits += points
                    lastResult = "$title demo result: +$points credits"
                    history = listOf("$title: +$points demo credits") + history
                }
                "Wallet" -> WalletScreen(Modifier.padding(padding), credits, history)
                "Profile" -> ProfileScreen(Modifier.padding(padding))
                else -> HomeScreen(Modifier.padding(padding), credits, lastResult) { tab = "Games" }
            }
        }
    }
}

@Composable
fun HomeScreen(modifier: Modifier, credits: Int, result: String, onPlay: () -> Unit) {
    LazyColumn(modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        item {
            Text("FRG", color = Gold, fontSize = 32.sp, fontWeight = FontWeight.Black)
            Text("PLAY • EXPLORE • ENJOY", color = Color.LightGray, letterSpacing = 2.sp)
        }
        item {
            Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(20.dp)) {
                Column(Modifier.fillMaxWidth().padding(20.dp)) {
                    Text("DEMO CREDIT BALANCE", color = Color.LightGray, fontSize = 12.sp)
                    Text("%,d".format(credits), color = Gold, fontSize = 34.sp, fontWeight = FontWeight.Bold)
                    Text("Virtual points only · No cash value", color = Mint, fontSize = 12.sp)
                }
            }
        }
        item { Text("Featured games", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold) }
        item { GameCard("Lucky Number", "Quick random-number demo", "Play demo", onPlay) }
        item { GameCard("Daily Challenge", "Try a new virtual-points challenge", "Explore games", onPlay) }
        item {
            Card(colors = CardDefaults.cardColors(containerColor = Panel)) {
                Column(Modifier.padding(16.dp)) {
                    Text("Latest activity", color = Gold, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(6.dp))
                    Text(result, color = Color.White)
                }
            }
        }
        item { Notice() }
    }
}

@Composable
fun GamesScreen(modifier: Modifier, credits: Int, result: String, onPlay: (String) -> Unit) {
    LazyColumn(modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item { Text("Games", color = Gold, fontSize = 28.sp, fontWeight = FontWeight.Bold) }
        item { Text("Demo-only games. Results award non-transferable virtual credits.", color = Color.LightGray) }
        item { GameCard("Lucky Number", "Generate a random demo result", "Play", { onPlay("Lucky Number") }) }
        item { GameCard("Daily Challenge", "A simple points-based challenge", "Play", { onPlay("Daily Challenge") }) }
        item { GameCard("Quick Quiz", "Coming soon", "Unavailable", {}, enabled = false) }
        item { Text(result, color = Mint) }
    }
}

@ComposableModifier.fillMaxWidth()
    .background(
        Brush.horizontalGradient(
            listOf(
                Color(0xFF23040A),
                Color(0xFF5A0B18),
                Color(0xFF23040A)
            )
        )
    )
    .padding(16.dp),
fun GameCard(title: String, desc: String, button: String, onClick: () -> Unit, enabled: Boolean = true) {
    Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(18.dp)) {
        Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.Casino, contentDescription = null, tint = Gold, modifier = Modifier.size(36.dp))
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                Text(desc, color = Color.LightGray, fontSize = 12.sp)
            }
            Button(onClick = onClick, enabled = enabled, colors = ButtonDefaults.buttonColors(containerColor = Gold, contentColor = Ink)) {
                Text(button)
            }
        }
    }
}

@Composable
fun WalletScreen(modifier: Modifier, credits: Int, history: List<String>) {
    LazyColumn(modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { Text("Wallet", color = Gold, fontSize = 28.sp, fontWeight = FontWeight.Bold) }
        item {
            Card(colors = CardDefaults.cardColors(containerColor = Panel)) {
                Column(Modifier.padding(20.dp)) {
                    Text("Virtual credit balance", color = Color.LightGray)
                    Text("%,d".format(credits), color = Gold, fontSize = 36.sp, fontWeight = FontWeight.Bold)
                    Text("No deposits, withdrawals, transfers or cash redemption.", color = Mint, fontSize = 12.sp)
                }
            }
        }
        item { Text("Activity", color = Color.White, fontSize = 19.sp, fontWeight = FontWeight.Bold) }
        items(history.size) { i -> Text("• ${history[i]}", color = Color.LightGray) }
    }
}

@Composable
fun ProfileScreen(modifier: Modifier) {
    Column(modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text("Profile", color = Gold, fontSize = 28.sp, fontWeight = FontWeight.Bold)
        Card(colors = CardDefaults.cardColors(containerColor = Panel)) {
            Column(Modifier.fillMaxWidth().padding(18.dp)) {
                Text("Guest player", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Text("Account setup and secure sign-in will be connected in the backend phase.", color = Color.LightGray)
            }
        }
        Notice()
    }
}

@Composable
fun Notice() {
    Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF382D1B))) {
        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.Top) {
            Icon(Icons.Default.Info, contentDescription = null, tint = Gold)
            Spacer(Modifier.width(10.dp))
            Text(
                "FRG is currently a demonstration build. Credits are fictional, have no monetary value and cannot be purchased, transferred or redeemed.",
                color = Color.White, fontSize = 12.sp
            )
        }
    }
}
