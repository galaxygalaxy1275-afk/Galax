package com.ammar.familyassistant

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.googlefonts.Font
import androidx.compose.ui.text.googlefonts.GoogleFont
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

// ---------- Data ----------

data class Expense(val id: Long, val name: String, val amount: Double, val date: String)
data class Purchase(val id: Long, val item: String, val price: Double, val buyer: String, val done: Boolean)
data class FamilyTask(val id: Long, val title: String, val whenText: String, val done: Boolean)

class FamilyStore(context: Context) {
    private val prefs = context.getSharedPreferences("family_assistant", Context.MODE_PRIVATE)

    fun loadExpenses(): List<Expense> {
        val arr = JSONArray(prefs.getString("expenses", "[]"))
        return List(arr.length()) { i ->
            val o = arr.getJSONObject(i)
            Expense(o.getLong("id"), o.getString("name"), o.getDouble("amount"), o.optString("date"))
        }
    }

    fun saveExpenses(list: List<Expense>) {
        val arr = JSONArray()
        list.forEach {
            arr.put(JSONObject().put("id", it.id).put("name", it.name)
                .put("amount", it.amount).put("date", it.date))
        }
        prefs.edit().putString("expenses", arr.toString()).apply()
    }

    fun loadPurchases(): List<Purchase> {
        val arr = JSONArray(prefs.getString("purchases", "[]"))
        return List(arr.length()) { i ->
            val o = arr.getJSONObject(i)
            Purchase(o.getLong("id"), o.getString("item"), o.getDouble("price"),
                o.optString("buyer", "عمار"), o.optBoolean("done"))
        }
    }

    fun savePurchases(list: List<Purchase>) {
        val arr = JSONArray()
        list.forEach {
            arr.put(JSONObject().put("id", it.id).put("item", it.item).put("price", it.price)
                .put("buyer", it.buyer).put("done", it.done))
        }
        prefs.edit().putString("purchases", arr.toString()).apply()
    }

    fun loadTasks(): List<FamilyTask> {
        val arr = JSONArray(prefs.getString("tasks", "[]"))
        return List(arr.length()) { i ->
            val o = arr.getJSONObject(i)
            FamilyTask(o.getLong("id"), o.getString("title"), o.optString("when"), o.optBoolean("done"))
        }
    }

    fun saveTasks(list: List<FamilyTask>) {
        val arr = JSONArray()
        list.forEach {
            arr.put(JSONObject().put("id", it.id).put("title", it.title)
                .put("when", it.whenText).put("done", it.done))
        }
        prefs.edit().putString("tasks", arr.toString()).apply()
    }
}

fun money(v: Double): String =
    if (v == v.toLong().toDouble()) "%,d".format(v.toLong()) else "%,.2f".format(v)

fun today(): String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

// ---------- Theme colors (from Ammar's reference image) ----------

val NavyDeep = Color(0xFF05081F)
val NavyMid = Color(0xFF101A4A)
val Gold = Color(0xFFFFC94D)
val GoldLight = Color(0xFFFFE3A3)
val GoldDeep = Color(0xFFB8860B)
val Purple = Color(0xFF7B2FF7)
val BlueGlow = Color(0xFF2196F3)
val CyanGlow = Color(0xFF4DD8FF)
val PinkGlow = Color(0xFFFF4DA6)
val GreenGlow = Color(0xFF00C853)
val OrangeGlow = Color(0xFFFF9100)
val TealGlow = Color(0xFF00BFA5)
val CardBorder = Color(0xFF3D5AFE)

enum class Screen { HOME, EXPENSES, PURCHASES, SCHEDULE, ADVICE, CHAT, STATS, MORE, ACCOUNT, BONDS, FUN, EDU, ISLAM, ADHKAR, STORIES, RECIPES, HEALTH, GAMES, PRAYER }

// FONT STRATEGY (single switch point): Almarai (beautiful + very clear Arabic)
// for all UI, Aref Ruqaa for the golden title.
// Currently downloadable Google Fonts; to embed fonts inside the APK (no
// internet needed), download Almarai/Aref Ruqaa TTFs into res/font at build
// time and replace ONLY the two FontFamily definitions below with
// FontFamily(Font(R.font.almarai_bold, FontWeight.Bold), ...).
// Until fonts load, Android falls back to its Arabic system font; sizes and
// weights below are tuned so the fallback still looks clean and clear.
@OptIn(ExperimentalTextApi::class)
val GoogleFontsProvider = GoogleFont.Provider(
    providerAuthority = "com.google.android.gms.fonts",
    providerPackage = "com.google.android.gms",
    certificates = R.array.com_google_android_gms_fonts_certs
)

@OptIn(ExperimentalTextApi::class)
val AlmaraiFont = FontFamily(
    Font(googleFont = GoogleFont("Almarai"), fontProvider = GoogleFontsProvider, weight = FontWeight.Normal),
    Font(googleFont = GoogleFont("Almarai"), fontProvider = GoogleFontsProvider, weight = FontWeight.Bold),
    Font(googleFont = GoogleFont("Almarai"), fontProvider = GoogleFontsProvider, weight = FontWeight.ExtraBold),
)

@OptIn(ExperimentalTextApi::class)
val RuqaaFont = FontFamily(
    Font(googleFont = GoogleFont("Aref Ruqaa"), fontProvider = GoogleFontsProvider, weight = FontWeight.Normal),
    Font(googleFont = GoogleFont("Aref Ruqaa"), fontProvider = GoogleFontsProvider, weight = FontWeight.Bold)
)

val FamilyTypography = Typography(
    displayLarge = TextStyle(fontFamily = AlmaraiFont, fontWeight = FontWeight.ExtraBold, fontSize = 58.sp),
    headlineLarge = TextStyle(fontFamily = AlmaraiFont, fontWeight = FontWeight.ExtraBold, fontSize = 26.sp),
    headlineMedium = TextStyle(fontFamily = AlmaraiFont, fontWeight = FontWeight.ExtraBold, fontSize = 22.sp),
    titleLarge = TextStyle(fontFamily = AlmaraiFont, fontWeight = FontWeight.ExtraBold, fontSize = 19.sp),
    titleMedium = TextStyle(fontFamily = AlmaraiFont, fontWeight = FontWeight.Bold, fontSize = 17.sp),
    bodyLarge = TextStyle(fontFamily = AlmaraiFont, fontWeight = FontWeight.Bold, fontSize = 17.sp, lineHeight = 26.sp),
    bodyMedium = TextStyle(fontFamily = AlmaraiFont, fontWeight = FontWeight.Bold, fontSize = 15.sp, lineHeight = 23.sp),
    bodySmall = TextStyle(fontFamily = AlmaraiFont, fontWeight = FontWeight.Bold, fontSize = 13.sp, lineHeight = 20.sp),
    labelLarge = TextStyle(fontFamily = AlmaraiFont, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp),
    labelMedium = TextStyle(fontFamily = AlmaraiFont, fontWeight = FontWeight.Bold, fontSize = 13.sp),
    labelSmall = TextStyle(fontFamily = AlmaraiFont, fontWeight = FontWeight.Bold, fontSize = 12.sp)
)

// Mosque-window arch: domed top, gently rounded bottom corners
val ArchShape = GenericShape { size, _ ->
    val w = size.width; val h = size.height
    val dome = h * 0.30f; val r = 20f
    moveTo(0f, h - r)
    quadraticBezierTo(0f, h, r, h)
    lineTo(w - r, h)
    quadraticBezierTo(w, h, w, h - r)
    lineTo(w, dome)
    cubicTo(w, dome * 0.35f, w * 0.72f, 0f, w / 2f, 0f)
    cubicTo(w * 0.28f, 0f, 0f, dome * 0.35f, 0f, dome)
    close()
}


// ---------- Hand-drawn Canvas icons (no emoji anywhere) ----------

enum class IconKind {
    WALLET, BAG, CLIPBOARD, HEART, CALENDAR, ROBOT, FAMILY, TASKS, GAME, BOOK,
    MOSQUE, GRID, CLOCK, HOUSE, CHART, PERSON, STAR, VOICE, SHIELD, COIN,
    SEND, PLUS, TRASH, SPARKLE, MOON, CHEVRON, BEADS, STORYBOOK, CHEF, HEALTH, DICE, PRAYER, SEARCH, RING, CLOSE
}

@Composable
fun DrawnIcon(kind: IconKind, modifier: Modifier = Modifier,
              tint: Color = Color.White, accent: Color = Gold) {
    Canvas(modifier) {
        val u = size.minDimension / 100f
        fun o(x: Float, y: Float) = Offset(x * u, y * u)
        fun sz(w: Float, h: Float) = Size(w * u, h * u)
        val navy = Color(0xFF101A4A)
        val pink = Color(0xFFFF4DA6)
        val cyan = Color(0xFF7DE8FF)
        fun starPath(cx: Float, cy: Float, rO: Float, rI: Float): Path {
            val path = Path()
            for (i in 0 until 10) {
                val r = if (i % 2 == 0) rO else rI
                val a = Math.toRadians(-90.0 + i * 36.0)
                val x = cx + r * cos(a).toFloat(); val y = cy + r * sin(a).toFloat()
                if (i == 0) path.moveTo(x * u, y * u) else path.lineTo(x * u, y * u)
            }
            path.close(); return path
        }
        fun sparkle(cx: Float, cy: Float, r: Float, color: Color) {
            val path = Path().apply {
                moveTo(cx * u, (cy - r) * u)
                quadraticBezierTo(cx * u, cy * u, (cx + r) * u, cy * u)
                quadraticBezierTo(cx * u, cy * u, cx * u, (cy + r) * u)
                quadraticBezierTo(cx * u, cy * u, (cx - r) * u, cy * u)
                quadraticBezierTo(cx * u, cy * u, cx * u, (cy - r) * u)
                close()
            }
            drawPath(path, color)
        }
        fun heartPath(cx: Float, cy: Float, w: Float): Path {
            val h = w * 0.92f
            return Path().apply {
                moveTo(cx * u, (cy + h * 0.42f) * u)
                cubicTo((cx - w * 0.62f) * u, (cy - h * 0.05f) * u,
                    (cx - w * 0.34f) * u, (cy - h * 0.52f) * u, cx * u, (cy - h * 0.18f) * u)
                cubicTo((cx + w * 0.34f) * u, (cy - h * 0.52f) * u,
                    (cx + w * 0.62f) * u, (cy - h * 0.05f) * u, cx * u, (cy + h * 0.42f) * u)
                close()
            }
        }
        fun crescent(cx: Float, cy: Float, r: Float, brush: Brush) {
            val outer = Rect(o(cx - r, cy - r), sz(r * 2, r * 2))
            val ir = r * 0.84f
            val inner = Rect(o(cx + r * 0.42f - ir, cy - ir), sz(ir * 2, ir * 2))
            val path = Path().apply {
                arcTo(outer, -55f, -250f, true)
                arcTo(inner, 79f, 202f, false)
                close()
            }
            drawPath(path, brush)
        }

        // ---- pseudo-3D helpers: ground shadow, gloss, rim light ----
        fun ground(cx: Float = 50f, cy: Float = 92f, w: Float = 72f) {
            drawOval(Color.Black.copy(alpha = 0.32f), o(cx - w / 2, cy - 5f), sz(w, 10f))
            drawOval(Color.Black.copy(alpha = 0.18f), o(cx - w / 2 - 6f, cy - 7f), sz(w + 12f, 14f))
        }
        fun gloss(cx: Float, cy: Float, w: Float, h: Float, alpha: Float = 0.5f) {
            drawOval(Color.White.copy(alpha = alpha), o(cx - w / 2, cy - h / 2), sz(w, h))
            drawOval(Color.White.copy(alpha = alpha * 0.45f), o(cx - w / 2 - 4f, cy - h / 2 - 3f), sz(w + 8f, h + 6f))
        }
        fun rim(path: Path, alpha: Float = 0.75f, width: Float = 2.2f) {
            drawPath(path, Color.White.copy(alpha = alpha),
                style = Stroke(width * u, join = StrokeJoin.Round))
        }
        if (kind in listOf(IconKind.WALLET, IconKind.BAG, IconKind.CLIPBOARD, IconKind.HEART,
                IconKind.CALENDAR, IconKind.ROBOT, IconKind.FAMILY, IconKind.TASKS,
                IconKind.GAME, IconKind.BOOK, IconKind.MOSQUE, IconKind.HOUSE, IconKind.BEADS, IconKind.STORYBOOK, IconKind.CHEF, IconKind.HEALTH, IconKind.DICE, IconKind.PRAYER,
                IconKind.SHIELD, IconKind.COIN)) ground()
        when (kind) {
            IconKind.WALLET -> {
                drawRoundRect(Color(0xFFD81B9A), o(14f, 40f), sz(80f, 54f), CornerRadius(14f * u, 14f * u))
                drawRoundRect(Brush.verticalGradient(listOf(Color(0xFFFFF3C4), accent)), o(30f, 14f), sz(42f, 30f), CornerRadius(6f * u, 6f * u))
                drawRoundRect(Brush.verticalGradient(listOf(Color.White, Color(0xFFFFD6EC))),
                    o(10f, 34f), sz(80f, 54f), CornerRadius(14f * u, 14f * u))
                drawRoundRect(navy.copy(alpha = 0.88f), o(56f, 50f), sz(34f, 24f),
                    CornerRadius(12f * u, 12f * u))
                drawCircle(accent, 7f * u, o(68f, 62f))
                drawCircle(Color.White, 3f * u, o(68f, 62f))
                drawLine(pink, o(20f, 48f), o(44f, 48f), 5f * u, StrokeCap.Round)
                gloss(36f, 46f, 36f, 14f, 0.55f)
                sparkle(88f, 20f, 8f, accent)
            }
            IconKind.BAG -> {
                drawArc(accent, 180f, 180f, false, o(32f, 12f), sz(36f, 40f),
                    style = Stroke(6.5f * u, cap = StrokeCap.Round))
                val bag = Path().apply {
                    moveTo(20f * u, 36f * u); lineTo(80f * u, 36f * u)
                    lineTo(86f * u, 90f * u); lineTo(14f * u, 90f * u); close()
                }
                drawPath(bag, Brush.verticalGradient(listOf(Color.White, Color(0xFFFFE3A3))))
                gloss(34f, 50f, 26f, 16f, 0.5f)
                drawPath(heartPath(50f, 64f, 34f),
                    Brush.verticalGradient(listOf(Color(0xFFFF8FC7), pink)))
                sparkle(76f, 26f, 9f, accent)
            }
            IconKind.CLIPBOARD -> {
                drawRoundRect(Brush.verticalGradient(listOf(Color(0xFFFFE3A3), accent)),
                    o(22f, 12f), sz(56f, 80f), CornerRadius(10f * u, 10f * u))
                drawRoundRect(Color.White, o(29f, 24f), sz(42f, 60f),
                    CornerRadius(6f * u, 6f * u))
                drawRoundRect(navy, o(39f, 5f), sz(22f, 15f), CornerRadius(6f * u, 6f * u))
                drawCircle(accent, 4f * u, o(50f, 12.5f))
                gloss(42f, 30f, 30f, 12f, 0.45f)
                listOf(38f, 52f, 66f).forEach { y ->
                    drawLine(Color(0xFF00A86B), o(35f, y), o(39f, y + 4f), 4.5f * u, StrokeCap.Round)
                    drawLine(Color(0xFF00A86B), o(39f, y + 4f), o(45f, y - 4f), 4.5f * u, StrokeCap.Round)
                    drawLine(navy.copy(alpha = 0.55f), o(49f, y), o(65f, y), 5f * u, StrokeCap.Round)
                }
            }
            IconKind.HEART -> {
                // glossy 3D heart held in two hands (like reference)
                val skin = Brush.verticalGradient(listOf(Color(0xFFFFD9B3), Color(0xFFF0A868)))
                listOf(-1f, 1f).forEach { side ->
                    val hand = Path().apply {
                        moveTo((50f + side * 6f) * u, 88f * u)
                        cubicTo((50f + side * 34f) * u, 84f * u, (50f + side * 44f) * u, 62f * u,
                            (50f + side * 40f) * u, 44f * u)
                        cubicTo((50f + side * 38f) * u, 34f * u, (50f + side * 28f) * u, 34f * u,
                            (50f + side * 27f) * u, 46f * u)
                        cubicTo((50f + side * 26f) * u, 62f * u, (50f + side * 18f) * u, 72f * u,
                            (50f + side * 6f) * u, 76f * u)
                        close()
                    }
                    drawPath(hand, skin)
                    rim(hand, 0.55f)
                    for (f in 0..2) {
                        drawLine(Color(0xFFD98A4B), o(50f + side * (30f - f * 5f), 44f + f * 7f),
                            o(50f + side * (24f - f * 4f), 56f + f * 7f), 3f * u, StrokeCap.Round)
                    }
                }
                val heart = heartPath(50f, 42f, 62f)
                drawPath(heart, Brush.linearGradient(
                    listOf(Color(0xFFFFB3D9), Color(0xFFFF4DA6), Color(0xFFC2188B)),
                    start = o(24f, 16f), end = o(76f, 70f)))
                rim(heart, 0.8f)
                gloss(38f, 30f, 22f, 13f, 0.65f)
                sparkle(84f, 18f, 10f, accent)
                sparkle(14f, 26f, 7f, accent)
            }
            IconKind.CALENDAR -> {
                drawRoundRect(Color(0xFF90A4D8), o(18f, 24f), sz(74f, 68f), CornerRadius(10f * u, 10f * u))
                drawRoundRect(Brush.verticalGradient(listOf(Color.White, Color(0xFFDCE9FF))), o(13f, 18f), sz(74f, 68f),
                    CornerRadius(10f * u, 10f * u))
                val band = Path().apply {
                    moveTo(13f * u, 28f * u)
                    quadraticBezierTo(13f * u, 18f * u, 23f * u, 18f * u)
                    lineTo(77f * u, 18f * u)
                    quadraticBezierTo(87f * u, 18f * u, 87f * u, 28f * u)
                    lineTo(87f * u, 38f * u); lineTo(13f * u, 38f * u); close()
                }
                drawPath(band, Brush.horizontalGradient(listOf(pink, Color(0xFFD81B9A))))
                drawLine(navy, o(31f, 10f), o(31f, 26f), 7f * u, StrokeCap.Round)
                drawLine(navy, o(69f, 10f), o(69f, 26f), 7f * u, StrokeCap.Round)
                for (r in 0..2) for (c in 0..3) {
                    val dotColor = if (r == 1 && c == 2) pink else navy.copy(alpha = 0.45f)
                    drawCircle(dotColor, 4.2f * u, o(27f + c * 15f, 50f + r * 13f))
                }
                gloss(36f, 46f, 34f, 13f, 0.4f)
                drawCircle(Color(0xFFB0BEC5), 18f * u, o(78f, 80f))
                drawCircle(Brush.radialGradient(listOf(Color.White, Color(0xFFDCE9FF))), 17f * u, o(76f, 78f))
                drawCircle(accent, 17f * u, o(76f, 78f), style = Stroke(4.5f * u))
                drawLine(navy, o(76f, 78f), o(76f, 68f), 4.5f * u, StrokeCap.Round)
                drawLine(navy, o(76f, 78f), o(83f, 81f), 4.5f * u, StrokeCap.Round)
            }
            IconKind.ROBOT -> {
                drawLine(tint, o(50f, 22f), o(50f, 10f), 6f * u, StrokeCap.Round)
                drawCircle(accent.copy(alpha = 0.4f), 10f * u, o(50f, 9f))
                drawCircle(accent, 6f * u, o(50f, 9f))
                drawRoundRect(Brush.verticalGradient(listOf(Color(0xFF8FA8FF), Color(0xFF3D7BFF))),
                    o(6f, 42f), sz(11f, 22f), CornerRadius(5f * u, 5f * u))
                drawRoundRect(Brush.verticalGradient(listOf(Color(0xFF8FA8FF), Color(0xFF3D7BFF))),
                    o(83f, 42f), sz(11f, 22f), CornerRadius(5f * u, 5f * u))
                drawRoundRect(Brush.verticalGradient(listOf(Color.White, Color(0xFFC9D6FF))),
                    o(15f, 22f), sz(70f, 62f), CornerRadius(24f * u, 24f * u))
                drawRoundRect(navy, o(25f, 33f), sz(50f, 40f), CornerRadius(18f * u, 18f * u))
                drawArc(cyan, 180f, 180f, false, o(32f, 46f), sz(13f, 11f),
                    style = Stroke(5f * u, cap = StrokeCap.Round))
                drawArc(cyan, 180f, 180f, false, o(55f, 46f), sz(13f, 11f),
                    style = Stroke(5f * u, cap = StrokeCap.Round))
                drawArc(cyan, 25f, 130f, false, o(42f, 52f), sz(16f, 12f),
                    style = Stroke(4.5f * u, cap = StrokeCap.Round))
                drawCircle(pink.copy(alpha = 0.65f), 5f * u, o(33f, 62f))
                drawCircle(pink.copy(alpha = 0.65f), 5f * u, o(67f, 62f))
                gloss(38f, 32f, 34f, 13f, 0.5f)
                listOf(6f to 8f, 78f to 62f).forEach { (bx, by) ->
                    drawRoundRect(Brush.verticalGradient(listOf(Color(0xFF4DD8FF), Color(0xFF1565C0))),
                        o(bx, by), sz(17f, 13f), CornerRadius(6f * u, 6f * u))
                    drawCircle(Color.White, 2f * u, o(bx + 5f, by + 6.5f))
                    drawCircle(Color.White, 2f * u, o(bx + 9f, by + 6.5f))
                    drawCircle(Color.White, 2f * u, o(bx + 13f, by + 6.5f))
                }
            }
            IconKind.FAMILY -> {
                fun figure(cx: Float, headY: Float, r: Float, bodyW: Float, bodyH: Float, color: Color) {
                    drawCircle(Color(0xFFFFD9B3), r * u, o(cx, headY))
                    drawArc(Color(0xFF5D4037), 180f, 180f, true,
                        o(cx - r, headY - r), sz(r * 2, r * 2))
                    drawRoundRect(Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.55f), color, color)), o(cx - bodyW / 2, headY + r + 2f), sz(bodyW, bodyH),
                        CornerRadius(bodyW * 0.45f * u, bodyW * 0.45f * u))
                }
                figure(28f, 26f, 12f, 27f, 48f, Color(0xFF42A5F5))
                figure(72f, 26f, 12f, 27f, 48f, pink)
                figure(50f, 48f, 10f, 24f, 38f, accent)
                drawPath(heartPath(50f, 18f, 22f), Brush.verticalGradient(listOf(Color(0xFFFF8FC7), pink)))
                gloss(50f, 14f, 10f, 6f, 0.6f)
                sparkle(88f, 30f, 8f, accent)
                sparkle(12f, 34f, 7f, accent)
            }
            IconKind.TASKS -> {
                // 3D clipboard with checks + diagonal pencil (like reference)
                drawRoundRect(Color(0xFF0D3B8F), o(24f, 16f), sz(54f, 76f),
                    CornerRadius(10f * u, 10f * u))
                drawRoundRect(Brush.verticalGradient(listOf(Color.White, Color(0xFFDCE9FF))),
                    o(18f, 12f), sz(54f, 76f), CornerRadius(10f * u, 10f * u))
                drawRoundRect(Brush.verticalGradient(listOf(Color(0xFF42A5F5), Color(0xFF1565C0))),
                    o(32f, 4f), sz(26f, 16f), CornerRadius(7f * u, 7f * u))
                drawCircle(Color.White, 4.5f * u, o(45f, 12f))
                gloss(34f, 24f, 26f, 10f, 0.5f)
                listOf(36f, 54f, 72f).forEach { y ->
                    drawRoundRect(Brush.verticalGradient(listOf(Color(0xFF69F0AE), Color(0xFF00A86B))),
                        o(26f, y - 7f), sz(15f, 15f), CornerRadius(4f * u, 4f * u))
                    drawLine(Color.White, o(29.5f, y), o(33f, y + 4f), 4f * u, StrokeCap.Round)
                    drawLine(Color.White, o(33f, y + 4f), o(38.5f, y - 4.5f), 4f * u, StrokeCap.Round)
                    drawRoundRect(navy.copy(alpha = 0.5f), o(47f, y - 3f), sz(18f, 6f),
                        CornerRadius(3f * u, 3f * u))
                }
                val pencil = Path().apply {
                    moveTo(62f * u, 84f * u); lineTo(90f * u, 40f * u)
                    lineTo(98f * u, 46f * u); lineTo(74f * u, 90f * u); close()
                }
                drawPath(pencil, Brush.linearGradient(listOf(Color(0xFFFFE082), Color(0xFFFF9100)),
                    start = o(62f, 84f), end = o(98f, 46f)))
                rim(pencil, 0.6f)
                val tip = Path().apply {
                    moveTo(62f * u, 84f * u); lineTo(74f * u, 90f * u); lineTo(60f * u, 94f * u); close()
                }
                drawPath(tip, Color(0xFFFFD9B3))
                drawCircle(navy, 2.6f * u, o(62f, 91f))
            }
            IconKind.GAME -> {
                // glossy 3D game controller (like reference)
                val body = Path().apply {
                    moveTo(28f * u, 30f * u)
                    cubicTo(16f * u, 30f * u, 8f * u, 52f * u, 6f * u, 72f * u)
                    cubicTo(5f * u, 84f * u, 16f * u, 90f * u, 24f * u, 82f * u)
                    lineTo(34f * u, 72f * u); lineTo(66f * u, 72f * u); lineTo(76f * u, 82f * u)
                    cubicTo(84f * u, 90f * u, 95f * u, 84f * u, 94f * u, 72f * u)
                    cubicTo(92f * u, 52f * u, 84f * u, 30f * u, 72f * u, 30f * u)
                    close()
                }
                drawPath(body, Brush.linearGradient(
                    listOf(Color.White, Color(0xFFC9D6FF), Color(0xFF7E9BE0)),
                    start = o(10f, 28f), end = o(90f, 88f)))
                rim(body, 0.85f)
                gloss(38f, 42f, 42f, 16f, 0.55f)
                drawCircle(navy.copy(alpha = 0.85f), 13f * u, o(30f, 54f))
                drawLine(Color.White, o(30f, 45f), o(30f, 63f), 7f * u, StrokeCap.Round)
                drawLine(Color.White, o(21f, 54f), o(39f, 54f), 7f * u, StrokeCap.Round)
                listOf(Triple(70f, 44f, pink), Triple(81f, 54f, accent),
                       Triple(70f, 64f, Color(0xFF00C853)), Triple(59f, 54f, Color(0xFF29B6F6)))
                    .forEach { (x, y, c) ->
                        drawCircle(Brush.radialGradient(listOf(Color.White, c), center = o(x - 2f, y - 2f),
                            radius = 8f * u), 6.5f * u, o(x, y))
                    }
                drawCircle(navy.copy(alpha = 0.7f), 4f * u, o(50f, 60f))
                sparkle(88f, 20f, 9f, accent)
            }
            IconKind.BOOK -> {
                // 3D graduation cap on stacked books (like reference)
                drawRoundRect(Brush.verticalGradient(listOf(Color(0xFF42A5F5), Color(0xFF1565C0))),
                    o(18f, 76f), sz(64f, 14f), CornerRadius(4f * u, 4f * u))
                drawRoundRect(Color.White, o(22f, 79f), sz(56f, 4f), CornerRadius(2f * u, 2f * u))
                drawRoundRect(Brush.verticalGradient(listOf(Color(0xFFFF8A65), Color(0xFFE64A19))),
                    o(24f, 63f), sz(54f, 13f), CornerRadius(4f * u, 4f * u))
                drawRoundRect(Color.White, o(28f, 66f), sz(46f, 4f), CornerRadius(2f * u, 2f * u))
                val head = Path().apply {
                    moveTo(30f * u, 46f * u)
                    quadraticBezierTo(50f * u, 60f * u, 70f * u, 46f * u)
                    lineTo(70f * u, 62f * u)
                    quadraticBezierTo(50f * u, 74f * u, 30f * u, 62f * u)
                    close()
                }
                drawPath(head, Brush.verticalGradient(listOf(Color(0xFF37474F), Color(0xFF102027))))
                val cap = Path().apply {
                    moveTo(50f * u, 16f * u); lineTo(96f * u, 38f * u)
                    lineTo(50f * u, 60f * u); lineTo(4f * u, 38f * u); close()
                }
                drawPath(cap, Brush.linearGradient(
                    listOf(Color(0xFF546E7A), Color(0xFF263238), Color(0xFF102027)),
                    start = o(4f, 16f), end = o(96f, 60f)))
                rim(cap, 0.65f)
                gloss(36f, 30f, 30f, 10f, 0.35f)
                drawLine(accent, o(88f, 42f), o(88f, 66f), 5f * u, StrokeCap.Round)
                drawCircle(Brush.radialGradient(listOf(Color(0xFFFFF3C4), accent)),
                    6.5f * u, o(88f, 72f))
                sparkle(14f, 16f, 8f, accent)
            }
            IconKind.MOSQUE -> {
                // 3D Quran on wooden rehal stand (like reference إسلاميات)
                crescent(82f, 16f, 10f, Brush.verticalGradient(listOf(Color(0xFFFFF3C4), accent)))
                sparkle(16f, 16f, 8f, accent)
                val wood = Brush.linearGradient(listOf(Color(0xFFC98A4B), Color(0xFF7A4A1F)),
                    start = o(10f, 50f), end = o(90f, 92f))
                listOf(1f, -1f).forEach { side ->
                    val leg = Path().apply {
                        moveTo((50f - side * 34f) * u, 52f * u)
                        lineTo((50f - side * 24f) * u, 48f * u)
                        lineTo((50f + side * 36f) * u, 90f * u)
                        lineTo((50f + side * 26f) * u, 94f * u)
                        close()
                    }
                    drawPath(leg, wood); rim(leg, 0.5f, 1.8f)
                }
                drawRoundRect(wood, o(14f, 86f), sz(72f, 7f), CornerRadius(3.5f * u, 3.5f * u))
                val coverL = Path().apply {
                    moveTo(50f * u, 30f * u)
                    cubicTo(38f * u, 22f * u, 24f * u, 22f * u, 12f * u, 28f * u)
                    lineTo(14f * u, 54f * u)
                    cubicTo(26f * u, 48f * u, 40f * u, 48f * u, 50f * u, 55f * u)
                    close()
                }
                val coverR = Path().apply {
                    moveTo(50f * u, 30f * u)
                    cubicTo(62f * u, 22f * u, 76f * u, 22f * u, 88f * u, 28f * u)
                    lineTo(86f * u, 54f * u)
                    cubicTo(74f * u, 48f * u, 60f * u, 48f * u, 50f * u, 55f * u)
                    close()
                }
                drawPath(coverL, Brush.verticalGradient(listOf(Color(0xFF00A86B), Color(0xFF0B5D3B))))
                drawPath(coverR, Brush.verticalGradient(listOf(Color(0xFF00C853), Color(0xFF0B7A43))))
                rim(coverL, 0.6f); rim(coverR, 0.6f)
                val pageL = Path().apply {
                    moveTo(50f * u, 34f * u)
                    cubicTo(40f * u, 27f * u, 28f * u, 27f * u, 18f * u, 32f * u)
                    lineTo(19f * u, 50f * u)
                    cubicTo(29f * u, 45f * u, 41f * u, 45f * u, 50f * u, 51f * u)
                    close()
                }
                val pageR = Path().apply {
                    moveTo(50f * u, 34f * u)
                    cubicTo(60f * u, 27f * u, 72f * u, 27f * u, 82f * u, 32f * u)
                    lineTo(81f * u, 50f * u)
                    cubicTo(71f * u, 45f * u, 59f * u, 45f * u, 50f * u, 51f * u)
                    close()
                }
                drawPath(pageL, Brush.verticalGradient(listOf(Color.White, Color(0xFFFFF3D6))))
                drawPath(pageR, Brush.verticalGradient(listOf(Color.White, Color(0xFFFFEBC2))))
                listOf(36f, 41f, 46f).forEach { y ->
                    drawLine(navy.copy(alpha = 0.45f), o(24f, y), o(44f, y - 2f), 3f * u, StrokeCap.Round)
                    drawLine(navy.copy(alpha = 0.45f), o(56f, y - 2f), o(76f, y), 3f * u, StrokeCap.Round)
                }
                gloss(32f, 32f, 24f, 9f, 0.45f)
            }
            IconKind.GRID -> {
                val cells = listOf(16f to 16f, 54f to 16f, 16f to 54f, 54f to 54f)
                cells.forEachIndexed { i, (x, y) ->
                    drawRoundRect(Brush.verticalGradient(listOf(Color.White, if (i % 2 == 0) tint else accent)), o(x, y), sz(30f, 30f),
                        CornerRadius(9f * u, 9f * u))
                }
            }
            IconKind.CLOCK -> {
                drawCircle(Brush.radialGradient(listOf(Color.White.copy(alpha = 0.5f), navy.copy(alpha = 0.35f))), 40f * u, o(50f, 50f))
                gloss(36f, 32f, 34f, 16f, 0.35f)
                drawCircle(tint, 40f * u, o(50f, 50f), style = Stroke(7f * u))
                for (i in 0 until 12) {
                    val a = Math.toRadians(i * 30.0)
                    drawCircle(accent, 2.6f * u,
                        o(50f + 31f * cos(a).toFloat(), 50f + 31f * sin(a).toFloat()))
                }
                drawLine(tint, o(50f, 50f), o(50f, 30f), 7f * u, StrokeCap.Round)
                drawLine(accent, o(50f, 50f), o(64f, 58f), 7f * u, StrokeCap.Round)
                drawCircle(accent, 5f * u, o(50f, 50f))
            }
            IconKind.HOUSE -> {
                drawRect(Color(0xFFB0BEC5), o(70f, 26f), sz(10f, 18f))
                val roof = Path().apply {
                    moveTo(6f * u, 50f * u); lineTo(50f * u, 14f * u); lineTo(94f * u, 50f * u)
                    lineTo(84f * u, 50f * u); lineTo(50f * u, 25f * u); lineTo(16f * u, 50f * u)
                    close()
                }
                drawPath(roof, Brush.verticalGradient(listOf(Color(0xFFFF8FC7), pink)))
                drawRoundRect(Brush.verticalGradient(listOf(Color.White, Color(0xFFFFE3A3))),
                    o(20f, 48f), sz(60f, 42f), CornerRadius(6f * u, 6f * u))
                val door = Path().apply {
                    moveTo(42f * u, 90f * u); lineTo(42f * u, 68f * u)
                    quadraticBezierTo(50f * u, 59f * u, 58f * u, 68f * u)
                    lineTo(58f * u, 90f * u); close()
                }
                drawPath(door, Color(0xFF8D5A2B))
                drawCircle(accent, 3f * u, o(54f, 78f))
                drawRoundRect(cyan, o(26f, 58f), sz(11f, 11f), CornerRadius(3f * u, 3f * u))
                drawRoundRect(cyan, o(63f, 58f), sz(11f, 11f), CornerRadius(3f * u, 3f * u))
                drawPath(heartPath(50f, 40f, 18f), Brush.verticalGradient(listOf(Color(0xFFFF8FC7), pink)))
                gloss(36f, 58f, 28f, 12f, 0.5f)
            }
            IconKind.CHART -> {
                drawLine(tint, o(14f, 88f), o(90f, 88f), 6f * u, StrokeCap.Round)
                val bars = listOf(
                    Triple(20f, 34f, Color(0xFF00C853)),
                    Triple(42f, 52f, Color(0xFF29B6F6)),
                    Triple(64f, 70f, pink)
                )
                bars.forEach { (x, hgt, color) ->
                    drawRoundRect(Brush.verticalGradient(listOf(Color.White, color, color)), o(x, 88f - hgt), sz(16f, hgt),
                        CornerRadius(5f * u, 5f * u))
                }
                val arrow = Path().apply {
                    moveTo(18f * u, 48f * u); lineTo(44f * u, 32f * u)
                    lineTo(62f * u, 38f * u); lineTo(86f * u, 14f * u)
                }
                drawPath(arrow, accent, style = Stroke(6f * u, cap = StrokeCap.Round, join = StrokeJoin.Round))
                val head = Path().apply {
                    moveTo(72f * u, 12f * u); lineTo(88f * u, 12f * u); lineTo(88f * u, 28f * u)
                }
                drawPath(head, accent, style = Stroke(6f * u, cap = StrokeCap.Round, join = StrokeJoin.Round))
            }
            IconKind.PERSON -> {
                drawCircle(Brush.verticalGradient(listOf(Color(0xFFFFD9B3), Color(0xFFFFBE8A))),
                    19f * u, o(50f, 34f))
                drawArc(Color(0xFF5D4037), 180f, 180f, true, o(31f, 15f), sz(38f, 38f))
                val shoulders = Path().apply {
                    moveTo(14f * u, 92f * u)
                    cubicTo(16f * u, 66f * u, 32f * u, 58f * u, 50f * u, 58f * u)
                    cubicTo(68f * u, 58f * u, 84f * u, 66f * u, 86f * u, 92f * u)
                    close()
                }
                drawPath(shoulders, Brush.verticalGradient(listOf(Color(0xFF8FA8FF), Color(0xFF3D7BFF))))
                gloss(38f, 68f, 30f, 13f, 0.4f)
                drawPath(heartPath(50f, 76f, 20f), Brush.verticalGradient(listOf(Color(0xFFFF8FC7), pink)))
            }
            IconKind.STAR -> {
                drawCircle(accent.copy(alpha = 0.30f), 44f * u, o(50f, 52f))
                drawPath(starPath(50f, 52f, 42f, 18f),
                    Brush.verticalGradient(listOf(Color(0xFFFFF3C4), accent, Color(0xFFD48806))))
                gloss(40f, 36f, 26f, 13f, 0.55f)
                drawPath(starPath(50f, 52f, 42f, 18f), Color.White.copy(alpha = 0.7f),
                    style = Stroke(2.5f * u, join = StrokeJoin.Round))
            }
            IconKind.VOICE -> {
                val heights = listOf(26f, 48f, 70f, 48f, 26f)
                heights.forEachIndexed { i, hgt ->
                    drawRoundRect(Brush.verticalGradient(listOf(Color.White, tint)), o(14f + i * 16f, 50f - hgt / 2), sz(9f, hgt),
                        CornerRadius(4.5f * u, 4.5f * u))
                }
            }
            IconKind.SHIELD -> {
                val shield = Path().apply {
                    moveTo(50f * u, 8f * u)
                    cubicTo(64f * u, 16f * u, 78f * u, 18f * u, 88f * u, 18f * u)
                    cubicTo(88f * u, 52f * u, 76f * u, 78f * u, 50f * u, 94f * u)
                    cubicTo(24f * u, 78f * u, 12f * u, 52f * u, 12f * u, 18f * u)
                    cubicTo(22f * u, 18f * u, 36f * u, 16f * u, 50f * u, 8f * u)
                    close()
                }
                drawPath(shield, Brush.verticalGradient(listOf(Color(0xFF42A5F5), Color(0xFF1565C0))))
                drawPath(shield, accent, style = Stroke(4f * u, join = StrokeJoin.Round))
                drawLine(Color.White, o(34f, 50f), o(46f, 63f), 8f * u, StrokeCap.Round)
                drawLine(Color.White, o(46f, 63f), o(68f, 36f), 8f * u, StrokeCap.Round)
            }
            IconKind.COIN -> {
                drawCircle(accent.copy(alpha = 0.55f), 30f * u, o(66f, 34f))
                drawCircle(Brush.radialGradient(listOf(Color(0xFFFFF3C4), accent, Color(0xFFD48806)),
                    center = o(42f, 58f), radius = 38f * u), 36f * u, o(42f, 58f))
                drawCircle(Color.White.copy(alpha = 0.85f), 27f * u, o(42f, 58f),
                    style = Stroke(3.5f * u))
                drawPath(starPath(42f, 58f, 17f, 7.5f), Color.White)
                sparkle(80f, 72f, 10f, accent)
            }
            IconKind.SEND -> {
                val plane = Path().apply {
                    moveTo(8f * u, 50f * u); lineTo(92f * u, 10f * u)
                    lineTo(58f * u, 92f * u); lineTo(42f * u, 62f * u); close()
                }
                drawPath(plane, Brush.linearGradient(listOf(Color.White, cyan)))
                drawLine(navy.copy(alpha = 0.6f), o(42f, 62f), o(92f, 10f), 4f * u, StrokeCap.Round)
                sparkle(20f, 82f, 8f, accent)
            }
            IconKind.PLUS -> {
                drawCircle(Color.White.copy(alpha = 0.22f), 42f * u, o(50f, 50f))
                drawCircle(accent, 42f * u, o(50f, 50f), style = Stroke(6f * u))
                drawLine(tint, o(50f, 30f), o(50f, 70f), 10f * u, StrokeCap.Round)
                drawLine(tint, o(30f, 50f), o(70f, 50f), 10f * u, StrokeCap.Round)
            }
            IconKind.TRASH -> {
                drawLine(tint, o(16f, 26f), o(84f, 26f), 8f * u, StrokeCap.Round)
                drawArc(tint, 180f, 180f, false, o(38f, 8f), sz(24f, 22f),
                    style = Stroke(7f * u, cap = StrokeCap.Round))
                val bin = Path().apply {
                    moveTo(24f * u, 34f * u); lineTo(76f * u, 34f * u)
                    lineTo(70f * u, 90f * u); lineTo(30f * u, 90f * u); close()
                }
                drawPath(bin, tint.copy(alpha = 0.28f))
                drawPath(bin, tint, style = Stroke(6f * u, join = StrokeJoin.Round))
                listOf(40f, 50f, 60f).forEach { x ->
                    drawLine(accent, o(x, 46f), o(x, 78f), 5.5f * u, StrokeCap.Round)
                }
            }
            IconKind.SPARKLE -> {
                sparkle(44f, 52f, 36f, accent)
                sparkle(78f, 24f, 14f, Color.White)
                sparkle(76f, 76f, 10f, pink)
            }
            IconKind.MOON -> {
                drawCircle(accent.copy(alpha = 0.28f), 46f * u, o(50f, 50f))
                crescent(46f, 50f, 40f,
                    Brush.verticalGradient(listOf(Color(0xFFFFF3C4), accent, Color(0xFFD48806))))
                sparkle(78f, 26f, 11f, Color.White)
            }

            IconKind.BEADS -> {
                // 3D prayer beads ring (سبحة) with tassel
                for (i in 0 until 14) {
                    val a = Math.toRadians(i * 360.0 / 14 - 90)
                    val bx = 50f + 30f * cos(a).toFloat(); val by = 44f + 30f * sin(a).toFloat()
                    drawCircle(Brush.radialGradient(listOf(Color.White, Color(0xFF00BFA5), Color(0xFF00695C)),
                        center = o(bx - 2f, by - 2f), radius = 9f * u), 7.5f * u, o(bx, by))
                }
                drawCircle(Brush.radialGradient(listOf(Color.White, accent, Color(0xFFD48806))),
                    9f * u, o(50f, 78f))
                drawLine(accent, o(50f, 84f), o(44f, 96f), 4f * u, StrokeCap.Round)
                drawLine(accent, o(50f, 84f), o(50f, 97f), 4f * u, StrokeCap.Round)
                drawLine(accent, o(50f, 84f), o(56f, 96f), 4f * u, StrokeCap.Round)
                sparkle(86f, 16f, 9f, accent)
            }
            IconKind.STORYBOOK -> {
                // 3D story book with moon and star
                drawRoundRect(Color(0xFF4A148C), o(24f, 16f), sz(56f, 72f), CornerRadius(8f * u, 8f * u))
                drawRoundRect(Brush.verticalGradient(listOf(Color(0xFFAB47BC), Color(0xFF6A1B9A))),
                    o(18f, 12f), sz(56f, 72f), CornerRadius(8f * u, 8f * u))
                drawRoundRect(Color.White, o(68f, 16f), sz(6f, 64f), CornerRadius(3f * u, 3f * u))
                crescent(42f, 40f, 16f, Brush.verticalGradient(listOf(Color(0xFFFFF3C4), accent)))
                sparkle(60f, 28f, 9f, Color.White)
                gloss(36f, 24f, 30f, 12f, 0.4f)
                drawRoundRect(accent, o(30f, 64f), sz(34f, 6f), CornerRadius(3f * u, 3f * u))
                drawRoundRect(Color.White.copy(alpha = 0.8f), o(34f, 74f), sz(26f, 5f), CornerRadius(2.5f * u, 2.5f * u))
            }
            IconKind.CHEF -> {
                // 3D chef hat over a cooking pot
                drawRoundRect(Brush.verticalGradient(listOf(Color(0xFFFF8A65), Color(0xFFE64A19))),
                    o(16f, 62f), sz(68f, 28f), CornerRadius(10f * u, 10f * u))
                drawRoundRect(Brush.verticalGradient(listOf(Color(0xFFFFCC80), Color(0xFFFF9100))),
                    o(12f, 56f), sz(76f, 12f), CornerRadius(6f * u, 6f * u))
                gloss(36f, 74f, 34f, 12f, 0.45f)
                drawCircle(Brush.radialGradient(listOf(Color.White, Color(0xFFDCE9FF))), 17f * u, o(32f, 40f))
                drawCircle(Brush.radialGradient(listOf(Color.White, Color(0xFFDCE9FF))), 20f * u, o(52f, 32f))
                drawCircle(Brush.radialGradient(listOf(Color.White, Color(0xFFDCE9FF))), 16f * u, o(70f, 42f))
                drawRoundRect(Brush.verticalGradient(listOf(Color.White, Color(0xFFC9D6FF))),
                    o(30f, 42f), sz(42f, 16f), CornerRadius(6f * u, 6f * u))
                sparkle(88f, 20f, 9f, accent)
            }
            IconKind.HEALTH -> {
                // 3D heart with pulse line and medical cross
                val heart = heartPath(48f, 52f, 74f)
                drawPath(heart, Brush.linearGradient(
                    listOf(Color(0xFFFFB3D9), Color(0xFFFF4DA6), Color(0xFFC2188B)),
                    start = o(16f, 20f), end = o(82f, 84f)))
                rim(heart, 0.8f)
                gloss(36f, 36f, 24f, 13f, 0.6f)
                val pulse = Path().apply {
                    moveTo(22f * u, 54f * u); lineTo(38f * u, 54f * u); lineTo(45f * u, 40f * u)
                    lineTo(53f * u, 66f * u); lineTo(59f * u, 54f * u); lineTo(74f * u, 54f * u)
                }
                drawPath(pulse, Color.White, style = Stroke(5.5f * u, cap = StrokeCap.Round, join = StrokeJoin.Round))
                drawCircle(Brush.radialGradient(listOf(Color.White, Color(0xFF69F0AE))), 15f * u, o(80f, 24f))
                drawLine(Color(0xFF00A86B), o(80f, 16f), o(80f, 32f), 6f * u, StrokeCap.Round)
                drawLine(Color(0xFF00A86B), o(72f, 24f), o(88f, 24f), 6f * u, StrokeCap.Round)
            }
            IconKind.DICE -> {
                // two glossy 3D dice
                drawRoundRect(Brush.verticalGradient(listOf(Color(0xFFFF8FC7), Color(0xFFD81B9A))),
                    o(44f, 38f), sz(48f, 48f), CornerRadius(12f * u, 12f * u))
                drawRoundRect(Brush.verticalGradient(listOf(Color.White, Color(0xFFDCE9FF))),
                    o(10f, 14f), sz(52f, 52f), CornerRadius(13f * u, 13f * u))
                gloss(30f, 26f, 30f, 13f, 0.55f)
                listOf(24f to 28f, 48f to 28f, 36f to 40f, 24f to 52f, 48f to 52f).forEach { (x, y) ->
                    drawCircle(Brush.radialGradient(listOf(Color(0xFF8FA8FF), navy)), 6f * u, o(x, y))
                }
                listOf(58f to 52f, 78f to 72f).forEach { (x, y) ->
                    drawCircle(Color.White, 6.5f * u, o(x, y))
                }
                sparkle(90f, 18f, 9f, accent)
            }
            IconKind.PRAYER -> {
                // mosque dome with clock badge (prayer reminder)
                crescent(50f, 12f, 9f, Brush.verticalGradient(listOf(Color(0xFFFFF3C4), accent)))
                val dome = Path().apply {
                    moveTo(24f * u, 62f * u)
                    cubicTo(24f * u, 38f * u, 38f * u, 28f * u, 50f * u, 24f * u)
                    cubicTo(62f * u, 28f * u, 76f * u, 38f * u, 76f * u, 62f * u)
                    close()
                }
                drawPath(dome, Brush.verticalGradient(listOf(Color(0xFF69F0AE), Color(0xFF00A86B))))
                rim(dome, 0.65f)
                gloss(40f, 40f, 26f, 12f, 0.45f)
                drawRoundRect(Brush.verticalGradient(listOf(Color.White, Color(0xFFFFE3A3))),
                    o(20f, 62f), sz(60f, 28f), CornerRadius(6f * u, 6f * u))
                val door = Path().apply {
                    moveTo(43f * u, 90f * u); lineTo(43f * u, 76f * u)
                    quadraticBezierTo(50f * u, 67f * u, 57f * u, 76f * u)
                    lineTo(57f * u, 90f * u); close()
                }
                drawPath(door, navy)
                drawCircle(Color(0xFFB0BEC5), 17f * u, o(82f, 80f))
                drawCircle(Brush.radialGradient(listOf(Color.White, Color(0xFFDCE9FF))), 16f * u, o(80f, 78f))
                drawCircle(accent, 16f * u, o(80f, 78f), style = Stroke(4f * u))
                drawLine(navy, o(80f, 78f), o(80f, 69f), 4.5f * u, StrokeCap.Round)
                drawLine(navy, o(80f, 78f), o(87f, 81f), 4.5f * u, StrokeCap.Round)
            }
            IconKind.SEARCH -> {
                drawCircle(Color.White.copy(alpha = 0.18f), 34f * u, o(44f, 44f))
                drawCircle(Brush.radialGradient(listOf(Color.White.copy(alpha = 0.55f), cyan.copy(alpha = 0.25f))),
                    30f * u, o(44f, 44f))
                drawCircle(accent, 31f * u, o(44f, 44f), style = Stroke(8f * u))
                drawLine(accent, o(66f, 66f), o(90f, 90f), 11f * u, StrokeCap.Round)
                gloss(34f, 32f, 24f, 12f, 0.6f)
                sparkle(44f, 44f, 10f, Color.White)
            }
            IconKind.RING -> {
                drawCircle(Brush.sweepGradient(listOf(accent, Color(0xFFFFF3C4), Color(0xFFD48806), accent),
                    center = o(50f, 58f)), 30f * u, o(50f, 58f), style = Stroke(11f * u))
                drawCircle(Color.White.copy(alpha = 0.7f), 30f * u, o(50f, 58f),
                    style = Stroke(2.5f * u))
                val gem = Path().apply {
                    moveTo(50f * u, 6f * u); lineTo(64f * u, 22f * u)
                    lineTo(50f * u, 38f * u); lineTo(36f * u, 22f * u); close()
                }
                drawPath(gem, Brush.linearGradient(listOf(Color.White, cyan, Color(0xFF1565C0)),
                    start = o(36f, 6f), end = o(64f, 38f)))
                rim(gem, 0.85f)
                sparkle(72f, 14f, 10f, accent)
                sparkle(26f, 24f, 7f, Color.White)
            }
            IconKind.CLOSE -> {
                drawCircle(Brush.radialGradient(listOf(Color(0xFFFF8FC7), Color(0xFFD81B9A))), 40f * u, o(50f, 50f))
                drawLine(Color.White, o(36f, 36f), o(64f, 64f), 9f * u, StrokeCap.Round)
                drawLine(Color.White, o(64f, 36f), o(36f, 64f), 9f * u, StrokeCap.Round)
                gloss(40f, 32f, 26f, 12f, 0.5f)
            }
            IconKind.CHEVRON -> {
                val chev = Path().apply {
                    moveTo(64f * u, 24f * u); lineTo(36f * u, 50f * u); lineTo(64f * u, 76f * u)
                }
                drawPath(chev, tint, style = Stroke(11f * u, cap = StrokeCap.Round, join = StrokeJoin.Round))
            }
        }
    }
}

@Composable
fun IconBadge(kind: IconKind, badgeSize: androidx.compose.ui.unit.Dp,
              iconSize: androidx.compose.ui.unit.Dp, modifier: Modifier = Modifier) {
    Box(
        modifier.size(badgeSize)
            .shadow(10.dp, CircleShape)
            .clip(CircleShape)
            .background(Brush.radialGradient(
                listOf(Color.White.copy(alpha = 0.42f), Color.White.copy(alpha = 0.10f))))
            .border(1.5.dp, Color.White.copy(alpha = 0.65f), CircleShape),
        contentAlignment = Alignment.Center
    ) { DrawnIcon(kind, Modifier.size(iconSize)) }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(
                colorScheme = darkColorScheme(
                    primary = Gold, background = NavyDeep, surface = NavyMid,
                    onBackground = Color.White, onSurface = Color.White
                ),
                typography = FamilyTypography
            ) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Surface(modifier = Modifier.fillMaxSize(), color = NavyDeep) {
                        FamilyApp()
                    }
                }
            }
        }
    }
}

// ---------- Night sky background ----------

@Composable
fun StarryBackground(modifier: Modifier = Modifier) {
    val stars = remember {
        val rnd = Random(42)
        List(220) { Triple(rnd.nextFloat(), rnd.nextFloat(), rnd.nextFloat()) }
    }
    Canvas(
        modifier = modifier.background(
            Brush.verticalGradient(
                listOf(Color(0xFF03051A), Color(0xFF081038), Color(0xFF12206B), Color(0xFF1B1150))
            )
        )
    ) {
        // soft nebula glows (radial, fading to transparent)
        fun nebula(color: Color, radius: Float, center: Offset) {
            drawCircle(
                Brush.radialGradient(listOf(color, Color.Transparent),
                    center = center, radius = radius),
                radius, center
            )
        }
        nebula(Color(0xFF5E35B1).copy(alpha = 0.45f), size.width * 0.62f,
            Offset(size.width * 0.88f, size.height * 0.08f))
        nebula(Color(0xFF1565C0).copy(alpha = 0.40f), size.width * 0.52f,
            Offset(size.width * 0.02f, size.height * 0.34f))
        nebula(Color(0xFFAD1457).copy(alpha = 0.26f), size.width * 0.55f,
            Offset(size.width * 0.55f, size.height * 0.78f))
        nebula(Color(0xFF00838F).copy(alpha = 0.22f), size.width * 0.42f,
            Offset(size.width * 0.95f, size.height * 0.55f))
        // glowing golden crescent with halo (drawn shape, no grey disc)
        val moonC = Offset(size.width * 0.085f, size.height * 0.040f)
        val moonR = size.minDimension * 0.038f
        drawCircle(
            Brush.radialGradient(
                listOf(Gold.copy(alpha = 0.45f), Gold.copy(alpha = 0.12f), Color.Transparent),
                center = moonC, radius = moonR * 3.2f),
            moonR * 3.2f, moonC
        )
        val moonOuter = Rect(moonC.x - moonR, moonC.y - moonR, moonC.x + moonR, moonC.y + moonR)
        val moonInnerR = moonR * 0.84f
        val moonInner = Rect(moonC.x + moonR * 0.42f - moonInnerR, moonC.y - moonInnerR,
            moonC.x + moonR * 0.42f + moonInnerR, moonC.y + moonInnerR)
        val moonPath = Path().apply {
            arcTo(moonOuter, -55f, -250f, true)
            arcTo(moonInner, 79f, 202f, false)
            close()
        }
        drawPath(moonPath, Brush.verticalGradient(
            listOf(Color(0xFFFFF8DC), Gold, Color(0xFFD48806))))
        drawCircle(Color.White, 3f, Offset(moonC.x + moonR * 1.5f, moonC.y - moonR * 0.7f))
        // shooting star
        val sx = size.width * 0.78f; val sy = size.height * 0.03f
        drawLine(Color.White.copy(alpha = 0.85f), Offset(sx, sy),
            Offset(sx - size.width * 0.16f, sy + size.height * 0.035f),
            strokeWidth = 2.5f, cap = StrokeCap.Round)
        drawCircle(Color.White, 3.5f, Offset(sx, sy))
        stars.forEach { (x, y, s) ->
            val tw = 0.30f + 0.70f * ((sin(s * 40f) + 1f) / 2f)
            drawCircle(
                if (s > 0.85f) GoldLight.copy(alpha = tw) else Color.White.copy(alpha = tw),
                radius = 0.8f + s * 2.0f,
                center = Offset(x * size.width, y * size.height)
            )
        }
    }
}

// ---------- Mosque skyline over a lake (Canvas silhouette) ----------

@Composable
fun MosqueSkyline(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width; val h = size.height
        val horizon = h * 0.68f
        val silhouette = Color(0xFF0A1038)
        val silhouette2 = Color(0xFF131C52)
        val windowGold = Color(0xFFFFD97A)

        fun minaret(cx: Float, top: Float, baseW: Float, color: Color) {
            val bodyW = baseW * 0.42f
            // shaft
            drawRect(color, Offset(cx - bodyW / 2, top + h * 0.16f),
                Size(bodyW, horizon - top - h * 0.16f))
            // balcony
            drawRoundRect(color, Offset(cx - baseW / 2, top + h * 0.30f),
                Size(baseW, h * 0.045f), CornerRadius(4f, 4f))
            drawRoundRect(color, Offset(cx - baseW * 0.42f, top + h * 0.52f),
                Size(baseW * 0.84f, h * 0.04f), CornerRadius(4f, 4f))
            // conical cap
            val cap = Path().apply {
                moveTo(cx - baseW * 0.55f, top + h * 0.17f)
                quadraticBezierTo(cx, top - h * 0.05f, cx + baseW * 0.55f, top + h * 0.17f)
                close()
            }
            drawPath(cap, color)
            // crescent finial
            drawCircle(windowGold, 3.2f, Offset(cx, top - h * 0.045f))
            // lit arched windows down the shaft
            var wy = top + h * 0.38f
            while (wy < horizon - h * 0.06f) {
                val ww = bodyW * 0.34f; val wh = h * 0.055f
                val win = Path().apply {
                    moveTo(cx - ww / 2, wy + wh)
                    lineTo(cx - ww / 2, wy + ww / 2)
                    arcTo(Rect(cx - ww / 2, wy, cx + ww / 2, wy + ww), 180f, 180f, false)
                    lineTo(cx + ww / 2, wy + wh)
                    close()
                }
                drawCircle(windowGold.copy(alpha = 0.20f), ww * 1.1f, Offset(cx, wy + wh / 2))
                drawPath(win, windowGold.copy(alpha = 0.95f))
                wy += h * 0.13f
            }
        }

        fun dome(cx: Float, baseY: Float, r: Float, color: Color) {
            val p = Path().apply {
                moveTo(cx - r, baseY)
                cubicTo(cx - r, baseY - r * 1.15f, cx - r * 0.35f, baseY - r * 1.45f, cx, baseY - r * 1.62f)
                cubicTo(cx + r * 0.35f, baseY - r * 1.45f, cx + r, baseY - r * 1.15f, cx + r, baseY)
                close()
            }
            drawPath(p, color)
            drawCircle(windowGold, 3f, Offset(cx, baseY - r * 1.68f))
        }

        // far layer
        minaret(w * 0.06f, h * 0.18f, w * 0.045f, silhouette2)
        minaret(w * 0.94f, h * 0.14f, w * 0.045f, silhouette2)
        // main prayer hall
        val hallL = w * 0.30f; val hallR = w * 0.70f; val hallTop = h * 0.40f
        drawRect(silhouette, Offset(hallL, hallTop), Size(hallR - hallL, horizon - hallTop))
        dome(w * 0.50f, hallTop + h * 0.02f, w * 0.115f, silhouette)
        dome(w * 0.345f, hallTop + h * 0.03f, w * 0.055f, silhouette)
        dome(w * 0.655f, hallTop + h * 0.03f, w * 0.055f, silhouette)
        // side wings
        drawRect(silhouette, Offset(w * 0.16f, h * 0.52f), Size(w * 0.14f, horizon - h * 0.52f))
        drawRect(silhouette, Offset(w * 0.70f, h * 0.52f), Size(w * 0.14f, horizon - h * 0.52f))
        dome(w * 0.23f, h * 0.53f, w * 0.045f, silhouette)
        dome(w * 0.77f, h * 0.53f, w * 0.045f, silhouette)
        // near minarets
        minaret(w * 0.135f, h * 0.06f, w * 0.055f, silhouette)
        minaret(w * 0.865f, h * 0.03f, w * 0.055f, silhouette)
        // arched golden windows on hall + wings (varied heights, glowing)
        val rnd = Random(7)
        fun archWindow(cx: Float, baseY: Float, ww: Float, wh: Float, alpha: Float) {
            drawCircle(windowGold.copy(alpha = 0.16f), ww * 1.5f, Offset(cx, baseY - wh / 2))
            val win = Path().apply {
                moveTo(cx - ww / 2, baseY)
                lineTo(cx - ww / 2, baseY - wh + ww / 2)
                arcTo(Rect(cx - ww / 2, baseY - wh, cx + ww / 2, baseY - wh + ww),
                    180f, 180f, false)
                lineTo(cx + ww / 2, baseY)
                close()
            }
            drawPath(win, Brush.verticalGradient(
                listOf(Color(0xFFFFF3C4).copy(alpha = alpha),
                    windowGold.copy(alpha = alpha))))
            drawLine(Color(0xFF0A1038).copy(alpha = 0.55f),
                Offset(cx, baseY - wh + ww * 0.3f), Offset(cx, baseY), strokeWidth = 1.6f)
        }
        val windowXs = mutableListOf<Float>()
        val heights = listOf(0.11f, 0.15f, 0.12f, 0.17f, 0.20f, 0.17f, 0.12f, 0.15f, 0.11f)
        for (i in 0 until 9) {
            val cx = hallL + (hallR - hallL) * (0.09f + i * 0.1025f)
            windowXs.add(cx)
            archWindow(cx, horizon - h * 0.035f, w * 0.024f, h * heights[i],
                0.80f + (i % 3) * 0.08f)
        }
        for (i in 0 until 3) {
            archWindow(w * (0.195f + i * 0.04f), horizon - h * 0.03f,
                w * 0.018f, h * (0.07f + i * 0.015f), 0.85f)
            archWindow(w * (0.735f + i * 0.04f), horizon - h * 0.03f,
                w * 0.018f, h * (0.10f - i * 0.015f), 0.85f)
        }
        // lake
        drawRect(
            Brush.verticalGradient(listOf(Color(0xFF0B1B5E), Color(0xFF05081F))),
            Offset(0f, horizon), Size(w, h - horizon)
        )
        // window light reflections shimmering on the lake
        windowXs.forEach { cx ->
            for (k in 0 until 4) {
                val ry = horizon + (h - horizon) * (0.10f + k * 0.20f)
                val len = w * (0.030f - k * 0.005f)
                val jitter = (rnd.nextFloat() - 0.5f) * w * 0.012f
                drawLine(windowGold.copy(alpha = 0.55f - k * 0.11f),
                    Offset(cx - len / 2 + jitter, ry), Offset(cx + len / 2 + jitter, ry),
                    strokeWidth = 3f, cap = StrokeCap.Round)
            }
        }
        // moonlight path on the water
        for (k in 0 until 6) {
            val ry = horizon + (h - horizon) * (0.08f + k * 0.15f)
            val len = w * (0.05f - k * 0.005f)
            val jitter = (rnd.nextFloat() - 0.5f) * w * 0.02f
            drawLine(Color(0xFFFFF3C4).copy(alpha = 0.5f - k * 0.07f),
                Offset(w * 0.085f - len / 2 + jitter, ry),
                Offset(w * 0.085f + len / 2 + jitter, ry),
                strokeWidth = 3f, cap = StrokeCap.Round)
        }
        // golden sparkles
        for (i in 0 until 60) {
            val rx = w * (0.08f + rnd.nextFloat() * 0.84f)
            val ry = horizon + (h - horizon) * (0.08f + rnd.nextFloat() * 0.85f)
            val len = w * (0.015f + rnd.nextFloat() * 0.05f)
            drawLine(
                if (rnd.nextFloat() > 0.45f) windowGold.copy(alpha = 0.5f)
                else CyanGlow.copy(alpha = 0.4f),
                Offset(rx, ry), Offset(rx + len, ry),
                strokeWidth = 2f, cap = StrokeCap.Round
            )
        }
        // shore glow line
        drawLine(Gold.copy(alpha = 0.55f), Offset(0f, horizon), Offset(w, horizon), strokeWidth = 2f)
    }
}

// ---------- Cute robot mascot drawn in Canvas ----------

@Composable
fun RobotMascot(modifier: Modifier = Modifier) {
    Box(modifier = modifier) {
        Canvas(Modifier.fillMaxSize()) {
            val w = size.width; val h = size.height
            val white = Brush.verticalGradient(listOf(Color.White, Color(0xFFC9D6FF)))
            val blueTrim = Color(0xFF3D7BFF)
            val dark = Color(0xFF0A1030)
            val glowCyan = Color(0xFF7DE8FF)

            // raised arm (viewer right) reaching to the hologram
            drawLine(Color(0xFFDCE6FF), Offset(w * 0.72f, h * 0.62f), Offset(w * 0.84f, h * 0.36f),
                strokeWidth = w * 0.13f, cap = StrokeCap.Round)
            drawLine(blueTrim.copy(alpha = 0.55f), Offset(w * 0.72f, h * 0.62f), Offset(w * 0.84f, h * 0.36f),
                strokeWidth = w * 0.05f, cap = StrokeCap.Round)
            // resting arm (viewer left)
            drawLine(Color(0xFFDCE6FF), Offset(w * 0.26f, h * 0.64f), Offset(w * 0.10f, h * 0.86f),
                strokeWidth = w * 0.13f, cap = StrokeCap.Round)
            drawCircle(Color(0xFFEFF4FF), w * 0.075f, Offset(w * 0.10f, h * 0.88f))

            // body
            drawRoundRect(white, Offset(w * 0.24f, h * 0.56f), Size(w * 0.52f, h * 0.40f),
                CornerRadius(w * 0.20f, w * 0.20f))
            drawRoundRect(blueTrim, Offset(w * 0.24f, h * 0.56f), Size(w * 0.52f, h * 0.40f),
                CornerRadius(w * 0.20f, w * 0.20f), style = Stroke(3f))
            // belly panel
            drawRoundRect(Brush.verticalGradient(listOf(Color(0xFF16206B), Color(0xFF0A1030))),
                Offset(w * 0.34f, h * 0.64f), Size(w * 0.32f, h * 0.24f),
                CornerRadius(w * 0.10f, w * 0.10f))

            // head
            drawRoundRect(white, Offset(w * 0.14f, h * 0.14f), Size(w * 0.72f, h * 0.42f),
                CornerRadius(w * 0.30f, w * 0.30f))
            drawRoundRect(blueTrim, Offset(w * 0.14f, h * 0.14f), Size(w * 0.72f, h * 0.42f),
                CornerRadius(w * 0.30f, w * 0.30f), style = Stroke(3f))
            // ear pods
            drawRoundRect(Brush.verticalGradient(listOf(Color(0xFF8FA8FF), blueTrim)),
                Offset(w * 0.07f, h * 0.30f), Size(w * 0.09f, h * 0.14f), CornerRadius(12f, 12f))
            drawRoundRect(Brush.verticalGradient(listOf(Color(0xFF8FA8FF), blueTrim)),
                Offset(w * 0.84f, h * 0.30f), Size(w * 0.09f, h * 0.14f), CornerRadius(12f, 12f))
            // face screen
            drawRoundRect(Brush.verticalGradient(listOf(Color(0xFF101A4A), dark)),
                Offset(w * 0.22f, h * 0.21f), Size(w * 0.56f, h * 0.28f),
                CornerRadius(w * 0.22f, w * 0.22f))
            // happy arc eyes
            drawArc(glowCyan, 180f, 180f, false,
                Offset(w * 0.30f, h * 0.30f), Size(w * 0.13f, h * 0.10f),
                style = Stroke(w * 0.035f, cap = StrokeCap.Round))
            drawArc(glowCyan, 180f, 180f, false,
                Offset(w * 0.57f, h * 0.30f), Size(w * 0.13f, h * 0.10f),
                style = Stroke(w * 0.035f, cap = StrokeCap.Round))
            // smile
            drawArc(glowCyan, 20f, 140f, false,
                Offset(w * 0.42f, h * 0.34f), Size(w * 0.16f, h * 0.11f),
                style = Stroke(w * 0.032f, cap = StrokeCap.Round))
            // blush
            drawCircle(PinkGlow.copy(alpha = 0.55f), w * 0.045f, Offset(w * 0.30f, h * 0.43f))
            drawCircle(PinkGlow.copy(alpha = 0.55f), w * 0.045f, Offset(w * 0.70f, h * 0.43f))
            // antenna with glowing ball
            drawLine(Color(0xFFB0BEC5), Offset(w * 0.50f, h * 0.14f), Offset(w * 0.50f, h * 0.055f),
                strokeWidth = w * 0.035f, cap = StrokeCap.Round)
            drawCircle(Gold.copy(alpha = 0.35f), w * 0.085f, Offset(w * 0.50f, h * 0.045f))
            drawCircle(Gold, w * 0.048f, Offset(w * 0.50f, h * 0.045f))

            // glowing house hologram above the raised hand
            val hx = w * 0.79f; val hy = h * 0.15f; val hs = w * 0.27f
            drawCircle(CyanGlow.copy(alpha = 0.18f), hs * 0.85f, Offset(hx, hy))
            val house = Path().apply {
                moveTo(hx - hs * 0.55f, hy + hs * 0.05f)
                lineTo(hx, hy - hs * 0.55f)
                lineTo(hx + hs * 0.55f, hy + hs * 0.05f)
                moveTo(hx - hs * 0.42f, hy - hs * 0.02f)
                lineTo(hx - hs * 0.42f, hy + hs * 0.52f)
                lineTo(hx + hs * 0.42f, hy + hs * 0.52f)
                lineTo(hx + hs * 0.42f, hy - hs * 0.02f)
            }
            drawPath(house, CyanGlow, style = Stroke(3.5f, cap = StrokeCap.Round))
            // family figures inside
            fun figure(cx: Float, baseY: Float, fh: Float) {
                drawCircle(Color.White, fh * 0.16f, Offset(cx, baseY - fh * 0.82f))
                drawLine(Color.White, Offset(cx, baseY - fh * 0.64f), Offset(cx, baseY - fh * 0.28f),
                    strokeWidth = fh * 0.16f, cap = StrokeCap.Round)
                drawLine(Color.White, Offset(cx, baseY - fh * 0.28f), Offset(cx - fh * 0.16f, baseY),
                    strokeWidth = fh * 0.13f, cap = StrokeCap.Round)
                drawLine(Color.White, Offset(cx, baseY - fh * 0.28f), Offset(cx + fh * 0.16f, baseY),
                    strokeWidth = fh * 0.13f, cap = StrokeCap.Round)
            }
            figure(hx - hs * 0.20f, hy + hs * 0.50f, hs * 0.62f)
            figure(hx + hs * 0.02f, hy + hs * 0.50f, hs * 0.54f)
            figure(hx + hs * 0.22f, hy + hs * 0.50f, hs * 0.38f)
            // hand glow
            drawCircle(CyanGlow.copy(alpha = 0.5f), w * 0.07f, Offset(w * 0.84f, h * 0.36f))
            drawCircle(Color.White, w * 0.045f, Offset(w * 0.84f, h * 0.36f))
        }
        // chest letter A over the belly panel
        Text(
            "A", color = CyanGlow, fontSize = 30.sp, fontWeight = FontWeight.ExtraBold,
            modifier = Modifier.align(Alignment.BottomCenter).offset(y = (-14).dp),
            style = TextStyle(shadow = Shadow(CyanGlow, Offset(0f, 0f), 14f))
        )
    }
}

// ---------- App shell ----------

@Composable
fun FamilyApp() {
    val context = LocalContext.current
    val store = remember { FamilyStore(context) }
    var screen by remember { mutableStateOf(Screen.HOME) }
    val expenses = remember { mutableStateListOf<Expense>().apply { addAll(store.loadExpenses()) } }
    val purchases = remember { mutableStateListOf<Purchase>().apply { addAll(store.loadPurchases()) } }
    val tasks = remember { mutableStateListOf<FamilyTask>().apply { addAll(store.loadTasks()) } }

    Box(Modifier.fillMaxSize()) {
        StarryBackground(Modifier.fillMaxSize())
        Column(Modifier.fillMaxSize()) {
            Box(Modifier.weight(1f)) {
                when (screen) {
                    Screen.HOME -> HomeScreen(
                        expensesTotal = expenses.sumOf { it.amount },
                        purchasesTotal = purchases.sumOf { it.price },
                        purchasesCount = purchases.size,
                        upcomingTasks = tasks.count { !it.done },
                        onOpen = { screen = it },
                        onShare = { shareSummary(context, expenses, purchases) }
                    )
                    Screen.EXPENSES -> ExpensesScreen(expenses) { store.saveExpenses(it) }
                    Screen.PURCHASES -> PurchasesScreen(purchases) { store.savePurchases(it) }
                    Screen.SCHEDULE -> ScheduleScreen(tasks) { store.saveTasks(it) }
                    Screen.ADVICE -> AdviceScreen()
                    Screen.CHAT -> ChatScreen()
                    Screen.STATS -> StatsScreen(expenses, purchases, tasks)
                    Screen.MORE -> MoreScreen(onOpen = { screen = it },
                        onShare = { shareSummary(context, expenses, purchases) })
                    Screen.ACCOUNT -> AccountScreen(expenses, purchases, tasks)
                    Screen.BONDS -> InfoScreen("تعزيز الروابط", IconKind.HEART, listOf(
                        "أنشطة عائلية" to "اجلسوا معاً كل يوم ولو ربع ساعة: شاي، حديث، وضحك بدون تلفونات.",
                        "كلمات حلوة" to "قل لأمك وأبيك كلمة طيبة كل يوم، الكلمة الحلوة تقرّب القلوب.",
                        "مساعدة في البيت" to "ساعد في ترتيب البيت أو شراء الأغراض، المساعدة الصغيرة تصنع محبة كبيرة.",
                        "يوم عائلي" to "اختاروا يوماً في الأسبوع لنزهة أو لعبة جماعية مع العائلة كلها."
                    ))
                    Screen.FUN -> InfoScreen("الترفيه العائلي", IconKind.GAME, listOf(
                        "ألعاب جماعية" to "العبوا لعبة ورق أو تخمين مع العائلة، الفائز يختار عشاء الليلة.",
                        "فيلم عائلي" to "شاهدوا فيلم أنيميشن معاً يوم الجمعة مع فشار وعصير.",
                        "مسابقة أسئلة" to "كل واحد يسأل سؤالاً، ومن يجيب أكثر يفوز بلقب بطل العائلة.",
                        "رسم وتلوين" to "ارسموا بيتكم وعائلتكم وعلّقوا الرسمة في الصالة."
                    ))
                    Screen.EDU -> InfoScreen("التربية والتعليم", IconKind.BOOK, listOf(
                        "جدول مذاكرة" to "ذاكر كل يوم في نفس الوقت، وابدأ بالمادة الصعبة وأنت نشيط.",
                        "تلخيص الدروس" to "بعد كل درس اكتب أهم 3 نقاط فهمتها، وراجعها قبل النوم.",
                        "أسئلة للمعلم" to "إذا لم تفهم شيئاً اسأل معلمك، السؤال أول طريق الفهم.",
                        "نوم مبكر" to "النوم المبكر يجعلك تركز في المدرسة وتتذكر دروسك."
                    ))
                    Screen.ADHKAR -> InfoScreen("أذكار وأدعية", IconKind.BEADS, listOf(
                        "أذكار الصباح" to "آية الكرسي، والمعوذات ثلاث مرات، و«بسم الله الذي لا يضر مع اسمه شيء» ثلاث مرات.",
                        "أذكار المساء" to "قلها بعد العصر أو المغرب: آية الكرسي والمعوذات و«رضيت بالله رباً وبالإسلام ديناً».",
                        "دعاء للوالدين" to "«رب ارحمهما كما ربياني صغيراً» — ادعُ لأبيك وأمك كل يوم.",
                        "الاستغفار" to "«أستغفر الله العظيم وأتوب إليه» مئة مرة، يفتح أبواب الرزق والفرج.",
                        "دعاء قبل النوم" to "«باسمك اللهم أموت وأحيا» واقرأ آية الكرسي، يحفظك الله حتى تصبح."
                    ))
                    Screen.STORIES -> InfoScreen("قصص الأنبياء", IconKind.STORYBOOK, listOf(
                        "سيدنا يوسف عليه السلام" to "صبر على البئر والسجن، فرفعه الله وجعله عزيز مصر. الصبر مفتاح الفرج.",
                        "سيدنا أيوب عليه السلام" to "مرض سنين طويلة وما ترك الدعاء والرضا، فشفاه الله وعوّضه خيراً.",
                        "سيدنا موسى عليه السلام" to "واجه فرعون بثقة بالله، فشقّ الله له البحر ونجّاه وقومه.",
                        "سيدنا إبراهيم عليه السلام" to "ترك الأصنام ودعا قومه إلى الله وحده، فجعله الله خليله وأبا الأنبياء.",
                        "سيدنا محمد صلى الله عليه وسلم" to "كان صادقاً أميناً رحيماً بالناس، وهو قدوتنا في الأخلاق والعبادة."
                    ))
                    Screen.RECIPES -> InfoScreen("وصفات طبخ", IconKind.CHEF, listOf(
                        "سلتة يمنية" to "مرق لحم أو دجاج مع الحلبة المخفوقة والرز، أكلة يمنية مشهورة تقدم ساخنة.",
                        "شفوت" to "لحوح مع لبن وحلبة وثوم وكزبرة، خفيف ولذيذ خصوصاً في رمضان.",
                        "عصيد" to "دقيق يطبخ مع مرق أو عسل وسمن، أكلة تشبع وتمنح طاقة.",
                        "شكشوكة" to "بيض مع طماطم وبصل وفلفل في مقلاة واحدة، فطور سريع للعائلة.",
                        "نصيحة مطبخ" to "اغسلوا الخضار جيداً، واكتبوا مشتريات المطبخ في قسم المشتريات حتى لا تنسوا شيئاً."
                    ))
                    Screen.HEALTH -> InfoScreen("صحة العائلة", IconKind.HEALTH, listOf(
                        "شرب الماء" to "اشربوا ماءً كافياً كل يوم، خصوصاً في الحر، الماء يحفظ الجسم من التعب.",
                        "نوم كافٍ" to "النوم المبكر يقوّي التركيز والذاكرة ويحسّن المزاج.",
                        "حركة ورياضة" to "امشوا أو العبوا نصف ساعة يومياً، الحركة تقوّي القلب والجسم.",
                        "أكل صحي" to "خضار وفواكه كل يوم، وقللوا الحلويات والمشروبات الغازية.",
                        "غسل اليدين" to "اغسلوا أيديكم قبل الأكل وبعده، النظافة تحمي من الأمراض."
                    ))
                    Screen.GAMES -> InfoScreen("ألعاب عائلية", IconKind.DICE, listOf(
                        "لعبة التخمين" to "واحد يفكر في شيء والباقون يسألون أسئلة بنعم أو لا حتى يعرفوه.",
                        "مسابقة أسئلة" to "أسئلة في الدين والعلوم والرياضة، والفائز يختار عشاء الليلة.",
                        "كلمات متقاطعة شفوية" to "قل كلمة، والذي بعدك يقول كلمة تبدأ بآخر حرف منها.",
                        "رسم وتخمين" to "ارسم شيئاً بدون كلام، وعلى العائلة تخمينه قبل انتهاء الوقت.",
                        "سباق الضحك" to "من يضحك أولاً يخسر، لعبة خفيفة تجمع العائلة على الفرح."
                    ))
                    Screen.PRAYER -> InfoScreen("تذكير بالصلاة", IconKind.PRAYER, listOf(
                        "الفجر" to "صلاة الفجر نور اليوم، من صلاها في جماعة فهو في ذمة الله.",
                        "الظهر والعصر" to "لا تؤجلوا الصلاة عن وقتها، وذكّروا بعضكم عند سماع الأذان.",
                        "المغرب والعشاء" to "اجتمعوا بعد المغرب على الأذكار، وصلّوا العشاء ثم ناموا مبكراً.",
                        "الوضوء" to "الوضوء يمحو الذنوب وينشّط الجسم، حافظوا عليه قبل كل صلاة.",
                        "صلاة الجماعة" to "صلاة الجماعة تفضل صلاة الفرد بسبع وعشرين درجة."
                    ))
                    Screen.ISLAM -> InfoScreen("إسلاميات", IconKind.MOSQUE, listOf(
                        "الصلاة" to "حافظ على الصلوات الخمس في وقتها، الصلاة نور وطمأنينة.",
                        "أذكار الصباح والمساء" to "قل أذكارك كل صباح ومساء تحفظك بإذن الله.",
                        "بر الوالدين" to "أطع والديك وساعدهما وادعُ لهما، رضا الله في رضاهما.",
                        "قراءة القرآن" to "اقرأ كل يوم ولو صفحة واحدة من القرآن الكريم."
                    ))
                }
            }
            BottomNav(screen) { screen = it }
        }
    }
}

fun shareSummary(context: Context, expenses: List<Expense>, purchases: List<Purchase>) {
    val total = expenses.sumOf { it.amount }
    val sb = StringBuilder()
    sb.append("ملخص عائلتنا من تطبيق أثير\n")
    sb.append("التاريخ: ${today()}\n\n")
    sb.append("ماذا اشترينا:\n")
    if (purchases.isEmpty()) sb.append("لا توجد مشتريات مسجلة بعد.\n")
    else purchases.forEach {
        sb.append("• ${it.item} — ${money(it.price)} ريال (اشتراه: ${it.buyer})${if (it.done) " ✓" else ""}\n")
    }
    sb.append("\nالمصروف:\n")
    if (expenses.isEmpty()) sb.append("لا يوجد مصروف مسجل بعد.\n")
    else expenses.takeLast(10).forEach {
        sb.append("• ${it.name} — ${money(it.amount)} ريال (${it.date})\n")
    }
    sb.append("\nالمجموع الكلي للمصروف: ${money(total)} ريال يمني\n")
    sb.append("معاً.. لحياة أجمل وأسرة سعيدة")
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, "ملخص مشتريات ومصروف العائلة")
        putExtra(Intent.EXTRA_TEXT, sb.toString())
    }
    context.startActivity(Intent.createChooser(intent, "إرسال ملخص لأبي وأمي"))
}

// ---------- Bottom navigation: floating capsule, raised round home medallion ----------

@Composable
fun BottomNav(current: Screen, onSelect: (Screen) -> Unit) {
    val items = listOf(
        Triple(Screen.MORE, "المزيد", IconKind.GRID),
        Triple(Screen.PURCHASES, "السجل", IconKind.CLOCK),
        Triple(Screen.HOME, "الرئيسية", IconKind.HOUSE),
        Triple(Screen.STATS, "إحصائيات", IconKind.CHART),
        Triple(Screen.ACCOUNT, "حسابي", IconKind.PERSON)
    )
    Box(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp)) {
        Row(
            Modifier.fillMaxWidth()
                .shadow(14.dp, RoundedCornerShape(34.dp))
                .clip(RoundedCornerShape(34.dp))
                .background(
                    Brush.horizontalGradient(
                        listOf(Color(0xFF2A0E5E), Color(0xFF0B1440), Color(0xFF2A0E5E))
                    )
                )
                .border(1.5.dp, Brush.horizontalGradient(listOf(Purple, Gold, Purple)),
                    RoundedCornerShape(34.dp))
                .padding(horizontal = 6.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            items.forEach { (scr, label, icon) ->
                val selected = current == scr
                val isHome = scr == Screen.HOME
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.clickable { onSelect(scr) }
                        .padding(horizontal = 4.dp)
                ) {
                    if (isHome) {
                      Box(contentAlignment = Alignment.Center) {
                        // golden wings like the reference
                        Canvas(Modifier.size(width = 118.dp, height = 56.dp).offset(y = (-14).dp)) {
                            listOf(-1f, 1f).forEach { side ->
                                for (f in 0..2) {
                                    val wing = Path().apply {
                                        val bx = size.width / 2f + side * size.width * 0.16f
                                        val by = size.height * (0.42f + f * 0.16f)
                                        moveTo(bx, by)
                                        quadraticBezierTo(bx + side * size.width * 0.22f,
                                            by - size.height * (0.34f - f * 0.07f),
                                            bx + side * size.width * 0.34f,
                                            by - size.height * (0.10f - f * 0.05f))
                                        quadraticBezierTo(bx + side * size.width * 0.20f,
                                            by + size.height * 0.10f, bx, by + size.height * 0.12f)
                                        close()
                                    }
                                    drawPath(wing, Brush.linearGradient(
                                        listOf(Color(0xFFFFF3C4), Gold, Color(0xFFD48806))))
                                    drawPath(wing, Color.White.copy(alpha = 0.55f),
                                        style = Stroke(1.6f, join = StrokeJoin.Round))
                                }
                            }
                        }
                        Box(
                            Modifier.size(56.dp).offset(y = (-14).dp)
                                .shadow(16.dp, CircleShape)
                                .clip(CircleShape)
                                .background(
                                    Brush.radialGradient(
                                        listOf(Color(0xFFFF8FC7), PinkGlow, Purple)
                                    )
                                )
                                .border(3.5.dp, Brush.sweepGradient(listOf(Gold, Color.White, GoldDeep, Gold)), CircleShape),
                            contentAlignment = Alignment.Center
                        ) { DrawnIcon(IconKind.HOUSE, Modifier.size(40.dp)) }
                      }
                        Text(label, color = GoldLight, fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.offset(y = (-10).dp))
                    } else {
                        Box(
                            Modifier.size(40.dp).clip(CircleShape)
                                .background(
                                    if (selected) Brush.radialGradient(
                                        listOf(Color(0xFF5E35B1), Color(0xFF283593))
                                    ) else Brush.radialGradient(
                                        listOf(Color.Transparent, Color.Transparent)
                                    )
                                ),
                            contentAlignment = Alignment.Center
                        ) { DrawnIcon(icon, Modifier.size(30.dp),
                                tint = if (selected) GoldLight else Color(0xFFB0BEC5)) }
                        Text(label,
                            color = if (selected) Color.White else Color(0xFFB0BEC5),
                            fontSize = 12.sp,
                            fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Bold)
                    }
                }
            }
        }
    }
}

// ---------- Summary chip + tall oval section card (matching the web app) ----------

@Composable
fun SummaryChip(
    label: String, value: String, icon: IconKind,
    colors: List<Color>, modifier: Modifier = Modifier, onClick: () -> Unit
) {
    BoxWithConstraints(
        modifier = modifier.height(150.dp)
            .shadow(12.dp, ArchShape)
            .clip(ArchShape)
            .background(Brush.linearGradient(colors))
            .clickable { onClick() }
    ) {
        Box(Modifier.fillMaxSize().padding(4.dp)
            .border(1.2.dp, Gold.copy(alpha = 0.7f), ArchShape))
        Box(
            Modifier.fillMaxSize()
                .background(Brush.linearGradient(
                    listOf(Color.White.copy(alpha = 0.28f), Color.Transparent,
                        Color.Black.copy(alpha = 0.18f))))
        )
        val narrowChip = maxWidth < 104.dp
        Column(
            Modifier.fillMaxSize().padding(top = 16.dp, bottom = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            DrawnIcon(icon, Modifier.size(if (narrowChip) 52.dp else 64.dp))
            Text(label, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
            Text(value, color = Color.White, fontSize = if (narrowChip) 16.sp else 19.sp,
                fontWeight = FontWeight.ExtraBold, maxLines = 1)
        }
    }
}

@Composable
fun GlowCard(
    title: String, subtitle: String, icon: IconKind,
    colors: List<Color>, modifier: Modifier = Modifier, onClick: () -> Unit
) {
    val oval = RoundedCornerShape(percent = 50)
    BoxWithConstraints(
        modifier = modifier.height(192.dp)
            .shadow(12.dp, oval)
            .clip(oval)
            .background(Brush.linearGradient(colors))
            .clickable { onClick() }
    ) {
        Box(Modifier.fillMaxSize().padding(4.dp)
            .border(1.2.dp, Gold.copy(alpha = 0.65f), oval))
        Box(
            Modifier.fillMaxSize()
                .background(Brush.linearGradient(
                    listOf(Color.White.copy(alpha = 0.32f), Color.Transparent,
                        Color.Black.copy(alpha = 0.20f))))
        )
        val narrow = maxWidth < 86.dp
        Column(
            Modifier.fillMaxSize().padding(horizontal = 6.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Box(Modifier.size(if (narrow) 76.dp else 92.dp), contentAlignment = Alignment.Center) {
                Canvas(Modifier.fillMaxSize()) {
                    drawCircle(Brush.sweepGradient(listOf(Gold, Color.White, PinkGlow, Gold)),
                        radius = size.minDimension / 2 - 3f, style = Stroke(3.5f))
                    drawCircle(Gold.copy(alpha = 0.35f),
                        radius = size.minDimension / 2 - 9f, style = Stroke(2f))
                }
                DrawnIcon(icon, Modifier.size(if (narrow) 62.dp else 76.dp))
            }
            Text(title, color = Color.White, fontSize = if (narrow) 13.sp else 15.5.sp,
                fontWeight = FontWeight.ExtraBold, textAlign = TextAlign.Center,
                lineHeight = 20.sp,
                style = TextStyle(shadow = Shadow(Color.Black.copy(alpha = 0.45f), Offset(0f, 2f), 5f)))
            Spacer(Modifier.height(14.dp))
        }
        // small pink arrow circle bottom-left, clear of text
        Box(
            Modifier.align(Alignment.BottomEnd).padding(10.dp).size(26.dp)
                .shadow(6.dp, CircleShape)
                .clip(CircleShape)
                .background(Brush.radialGradient(listOf(Color(0xFFFF8FC7), Color(0xFFD81B9A))))
                .border(1.dp, Color.White.copy(alpha = 0.8f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            DrawnIcon(IconKind.CHEVRON, Modifier.size(16.dp))
        }
    }
}

// ---------- Home ----------

@Composable
fun HomeScreen(expensesTotal: Double, purchasesTotal: Double, purchasesCount: Int, upcomingTasks: Int, onOpen: (Screen) -> Unit, onShare: () -> Unit) {
    var search by remember { mutableStateOf("") }
    val sections = listOf(
        Triple("تعزيز الروابط", IconKind.HEART, Screen.BONDS) to listOf(Color(0xFFFF8F00), Color(0xFFFFB300), OrangeGlow),
        Triple("تنظيم الأسرة", IconKind.CALENDAR, Screen.SCHEDULE) to listOf(Color(0xFF00A86B), Color(0xFF00C853), Color(0xFF69F0AE)),
        Triple("محادثة ذكية", IconKind.ROBOT, Screen.CHAT) to listOf(Color(0xFF1565C0), Color(0xFF2196F3), CyanGlow),
        Triple("حل مشاكل العائلة", IconKind.FAMILY, Screen.ADVICE) to listOf(Color(0xFF8E24AA), Color(0xFFAB47BC), PinkGlow),
        Triple("مهامي العائلية", IconKind.TASKS, Screen.SCHEDULE) to listOf(Color(0xFF6A1B9A), Color(0xFF8E24AA), PinkGlow),
        Triple("الترفيه العائلي", IconKind.GAME, Screen.FUN) to listOf(Color(0xFF0277BD), Color(0xFF29B6F6), CyanGlow),
        Triple("التربية والتعليم", IconKind.BOOK, Screen.EDU) to listOf(Color(0xFFEF6C00), Color(0xFFFF9100), Color(0xFFFFB300)),
        Triple("إسلاميات", IconKind.MOSQUE, Screen.ISLAM) to listOf(Color(0xFF1B7A43), Color(0xFF00A86B), TealGlow),
        Triple("أذكار وأدعية", IconKind.BEADS, Screen.ADHKAR) to listOf(Color(0xFF00695C), Color(0xFF00BFA5), Color(0xFF69F0AE)),
        Triple("قصص الأنبياء", IconKind.STORYBOOK, Screen.STORIES) to listOf(Color(0xFF4A148C), Color(0xFF8E24AA), Color(0xFFAB47BC)),
        Triple("وصفات طبخ", IconKind.CHEF, Screen.RECIPES) to listOf(Color(0xFFBF360C), Color(0xFFFF5722), Color(0xFFFF9100)),
        Triple("صحة العائلة", IconKind.HEALTH, Screen.HEALTH) to listOf(Color(0xFFAD1457), PinkGlow, Color(0xFFFF8FC7)),
        Triple("ألعاب عائلية", IconKind.DICE, Screen.GAMES) to listOf(Color(0xFF283593), Color(0xFF3D5AFE), CyanGlow),
        Triple("تذكير بالصلاة", IconKind.PRAYER, Screen.PRAYER) to listOf(Color(0xFF0B5D3B), Color(0xFF00A86B), Gold)
    )
    val shownSections = if (search.isBlank()) sections
        else sections.filter { it.first.first.contains(search.trim()) }
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState())
    ) {
        // Hero scene: robot + golden title over mosque skyline and lake
        Box(
            Modifier.fillMaxWidth().height(348.dp)
                .clip(GenericShape { size, _ ->
                    moveTo(0f, 0f); lineTo(size.width, 0f); lineTo(size.width, size.height * 0.82f)
                    quadraticBezierTo(size.width / 2f, size.height * 1.08f, 0f, size.height * 0.82f)
                    close()
                })
        ) {
            MosqueSkyline(Modifier.fillMaxWidth().height(150.dp).align(Alignment.BottomCenter))
            Row(
                Modifier.fillMaxWidth().padding(start = 12.dp, end = 14.dp, top = 38.dp, bottom = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                RobotMascot(Modifier.size(width = 152.dp, height = 208.dp))
                Column(
                    Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        // glowing orbiting rings around the title
                        Canvas(Modifier.size(width = 210.dp, height = 104.dp)) {
                            drawOval(Gold.copy(alpha = 0.85f),
                                topLeft = Offset(size.width * 0.04f, size.height * 0.30f),
                                size = Size(size.width * 0.92f, size.height * 0.42f),
                                style = Stroke(3.5f))
                            drawOval(CyanGlow.copy(alpha = 0.65f),
                                topLeft = Offset(size.width * 0.10f, size.height * 0.18f),
                                size = Size(size.width * 0.80f, size.height * 0.64f),
                                style = Stroke(2.5f))
                            drawCircle(Color.White, 4.5f, Offset(size.width * 0.96f, size.height * 0.42f))
                            drawCircle(Gold, 7f, Offset(size.width * 0.96f, size.height * 0.42f))
                            drawCircle(CyanGlow, 5f, Offset(size.width * 0.08f, size.height * 0.66f))
                        }
                    Text(
                        "أثير", fontFamily = RuqaaFont, fontSize = 72.sp, lineHeight = 86.sp,
                        fontWeight = FontWeight.Bold,
                        style = TextStyle(
                            brush = Brush.verticalGradient(
                                listOf(Color(0xFFFFF3C4), Gold, Color(0xFFD48806))
                            ),
                            shadow = Shadow(Gold.copy(alpha = 0.75f), Offset(0f, 0f), 22f)
                        )
                    )
                    }
                    // golden swoosh under title
                    Canvas(Modifier.width(150.dp).height(16.dp)) {
                        val p = Path().apply {
                            moveTo(0f, size.height * 0.25f)
                            quadraticBezierTo(size.width * 0.5f, size.height * 1.15f,
                                size.width, size.height * 0.1f)
                        }
                        drawPath(p, Gold, style = Stroke(3.5f, cap = StrokeCap.Round))
                        drawCircle(Color.White, 3.5f, Offset(size.width * 0.97f, size.height * 0.12f))
                    }
                    Text("المساعد الذكي للعائلة", color = Color.White, fontSize = 20.sp,
                        fontWeight = FontWeight.ExtraBold, textAlign = TextAlign.Center,
                        style = TextStyle(shadow = Shadow(Color.Black.copy(alpha = 0.6f), Offset(0f, 2f), 6f)))
                    Spacer(Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        Text("«معاً.. لحياة أجمل وأسرة سعيدة»", color = GoldLight, fontSize = 13.5.sp,
                            fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                        DrawnIcon(IconKind.HEART, Modifier.size(17.dp))
                    }
                }
            }
        }
        Column(Modifier.padding(horizontal = 14.dp)) {
            // Greeting capsule
            Box(
                Modifier.fillMaxWidth()
                    .shadow(12.dp, RoundedCornerShape(50))
                    .clip(RoundedCornerShape(50))
                    .background(Brush.horizontalGradient(
                        listOf(Color(0xFF1A237E), Purple, Color(0xFF4A148C), Color(0xFF1A237E))))
                    .border(2.dp, Brush.horizontalGradient(listOf(GoldDeep, GoldLight, GoldDeep)),
                        RoundedCornerShape(50))
                    .padding(vertical = 12.dp, horizontal = 18.dp)
            ) {
                DrawnIcon(IconKind.STAR, Modifier.align(Alignment.CenterStart).size(34.dp))
                Column(
                    Modifier.align(Alignment.Center),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("مرحباً بك يا عمار", color = Color.White, fontSize = 21.sp,
                        fontWeight = FontWeight.ExtraBold)
                    Text("«كيف يمكنني مساعدتك اليوم؟»", color = GoldLight, fontSize = 14.sp,
                        fontWeight = FontWeight.Bold)
                }
                // voice-wave circle
                Box(
                    Modifier.align(Alignment.CenterEnd).size(52.dp)
                        .clip(CircleShape)
                        .background(Brush.radialGradient(listOf(Color(0xFF29B6F6), Color(0xFF1565C0))))
                        .border(1.5.dp, CyanGlow, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    DrawnIcon(IconKind.VOICE, Modifier.size(32.dp))
                }
            }
            Spacer(Modifier.height(14.dp))
            // Search bar with drawn magnifier + clear button
            OutlinedTextField(
                value = search, onValueChange = { search = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("بحث عن قسم... مثال: أذكار، طبخ، صلاة", color = Color(0xFFB0BEC5), fontWeight = FontWeight.Bold) },
                leadingIcon = { DrawnIcon(IconKind.SEARCH, Modifier.size(30.dp)) },
                trailingIcon = {
                    if (search.isNotEmpty()) {
                        Box(Modifier.size(34.dp).clickable { search = "" },
                            contentAlignment = Alignment.Center) {
                            DrawnIcon(IconKind.CLOSE, Modifier.size(26.dp))
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(50),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color(0xFF16206B),
                    unfocusedContainerColor = Color(0xFF101A4A),
                    focusedBorderColor = Gold,
                    unfocusedBorderColor = Purple,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    cursorColor = Gold
                )
            )
            Spacer(Modifier.height(16.dp))
            // Summary chips row (like the web app)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                SummaryChip("المصروف", "${money(expensesTotal)} ر.ي", IconKind.WALLET,
                    listOf(Color(0xFF0B5D3B), Color(0xFF00A86B)), Modifier.weight(1f)) { onOpen(Screen.EXPENSES) }
                SummaryChip("المشتريات", "${money(purchasesTotal)} ر.ي", IconKind.BAG,
                    listOf(Color(0xFFB85C00), Color(0xFFFF9100)), Modifier.weight(1f)) { onOpen(Screen.PURCHASES) }
                SummaryChip("مهام قادمة", "$upcomingTasks", IconKind.CLIPBOARD,
                    listOf(Color(0xFF0D3B8F), Color(0xFF2196F3)), Modifier.weight(1f)) { onOpen(Screen.SCHEDULE) }
            }
            Spacer(Modifier.height(16.dp))
            // Section cards: 4 per row, filtered by search
            if (shownSections.isEmpty()) {
                Column(Modifier.fillMaxWidth().padding(vertical = 18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally) {
                    DrawnIcon(IconKind.SEARCH, Modifier.size(56.dp))
                    Spacer(Modifier.height(8.dp))
                    Text("لا يوجد قسم بهذا الاسم يا عمار، جرّب كلمة أخرى",
                        color = GoldLight, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold,
                        textAlign = TextAlign.Center)
                }
            }
            shownSections.chunked(4).forEach { rowItems ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                    rowItems.forEach { (info, colors) ->
                        GlowCard(info.first, "", info.second, colors, Modifier.weight(1f)) { onOpen(info.third) }
                    }
                    repeat(4 - rowItems.size) { Spacer(Modifier.weight(1f)) }
                }
                Spacer(Modifier.height(12.dp))
            }
            Spacer(Modifier.height(4.dp))
            // Money quick panel
            Box(
                Modifier.fillMaxWidth()
                    .shadow(12.dp, RoundedCornerShape(26.dp))
                    .clip(RoundedCornerShape(26.dp))
                    .background(Brush.linearGradient(
                        listOf(Color(0xFF1B1150), Color(0xFF101A4A), Color(0xFF0D2B6B))))
                    .border(1.5.dp, Gold.copy(alpha = 0.65f), RoundedCornerShape(26.dp))
                    .padding(16.dp)
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        DrawnIcon(IconKind.COIN, Modifier.size(30.dp))
                        Text("مال العائلة", color = Gold, fontSize = 19.sp, fontWeight = FontWeight.ExtraBold)
                    }
                    Spacer(Modifier.height(6.dp))
                    Text("مجموع المصروف المسجل: ${money(expensesTotal)} ريال يمني",
                        color = Color.White, fontWeight = FontWeight.Bold)
                    Text("عدد المشتريات المسجلة: $purchasesCount",
                        color = Color.White, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(onClick = { onOpen(Screen.EXPENSES) }, modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(18.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Purple)) {
                            Text("المصروف", color = Color.White, fontWeight = FontWeight.ExtraBold)
                        }
                        Button(onClick = { onOpen(Screen.PURCHASES) }, modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(18.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = BlueGlow)) {
                            Text("المشتريات", color = Color.White, fontWeight = FontWeight.ExtraBold)
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Button(onClick = onShare, modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32))) {
                        DrawnIcon(IconKind.SEND, Modifier.size(22.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("إرسال ملخص لأبي وأمي", color = Color.White, fontWeight = FontWeight.ExtraBold)
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
            // Info panels like the reference image
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                InfoPanel("مميزات أثير",
                    "ذكاء اصطناعي متقدم ✓\nحلول عملية ومناسبة ✓\nخصوصية وأمان تام ✓\nواجهة سهلة وجميلة ✓\nآمن دائماً ✓",
                    Modifier.weight(1f), IconKind.SHIELD)
                InfoPanel("أقوال ملهمة",
                    "«الأسرة هي السند الحقيقي في هذه الحياة..»",
                    Modifier.weight(1f), IconKind.STAR)
            }
            Spacer(Modifier.height(12.dp))
            InfoPanel("معلومات مفيدة",
                "«فضل الصبر، فيه تُحلّ المشكلات وتُبنى الأسر السعيدة.»",
                Modifier.fillMaxWidth(), IconKind.SPARKLE)
            Spacer(Modifier.height(14.dp))
        }
    }
}

@Composable
fun InfoPanel(title: String, body: String, modifier: Modifier = Modifier, icon: IconKind? = null) {
    Box(
        modifier
            .shadow(10.dp, RoundedCornerShape(24.dp))
            .clip(RoundedCornerShape(24.dp))
            .background(Brush.linearGradient(
                listOf(Color(0xFF16206B), Color(0xFF101A4A), Color(0xFF1B1150))))
            .border(1.5.dp, Brush.linearGradient(listOf(Gold.copy(alpha = 0.8f), CardBorder)),
                RoundedCornerShape(24.dp))
            .padding(15.dp)
    ) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                if (icon != null) DrawnIcon(icon, Modifier.size(26.dp))
                Text(title, color = Gold, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
            }
            Spacer(Modifier.height(7.dp))
            Text(body, color = Color.White, fontSize = 13.5.sp, lineHeight = 22.sp,
                fontWeight = FontWeight.Bold)
        }
    }
}

// ---------- Shared screen pieces ----------

@Composable
fun ScreenTitle(title: String, icon: IconKind? = null) {
    Column(Modifier.padding(bottom = 14.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            if (icon != null) IconBadge(icon, 48.dp, 34.dp)
            Text(title, color = Gold, fontSize = 26.sp, fontWeight = FontWeight.ExtraBold,
                style = TextStyle(shadow = Shadow(Gold.copy(alpha = 0.55f), Offset(0f, 0f), 14f)))
        }
        Spacer(Modifier.height(5.dp))
        Box(Modifier.width(90.dp).height(4.dp).clip(RoundedCornerShape(2.dp))
            .background(Brush.horizontalGradient(listOf(Gold, PinkGlow, Purple))))
    }
}

@Composable
fun Field(value: String, onChange: (String) -> Unit, label: String, numeric: Boolean = false) {
    OutlinedTextField(
        value = value, onValueChange = onChange, label = { Text(label) },
        singleLine = true, modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        keyboardOptions = KeyboardOptions(keyboardType = if (numeric) KeyboardType.Number else KeyboardType.Text),
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = Color.White, unfocusedTextColor = Color.White,
            focusedLabelColor = Gold, unfocusedLabelColor = Color(0xFFB0BEC5),
            focusedBorderColor = Gold, unfocusedBorderColor = CardBorder,
            cursorColor = Gold,
            focusedContainerColor = Color(0x66101A4A), unfocusedContainerColor = Color(0x66101A4A)
        )
    )
}

@Composable
fun ItemCard(content: @Composable () -> Unit) {
    Box(
        Modifier.fillMaxWidth().padding(vertical = 5.dp)
            .shadow(8.dp, RoundedCornerShape(20.dp))
            .clip(RoundedCornerShape(20.dp))
            .background(Brush.linearGradient(listOf(Color(0xFF1B2A7A), Color(0xFF101A4A))))
            .border(1.2.dp, CardBorder.copy(alpha = 0.8f), RoundedCornerShape(20.dp))
            .padding(14.dp)
    ) { content() }
}

@Composable
fun GlowButton(text: String, color: Color, modifier: Modifier = Modifier,
               icon: IconKind? = null, onClick: () -> Unit) {
    Button(onClick = onClick, modifier = modifier.height(52.dp),
        shape = RoundedCornerShape(18.dp),
        colors = ButtonDefaults.buttonColors(containerColor = color)) {
        if (icon != null) {
            DrawnIcon(icon, Modifier.size(24.dp))
            Spacer(Modifier.width(8.dp))
        }
        Text(text, color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
    }
}

// ---------- Feature screens (functionality unchanged) ----------

@Composable
fun ExpensesScreen(expenses: SnapshotStateList<Expense>, onSave: (List<Expense>) -> Unit) {
    var name by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf("") }
    var date by remember { mutableStateOf(today()) }
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        ScreenTitle("المصروف", IconKind.WALLET)
        Text("المجموع الكلي: ${money(expenses.sumOf { it.amount })} ريال يمني",
            color = GoldLight, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
        Spacer(Modifier.height(12.dp))
        Field(name, { name = it }, "اسم المصروف (مثال: خبز وحليب)")
        Spacer(Modifier.height(8.dp))
        Field(amount, { amount = it }, "المبلغ بالريال اليمني", numeric = true)
        Spacer(Modifier.height(8.dp))
        Field(date, { date = it }, "التاريخ")
        Spacer(Modifier.height(12.dp))
        GlowButton("إضافة مصروف", Purple, Modifier.fillMaxWidth(), IconKind.PLUS) {
            val v = amount.toDoubleOrNull()
            if (name.isNotBlank() && v != null && v > 0) {
                expenses.add(0, Expense(System.currentTimeMillis(), name.trim(), v, date.trim()))
                onSave(expenses.toList()); name = ""; amount = ""
            }
        }
        Spacer(Modifier.height(12.dp))
        if (expenses.isEmpty()) Text("لا يوجد مصروف مسجل بعد. أضف أول مصروف فوق",
            color = Color.White, fontWeight = FontWeight.Bold)
        LazyColumn(Modifier.weight(1f)) {
            items(expenses, key = { it.id }) { e ->
                ItemCard {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(e.name, color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                            Text("${money(e.amount)} ريال • ${e.date}", color = GoldLight, fontSize = 13.sp,
                                fontWeight = FontWeight.Bold)
                        }
                        TextButton(onClick = { expenses.remove(e); onSave(expenses.toList()) }) {
                            DrawnIcon(IconKind.TRASH, Modifier.size(19.dp), tint = PinkGlow)
                            Spacer(Modifier.width(4.dp))
                            Text("حذف", color = PinkGlow, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PurchasesScreen(purchases: SnapshotStateList<Purchase>, onSave: (List<Purchase>) -> Unit) {
    var item by remember { mutableStateOf("") }
    var price by remember { mutableStateOf("") }
    var buyer by remember { mutableStateOf("أمي") }
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        ScreenTitle("المشتريات — ماذا اشترينا", IconKind.BAG)
        Field(item, { item = it }, "ماذا اشترينا؟ (مثال: أرز وسكر)")
        Spacer(Modifier.height(8.dp))
        Field(price, { price = it }, "السعر بالريال اليمني", numeric = true)
        Spacer(Modifier.height(10.dp))
        Text("من اشتراها؟", color = Color.White, fontWeight = FontWeight.ExtraBold)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(vertical = 8.dp)) {
            listOf("أمي", "أبي", "عمار").forEach { b ->
                Button(
                    onClick = { buyer = b },
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (buyer == b) PinkGlow else Color(0xFF283593))
                ) { Text(b, color = Color.White, fontWeight = FontWeight.ExtraBold) }
            }
        }
        GlowButton("إضافة مشتريات", BlueGlow, Modifier.fillMaxWidth(), IconKind.PLUS) {
            val v = price.toDoubleOrNull() ?: 0.0
            if (item.isNotBlank()) {
                purchases.add(0, Purchase(System.currentTimeMillis(), item.trim(), v, buyer, false))
                onSave(purchases.toList()); item = ""; price = ""
            }
        }
        Spacer(Modifier.height(12.dp))
        if (purchases.isEmpty()) Text("لا توجد مشتريات مسجلة بعد. اكتب ماذا اشتريتم فوق",
            color = Color.White, fontWeight = FontWeight.Bold)
        LazyColumn(Modifier.weight(1f)) {
            items(purchases, key = { it.id }) { p ->
                ItemCard {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(
                            checked = p.done,
                            onCheckedChange = { checked ->
                                val i = purchases.indexOf(p)
                                if (i >= 0) purchases[i] = p.copy(done = checked)
                                onSave(purchases.toList())
                            },
                            colors = CheckboxDefaults.colors(checkedColor = GreenGlow)
                        )
                        Column(Modifier.weight(1f)) {
                            Text(p.item, color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                            Text("${money(p.price)} ريال • اشتراه: ${p.buyer}" +
                                if (p.done) " • تم ✓" else "",
                                color = GoldLight, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        }
                        TextButton(onClick = { purchases.remove(p); onSave(purchases.toList()) }) {
                            DrawnIcon(IconKind.TRASH, Modifier.size(19.dp), tint = PinkGlow)
                            Spacer(Modifier.width(4.dp))
                            Text("حذف", color = PinkGlow, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ScheduleScreen(tasks: SnapshotStateList<FamilyTask>, onSave: (List<FamilyTask>) -> Unit) {
    var title by remember { mutableStateOf("") }
    var whenText by remember { mutableStateOf("") }
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        ScreenTitle("تنظيم الأسرة — الجدول والمهام", IconKind.CALENDAR)
        Field(title, { title = it }, "المهمة أو الموعد (مثال: زيارة الجدة)")
        Spacer(Modifier.height(8.dp))
        Field(whenText, { whenText = it }, "اليوم والوقت (مثال: الجمعة 4 عصراً)")
        Spacer(Modifier.height(12.dp))
        GlowButton("إضافة للجدول", Color(0xFF00897B), Modifier.fillMaxWidth(), IconKind.PLUS) {
            if (title.isNotBlank()) {
                tasks.add(FamilyTask(System.currentTimeMillis(), title.trim(), whenText.trim(), false))
                onSave(tasks.toList()); title = ""; whenText = ""
            }
        }
        Spacer(Modifier.height(12.dp))
        if (tasks.isEmpty()) Text("الجدول فارغ. أضف أول مهمة عائلية فوق",
            color = Color.White, fontWeight = FontWeight.Bold)
        LazyColumn(Modifier.weight(1f)) {
            items(tasks, key = { it.id }) { t ->
                ItemCard {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(
                            checked = t.done,
                            onCheckedChange = { checked ->
                                val i = tasks.indexOf(t)
                                if (i >= 0) tasks[i] = t.copy(done = checked)
                                onSave(tasks.toList())
                            },
                            colors = CheckboxDefaults.colors(checkedColor = GreenGlow)
                        )
                        Column(Modifier.weight(1f)) {
                            Text(t.title, color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                            if (t.whenText.isNotBlank())
                                Text(t.whenText, color = GoldLight, fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold)
                        }
                        TextButton(onClick = { tasks.remove(t); onSave(tasks.toList()) }) {
                            DrawnIcon(IconKind.TRASH, Modifier.size(19.dp), tint = PinkGlow)
                            Spacer(Modifier.width(4.dp))
                            Text("حذف", color = PinkGlow, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AdviceScreen() {
    InfoScreen("حل مشاكل العائلة", IconKind.FAMILY, listOf(
        "استمع أولاً" to "عند الخلاف، اسمع الطرف الثاني حتى ينتهي دون مقاطعة. نصف الحل أن يشعر كل واحد أنه مسموع.",
        "تكلّم بهدوء" to "اختر وقتاً هادئاً للكلام، وابدأ بـ«أنا أشعر» بدل «أنت دائماً». الصوت الهادئ يفتح القلوب.",
        "العدل في المال" to "اكتبوا المصروف والمشتريات في هذا التطبيق أولاً بأول، فالوضوح يمنع سوء الفهم حول المال.",
        "لا تناموا على زعل" to "قبل النوم صالحوا بعضكم ولو بكلمة «آسف». الزعل الصغير يكبر إذا تُرك.",
        "وقت معاً" to "خصصوا وقتاً يومياً للجلوس معاً بدون تلفونات، القرب اليومي يمنع المشاكل الكبيرة.",
        "ادعوا لبعضكم" to "ادعُ لأبيك وأمك في صلاتك، والدعاء يجمع القلوب ويبارك البيت."
    ))
}

@Composable
fun InfoScreen(title: String, icon: IconKind, cards: List<Pair<String, String>>) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)) {
        ScreenTitle(title, icon)
        cards.forEach { (t, body) ->
            ItemCard {
                Column {
                    Text(t, color = Gold, fontSize = 17.sp, fontWeight = FontWeight.ExtraBold)
                    Spacer(Modifier.height(4.dp))
                    Text(body, color = Color.White, fontSize = 15.sp, lineHeight = 24.sp,
                        fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun ChatScreen() {
    val replies = listOf(
        "أهلاً يا عمار، أنا أثير، أخوك ومساعد عائلتك. جرّب تسجل مصروف اليوم أو مشتريات أمك، وبعدها أرسل الملخص لأبيك وأمك من الزر الأخضر في الرئيسية.",
        "نصيحة اليوم: اكتب كل مشتريات البيت أولاً بأول، وبكذا تعرف العائلة وين يروح المصروف بدون خلاف",
        "إذا صار خلاف في البيت، تذكّر: اسمع أولاً، تكلّم بهدوء، ولا تنم على زعل",
        "رتّب جدول عائلتك في قسم «تنظيم الأسرة» عشان ما تنسوا المواعيد والمهام"
    )
    var index by remember { mutableStateOf(0) }
    Column(Modifier.fillMaxSize().padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        ScreenTitle("محادثة ذكية مع أثير", IconKind.ROBOT)
        RobotMascot(Modifier.size(width = 165.dp, height = 225.dp))
        Spacer(Modifier.height(14.dp))
        ItemCard {
            Text(replies[index % replies.size], color = Color.White, fontSize = 16.sp,
                lineHeight = 26.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(14.dp))
        GlowButton("قل لي شيئاً آخر يا أثير", Purple, Modifier.fillMaxWidth(), IconKind.SPARKLE) { index++ }
    }
}

@Composable
fun StatsScreen(expenses: List<Expense>, purchases: List<Purchase>, tasks: List<FamilyTask>) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)) {
        ScreenTitle("إحصائيات العائلة", IconKind.CHART)
        InfoPanel("المصروف",
            "المجموع الكلي: ${money(expenses.sumOf { it.amount })} ريال يمني\nعدد مرات المصروف: ${expenses.size}",
            Modifier.fillMaxWidth(), IconKind.COIN)
        Spacer(Modifier.height(12.dp))
        InfoPanel("المشتريات",
            "عدد المشتريات: ${purchases.size}\nمجموع أسعارها: ${money(purchases.sumOf { it.price })} ريال يمني\nاشترتها أمي: ${purchases.count { it.buyer == "أمي" }} • أبي: ${purchases.count { it.buyer == "أبي" }} • عمار: ${purchases.count { it.buyer == "عمار" }}",
            Modifier.fillMaxWidth(), IconKind.BAG)
        Spacer(Modifier.height(12.dp))
        InfoPanel("المهام",
            "مهام الجدول: ${tasks.size}\nأُنجزت: ${tasks.count { it.done }} • باقية: ${tasks.count { !it.done }}",
            Modifier.fillMaxWidth(), IconKind.TASKS)
    }
}

@Composable
fun MoreScreen(onOpen: (Screen) -> Unit, onShare: () -> Unit) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)) {
        ScreenTitle("المزيد", IconKind.GRID)
        val rows = listOf(
            Triple("المصروف", Screen.EXPENSES, IconKind.WALLET),
            Triple("المشتريات", Screen.PURCHASES, IconKind.BAG),
            Triple("الجدول والمهام", Screen.SCHEDULE, IconKind.CALENDAR),
            Triple("حل مشاكل العائلة", Screen.ADVICE, IconKind.FAMILY),
            Triple("تعزيز الروابط", Screen.BONDS, IconKind.HEART),
            Triple("الترفيه العائلي", Screen.FUN, IconKind.GAME),
            Triple("التربية والتعليم", Screen.EDU, IconKind.BOOK),
            Triple("إسلاميات", Screen.ISLAM, IconKind.MOSQUE),
            Triple("أذكار وأدعية", Screen.ADHKAR, IconKind.BEADS),
            Triple("قصص الأنبياء", Screen.STORIES, IconKind.STORYBOOK),
            Triple("وصفات طبخ", Screen.RECIPES, IconKind.CHEF),
            Triple("صحة العائلة", Screen.HEALTH, IconKind.HEALTH),
            Triple("ألعاب عائلية", Screen.GAMES, IconKind.DICE),
            Triple("تذكير بالصلاة", Screen.PRAYER, IconKind.PRAYER)
        )
        rows.forEach { (label, scr, icon) ->
            ItemCard {
                Row(
                    Modifier.fillMaxWidth().clickable { onOpen(scr) }.padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    IconBadge(icon, 46.dp, 32.dp)
                    Text(label, color = Color.White, fontSize = 17.sp,
                        fontWeight = FontWeight.ExtraBold)
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        GlowButton("إرسال ملخص لأبي وأمي", Color(0xFF2E7D32), Modifier.fillMaxWidth(), IconKind.SEND) { onShare() }
    }
}

@Composable
fun AccountScreen(expenses: List<Expense>, purchases: List<Purchase>, tasks: List<FamilyTask>) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally) {
        ScreenTitle("حسابي", IconKind.PERSON)
        RobotMascot(Modifier.size(width = 150.dp, height = 205.dp))
        Spacer(Modifier.height(10.dp))
        Text("عمار", color = Color.White, fontSize = 25.sp, fontWeight = FontWeight.ExtraBold)
        Text("صاحب تطبيق أثير — المساعد الذكي للعائلة", color = GoldLight, fontSize = 14.sp,
            fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(16.dp))
        InfoPanel("بياناتك محفوظة في تلفونك",
            "المصروف المسجل: ${expenses.size}\nالمشتريات المسجلة: ${purchases.size}\nمهام الجدول: ${tasks.size}\nكل بياناتك تبقى داخل تلفونك ولا تخرج إلا إذا أرسلت الملخص بنفسك.",
            Modifier.fillMaxWidth(), IconKind.SHIELD)
    }
}
