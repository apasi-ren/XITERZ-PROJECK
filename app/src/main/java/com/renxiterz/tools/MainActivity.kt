package com.renxiterz.tools

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.hypot
import kotlin.random.Random

private val Bg = Color(0xFF09090D)
private val Panel = Color(0xFF17131A)
private val Crimson = Color(0xFFFF2948)
private val Muted = Color(0xFFAAA0AA)
private val White = Color(0xFFF7F1F5)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = android.graphics.Color.rgb(9, 9, 13)
        window.navigationBarColor = android.graphics.Color.rgb(9, 9, 13)
        setContent { RenxiterzApp() }
    }
}

@Composable
fun RenxiterzApp() {
    var page by remember { mutableStateOf("HOME") }
    var selectedCrosshair by remember { mutableStateOf("⊕") }
    val switches = remember {
        mutableStateMapOf(
            "DRAG HS SYSTEM" to false,
            "DRAG ANGIN" to false,
            "DRAG HS 54%" to false,
            "HIDE SS00 (LOCAL PREVIEW)" to false,
            "BODY DEFENSE (REACTION DRILL)" to false
        )
    }
    MaterialTheme(colorScheme = darkColorScheme(
        primary = Crimson, background = Bg, surface = Panel,
        onPrimary = White, onBackground = White, onSurface = White
    )) {
        Scaffold(
            containerColor = Bg,
            bottomBar = {
                NavigationBar(containerColor = Panel, contentColor = White) {
                    listOf("HOME", "PANEL", "CROSSHAIR", "LATIHAN").forEach { item ->
                        NavigationBarItem(
                            selected = page == item,
                            onClick = { page = item },
                            icon = { Text(when(item) { "HOME" -> "⌂"; "PANEL" -> "◈"; "CROSSHAIR" -> "⊕"; else -> "◎" }, fontSize = 20.sp) },
                            label = { Text(item, fontSize = 9.sp) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = Crimson, selectedTextColor = Crimson,
                                indicatorColor = Crimson.copy(alpha = .12f),
                                unselectedIconColor = Muted, unselectedTextColor = Muted
                            )
                        )
                    }
                }
            }
        ) { padding ->
            Column(Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState())) {
                Header()
                when (page) {
                    "HOME" -> HomeScreen(
                        onPanel = { page = "PANEL" },
                        onPractice = { page = "LATIHAN" },
                        crosshair = selectedCrosshair,
                        activeCount = switches.values.count { it }
                    )
                    "PANEL" -> PanelScreen(switches)
                    "CROSSHAIR" -> CrosshairScreen(selectedCrosshair) { selectedCrosshair = it }
                    else -> TrainingScreen()
                }
                Footer()
            }
        }
    }
}

@Composable
fun Header() {
    Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 22.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(42.dp).background(Crimson, RoundedCornerShape(13.dp)), contentAlignment = Alignment.Center) {
                Text("R", color = White, fontWeight = FontWeight.Black, fontSize = 25.sp)
            }
            Spacer(Modifier.width(12.dp))
            Column {
                Text("RENXITERZ", color = White, fontSize = 20.sp, fontWeight = FontWeight.Black, letterSpacing = 2.sp)
                Text("FREE FIRE TRAINING TOOLS", color = Crimson, fontSize = 9.sp, letterSpacing = 1.5.sp)
            }
            Spacer(Modifier.weight(1f))
            Surface(color = Color(0xFF25121A), shape = CircleShape) {
                Text("v1.0", Modifier.padding(horizontal = 12.dp, vertical = 6.dp), color = Crimson, fontSize = 10.sp, fontWeight = FontWeight.Bold)
            }
        }
        Spacer(Modifier.height(18.dp))
        Box(Modifier.fillMaxWidth().height(1.dp).background(Crimson.copy(alpha = .35f)))
    }
}

@Composable
fun HomeScreen(onPanel: () -> Unit, onPractice: () -> Unit, crosshair: String, activeCount: Int) {
    Column(Modifier.padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text("CONTROL CENTER", color = Muted, fontSize = 11.sp, letterSpacing = 2.sp)
        Text("Train sharp.\nPlay your style.", color = White, fontSize = 31.sp, lineHeight = 36.sp, fontWeight = FontWeight.ExtraBold)
        Surface(color = Panel, shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(18.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("TRAINING STATUS", color = Muted, fontSize = 10.sp, letterSpacing = 1.sp)
                        Text("READY TO PRACTICE", color = White, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                    }
                    Text("●", color = Color(0xFF45D483), fontSize = 18.sp)
                }
                Spacer(Modifier.height(14.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    StatChip("ACTIVE LOCAL", "$activeCount")
                    StatChip("CROSSHAIR", crosshair)
                    StatChip("MODE", "SAFE")
                }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            ActionCard("TOOLS PANEL", "Toggle local training options", "◈", Modifier.weight(1f), onPanel)
            ActionCard("DRAG TRAINER", "Practice target tracking", "◎", Modifier.weight(1f), onPractice)
        }
    }
}

@Composable
fun StatChip(label: String, value: String) {
    Column(Modifier.background(Color(0xFF241E26), RoundedCornerShape(12.dp)).padding(10.dp)) {
        Text(label, color = Muted, fontSize = 8.sp)
        Text(value, color = Crimson, fontWeight = FontWeight.Bold, fontSize = 13.sp)
    }
}

@Composable
fun ActionCard(title: String, subtitle: String, symbol: String, modifier: Modifier, onClick: () -> Unit) {
    Surface(onClick = onClick, modifier = modifier.height(132.dp), color = Panel, shape = RoundedCornerShape(18.dp), border = androidx.compose.foundation.BorderStroke(1.dp, Crimson.copy(alpha = .22f))) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.SpaceBetween) {
            Text(symbol, color = Crimson, fontSize = 27.sp)
            Column {
                Text(title, color = White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                Text(subtitle, color = Muted, fontSize = 9.sp, lineHeight = 13.sp)
            }
        }
    }
}

@Composable
fun PanelScreen(switches: MutableMap<String, Boolean>) {
    Column(Modifier.padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("TOOLS PANEL", color = White, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold)
        Text("Kontrol simulasi dan latihan lokal", color = Muted, fontSize = 12.sp)
        switches.keys.toList().forEach { key ->
            Surface(color = Panel, shape = RoundedCornerShape(15.dp), modifier = Modifier.fillMaxWidth()) {
                Row(Modifier.padding(horizontal = 15.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        key,
                        modifier = Modifier.weight(1f),
                        color = White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                    Switch(checked = switches[key] == true, onCheckedChange = { switches[key] = it },
                        colors = SwitchDefaults.colors(checkedThumbColor = White, checkedTrackColor = Crimson))
                }
            }
        }
    }
}

@Composable
fun CrosshairScreen(selected: String, onSelect: (String) -> Unit) {
    val shapes = listOf("＋", "⊙", "⌖", "✛", "⊕", "◇", "✥", "◎", "╳", "△", "⊗", "✧")
    Column(Modifier.padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text("CROSSHAIR LAB", color = White, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold)
        Text("Pilih bentuk untuk preview latihan.", color = Muted, fontSize = 12.sp)
        Surface(color = Panel, shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
            Box(Modifier.fillMaxWidth().height(150.dp), contentAlignment = Alignment.Center) {
                Text(selected, color = Crimson, fontSize = 72.sp, fontWeight = FontWeight.Light)
            }
        }
        LazyVerticalGrid(columns = GridCells.Fixed(3), modifier = Modifier.height(260.dp), userScrollEnabled = false, horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(shapes) { shape ->
                Surface(onClick = { onSelect(shape) }, color = if (selected == shape) Color(0xFF3A1420) else Panel,
                    shape = RoundedCornerShape(14.dp), border = androidx.compose.foundation.BorderStroke(1.dp, if (selected == shape) Crimson else Color.Transparent)) {
                    Box(Modifier.height(72.dp), contentAlignment = Alignment.Center) {
                        Text(shape, color = Crimson, fontSize = 34.sp)
                    }
                }
            }
        }
    }
}

@Composable
fun TrainingScreen() {
    var target by remember { mutableStateOf(Offset(.72f, .35f)) }
    var score by remember { mutableIntStateOf(0) }
    var attempts by remember { mutableIntStateOf(0) }
    var dragging by remember { mutableStateOf(false) }
    var lastHit by remember { mutableStateOf(false) }
    val pulse = rememberInfiniteTransition(label = "targetPulse")
    val scale by pulse.animateFloat(1f, 1.14f, infiniteRepeatable(tween(650, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "pulse")
    val accuracy = if (attempts == 0) 0 else (score * 100 / attempts)
    Column(Modifier.padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("DRAG TRAINER", color = White, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold)
        Text("Seret titik bidik ke target merah. Latihan berlangsung lokal.", color = Muted, fontSize = 12.sp)
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            StatChip("HIT", "$score")
            StatChip("ATTEMPTS", "$attempts")
            StatChip("ACCURACY", "$accuracy%")
        }
        Canvas(
            Modifier.fillMaxWidth().height(330.dp)
                .background(Color(0xFF111016), RoundedCornerShape(20.dp))
                .border(1.dp, Crimson.copy(alpha = .35f), RoundedCornerShape(20.dp))
                .pointerInput(target) {
                    detectDragGestures(
                        onDragStart = { dragging = true; attempts++ },
                        onDragEnd = { dragging = false },
                        onDragCancel = { dragging = false },
                        onDrag = { change, dragAmount ->
                            change.consume()
                            val p = Offset(
                                (change.position.x / size.width).coerceIn(0f, 1f),
                                (change.position.y / size.height).coerceIn(0f, 1f)
                            )
                            val distance = hypot((p.x - target.x) * size.width, (p.y - target.y) * size.height)
                            if (distance < 42f) {
                                score++
                                lastHit = true
                                target = Offset(Random.nextFloat() * .72f + .14f, Random.nextFloat() * .66f + .17f)
                            } else lastHit = false
                        }
                    )
                }
        ) {
            val center = Offset(target.x * size.width, target.y * size.height)
            val radius = 22f * scale
            drawCircle(Crimson.copy(alpha = .18f), radius = radius * 2f, center = center)
            drawCircle(Crimson, radius = radius, center = center, style = Stroke(width = 3f))
            drawCircle(Crimson, radius = 5f, center = center)
            val cx = size.width / 2f
            val cy = size.height / 2f
            drawLine(Color.White.copy(alpha = .20f), Offset(cx - 16, cy), Offset(cx + 16, cy), 2f)
            drawLine(Color.White.copy(alpha = .20f), Offset(cx, cy - 16), Offset(cx, cy + 16), 2f)
        }
        Text(if (lastHit) "NICE HIT! TARGET BERPINDAH." else if (dragging) "DRAG..." else "Sentuh lalu geser di area latihan.", color = if (lastHit) Crimson else Muted, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        OutlinedButton(onClick = { score = 0; attempts = 0; lastHit = false; target = Offset(.72f, .35f) }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.outlinedButtonColors(contentColor = Crimson)) {
            Text("RESET LATIHAN")
        }
    }
}

@Composable
fun Footer() {
    Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 26.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Box(Modifier.fillMaxWidth().height(1.dp).background(Crimson.copy(alpha = .25f)))
        Spacer(Modifier.height(14.dp))
        Text("POWERED BY: RENXITERZ", color = White, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
        Text("GENERATE BY: RENXITERZ CREATOR TEAM", color = Muted, fontSize = 8.sp)
        Text("©2026 RENXITERZ", color = Crimson, fontSize = 9.sp, fontWeight = FontWeight.Bold)
    }
}
             
