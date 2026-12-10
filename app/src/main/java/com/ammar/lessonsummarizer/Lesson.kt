package com.ammar.lessonsummarizer

import java.util.UUID

data class Lesson(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val subject: String,
    val text: String,
    val summary: String,
    val keyPoints: List<String>,
    val terms: List<String>,
    val createdAt: Long = System.currentTimeMillis()
)
