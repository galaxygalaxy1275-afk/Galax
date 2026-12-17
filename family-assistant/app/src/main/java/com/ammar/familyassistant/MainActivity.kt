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

enum class Screen { HOME, EXPENSES, PURCHASES, SCHEDULE, ADVICE, CHAT, STATS, MORE, ACCOUNT, BONDS, FUN, EDU, ISLAM }

// Downloadable Google Fonts — same Cairo as the web app, Aref Ruqaa for the title.
// Falls back to system font until download finishes / without Play services.
@OptIn(ExperimentalTextApi::class)
val GoogleFontsProvider = GoogleFont.Provider(
    providerAuthority = "com.google.android.gms.fonts",
    providerPackage = "com.google.android.gms",
    certificates = R.array.com_google_android_gms_fonts_certs
)

@OptIn(ExperimentalTextApi::class)
val CairoFont = FontFamily(
    Font(googleFont = GoogleFont("Cairo"), fontProvider = GoogleFontsProvider, weight = FontWeight.Normal),
    Font(googleFont = GoogleFont("Cairo"), fontProvider = GoogleFontsProvider, weight = FontWeight.Bold),
    Font(googleFont = GoogleFont("Cairo"), fontProvider = GoogleFontsProvider, weight = FontWeight.ExtraBold),
    Font(googleFont = GoogleFont("Cairo"), fontProvider = GoogleFontsProvider, weight = FontWeight.Black)
)

@OptIn(ExperimentalTextApi::class)
val RuqaaFont = FontFamily(
    Font(googleFont = GoogleFont("Aref Ruqaa"), fontProvider = GoogleFontsProvider, weight = FontWeight.Normal),
    Font(googleFont = GoogleFont("Aref Ruqaa"), fontProvider = GoogleFontsProvider, weight = FontWeight.Bold)
)

val FamilyTypography = Typography(
    displayLarge = TextStyle(fontFamily = CairoFont, fontWeight = FontWeight.ExtraBold, fontSize = 58.sp),
    headlineLarge = TextStyle(fontFamily = CairoFont, fontWeight = FontWeight.ExtraBold, fontSize = 26.sp),
    headlineMedium = TextStyle(fontFamily = CairoFont, fontWeight = FontWeight.ExtraBold, fontSize = 22.sp),
    titleLarge = TextStyle(fontFamily = CairoFont, fontWeight = FontWeight.ExtraBold, fontSize = 19.sp),
    titleMedium = TextStyle(fontFamily = CairoFont, fontWeight = FontWeight.Bold, fontSize = 17.sp),
    bodyLarge = TextStyle(fontFamily = CairoFont, fontWeight = FontWeight.Bold, fontSize = 17.sp, lineHeight = 26.sp),
    bodyMedium = TextStyle(fontFamily = CairoFont, fontWeight = FontWeight.Bold, fontSize = 15.sp, lineHeight = 23.sp),
    bodySmall = TextStyle(fontFamily = CairoFont, fontWeight = FontWeight.Bold, fontSize = 13.sp, lineHeight = 20.sp),
    labelLarge = TextStyle(fontFamily = CairoFont, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp),
    labelMedium = TextStyle(fontFamily = CairoFont, fontWeight = FontWeight.Bold, fontSize = 13.sp),
    labelSmall = TextStyle(fontFamily = CairoFont, fontWeight = FontWeight.Bold, fontSize = 12.sp)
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
        // soft nebula glows
        drawCircle(Color(0xFF3D2B8F).copy(alpha = 0.35f), size.width * 0.55f,
            Offset(size.width * 0.85f, size.height * 0.10f))
        drawCircle(Color(0xFF0D47A1).copy(alpha = 0.30f), size.width * 0.45f,
            Offset(size.width * 0.05f, size.height * 0.35f))
        drawCircle(Color(0xFF6A1B9A).copy(alpha = 0.22f), size.width * 0.50f,
            Offset(size.width * 0.55f, size.height * 0.75f))
        // small glowing crescent, top corner, away from the title
        val moonC = Offset(size.width * 0.10f, size.height * 0.045f)
        val moonR = size.minDimension * 0.045f
        drawCircle(Color(0xFFFFE9B0).copy(alpha = 0.25f), moonR * 2.1f, moonC)
        drawCircle(Color(0xFFFFF3C4), moonR, moonC)
        drawCircle(Color(0xFF081038), moonR * 0.88f,
            Offset(moonC.x + moonR * 0.45f, moonC.y - moonR * 0.25f))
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
            // lit windows down the shaft
            var wy = top + h * 0.38f
            while (wy < horizon - h * 0.06f) {
                drawRoundRect(windowGold.copy(alpha = 0.95f),
                    Offset(cx - bodyW * 0.16f, wy), Size(bodyW * 0.32f, h * 0.05f),
                    CornerRadius(6f, 6f))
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
        // arched golden windows on hall + wings
        val rnd = Random(7)
        for (i in 0 until 9) {
            val wx = hallL + (hallR - hallL) * (0.08f + i * 0.105f)
            drawRoundRect(windowGold.copy(alpha = 0.92f),
                Offset(wx, hallTop + h * 0.10f), Size(w * 0.020f, h * 0.13f),
                CornerRadius(10f, 10f))
        }
        for (i in 0 until 3) {
            drawRoundRect(windowGold.copy(alpha = 0.85f),
                Offset(w * (0.185f + i * 0.04f), h * 0.58f), Size(w * 0.016f, h * 0.08f),
                CornerRadius(8f, 8f))
            drawRoundRect(windowGold.copy(alpha = 0.85f),
                Offset(w * (0.725f + i * 0.04f), h * 0.58f), Size(w * 0.016f, h * 0.08f),
                CornerRadius(8f, 8f))
        }
        // lake
        drawRect(
            Brush.verticalGradient(listOf(Color(0xFF0B1B5E), Color(0xFF05081F))),
            Offset(0f, horizon), Size(w, h - horizon)
        )
        // golden reflections
        for (i in 0 until 46) {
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
            drawLine(Color(0xFFDCE6FF), Offset(w * 0.72f, h * 0.62f), Offset(w * 0.97f, h * 0.34f),
                strokeWidth = w * 0.13f, cap = StrokeCap.Round)
            drawLine(blueTrim.copy(alpha = 0.55f), Offset(w * 0.72f, h * 0.62f), Offset(w * 0.97f, h * 0.34f),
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
            val hx = w * 0.97f; val hy = h * 0.16f; val hs = w * 0.30f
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
            drawCircle(CyanGlow.copy(alpha = 0.5f), w * 0.07f, Offset(w * 0.97f, h * 0.34f))
            drawCircle(Color.White, w * 0.045f, Offset(w * 0.97f, h * 0.34f))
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
                    Screen.BONDS -> InfoScreen("تعزيز الروابط 💖", listOf(
                        "أنشطة عائلية" to "اجلسوا معاً كل يوم ولو ربع ساعة: شاي، حديث، وضحك بدون تلفونات.",
                        "كلمات حلوة" to "قل لأمك وأبيك كلمة طيبة كل يوم، الكلمة الحلوة تقرّب القلوب.",
                        "مساعدة في البيت" to "ساعد في ترتيب البيت أو شراء الأغراض، المساعدة الصغيرة تصنع محبة كبيرة.",
                        "يوم عائلي" to "اختاروا يوماً في الأسبوع لنزهة أو لعبة جماعية مع العائلة كلها."
                    ))
                    Screen.FUN -> InfoScreen("الترفيه العائلي 🎮", listOf(
                        "ألعاب جماعية" to "العبوا لعبة ورق أو تخمين مع العائلة، الفائز يختار عشاء الليلة.",
                        "فيلم عائلي" to "شاهدوا فيلم أنيميشن معاً يوم الجمعة مع فشار وعصير.",
                        "مسابقة أسئلة" to "كل واحد يسأل سؤالاً، ومن يجيب أكثر يفوز بلقب بطل العائلة.",
                        "رسم وتلوين" to "ارسموا بيتكم وعائلتكم وعلّقوا الرسمة في الصالة."
                    ))
                    Screen.EDU -> InfoScreen("التربية والتعليم 🎓", listOf(
                        "جدول مذاكرة" to "ذاكر كل يوم في نفس الوقت، وابدأ بالمادة الصعبة وأنت نشيط.",
                        "تلخيص الدروس" to "بعد كل درس اكتب أهم 3 نقاط فهمتها، وراجعها قبل النوم.",
                        "أسئلة للمعلم" to "إذا لم تفهم شيئاً اسأل معلمك، السؤال أول طريق الفهم.",
                        "نوم مبكر" to "النوم المبكر يجعلك تركز في المدرسة وتتذكر دروسك."
                    ))
                    Screen.ISLAM -> InfoScreen("إسلاميات 🕌", listOf(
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
    sb.append("🏠 ملخص عائلتنا من تطبيق أثير\n")
    sb.append("التاريخ: ${today()}\n\n")
    sb.append("🛒 ماذا اشترينا:\n")
    if (purchases.isEmpty()) sb.append("لا توجد مشتريات مسجلة بعد.\n")
    else purchases.forEach {
        sb.append("• ${it.item} — ${money(it.price)} ريال (اشتراه: ${it.buyer})${if (it.done) " ✓" else ""}\n")
    }
    sb.append("\n💰 المصروف:\n")
    if (expenses.isEmpty()) sb.append("لا يوجد مصروف مسجل بعد.\n")
    else expenses.takeLast(10).forEach {
        sb.append("• ${it.name} — ${money(it.amount)} ريال (${it.date})\n")
    }
    sb.append("\nالمجموع الكلي للمصروف: ${money(total)} ريال يمني\n")
    sb.append("معاً.. لحياة أجمل وأسرة سعيدة 💖")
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
        Triple(Screen.MORE, "المزيد", "▦"),
        Triple(Screen.PURCHASES, "السجل", "🕘"),
        Triple(Screen.HOME, "الرئيسية", "🏠"),
        Triple(Screen.STATS, "إحصائيات", "📊"),
        Triple(Screen.ACCOUNT, "حسابي", "👤")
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
                        Box(
                            Modifier.size(56.dp).offset(y = (-14).dp)
                                .shadow(16.dp, CircleShape)
                                .clip(CircleShape)
                                .background(
                                    Brush.radialGradient(
                                        listOf(Color(0xFFFF8FC7), PinkGlow, Purple)
                                    )
                                )
                                .border(2.5.dp, Gold, CircleShape),
                            contentAlignment = Alignment.Center
                        ) { Text("🏠", fontSize = 27.sp) }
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
                        ) { Text(icon, fontSize = 19.sp) }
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
    label: String, value: String, emoji: String,
    colors: List<Color>, modifier: Modifier = Modifier, onClick: () -> Unit
) {
    Box(
        modifier = modifier.height(128.dp)
            .shadow(12.dp, ArchShape)
            .clip(ArchShape)
            .background(Brush.linearGradient(colors))
            .clickable { onClick() }
    ) {
        Box(Modifier.fillMaxSize().padding(4.dp)
            .border(1.2.dp, Gold.copy(alpha = 0.7f), ArchShape))
        Column(
            Modifier.fillMaxSize().padding(top = 20.dp, bottom = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Text(emoji, fontSize = 28.sp)
            Text(label, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
            Text(value, color = Color.White, fontSize = 19.sp, fontWeight = FontWeight.ExtraBold)
        }
    }
}

@Composable
fun GlowCard(
    title: String, subtitle: String, emoji: String,
    colors: List<Color>, modifier: Modifier = Modifier, onClick: () -> Unit
) {
    val oval = RoundedCornerShape(percent = 50)
    Box(
        modifier = modifier.height(168.dp)
            .shadow(12.dp, oval)
            .clip(oval)
            .background(Brush.linearGradient(colors))
            .clickable { onClick() }
    ) {
        Box(Modifier.fillMaxSize().padding(4.dp)
            .border(1.2.dp, Gold.copy(alpha = 0.65f), oval))
        Box(
            Modifier.fillMaxWidth().height(64.dp)
                .background(Brush.verticalGradient(
                    listOf(Color.White.copy(alpha = 0.30f), Color.Transparent)))
        )
        Column(
            Modifier.fillMaxSize().padding(horizontal = 6.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Text(emoji, fontSize = 34.sp)
            Text(title, color = Color.White, fontSize = 15.sp,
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
            Text("‹", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
        }
    }
}

// ---------- Home ----------

@Composable
fun HomeScreen(expensesTotal: Double, purchasesTotal: Double, purchasesCount: Int, upcomingTasks: Int, onOpen: (Screen) -> Unit, onShare: () -> Unit) {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState())
    ) {
        // Hero scene: robot + golden title over mosque skyline and lake
        Box(
            Modifier.fillMaxWidth().height(320.dp)
                .clip(GenericShape { size, _ ->
                    moveTo(0f, 0f); lineTo(size.width, 0f); lineTo(size.width, size.height * 0.82f)
                    quadraticBezierTo(size.width / 2f, size.height * 1.08f, 0f, size.height * 0.82f)
                    close()
                })
        ) {
            MosqueSkyline(Modifier.fillMaxWidth().height(150.dp).align(Alignment.BottomCenter))
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                RobotMascot(Modifier.size(width = 150.dp, height = 205.dp))
                Column(
                    Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        "أثير", fontFamily = RuqaaFont, fontSize = 64.sp,
                        fontWeight = FontWeight.Bold,
                        style = TextStyle(
                            brush = Brush.verticalGradient(
                                listOf(Color(0xFFFFF3C4), Gold, Color(0xFFD48806))
                            ),
                            shadow = Shadow(Gold.copy(alpha = 0.75f), Offset(0f, 0f), 22f)
                        )
                    )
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
                    Text("«معاً.. لحياة أجمل وأسرة سعيدة» ♡", color = GoldLight, fontSize = 13.5.sp,
                        fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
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
                Text("⭐", fontSize = 24.sp, modifier = Modifier.align(Alignment.CenterStart))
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
                    Row(horizontalArrangement = Arrangement.spacedBy(3.dp),
                        verticalAlignment = Alignment.CenterVertically) {
                        listOf(10, 18, 26, 18, 10).forEach { hgt ->
                            Box(Modifier.width(4.dp).height(hgt.dp).clip(RoundedCornerShape(2.dp))
                                .background(Color.White))
                        }
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
            // Summary chips row (like the web app)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                SummaryChip("المصروف", "${money(expensesTotal)} ر.ي", "👛",
                    listOf(Color(0xFF0B5D3B), Color(0xFF00A86B)), Modifier.weight(1f)) { onOpen(Screen.EXPENSES) }
                SummaryChip("المشتريات", "${money(purchasesTotal)} ر.ي", "🛍️",
                    listOf(Color(0xFFB85C00), Color(0xFFFF9100)), Modifier.weight(1f)) { onOpen(Screen.PURCHASES) }
                SummaryChip("مهام قادمة", "$upcomingTasks", "📋",
                    listOf(Color(0xFF0D3B8F), Color(0xFF2196F3)), Modifier.weight(1f)) { onOpen(Screen.SCHEDULE) }
            }
            Spacer(Modifier.height(16.dp))
            // Section cards: 4 per row, tall ovals (like the web app)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                GlowCard("تعزيز الروابط", "", "💖",
                    listOf(Color(0xFFFF8F00), Color(0xFFFFB300), OrangeGlow), Modifier.weight(1f)) { onOpen(Screen.BONDS) }
                GlowCard("تنظيم الأسرة", "", "📅",
                    listOf(Color(0xFF00A86B), Color(0xFF00C853), Color(0xFF69F0AE)), Modifier.weight(1f)) { onOpen(Screen.SCHEDULE) }
                GlowCard("محادثة ذكية", "", "🤖",
                    listOf(Color(0xFF1565C0), Color(0xFF2196F3), CyanGlow), Modifier.weight(1f)) { onOpen(Screen.CHAT) }
                GlowCard("حل مشاكل العائلة", "", "👨‍👩‍👧",
                    listOf(Color(0xFF8E24AA), Color(0xFFAB47BC), PinkGlow), Modifier.weight(1f)) { onOpen(Screen.ADVICE) }
            }
            Spacer(Modifier.height(12.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                GlowCard("مهامي العائلية", "", "📋",
                    listOf(Color(0xFF6A1B9A), Color(0xFF8E24AA), PinkGlow), Modifier.weight(1f)) { onOpen(Screen.SCHEDULE) }
                GlowCard("الترفيه العائلي", "", "🎮",
                    listOf(Color(0xFF0277BD), Color(0xFF29B6F6), CyanGlow), Modifier.weight(1f)) { onOpen(Screen.FUN) }
                GlowCard("التربية والتعليم", "", "🎓",
                    listOf(Color(0xFFEF6C00), Color(0xFFFF9100), Color(0xFFFFB300)), Modifier.weight(1f)) { onOpen(Screen.EDU) }
                GlowCard("إسلاميات", "", "🕌",
                    listOf(Color(0xFF1B7A43), Color(0xFF00A86B), TealGlow), Modifier.weight(1f)) { onOpen(Screen.ISLAM) }
            }
            Spacer(Modifier.height(16.dp))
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
                    Text("💰 مال العائلة", color = Gold, fontSize = 19.sp, fontWeight = FontWeight.ExtraBold)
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
                        Text("📩 إرسال ملخص لأبي وأمي", color = Color.White, fontWeight = FontWeight.ExtraBold)
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
            // Info panels like the reference image
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                InfoPanel("مميزات أثير 🛡️",
                    "ذكاء اصطناعي متقدم ✓\nحلول عملية ومناسبة ✓\nخصوصية وأمان تام ✓\nواجهة سهلة وجميلة ✓\nآمن دائماً ✅",
                    Modifier.weight(1f))
                InfoPanel("أقوال ملهمة ⭐",
                    "«الأسرة هي السند الحقيقي في هذه الحياة..»",
                    Modifier.weight(1f))
            }
            Spacer(Modifier.height(12.dp))
            InfoPanel("معلومات مفيدة ⭐",
                "«فضل الصبر، فيه تُحلّ المشكلات وتُبنى الأسر السعيدة.»",
                Modifier.fillMaxWidth())
            Spacer(Modifier.height(14.dp))
        }
    }
}

@Composable
fun InfoPanel(title: String, body: String, modifier: Modifier = Modifier) {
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
            Text(title, color = Gold, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
            Spacer(Modifier.height(7.dp))
            Text(body, color = Color.White, fontSize = 13.5.sp, lineHeight = 22.sp,
                fontWeight = FontWeight.Bold)
        }
    }
}

// ---------- Shared screen pieces ----------

@Composable
fun ScreenTitle(title: String) {
    Column(Modifier.padding(bottom = 14.dp)) {
        Text(title, color = Gold, fontSize = 27.sp, fontWeight = FontWeight.ExtraBold,
            style = TextStyle(shadow = Shadow(Gold.copy(alpha = 0.55f), Offset(0f, 0f), 14f)))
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
fun GlowButton(text: String, color: Color, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Button(onClick = onClick, modifier = modifier.height(52.dp),
        shape = RoundedCornerShape(18.dp),
        colors = ButtonDefaults.buttonColors(containerColor = color)) {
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
        ScreenTitle("💰 المصروف")
        Text("المجموع الكلي: ${money(expenses.sumOf { it.amount })} ريال يمني",
            color = GoldLight, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
        Spacer(Modifier.height(12.dp))
        Field(name, { name = it }, "اسم المصروف (مثال: خبز وحليب)")
        Spacer(Modifier.height(8.dp))
        Field(amount, { amount = it }, "المبلغ بالريال اليمني", numeric = true)
        Spacer(Modifier.height(8.dp))
        Field(date, { date = it }, "التاريخ")
        Spacer(Modifier.height(12.dp))
        GlowButton("➕ إضافة مصروف", Purple, Modifier.fillMaxWidth()) {
            val v = amount.toDoubleOrNull()
            if (name.isNotBlank() && v != null && v > 0) {
                expenses.add(0, Expense(System.currentTimeMillis(), name.trim(), v, date.trim()))
                onSave(expenses.toList()); name = ""; amount = ""
            }
        }
        Spacer(Modifier.height(12.dp))
        if (expenses.isEmpty()) Text("لا يوجد مصروف مسجل بعد. أضف أول مصروف فوق 👆",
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
                            Text("حذف 🗑️", color = PinkGlow, fontWeight = FontWeight.Bold)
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
        ScreenTitle("🛒 المشتريات — ماذا اشترينا")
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
        GlowButton("➕ إضافة مشتريات", BlueGlow, Modifier.fillMaxWidth()) {
            val v = price.toDoubleOrNull() ?: 0.0
            if (item.isNotBlank()) {
                purchases.add(0, Purchase(System.currentTimeMillis(), item.trim(), v, buyer, false))
                onSave(purchases.toList()); item = ""; price = ""
            }
        }
        Spacer(Modifier.height(12.dp))
        if (purchases.isEmpty()) Text("لا توجد مشتريات مسجلة بعد. اكتب ماذا اشتريتم فوق 👆",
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
                            Text("حذف 🗑️", color = PinkGlow, fontWeight = FontWeight.Bold)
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
        ScreenTitle("📅 تنظيم الأسرة — الجدول والمهام")
        Field(title, { title = it }, "المهمة أو الموعد (مثال: زيارة الجدة)")
        Spacer(Modifier.height(8.dp))
        Field(whenText, { whenText = it }, "اليوم والوقت (مثال: الجمعة 4 عصراً)")
        Spacer(Modifier.height(12.dp))
        GlowButton("➕ إضافة للجدول", Color(0xFF00897B), Modifier.fillMaxWidth()) {
            if (title.isNotBlank()) {
                tasks.add(FamilyTask(System.currentTimeMillis(), title.trim(), whenText.trim(), false))
                onSave(tasks.toList()); title = ""; whenText = ""
            }
        }
        Spacer(Modifier.height(12.dp))
        if (tasks.isEmpty()) Text("الجدول فارغ. أضف أول مهمة عائلية فوق 👆",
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
                            Text("حذف 🗑️", color = PinkGlow, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AdviceScreen() {
    InfoScreen("👨‍👩‍👧 حل مشاكل العائلة", listOf(
        "استمع أولاً 👂" to "عند الخلاف، اسمع الطرف الثاني حتى ينتهي دون مقاطعة. نصف الحل أن يشعر كل واحد أنه مسموع.",
        "تكلّم بهدوء 🕊️" to "اختر وقتاً هادئاً للكلام، وابدأ بـ«أنا أشعر» بدل «أنت دائماً». الصوت الهادئ يفتح القلوب.",
        "العدل في المال ⚖️" to "اكتبوا المصروف والمشتريات في هذا التطبيق أولاً بأول، فالوضوح يمنع سوء الفهم حول المال.",
        "لا تناموا على زعل 🌙" to "قبل النوم صالحوا بعضكم ولو بكلمة «آسف». الزعل الصغير يكبر إذا تُرك.",
        "وقت معاً 💖" to "خصصوا وقتاً يومياً للجلوس معاً بدون تلفونات، القرب اليومي يمنع المشاكل الكبيرة.",
        "ادعوا لبعضكم 🤲" to "ادعُ لأبيك وأمك في صلاتك، والدعاء يجمع القلوب ويبارك البيت."
    ))
}

@Composable
fun InfoScreen(title: String, cards: List<Pair<String, String>>) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)) {
        ScreenTitle(title)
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
        "أهلاً يا عمار 💖 أنا أثير، أخوك ومساعد عائلتك. جرّب تسجل مصروف اليوم أو مشتريات أمك، وبعدها أرسل الملخص لأبيك وأمك من الزر الأخضر في الرئيسية.",
        "نصيحة اليوم: اكتب كل مشتريات البيت أولاً بأول، وبكذا تعرف العائلة وين يروح المصروف بدون خلاف ⚖️",
        "إذا صار خلاف في البيت، تذكّر: اسمع أولاً، تكلّم بهدوء، ولا تنم على زعل 🕊️",
        "رتّب جدول عائلتك في قسم «تنظيم الأسرة» عشان ما تنسوا المواعيد والمهام 📅"
    )
    var index by remember { mutableStateOf(0) }
    Column(Modifier.fillMaxSize().padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        ScreenTitle("🤖 محادثة ذكية مع أثير")
        RobotMascot(Modifier.size(width = 165.dp, height = 225.dp))
        Spacer(Modifier.height(14.dp))
        ItemCard {
            Text(replies[index % replies.size], color = Color.White, fontSize = 16.sp,
                lineHeight = 26.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(14.dp))
        GlowButton("💬 قل لي شيئاً آخر يا أثير", Purple, Modifier.fillMaxWidth()) { index++ }
    }
}

@Composable
fun StatsScreen(expenses: List<Expense>, purchases: List<Purchase>, tasks: List<FamilyTask>) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)) {
        ScreenTitle("📊 إحصائيات العائلة")
        InfoPanel("💰 المصروف",
            "المجموع الكلي: ${money(expenses.sumOf { it.amount })} ريال يمني\nعدد مرات المصروف: ${expenses.size}",
            Modifier.fillMaxWidth())
        Spacer(Modifier.height(12.dp))
        InfoPanel("🛒 المشتريات",
            "عدد المشتريات: ${purchases.size}\nمجموع أسعارها: ${money(purchases.sumOf { it.price })} ريال يمني\nاشترتها أمي: ${purchases.count { it.buyer == "أمي" }} • أبي: ${purchases.count { it.buyer == "أبي" }} • عمار: ${purchases.count { it.buyer == "عمار" }}",
            Modifier.fillMaxWidth())
        Spacer(Modifier.height(12.dp))
        InfoPanel("📋 المهام",
            "مهام الجدول: ${tasks.size}\nأُنجزت: ${tasks.count { it.done }} • باقية: ${tasks.count { !it.done }}",
            Modifier.fillMaxWidth())
    }
}

@Composable
fun MoreScreen(onOpen: (Screen) -> Unit, onShare: () -> Unit) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)) {
        ScreenTitle("▦ المزيد")
        val rows = listOf(
            "💰 المصروف" to Screen.EXPENSES,
            "🛒 المشتريات" to Screen.PURCHASES,
            "📅 الجدول والمهام" to Screen.SCHEDULE,
            "👨‍👩‍👧 حل مشاكل العائلة" to Screen.ADVICE,
            "💖 تعزيز الروابط" to Screen.BONDS,
            "🎮 الترفيه العائلي" to Screen.FUN,
            "🎓 التربية والتعليم" to Screen.EDU,
            "🕌 إسلاميات" to Screen.ISLAM
        )
        rows.forEach { (label, scr) ->
            ItemCard {
                Text(label, color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.fillMaxWidth().clickable { onOpen(scr) }.padding(vertical = 5.dp))
            }
        }
        Spacer(Modifier.height(12.dp))
        GlowButton("📩 إرسال ملخص لأبي وأمي", Color(0xFF2E7D32), Modifier.fillMaxWidth()) { onShare() }
    }
}

@Composable
fun AccountScreen(expenses: List<Expense>, purchases: List<Purchase>, tasks: List<FamilyTask>) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally) {
        ScreenTitle("👤 حسابي")
        RobotMascot(Modifier.size(width = 150.dp, height = 205.dp))
        Spacer(Modifier.height(10.dp))
        Text("عمار", color = Color.White, fontSize = 25.sp, fontWeight = FontWeight.ExtraBold)
        Text("صاحب تطبيق أثير — المساعد الذكي للعائلة", color = GoldLight, fontSize = 14.sp,
            fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(16.dp))
        InfoPanel("بياناتك محفوظة في تلفونك 🔒",
            "المصروف المسجل: ${expenses.size}\nالمشتريات المسجلة: ${purchases.size}\nمهام الجدول: ${tasks.size}\nكل بياناتك تبقى داخل تلفونك ولا تخرج إلا إذا أرسلت الملخص بنفسك.",
            Modifier.fillMaxWidth())
    }
}
