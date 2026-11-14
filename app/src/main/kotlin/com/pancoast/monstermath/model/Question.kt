package com.pancoast.monstermath.model

enum class Subject(val title: String, val icon: String) {
    ADDITION("Addition", "➕"),
    SUBTRACTION("Subtraction", "➖"),
    MULTIPLICATION("Multiplication", "✖️"),
    PHONICS("Phonics & Words", "🔤")
}

data class Question(
    val id: String,
    val subject: Subject,
    val prompt: String,
    val visualAid: String? = null,
    val choices: List<String>,
    val correctIndex: Int,
    val funFact: String = ""
)
