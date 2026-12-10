package com.ammar.lessonsummarizer

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val store = LessonStore(this)
        setContent {
            MaterialTheme {
                // الواجهة عربية من اليمين إلى اليسار.
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    LessonSummarizerScreen(store)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LessonSummarizerScreen(store: LessonStore) {
    var title by remember { mutableStateOf("") }
    var subject by remember { mutableStateOf("") }
    var lessonText by remember { mutableStateOf("") }
    var result by remember { mutableStateOf<SummaryResult?>(null) }
    var message by remember { mutableStateOf("") }
    var savedLessons by remember { mutableStateOf(store.loadAll()) }
    var expandedId by remember { mutableStateOf<String?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("تلخيص الدروس المدرسية") })
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text(
                    "الصق نص الدرس، وسألخّصه لك في ثوانٍ.",
                    style = MaterialTheme.typography.bodyLarge
                )
            }

            item {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("عنوان الدرس") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
            }

            item {
                OutlinedTextField(
                    value = subject,
                    onValueChange = { subject = it },
                    label = { Text("المادة (اختياري)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
            }

            item {
                OutlinedTextField(
                    value = lessonText,
                    onValueChange = { lessonText = it },
                    label = { Text("نص الدرس") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp),
                    minLines = 8
                )
            }

            item {
                if (message.isNotEmpty()) {
                    Text(message, color = MaterialTheme.colorScheme.error)
                }
                Button(
                    onClick = {
                        if (lessonText.trim().length < 50) {
                            message = "الصق نص الدرس أولاً (50 حرفًا على الأقل)."
                            result = null
                        } else {
                            message = ""
                            result = Summarizer.summarize(lessonText)
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("لخّص الدرس")
                }
            }

            result?.let { summary ->
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer
                        )
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("الملخص", fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(8.dp))
                            Text(summary.summary)

                            if (summary.keyPoints.isNotEmpty()) {
                                Spacer(Modifier.height(12.dp))
                                Text("النقاط الرئيسية", fontWeight = FontWeight.Bold)
                                for (point in summary.keyPoints) {
                                    Text("• $point")
                                }
                            }

                            if (summary.terms.isNotEmpty()) {
                                Spacer(Modifier.height(12.dp))
                                Text("المصطلحات المهمة", fontWeight = FontWeight.Bold)
                                Text(summary.terms.joinToString("، "))
                            }

                            Spacer(Modifier.height(12.dp))
                            Button(
                                onClick = {
                                    val lesson = Lesson(
                                        title = title.trim().ifEmpty { "درس بدون عنوان" },
                                        subject = subject.trim(),
                                        text = lessonText,
                                        summary = summary.summary,
                                        keyPoints = summary.keyPoints,
                                        terms = summary.terms
                                    )
                                    store.save(lesson)
                                    savedLessons = store.loadAll()
                                    message = "تم حفظ الدرس."
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("حفظ الدرس")
                            }
                        }
                    }
                }
            }

            item {
                Text(
                    "دروسي المحفوظة (${savedLessons.size})",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            if (savedLessons.isEmpty()) {
                item {
                    Text("لا توجد دروس محفوظة بعد. لخّص أول درس واحفظه.")
                }
            }

            items(savedLessons, key = { it.id }) { lesson ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(lesson.title, fontWeight = FontWeight.Bold)
                        if (lesson.subject.isNotBlank()) {
                            Text("المادة: ${lesson.subject}")
                        }
                        val date = SimpleDateFormat("dd/MM/yyyy", Locale("ar"))
                            .format(Date(lesson.createdAt))
                        Text(date, style = MaterialTheme.typography.bodySmall)

                        if (expandedId == lesson.id) {
                            Spacer(Modifier.height(8.dp))
                            Text("الملخص", fontWeight = FontWeight.Bold)
                            Text(lesson.summary)
                            Spacer(Modifier.height(8.dp))
                            Text("النص الأصلي", fontWeight = FontWeight.Bold)
                            Text(lesson.text)
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            TextButton(onClick = {
                                expandedId = if (expandedId == lesson.id) null else lesson.id
                            }) {
                                Text(if (expandedId == lesson.id) "إخفاء" else "عرض")
                            }
                            OutlinedButton(onClick = {
                                store.delete(lesson.id)
                                savedLessons = store.loadAll()
                            }) {
                                Text("حذف")
                            }
                        }
                    }
                }
            }
        }
    }
}
