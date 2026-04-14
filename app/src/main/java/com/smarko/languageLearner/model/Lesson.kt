package com.smarko.languageLearner.model

data class Lesson(
    val id: String = "",
    val title: String = "",
    val order: Long = 0,
    val grammar: Grammar = Grammar(),
    val flashcards: List<Flashcard> = emptyList(),
    val tests: List<TestQuestion> = emptyList()
)

data class Grammar(
    val title: String = "",
    val explanation: String = ""
)

data class Flashcard(
    val word: String = "",
    val translation: String = ""
)

data class TestQuestion(
    val type: String = "",
    val question: String = "",
    val correctAnswer: String = "",
    val options: List<String> = emptyList(),
    val audioText: String = "",
    val matchPairs: List<MatchPair> = emptyList()
)

data class MatchPair(
    val word: String = "",
    val translation: String = ""
)