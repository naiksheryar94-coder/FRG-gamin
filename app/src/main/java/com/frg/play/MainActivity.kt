package com.frg.play

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Bg = Color(0xFF160307)
private val Panel = Color(0xFF310812)
private val Panel2 = Color(0xFF4A0B1B)
private val Gold = Color(0xFFFFD36A)
private val Gold2 = Color(0xFFFFA51F)
private val Red = Color(0xFFB90036)
private val Cream = Color(0xFFFFF0C2)
private val symbols = listOf("🐚", "⭐", "🐠", "🪸", "🔱", "💎", "🐙", "👑")

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = android.graphics.Color.rgb(22, 3, 7)
        window.navigationBarColor = android.graphics.Color.rgb(22, 3, 7)
        setContent { FRGApp() }
    }
}

@Composable
private fun FRGApp() {
    var page by rememberSaveable { mutableStateOf("Home") }
    var credits by rememberSaveable { mutableIntStateOf(1000) }
    var bet by rememberSaveable { mutableIntStateOf(5) }
    var result by rememberSaveable { mutableStateOf("Welcome! Your FRG demo credits are ready.") }
    var reels by remember { mutableStateOf(List(20) { symbols.random() }) }
    var history by remember { mutableStateOf(listOf("Welcome bonus · +1,000 demo credits")) }

    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = Gold,
            secondary = Gold2,
            background = Bg,
            surface = Panel,
            onPrimary = Bg,
            onBackground = Cream,
            onSurface = Cream
        )
    ) {
        Scaffold(
            containerColor = Bg,
            bottomBar = {
                NavigationBar(containerColor = Color(0xFF26060D), contentColor = Gold) {
                    listOf(
                        Triple("Home", Icons.Default.Home, "Home"),
                        Triple("Ranking", Icons.Default.EmojiEvents, "Ranking"),
                        Triple("Rewards", Icons.Default.CardGiftcard, "Rewards"),
                        Triple("VIP", Icons.Default.Verified, "VIP"),
                        Triple("Earn", Icons.Default.AccountBalanceWallet, "Wallet")
                    ).forEach { (label, icon, target) ->
                        NavigationBarItem(
                            selected = page == target,
                            onClick = { page = target },
                            icon = { Icon(icon, contentDescription = label) },
                            label = { Text(label, fontSize = 10.sp) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = Gold,
                                selectedTextColor = Gold,
                                indicatorColor = Panel2,
                                unselectedIconColor = Color.LightGray,
                                unselectedTextColor = Color.LightGray
                            )
                        )
                    }
                }
            }
        ) { padding ->
            when (page) {
                "Game" -> KrakenGame(
                    Modifier.padding(padding), credits, bet, reels, result,
                    onBet = { bet = (bet + it).coerceIn(1, 100) },
                    onSpin = {
                        if (credits < bet) {
                            result = "Not enough demo credits. Visit Rewards for a free demo bonus."
                        } else {
                            val next = List(20) { symbols.random() }
                            reels = next
                            val counts = next.groupingBy { it }.eachCount()
                            val match = counts.values.maxOrNull() ?: 0
                            val win = when {
                                match >= 5 -> bet * 12
                                match >= 4 -> bet * 4
                                match >= 3 -> bet * 2
                                else -> 0
                            }
                            credits = credits - bet + win
                            result = if (win > 0) {
                                "Nice spin! You won $win demo credits."
                            } else {
                                "No win this spin. Try again!"
                            }
                            history = listOf(
                                "Kraken spin · ${if (win > 0) "+$win" else "-$bet"} demo credits"
                            ) + history
                        }
                    },
                    onBack = { page = "Home" },
                    onWallet = { page = "Wallet" }
                )

                "Wallet" -> WalletPage(Modifier.padding(padding), credits, history)

                "Ranking" -> SimplePage(
                    Modifier.padding(padding),
                    "FRG Ranking",
                    "🏆",
                    "Demo leaderboard\n\n1. OceanKing · 8,450 pts\n2. GoldPlayer · 7,920 pts\n3. FRG Guest · ${credits} pts"
                )

                "Rewards" -> RewardsPage(
                    Modifier.padding(padding),
                    onClaim = {
                        credits += 100
                        history = listOf("Daily demo reward · +100 credits") + history
                        result = "100 demo credits added!"
                    }
                )

                "VIP" -> SimplePage(
                    Modifier.padding(padding),
                    "FRG VIP",
                    "👑",
                    "VIP levels are visual demo features.\n\nKeep playing with virtual credits to explore the app."
                )

                else -> HomePage(
                    Modifier.padding(padding),
                    credits,
                    result,
                    onPlay = { page = "Game" },
                    onWallet = { page = "Wallet" },
                    onRewards = { page = "Rewards" }
                )
            }
        }
    }
}

@Composable
private fun HomePage(
    modifier: Modifier,
    credits: Int,
    result: String,
    onPlay: () -> Unit,
    onWallet: () -> Unit,
    onRewards: () -> Unit
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 18.dp)
    ) {
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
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
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    "♠  FRG",
                    color = Gold,
                    fontSize = 25.sp,
                    fontWeight = FontWeight.Black
                )
                Text("🎁     🎧     ✉", color = Gold, fontSize = 21.sp)
            }
        }

        item {
            Box(
                Modifier
                    .fillMaxWidth()
                    .padding(12.dp)
                    .height(160.dp)
                    .background(
                        Brush.linearGradient(
                            listOf(
                                Color(0xFF7C111D),
                                Color(0xFF21040A),
                                Color(0xFF9B4A0C)
                            )
                        ),
                        RoundedCornerShape(18.dp)
                    )
                    .border(1.dp, Gold2, RoundedCornerShape(18.dp))
                    .clickable { onPlay() },
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("FRG", color = Gold, fontSize = 38.sp, fontWeight = FontWeight.Black)
                    Text("PLAY • EXPLORE • ENJOY", color = Cream, letterSpacing = 3.sp)
                    Text(
                        "🌊  ENTER THE OCEAN  🌊",
                        color = Gold,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(top = 12.dp)
                    )
                }
            }
        }

        item {
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                GoldCard("DEMO BALANCE", "₹$credits", Modifier.weight(1f), onWallet)
                GoldCard("DAILY REWARD", "Claim +100", Modifier.weight(1f), onRewards)
            }
        }

        item {
            Text(
                "  🔥  FEATURED GAMES",
                color = Gold,
                fontSize = 19.sp,
                fontWeight = FontWeight.ExtraBold,
                modifier = Modifier.padding(top = 20.dp, bottom = 10.dp)
            )
        }

        item {
            Box(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp)
                    .height(145.dp)
                    .background(
                        Brush.linearGradient(
                            listOf(
                                Color(0xFF005B69),
                                Color(0xFF071D46),
                                Color(0xFF003F3B)
                            )
                        ),
                        RoundedCornerShape(16.dp)
                    )
                    .border(1.dp, Color(0xFF39D8E9), RoundedCornerShape(16.dp))
                    .clickable { onPlay() },
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        "🐙  POWER OF THE KRAKEN  🐙",
                        color = Color.Cyan,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Black
                    )
                    Text("OCEAN SLOT • VIRTUAL CREDITS", color = Cream, fontSize = 11.sp)
                    Text(
                        "▶  PLAY DEMO",
                        color = Gold,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Black,
                        modifier = Modifier.padding(top = 12.dp)
                    )
                }
            }
        }

        item {
            Text(
                "  GAME CATEGORIES",
                color = Gold,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 18.dp, bottom = 8.dp)
            )
        }

        items(listOf("🎰  SLOTS", "🐟  FISHING", "💥  CRASH", "🎯  IN & OUT", "🎁  REWARDS CENTER", "🔥  HOT GAMES")) { game ->
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 4.dp)
                    .background(Panel, RoundedCornerShape(10.dp))
                    .clickable { onPlay() }
                    .padding(14.dp)
            ) {
                Text(game, color = Cream, fontWeight = FontWeight.Bold)
                Spacer(Modifier.weight(1f))
                Text("OPEN  ›", color = Gold)
            }
        }

        item {
            Text(result, color = Gold, modifier = Modifier.padding(16.dp), fontSize = 12.sp)
        }
        item { DemoNotice() }
    }
}

@Composable
private fun GoldCard(title: String, value: String, modifier: Modifier, onClick: () -> Unit) {
    Column(
        modifier
            .background(
                Brush.verticalGradient(listOf(Color(0xFFFFE39A), Color(0xFFC58A32))),
                RoundedCornerShape(12.dp)
            )
            .clickable { onClick() }
            .padding(14.dp)
    ) {
        Text(title, color = Color(0xFF5C2808), fontSize = 10.sp, fontWeight = FontWeight.Bold)
        Text(value, color = Color(0xFF4C1B06), fontSize = 20.sp, fontWeight = FontWeight.Black)
    }
}

@Composable
private fun KrakenGame(
    modifier: Modifier,
    credits: Int,
    bet: Int,
    reels: List<String>,
    result: String,
    onBet: (Int) -> Unit,
    onSpin: () -> Unit,
    onBack: () -> Unit,
    onWallet: () -> Unit
) {
    Column(
        modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF003E59), Color(0xFF061A3D), Bg)
                )
            )
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .background(Color(0xFF1D050A))
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("‹", color = Gold, fontSize = 32.sp, modifier = Modifier.clickable { onBack() })
            Spacer(Modifier.weight(1f))
            Text("POWER OF THE KRAKEN", color = Cream, fontWeight = FontWeight.Bold)
            Spacer(Modifier.weight(1f))
            Text("₹$credits", color = Gold, modifier = Modifier.clickable { onWallet() })
        }

        Column(
            Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceEvenly
        ) {
            Text("🌊  UNDER THE DEEP  🌊", color = Color.Cyan, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            Text("🐙", fontSize = 74.sp)
            Text(
                "POWER OF THE KRAKEN",
                color = Gold,
                fontSize = 24.sp,
                fontWeight = FontWeight.Black,
                textAlign = TextAlign.Center
            )

            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                Prize("GRAND", "50")
                Prize("MAJOR", "52")
                Prize("MINI", "48")
            }

            Column(
                Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF090B37), RoundedCornerShape(12.dp))
                    .border(2.dp, Color(0xFF19BEEA), RoundedCornerShape(12.dp))
                    .padding(8.dp)
            ) {
                for (row in 0..3) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                        for (col in 0..4) {
                            Box(
                                Modifier
                                    .weight(1f)
                                    .padding(3.dp)
                                    .height(58.dp)
                                    .background(Color(0xFF15144E), RoundedCornerShape(6.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(reels[row * 5 + col], fontSize = 28.sp)
                            }
                        }
                    }
                }
            }

            Text(result, color = Gold, fontSize = 12.sp, textAlign = TextAlign.Center)
            Text("TOTAL BET  ₹$bet", color = Cream, fontWeight = FontWeight.Bold)

            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                RoundButton("−", { onBet(-1) }, Color(0xFF7B168F))
                RoundButton("+", { onBet(1) }, Color(0xFF7B168F))
                RoundButton("MAX", { onBet(95) }, Gold2)
                Button(
                    onClick = onSpin,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF6EDB39),
                        contentColor = Color(0xFF12320A)
                    ),
                    shape = RoundedCornerShape(28.dp)
                ) {
                    Text(
                        "SPIN",
                        fontSize = 23.sp,
                        fontWeight = FontWeight.Black,
                        modifier = Modifier.padding(horizontal = 24.dp, vertical = 5.dp)
                    )
                }
            }
        }

        Text(
            "DEMO GAME • VIRTUAL CREDITS ONLY",
            color = Color.LightGray,
            fontSize = 10.sp,
            modifier = Modifier.align(Alignment.CenterHorizontally).padding(8.dp)
        )
    }
}

@Composable
private fun Prize(label: String, value: String) {
    Column(
        Modifier
            .background(Color(0xFF5C0718), RoundedCornerShape(8.dp))
            .border(1.dp, Gold2, RoundedCornerShape(8.dp))
            .padding(horizontal = 13.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(label, color = Gold, fontSize = 10.sp, fontWeight = FontWeight.Bold)
        Text(value, color = Cream, fontWeight = FontWeight.Black)
    }
}

@Composable
private fun RoundButton(text: String, onClick: () -> Unit, color: Color) {
    Button(
        onClick = onClick,
        colors = ButtonDefaults.buttonColors(containerColor = color),
        contentPadding = PaddingValues(horizontal = 15.dp, vertical = 8.dp)
    ) {
        Text(text, fontWeight = FontWeight.Black)
    }
}

@Composable
private fun WalletPage(modifier: Modifier, credits: Int, history: List<String>) {
    LazyColumn(
        modifier = modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("FRG WALLET", color = Gold, fontSize = 27.sp, fontWeight = FontWeight.Black)
        }
        item {
            Box(
                Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.horizontalGradient(listOf(Color(0xFFFFE59B), Color(0xFFC78A36))),
                        RoundedCornerShape(12.dp)
                    )
                    .padding(22.dp)
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("DEMO CREDIT BALANCE", color = Color(0xFF542307))
                    Text("₹$credits", color = Color(0xFF542307), fontSize = 34.sp, fontWeight = FontWeight.Black)
                    Text("Virtual points only · No cash value", color = Color(0xFF542307), fontSize = 11.sp)
                }
            }
        }
        item { Text("WALLET SERVICES", color = Gold, fontWeight = FontWeight.Bold) }
        item { WalletAction("＋  Add demo credits", "Use Rewards to claim free virtual credits") }
        item { WalletAction("▣  Demo transaction history", "No real bank account or payment connection")
