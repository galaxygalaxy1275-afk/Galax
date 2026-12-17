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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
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

val NavyDeep = Color(0xFF070B24)
val NavyMid = Color(0xFF101A4A)
val Gold = Color(0xFFFFC94D)
val GoldLight = Color(0xFFFFE3A3)
val Purple = Color(0xFF7B2FF7)
val BlueGlow = Color(0xFF2196F3)
val PinkGlow = Color(0xFFFF4DA6)
val GreenGlow = Color(0xFF00C853)
val OrangeGlow = Color(0xFFFF9100)
val TealGlow = Color(0xFF00BFA5)
val CardBorder = Color(0xFF3D5AFE)

enum class Screen { HOME, EXPENSES, PURCHASES, SCHEDULE, ADVICE, CHAT, STATS, MORE, ACCOUNT, BONDS, FUN, EDU, ISLAM }

// Clear, bold Arabic font matching the web app's Cairo look, using the
// system sans-serif family (no binary font files). Interface unchanged.
val FamilyTypography = Typography(
    displayLarge = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.ExtraBold, fontSize = 54.sp),
    headlineLarge = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.ExtraBold, fontSize = 26.sp),
    headlineMedium = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.ExtraBold, fontSize = 22.sp),
    titleLarge = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.ExtraBold, fontSize = 19.sp),
    titleMedium = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Bold, fontSize = 17.sp),
    bodyLarge = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Bold, fontSize = 17.sp, lineHeight = 26.sp),
    bodyMedium = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Bold, fontSize = 15.sp, lineHeight = 23.sp),
    bodySmall = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Bold, fontSize = 13.sp, lineHeight = 20.sp),
    labelLarge = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp),
    labelMedium = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Bold, fontSize = 13.sp),
    labelSmall = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Bold, fontSize = 12.sp)
)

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

@Composable
fun StarryBackground(modifier: Modifier = Modifier) {
    val stars = remember {
        val rnd = Random(42)
        List(140) { Triple(rnd.nextFloat(), rnd.nextFloat(), rnd.nextFloat()) }
    }
    Canvas(modifier = modifier.background(
        Brush.verticalGradient(listOf(Color(0xFF05081F), Color(0xFF0B1440), Color(0xFF16206B)))
    )) {
        // moon glow
        drawCircle(Color(0xFF8FA8FF).copy(alpha = 0.25f), radius = size.minDimension * 0.16f,
            center = Offset(size.width * 0.22f, size.height * 0.07f))
        drawCircle(Color(0xFFDCE6FF).copy(alpha = 0.9f), radius = size.minDimension * 0.075f,
            center = Offset(size.width * 0.22f, size.height * 0.07f))
        drawCircle(Color(0xFF0B1440).copy(alpha = 0.55f), radius = size.minDimension * 0.065f,
            center = Offset(size.width * 0.25f, size.height * 0.06f))
        stars.forEach { (x, y, s) ->
            val tw = 0.35f + 0.65f * ((sin(s * 40f) + 1f) / 2f)
            drawCircle(Color.White.copy(alpha = tw), radius = 1f + s * 2.2f,
                center = Offset(x * size.width, y * size.height))
        }
    }
}

@Composable
fun RobotMascot(modifier: Modifier = Modifier) {
    // Cute white robot with letter A, drawn with Compose shapes
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            // antenna
            Box(Modifier.size(10.dp).clip(CircleShape).background(Gold))
            Box(Modifier.width(4.dp).height(12.dp).background(Color(0xFFB0BEC5)))
            // head
            Box(
                Modifier.size(width = 92.dp, height = 72.dp)
                    .clip(RoundedCornerShape(34.dp))
                    .background(Brush.verticalGradient(listOf(Color.White, Color(0xFFCFD8FF))))
                    .border(2.dp, BlueGlow, RoundedCornerShape(34.dp)),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    Modifier.size(width = 72.dp, height = 48.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(Color(0xFF0A1030)),
                    contentAlignment = Alignment.Center
                ) {
                    Text("◠ ◠", color = Color(0xFF7DE8FF), fontSize = 26.sp, fontWeight = FontWeight.Bold)
                }
            }
            Spacer(Modifier.height(4.dp))
            // body with A
            Box(
                Modifier.size(width = 64.dp, height = 52.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(Brush.verticalGradient(listOf(Color.White, Color(0xFFB9C6FF))))
                    .border(2.dp, Purple, RoundedCornerShape(20.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text("A", color = Color(0xFF1565C0), fontSize = 30.sp, fontWeight = FontWeight.ExtraBold)
            }
        }
    }
}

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
                        purchasesCount = purchases.size,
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

@Composable
fun BottomNav(current: Screen, onSelect: (Screen) -> Unit) {
    val items = listOf(
        Triple(Screen.MORE, "المزيد", "▦"),
        Triple(Screen.PURCHASES, "السجل", "🕘"),
        Triple(Screen.HOME, "الرئيسية", "🏠"),
        Triple(Screen.STATS, "إحصائيات", "📊"),
        Triple(Screen.ACCOUNT, "حسابي", "👤")
    )
    Row(
        Modifier.fillMaxWidth()
            .background(Brush.horizontalGradient(listOf(Color(0xFF1A0B3D), Color(0xFF0B1440), Color(0xFF1A0B3D))))
            .border(1.dp, CardBorder)
            .padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        items.forEach { (scr, label, icon) ->
            val selected = current == scr
            val isHome = scr == Screen.HOME
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .clip(RoundedCornerShape(if (isHome) 22.dp else 14.dp))
                    .background(
                        if (isHome) Brush.verticalGradient(listOf(Purple, PinkGlow))
                        else if (selected) Brush.verticalGradient(listOf(Color(0xFF283593), Color(0xFF283593)))
                        else Brush.verticalGradient(listOf(Color.Transparent, Color.Transparent))
                    )
                    .clickable { onSelect(scr) }
                    .padding(horizontal = if (isHome) 20.dp else 10.dp, vertical = 6.dp)
            ) {
                Text(icon, fontSize = if (isHome) 24.sp else 19.sp)
                Text(label, color = if (selected || isHome) Color.White else Color(0xFFB0BEC5),
                    fontSize = 12.sp, fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal)
            }
        }
    }
}

@Composable
fun GlowCard(
    title: String, subtitle: String, emoji: String,
    colors: List<Color>, modifier: Modifier = Modifier, onClick: () -> Unit
) {
    Card(
        modifier = modifier.height(118.dp).clickable { onClick() },
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent)
    ) {
        Box(
            Modifier.fillMaxSize()
                .background(Brush.linearGradient(colors))
                .border(1.5.dp, Color.White.copy(alpha = 0.35f), RoundedCornerShape(22.dp))
                .padding(12.dp)
        ) {
            Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween) {
                Text(emoji, fontSize = 34.sp)
                Column {
                    Text(title, color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.ExtraBold)
                    Text(subtitle, color = Color.White.copy(alpha = 0.85f), fontSize = 11.sp)
                }
            }
            Text("‹", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold,
                modifier = Modifier.align(Alignment.BottomStart)
                    .clip(CircleShape).background(Color.White.copy(alpha = 0.25f))
                    .padding(horizontal = 9.dp, vertical = 1.dp))
        }
    }
}

@Composable
fun HomeScreen(expensesTotal: Double, purchasesCount: Int, onOpen: (Screen) -> Unit, onShare: () -> Unit) {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(14.dp)
    ) {
        // Header: robot + title
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            RobotMascot(Modifier.size(width = 110.dp, height = 150.dp))
            Spacer(Modifier.width(6.dp))
            Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                Text("أثير", color = Gold, fontSize = 54.sp, fontWeight = FontWeight.ExtraBold)
                Text("المساعد الذكي للعائلة", color = Color.White, fontSize = 19.sp,
                    fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                Text("«معاً.. لحياة أجمل وأسرة سعيدة» ♡", color = GoldLight, fontSize = 13.sp,
                    textAlign = TextAlign.Center)
                Spacer(Modifier.height(6.dp))
                Text("🕌 🌙", fontSize = 18.sp)
            }
        }
        Spacer(Modifier.height(10.dp))
        // Greeting bar
        Box(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(26.dp))
                .background(Brush.horizontalGradient(listOf(Color(0xFF1A237E), Purple, Color(0xFF1A237E))))
                .border(1.5.dp, Gold.copy(alpha = 0.7f), RoundedCornerShape(26.dp))
                .padding(vertical = 12.dp, horizontal = 16.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("⭐ مرحباً بك يا عمار", color = Color.White, fontSize = 20.sp,
                    fontWeight = FontWeight.ExtraBold)
                Text("«كيف يمكنني مساعدتك اليوم؟»", color = GoldLight, fontSize = 14.sp)
            }
        }
        Spacer(Modifier.height(14.dp))
        // Cards grid 2x4 (RTL order like the image)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            GlowCard("تعزيز الروابط", "أنشطة وتقارب أسري", "💖",
                listOf(Color(0xFFB8860B), OrangeGlow), Modifier.weight(1f)) { onOpen(Screen.BONDS) }
            GlowCard("تنظيم الأسرة", "مواعيد ومهام عائلية", "📅",
                listOf(Color(0xFF00695C), GreenGlow), Modifier.weight(1f)) { onOpen(Screen.SCHEDULE) }
        }
        Spacer(Modifier.height(10.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            GlowCard("محادثة ذكية", "مع أثير بالصوت والنص", "🤖",
                listOf(Color(0xFF0D47A1), BlueGlow), Modifier.weight(1f)) { onOpen(Screen.CHAT) }
            GlowCard("حل مشاكل العائلة", "مستشار ذكي لحل الخلافات", "👨‍👩‍👧",
                listOf(Color(0xFF4A148C), Purple), Modifier.weight(1f)) { onOpen(Screen.ADVICE) }
        }
        Spacer(Modifier.height(10.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            GlowCard("مهامي العائلية", "قائمة المهام والتذكيرات", "📋",
                listOf(Color(0xFF6A1B9A), PinkGlow), Modifier.weight(1f)) { onOpen(Screen.SCHEDULE) }
            GlowCard("الترفيه العائلي", "ألعاب وأسئلة ممتعة", "🎮",
                listOf(Color(0xFF01579B), Color(0xFF29B6F6)), Modifier.weight(1f)) { onOpen(Screen.FUN) }
        }
        Spacer(Modifier.height(10.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            GlowCard("التربية والتعليم", "نصائح تربوية للأبناء", "🎓",
                listOf(Color(0xFFE65100), OrangeGlow), Modifier.weight(1f)) { onOpen(Screen.EDU) }
            GlowCard("إسلاميات", "القرآن والأذكار والنصائح", "🕋",
                listOf(Color(0xFF1B5E20), TealGlow), Modifier.weight(1f)) { onOpen(Screen.ISLAM) }
        }
        Spacer(Modifier.height(14.dp))
        // Money quick panel
        Card(
            Modifier.fillMaxWidth(), shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xCC101A4A))
        ) {
            Column(Modifier.padding(16.dp)) {
                Text("💰 مال العائلة", color = Gold, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
                Spacer(Modifier.height(6.dp))
                Text("مجموع المصروف المسجل: ${money(expensesTotal)} ريال يمني", color = Color.White)
                Text("عدد المشتريات المسجلة: $purchasesCount", color = Color.White)
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = { onOpen(Screen.EXPENSES) }, modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = Purple)) {
                        Text("المصروف", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                    Button(onClick = { onOpen(Screen.PURCHASES) }, modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = BlueGlow)) {
                        Text("المشتريات", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
                Spacer(Modifier.height(8.dp))
                Button(onClick = onShare, modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32))) {
                    Text("📩 إرسال ملخص لأبي وأمي", color = Color.White, fontWeight = FontWeight.ExtraBold)
                }
            }
        }
        Spacer(Modifier.height(14.dp))
        // Info panels like the image
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            InfoPanel("مميزات أثير 🛡️",
                "ذكاء اصطناعي متقدم ✓\nحلول عملية ومناسبة ✓\nخصوصية وأمان تام ✓\nواجهة سهلة وجميلة ✓",
                Modifier.weight(1f))
            InfoPanel("أقوال ملهمة ⭐",
                "«الأسرة هي السند الحقيقي في هذه الحياة..»",
                Modifier.weight(1f))
        }
        Spacer(Modifier.height(10.dp))
        InfoPanel("معلومات مفيدة ⭐",
            "«فضل الصبر، فيه تُحلّ المشكلات وتُبنى الأسر السعيدة.»",
            Modifier.fillMaxWidth())
        Spacer(Modifier.height(10.dp))
    }
}

@Composable
fun InfoPanel(title: String, body: String, modifier: Modifier = Modifier) {
    Card(modifier, shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xCC101A4A))) {
        Column(Modifier.border(1.dp, CardBorder, RoundedCornerShape(20.dp)).padding(14.dp)) {
            Text(title, color = Gold, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
            Spacer(Modifier.height(6.dp))
            Text(body, color = Color.White, fontSize = 13.sp, lineHeight = 20.sp)
        }
    }
}

@Composable
fun ScreenTitle(title: String) {
    Text(title, color = Gold, fontSize = 26.sp, fontWeight = FontWeight.ExtraBold,
        modifier = Modifier.padding(bottom = 12.dp))
}

@Composable
fun Field(value: String, onChange: (String) -> Unit, label: String, numeric: Boolean = false) {
    OutlinedTextField(
        value = value, onValueChange = onChange, label = { Text(label) },
        singleLine = true, modifier = Modifier.fillMaxWidth(),
        keyboardOptions = KeyboardOptions(keyboardType = if (numeric) KeyboardType.Number else KeyboardType.Text),
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = Color.White, unfocusedTextColor = Color.White,
            focusedLabelColor = Gold, unfocusedLabelColor = Color(0xFFB0BEC5),
            focusedBorderColor = Gold, unfocusedBorderColor = CardBorder,
            cursorColor = Gold
        )
    )
}

@Composable
fun ItemCard(content: @Composable () -> Unit) {
    Card(Modifier.fillMaxWidth().padding(vertical = 4.dp), shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xCC16206B))) {
        Box(Modifier.border(1.dp, CardBorder, RoundedCornerShape(16.dp)).padding(12.dp)) { content() }
    }
}

@Composable
fun ExpensesScreen(expenses: SnapshotStateList<Expense>, onSave: (List<Expense>) -> Unit) {
    var name by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf("") }
    var date by remember { mutableStateOf(today()) }
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        ScreenTitle("💰 المصروف")
        Text("المجموع الكلي: ${money(expenses.sumOf { it.amount })} ريال يمني",
            color = GoldLight, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(12.dp))
        Field(name, { name = it }, "اسم المصروف (مثال: خبز وحليب)")
        Spacer(Modifier.height(8.dp))
        Field(amount, { amount = it }, "المبلغ بالريال اليمني", numeric = true)
        Spacer(Modifier.height(8.dp))
        Field(date, { date = it }, "التاريخ")
        Spacer(Modifier.height(10.dp))
        Button(
            onClick = {
                val v = amount.toDoubleOrNull()
                if (name.isNotBlank() && v != null && v > 0) {
                    expenses.add(0, Expense(System.currentTimeMillis(), name.trim(), v, date.trim()))
                    onSave(expenses.toList()); name = ""; amount = ""
                }
            },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = Purple)
        ) { Text("➕ إضافة مصروف", color = Color.White, fontWeight = FontWeight.ExtraBold) }
        Spacer(Modifier.height(12.dp))
        if (expenses.isEmpty()) Text("لا يوجد مصروف مسجل بعد. أضف أول مصروف فوق 👆", color = Color.White)
        LazyColumn(Modifier.weight(1f)) {
            items(expenses, key = { it.id }) { e ->
                ItemCard {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(e.name, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            Text("${money(e.amount)} ريال • ${e.date}", color = GoldLight, fontSize = 13.sp)
                        }
                        TextButton(onClick = { expenses.remove(e); onSave(expenses.toList()) }) {
                            Text("حذف 🗑️", color = PinkGlow)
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
        Text("من اشتراها؟", color = Color.White, fontWeight = FontWeight.Bold)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(vertical = 6.dp)) {
            listOf("أمي", "أبي", "عمار").forEach { b ->
                Button(
                    onClick = { buyer = b },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (buyer == b) PinkGlow else Color(0xFF283593))
                ) { Text(b, color = Color.White, fontWeight = FontWeight.Bold) }
            }
        }
        Button(
            onClick = {
                val v = price.toDoubleOrNull() ?: 0.0
                if (item.isNotBlank()) {
                    purchases.add(0, Purchase(System.currentTimeMillis(), item.trim(), v, buyer, false))
                    onSave(purchases.toList()); item = ""; price = ""
                }
            },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = BlueGlow)
        ) { Text("➕ إضافة مشتريات", color = Color.White, fontWeight = FontWeight.ExtraBold) }
        Spacer(Modifier.height(12.dp))
        if (purchases.isEmpty()) Text("لا توجد مشتريات مسجلة بعد. اكتب ماذا اشتريتم فوق 👆", color = Color.White)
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
                            Text(p.item, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            Text("${money(p.price)} ريال • اشتراه: ${p.buyer}" +
                                if (p.done) " • تم ✓" else "",
                                color = GoldLight, fontSize = 13.sp)
                        }
                        TextButton(onClick = { purchases.remove(p); onSave(purchases.toList()) }) {
                            Text("حذف 🗑️", color = PinkGlow)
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
        Spacer(Modifier.height(10.dp))
        Button(
            onClick = {
                if (title.isNotBlank()) {
                    tasks.add(FamilyTask(System.currentTimeMillis(), title.trim(), whenText.trim(), false))
                    onSave(tasks.toList()); title = ""; whenText = ""
                }
            },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00695C))
        ) { Text("➕ إضافة للجدول", color = Color.White, fontWeight = FontWeight.ExtraBold) }
        Spacer(Modifier.height(12.dp))
        if (tasks.isEmpty()) Text("الجدول فارغ. أضف أول مهمة عائلية فوق 👆", color = Color.White)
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
                            Text(t.title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            if (t.whenText.isNotBlank())
                                Text(t.whenText, color = GoldLight, fontSize = 13.sp)
                        }
                        TextButton(onClick = { tasks.remove(t); onSave(tasks.toList()) }) {
                            Text("حذف 🗑️", color = PinkGlow)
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
                    Text(body, color = Color.White, fontSize = 15.sp, lineHeight = 23.sp)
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
        RobotMascot(Modifier.size(width = 120.dp, height = 165.dp))
        Spacer(Modifier.height(14.dp))
        ItemCard {
            Text(replies[index % replies.size], color = Color.White, fontSize = 16.sp, lineHeight = 25.sp)
        }
        Spacer(Modifier.height(14.dp))
        Button(onClick = { index++ }, modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = Purple)) {
            Text("💬 قل لي شيئاً آخر يا أثير", color = Color.White, fontWeight = FontWeight.ExtraBold)
        }
    }
}

@Composable
fun StatsScreen(expenses: List<Expense>, purchases: List<Purchase>, tasks: List<FamilyTask>) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)) {
        ScreenTitle("📊 إحصائيات العائلة")
        InfoPanel("💰 المصروف",
            "المجموع الكلي: ${money(expenses.sumOf { it.amount })} ريال يمني\nعدد مرات المصروف: ${expenses.size}",
            Modifier.fillMaxWidth())
        Spacer(Modifier.height(10.dp))
        InfoPanel("🛒 المشتريات",
            "عدد المشتريات: ${purchases.size}\nمجموع أسعارها: ${money(purchases.sumOf { it.price })} ريال يمني\nاشترتها أمي: ${purchases.count { it.buyer == "أمي" }} • أبي: ${purchases.count { it.buyer == "أبي" }} • عمار: ${purchases.count { it.buyer == "عمار" }}",
            Modifier.fillMaxWidth())
        Spacer(Modifier.height(10.dp))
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
                Text(label, color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Bold,
                    modifier = Modifier.fillMaxWidth().clickable { onOpen(scr) }.padding(vertical = 4.dp))
            }
        }
        Spacer(Modifier.height(10.dp))
        Button(onClick = onShare, modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32))) {
            Text("📩 إرسال ملخص لأبي وأمي", color = Color.White, fontWeight = FontWeight.ExtraBold)
        }
    }
}

@Composable
fun AccountScreen(expenses: List<Expense>, purchases: List<Purchase>, tasks: List<FamilyTask>) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally) {
        ScreenTitle("👤 حسابي")
        RobotMascot(Modifier.size(width = 110.dp, height = 150.dp))
        Spacer(Modifier.height(10.dp))
        Text("عمار", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold)
        Text("صاحب تطبيق أثير — المساعد الذكي للعائلة", color = GoldLight, fontSize = 14.sp)
        Spacer(Modifier.height(16.dp))
        InfoPanel("بياناتك محفوظة في تلفونك 🔒",
            "المصروف المسجل: ${expenses.size}\nالمشتريات المسجلة: ${purchases.size}\nمهام الجدول: ${tasks.size}\nكل بياناتك تبقى داخل تلفونك ولا تخرج إلا إذا أرسلت الملخص بنفسك.",
            Modifier.fillMaxWidth())
    }
}
