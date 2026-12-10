package com.ammar.lessonsummarizer

/**
 * تلخيص محلي بالكامل، بدون أي مفتاح API خارجي.
 * يقسّم النص إلى جمل، ويقيّم كل جملة بتكرار كلماتها المهمة،
 * ثم يختار أفضل الجمل للملخص والنقاط الرئيسية،
 * ويستخرج أكثر الكلمات تكرارًا كمصطلحات مهمة.
 */
data class SummaryResult(
    val summary: String,
    val keyPoints: List<String>,
    val terms: List<String>
)

object Summarizer {

    private val stopwords = setOf(
        "من", "إلى", "إلي", "على", "في", "عن", "مع", "بعد", "قبل", "عند", "بين", "دون",
        "هذا", "هذه", "ذلك", "تلك", "هو", "هي", "هم", "هن", "نحن", "أنتم", "أنت", "أنا",
        "كان", "كانت", "يكون", "تكون", "يتم", "تم", "قد", "لقد", "ما", "ماذا", "كيف",
        "التي", "الذي", "الذين", "اللاتي", "ثم", "أو", "و", "ف", "ل", "ب", "ك",
        "إن", "أن", "لكن", "لأن", "كما", "عندما", "حيث", "غير", "كل", "بعض", "أي",
        "يوجد", "توجد", "هناك", "أيضا", "أيضًا", "جدا", "جدًا", "فقط", "نحو", "حول",
        "خلال", "أثناء", "بعدها", "قبلها", "منها", "فيها", "عليها", "إليها", "بها"
    )

    fun summarize(text: String): SummaryResult {
        val sentences = splitSentences(text)
        if (sentences.isEmpty()) {
            return SummaryResult(summary = "", keyPoints = emptyList(), terms = emptyList())
        }

        val frequencies = wordFrequencies(text)
        val scored = sentences.map { sentence ->
            val words = tokenize(sentence)
            val score = words.sumOf { frequencies[it] ?: 0 } /
                kotlin.math.sqrt(words.size.coerceAtLeast(1).toDouble())
            sentence to score
        }.sortedByDescending { it.second }

        // الملخص: أفضل 4 جمل مرتبة بترتيبها الأصلي في النص.
        val summarySentences = scored.take(4)
            .sortedBy { sentences.indexOf(it.first) }
            .map { it.first }
        val summary = summarySentences.joinToString(" ")

        // النقاط الرئيسية: أفضل 5 جمل.
        val keyPoints = scored.take(5)
            .sortedBy { sentences.indexOf(it.first) }
            .map { it.first }

        // المصطلحات المهمة: أكثر 10 كلمات تكرارًا (أطول من حرفين، وليست من كلمات الإيقاف).
        val terms = frequencies.entries
            .sortedByDescending { it.value }
            .take(10)
            .map { it.key }

        return SummaryResult(summary = summary, keyPoints = keyPoints, terms = terms)
    }

    private fun splitSentences(text: String): List<String> {
        return text
            .split(Regex("[.!؟\\n]+"))
            .map { it.trim().replace(Regex("\\s+"), " ") }
            .filter { it.length >= 10 }
    }

    private fun tokenize(sentence: String): List<String> {
        return sentence
            .replace(Regex("[^\\p{L}\\p{N} ]"), " ")
            .split(Regex("\\s+"))
            .map { it.trim() }
            .filter { it.length > 2 && it !in stopwords }
    }

    private fun wordFrequencies(text: String): Map<String, Int> {
        val counts = mutableMapOf<String, Int>()
        for (word in tokenize(text)) {
            counts[word] = (counts[word] ?: 0) + 1
        }
        return counts
    }
}
