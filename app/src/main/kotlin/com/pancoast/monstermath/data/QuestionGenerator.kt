package com.pancoast.monstermath.data

import com.pancoast.monstermath.model.CharacterTheme
import com.pancoast.monstermath.model.Question
import com.pancoast.monstermath.model.Subject
import java.util.UUID
import kotlin.random.Random

object QuestionGenerator {

    fun generateQuestion(
        allowedSubjects: Set<Subject>,
        theme: CharacterTheme = CharacterTheme.DOG_MAN,
        maxLimit: Int = 5,
        allowWordProblems: Boolean = false
    ): Question {
        val available = if (allowedSubjects.isEmpty()) setOf(Subject.ADDITION) else allowedSubjects
        val subject = available.random()

        return when (subject) {
            Subject.ADDITION -> generateAddition(theme, maxLimit)
            Subject.SUBTRACTION -> generateSubtraction(theme, maxLimit)
            Subject.PHONICS -> generateCounting(theme, maxLimit)
            Subject.MULTIPLICATION -> {
                // If multiplication is somehow enabled for 4yo, gracefully fall back to simple doubles
                generateDoubles(theme)
            }
        }
    }

    private fun getThemeEmoji(theme: CharacterTheme): String {
        return when (theme) {
            CharacterTheme.DOG_MAN -> listOf("🦴", "🐾", "⚡", "⭐").random()
            CharacterTheme.NUMBERBLOCKS -> listOf("🟥", "🟧", "🟨", "🟩", "🟦").random()
            CharacterTheme.COLORBLOCKS -> listOf("🔴", "🟡", "🔵", "🟢").random()
            CharacterTheme.ALPHABLOCKS -> listOf("⭐", "🚀", "🎈", "🍎").random()
            CharacterTheme.MONSTER -> listOf("🍎", "🍪", "🍓", "🍉").random()
        }
    }

    private fun generateAddition(theme: CharacterTheme, maxLimit: Int): Question {
        val emoji = getThemeEmoji(theme)
        val limit = if (maxLimit <= 5) 5 else 10

        // For preschool/pre-k: pick friendly pairs
        val pairs = if (limit == 5) {
            listOf(
                1 to 1, 1 to 2, 2 to 1, 2 to 2,
                3 to 1, 1 to 3, 3 to 2, 2 to 3,
                4 to 1, 1 to 4
            )
        } else {
            listOf(
                2 to 3, 3 to 3, 4 to 2, 5 to 1,
                5 to 2, 4 to 3, 5 to 5, 6 to 2,
                3 to 4, 4 to 4, 7 to 1, 5 to 3
            )
        }

        val (a, b) = pairs.random()
        val sum = a + b

        val countList = mutableListOf<String>()
        repeat(a) { countList.add(emoji) }
        repeat(b) { countList.add(emoji) }

        val visual = (1..a).joinToString("") { emoji } + "  ➕  " + (1..b).joinToString("") { emoji }

        val foils = mutableSetOf<Int>()
        while (foils.size < 2) {
            val delta = listOf(-1, 1, 2, -2).random()
            val candidate = sum + delta
            if (candidate > 0 && candidate != sum) {
                foils.add(candidate)
            }
        }

        val choicesInt = (foils.toList() + sum).shuffled()
        val correctIndex = choicesInt.indexOf(sum)

        return Question(
            id = UUID.randomUUID().toString(),
            subject = Subject.ADDITION,
            prompt = "$a + $b = ?",
            visualAid = visual,
            choices = choicesInt.map { it.toString() },
            correctIndex = correctIndex,
            funFact = "$a + $b = $sum! Great job!",
            spokenPrompt = "What is $a plus $b?",
            countItems = countList,
            equationLeft = a,
            equationOperator = "+",
            equationRight = b
        )
    }

    private fun generateSubtraction(theme: CharacterTheme, maxLimit: Int): Question {
        val emoji = getThemeEmoji(theme)
        val limit = if (maxLimit <= 5) 5 else 10

        val pairs = if (limit == 5) {
            listOf(
                2 to 1, 3 to 1, 3 to 2,
                4 to 1, 4 to 2, 4 to 3,
                5 to 1, 5 to 2, 5 to 3, 5 to 4
            )
        } else {
            listOf(
                6 to 1, 6 to 2, 6 to 3,
                7 to 2, 8 to 2, 8 to 4,
                9 to 3, 10 to 5, 7 to 3
            )
        }

        val (a, b) = pairs.random()
        val diff = a - b

        // Visual: "a items" take away "b items"
        val leftIcons = (1..diff).joinToString("") { emoji }
        val crossedIcons = (1..b).joinToString("") { "❌" }
        val visual = "$leftIcons $crossedIcons  (Take away $b)"

        val foils = mutableSetOf<Int>()
        while (foils.size < 2) {
            val delta = listOf(-1, 1, 2, -2).random()
            val candidate = diff + delta
            if (candidate >= 0 && candidate != diff) {
                foils.add(candidate)
            }
        }

        val choicesInt = (foils.toList() + diff).shuffled()
        val correctIndex = choicesInt.indexOf(diff)

        val countList = mutableListOf<String>()
        repeat(diff) { countList.add(emoji) }

        return Question(
            id = UUID.randomUUID().toString(),
            subject = Subject.SUBTRACTION,
            prompt = "$a - $b = ?",
            visualAid = visual,
            choices = choicesInt.map { it.toString() },
            correctIndex = correctIndex,
            funFact = "$a take away $b leaves $diff!",
            spokenPrompt = "What is $a take away $b?",
            countItems = countList,
            equationLeft = a,
            equationOperator = "-",
            equationRight = b
        )
    }

    private fun generateCounting(theme: CharacterTheme, maxLimit: Int): Question {
        val emoji = getThemeEmoji(theme)
        val count = if (maxLimit <= 5) Random.nextInt(1, 6) else Random.nextInt(2, 9)

        val countList = mutableListOf<String>()
        repeat(count) { countList.add(emoji) }

        val visual = countList.joinToString(" ")

        val foils = mutableSetOf<Int>()
        while (foils.size < 2) {
            val delta = listOf(-1, 1, 2, -2).random()
            val candidate = count + delta
            if (candidate > 0 && candidate != count) {
                foils.add(candidate)
            }
        }

        val choicesInt = (foils.toList() + count).shuffled()
        val correctIndex = choicesInt.indexOf(count)

        return Question(
            id = UUID.randomUUID().toString(),
            subject = Subject.PHONICS,
            prompt = "How many?",
            visualAid = visual,
            choices = choicesInt.map { it.toString() },
            correctIndex = correctIndex,
            funFact = "There are $count! Awesome counting!",
            spokenPrompt = "Can you count how many there are?",
            countItems = countList,
            equationLeft = count,
            equationOperator = "=",
            equationRight = count
        )
    }

    private fun generateDoubles(theme: CharacterTheme): Question {
        val emoji = getThemeEmoji(theme)
        val a = Random.nextInt(1, 4) // 1+1, 2+2, 3+3
        val sum = a * 2

        val visual = (1..a).joinToString("") { emoji } + "  ➕  " + (1..a).joinToString("") { emoji }
        val foils = mutableSetOf<Int>()
        while (foils.size < 2) {
            val delta = listOf(-1, 1, 2).random()
            val candidate = sum + delta
            if (candidate > 0 && candidate != sum) {
                foils.add(candidate)
            }
        }

        val choicesInt = (foils.toList() + sum).shuffled()
        val correctIndex = choicesInt.indexOf(sum)

        val countList = mutableListOf<String>()
        repeat(sum) { countList.add(emoji) }

        return Question(
            id = UUID.randomUUID().toString(),
            subject = Subject.MULTIPLICATION,
            prompt = "$a + $a = ?",
            visualAid = visual,
            choices = choicesInt.map { it.toString() },
            correctIndex = correctIndex,
            funFact = "Double $a is $sum!",
            spokenPrompt = "What is double $a?",
            countItems = countList,
            equationLeft = a,
            equationOperator = "+",
            equationRight = a
        )
    }
}
