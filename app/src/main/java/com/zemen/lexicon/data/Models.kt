package com.zemen.lexicon.data

data class Example(
    val am: String,
    val en: String,
)

data class Sense(
    val en: String,
    val pos: String,
    val labels: List<String>,
    val gloss: String,
    val examples: List<Example>,
    val source: String,
    /** Language code ("ti", "om") to translated text. */
    val translations: Map<String, String> = emptyMap(),
)

data class Entry(
    val id: String,
    val am: String,
    val tr: String,
    val ipa: String,
    val category: String,
    val frequency: Int,
    val featured: Boolean,
    val curated: Boolean,
    val labels: List<String>,
    val senses: List<Sense>,
    val note: String,
    val variants: List<String>,
    val forms: List<String>,
    val idioms: List<String>,
    val derived: List<String>,
    val seeAlso: List<String>,
    val sources: List<String>,
    val etymology: String,
) {
    val primary: Sense? get() = senses.firstOrNull()
    val english: String get() = primary?.en ?: ""
    val pos: String get() = primary?.pos ?: ""
    val hasExamples: Boolean get() = senses.any { it.examples.isNotEmpty() }
}

data class QuizQuestion(
    val entry: Entry,
    val options: List<String>,
    val correct: Int,
)

data class CategoryInfo(
    val key: String,
    val title: String,
    val subtitle: String,
    val amharic: String,
    val count: Int,
)
