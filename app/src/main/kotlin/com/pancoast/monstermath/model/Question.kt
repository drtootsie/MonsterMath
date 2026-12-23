package com.pancoast.monstermath.model

enum class Subject(val title: String, val icon: String) {
    ADDITION("Addition", "➕"),
    SUBTRACTION("Subtraction", "➖"),
    MULTIPLICATION("Multiplication", "✖️"),
    PHONICS("Counting & Numbers", "🔢")
}

data class Question(
    val id: String,
    val subject: Subject,
    val prompt: String,
    val visualAid: String? = null,
    val choices: List<String>,
    val correctIndex: Int,
    val funFact: String = "",
    val spokenPrompt: String = "",
    val countItems: List<String> = emptyList(),
    val equationLeft: Int? = null,
    val equationOperator: String? = null,
    val equationRight: Int? = null
)
