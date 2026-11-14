package com.pancoast.monstermath.data

import com.pancoast.monstermath.model.CharacterTheme
import com.pancoast.monstermath.model.Question
import com.pancoast.monstermath.model.Subject
import java.util.UUID
import kotlin.random.Random

object QuestionGenerator {

    private val EMOJIS = listOf("🍎", "🍓", "⭐", "🚀", "🦖", "🚗", "🍪", "🎈", "🍉", "🍒")

    // Dog Man questions
    private val DOG_MAN_STORIES = listOf(
        StoryTemplate(
            prompt = "Dog Man & Li'l Petey catch fleas!",
            visual = "🐕 Dog Man catches 4 fleas.\n🤖 80-HD catches 3 fleas.\nHow many fleas caught in all?",
            choices = listOf("7", "6", "8"),
            correct = "7",
            fact = "Supa Buddies caught all 7 fleas!"
        ),
        StoryTemplate(
            prompt = "Bark Knight bone biscuits!",
            visual = "🦴 Dog Man has 6 bone biscuits.\nHe shares 2 with Chief.\nHow many does Dog Man have left?",
            choices = listOf("4", "5", "3"),
            correct = "4",
            fact = "Chief says: Good boy Dog Man!"
        ),
        StoryTemplate(
            prompt = "Li'l Petey makes robot soup!",
            visual = "🍲 Petey adds 5 nuts and 5 bolts.\nHow many total pieces in the soup?",
            choices = listOf("10", "9", "11"),
            correct = "10",
            fact = "80-HD loved the 10-piece robot soup!"
        ),
        StoryTemplate(
            prompt = "Supa Buddies rescue kittens!",
            visual = "🐱 3 boxes with 2 kittens in each box.\n3 groups of 2 = ?",
            choices = listOf("6", "5", "8"),
            correct = "6",
            fact = "All 6 kittens are safe!"
        ),
        StoryTemplate(
            prompt = "Rhyme with BARK!",
            visual = "🐕 What rhymes with BARK?",
            choices = listOf("PARK", "CAT", "SUN"),
            correct = "PARK",
            fact = "Bark and Park rhyme! Woof!"
        ),
        StoryTemplate(
            prompt = "Rhyme with FLIP!",
            visual = "📖 Flip-O-Rama! What rhymes with FLIP?",
            choices = listOf("TRIP", "DOG", "BOOK"),
            correct = "TRIP",
            fact = "Flip and Trip rhyme!"
        )
    )

    // Numberblocks questions
    private val NUMBERBLOCK_ITEMS = listOf(
        StoryTemplate(
            prompt = "Numberblock Addition!",
            visual = "🟥 One  ➕  🟧🟧 Two  =\nWho do they make?",
            choices = listOf("🟨🟨🟨 Three", "🟩 Four", "🟦 Five"),
            correct = "🟨🟨🟨 Three",
            fact = "1 + 2 = 3! One and Two make Three!"
        ),
        StoryTemplate(
            prompt = "Numberblock Four is a SQUARE!",
            visual = "🟩 2 rows of 2 blocks:\n2 x 2 = ?",
            choices = listOf("4", "3", "5"),
            correct = "4",
            fact = "Four is a perfect square! 2 x 2 = 4!"
        ),
        StoryTemplate(
            prompt = "High Five with Numberblock Five!",
            visual = "🖐️ Five has 5 fingers on his star glove.\nTwo Numberblock Fives high-five!\n5 + 5 = ?",
            choices = listOf("10", "8", "9"),
            correct = "10",
            fact = "5 + 5 = 10! Ten out of Ten!"
        ),
        StoryTemplate(
            prompt = "Numberblock Stacking!",
            visual = "🟨🟨🟨 Three  ➕  🟨🟨🟨 Three  =\nWho do they make?",
            choices = listOf("6 Six", "5 Five", "7 Seven"),
            correct = "6 Six",
            fact = "3 + 3 = 6! Six loves games!"
        ),
        StoryTemplate(
            prompt = "Numberblock Ten Frame!",
            visual = "🔟 Ten blocks tall! Take away 4 blocks.\n10 - 4 = ?",
            choices = listOf("6", "5", "7"),
            correct = "6",
            fact = "10 - 4 = 6!"
        )
    )

    // Colorblocks questions
    private val COLORBLOCK_ITEMS = listOf(
        StoryTemplate(
            prompt = "Colorblocks Magic Mix!",
            visual = "🔴 Red block  ➕  🟡 Yellow block  =\nWhat color do they make?",
            choices = listOf("🟠 Orange", "🟢 Green", "🟣 Purple"),
            correct = "🟠 Orange",
            fact = "Red and Yellow mix to make bright Orange!"
        ),
        StoryTemplate(
            prompt = "Colorblocks Magic Mix!",
            visual = "🔵 Blue block  ➕  🟡 Yellow block  =\nWhat color do they make?",
            choices = listOf("🟢 Green", "🟠 Orange", "🟤 Brown"),
            correct = "🟢 Green",
            fact = "Blue and Yellow mix to make lovely Green!"
        ),
        StoryTemplate(
            prompt = "Colorblocks Magic Mix!",
            visual = "🔴 Red block  ➕  🔵 Blue block  =\nWhat color do they make?",
            choices = listOf("🟣 Purple", "🟢 Green", "🟡 Yellow"),
            correct = "🟣 Purple",
            fact = "Red and Blue mix to make royal Purple!"
        ),
        StoryTemplate(
            prompt = "Color Pattern Detective!",
            visual = "🔴 🔵 🔴 🔵 [ ? ]\nWhat comes next in the pattern?",
            choices = listOf("🔴 Red", "🟡 Yellow", "🟢 Green"),
            correct = "🔴 Red",
            fact = "Red comes next! You solved the pattern!"
        )
    )

    // Alphablocks Word Magic
    private val ALPHABLOCK_ITEMS = listOf(
        StoryTemplate(
            prompt = "Alphablocks Word Magic!",
            visual = "🔤 Connect the Alphablocks:\n[ C ]  [ A ]  [ T ]  =\nWhat word did they make?",
            choices = listOf("🐱 CAT", "🐶 DOG", "☀️ SUN"),
            correct = "🐱 CAT",
            fact = "C-A-T makes CAT! Purr-fect word magic!"
        ),
        StoryTemplate(
            prompt = "Alphablocks Word Magic!",
            visual = "🔤 Connect the Alphablocks:\n[ D ]  [ O ]  [ G ]  =\nWhat word did they make?",
            choices = listOf("🐶 DOG", "🐷 PIG", "🛏️ BED"),
            correct = "🐶 DOG",
            fact = "D-O-G makes DOG! Just like Dog Man!"
        ),
        StoryTemplate(
            prompt = "Alphablocks Magic E!",
            visual = "✨ Magic E lands at the end:\n[ H ] [ O ] [ P ]  +  [ E ]  =\nWhat word does it become?",
            choices = listOf("HOPE", "HAT", "HOT"),
            correct = "HOPE",
            fact = "Magic E makes the vowel say its name: HOPE!"
        ),
        StoryTemplate(
            prompt = "Alphablocks Word Magic!",
            visual = "🔤 Connect the Alphablocks:\n[ S ]  [ T ]  [ A ]  [ R ]  =\nWhat word did they make?",
            choices = listOf("⭐ STAR", "🚗 CAR", "🌙 MOON"),
            correct = "⭐ STAR",
            fact = "S-T-A-R makes STAR! Starlight power!"
        )
    )

    data class StoryTemplate(
        val prompt: String,
        val visual: String,
        val choices: List<String>,
        val correct: String,
        val fact: String
    )

    fun generateQuestion(
        allowedSubjects: Set<Subject>,
        theme: CharacterTheme = CharacterTheme.DOG_MAN
    ): Question {
        // 35% chance to feature a rich character story question matching his favorite buddy
        if (Random.nextFloat() < 0.40f) {
            when (theme) {
                CharacterTheme.DOG_MAN -> {
                    val item = DOG_MAN_STORIES.random()
                    return createFromStory(item, Subject.ADDITION)
                }
                CharacterTheme.NUMBERBLOCKS -> {
                    val item = NUMBERBLOCK_ITEMS.random()
                    return createFromStory(item, Subject.ADDITION)
                }
                CharacterTheme.COLORBLOCKS -> {
                    val item = COLORBLOCK_ITEMS.random()
                    return createFromStory(item, Subject.PHONICS)
                }
                CharacterTheme.ALPHABLOCKS -> {
                    val item = ALPHABLOCK_ITEMS.random()
                    return createFromStory(item, Subject.PHONICS)
                }
                CharacterTheme.MONSTER -> {}
            }
        }

        val available = if (allowedSubjects.isEmpty()) setOf(Subject.ADDITION) else allowedSubjects
        val subject = available.random()
        return when (subject) {
            Subject.ADDITION -> generateAddition(theme)
            Subject.SUBTRACTION -> generateSubtraction(theme)
            Subject.MULTIPLICATION -> generateMultiplication(theme)
            Subject.PHONICS -> generatePhonics(theme)
        }
    }

    private fun createFromStory(template: StoryTemplate, subject: Subject): Question {
        val shuffledChoices = template.choices.shuffled()
        val correctIndex = shuffledChoices.indexOf(template.correct)
        return Question(
            id = UUID.randomUUID().toString(),
            subject = subject,
            prompt = template.prompt,
            visualAid = template.visual,
            choices = shuffledChoices,
            correctIndex = correctIndex,
            funFact = template.fact
        )
    }

    private fun generateAddition(theme: CharacterTheme): Question {
        val a = Random.nextInt(1, 10)
        val b = Random.nextInt(1, 10)
        val sum = a + b
        val emoji = if (theme == CharacterTheme.NUMBERBLOCKS) "🟥" else if (theme == CharacterTheme.DOG_MAN) "🦴" else EMOJIS.random()

        val visual = (1..a).joinToString("") { emoji } + "  ➕  " + (1..b).joinToString("") { emoji }

        val foils = mutableSetOf<Int>()
        while (foils.size < 2) {
            val delta = if (Random.nextBoolean()) 1 else 2
            val candidate = sum + if (Random.nextBoolean()) delta else -delta
            if (candidate > 0 && candidate != sum) {
                foils.add(candidate)
            }
        }

        val choicesInt = (foils.toList() + sum).shuffled()
        val correctIndex = choicesInt.indexOf(sum)

        val promptText = when (theme) {
            CharacterTheme.DOG_MAN -> "🦴 Dog Man Math: $a + $b = ?"
            CharacterTheme.NUMBERBLOCKS -> "🟥 Numberblocks: $a + $b = ?"
            else -> "$a + $b = ?"
        }

        return Question(
            id = UUID.randomUUID().toString(),
            subject = Subject.ADDITION,
            prompt = promptText,
            visualAid = visual,
            choices = choicesInt.map { it.toString() },
            correctIndex = correctIndex,
            funFact = "$a plus $b equals $sum!"
        )
    }

    private fun generateSubtraction(theme: CharacterTheme): Question {
        val a = Random.nextInt(3, 15)
        val b = Random.nextInt(1, a)
        val diff = a - b
        val emoji = if (theme == CharacterTheme.NUMBERBLOCKS) "🟧" else if (theme == CharacterTheme.DOG_MAN) "🦴" else EMOJIS.random()

        val visual = (1..a).joinToString("") { emoji } + "  take away $b"

        val foils = mutableSetOf<Int>()
        while (foils.size < 2) {
            val candidate = diff + if (Random.nextBoolean()) 1 else -1
            if (candidate >= 0 && candidate != diff) {
                foils.add(candidate)
            }
        }

        val choicesInt = (foils.toList() + diff).shuffled()
        val correctIndex = choicesInt.indexOf(diff)

        val promptText = when (theme) {
            CharacterTheme.DOG_MAN -> "🦴 Bark Knight: $a - $b = ?"
            CharacterTheme.NUMBERBLOCKS -> "🟧 Numberblocks: $a - $b = ?"
            else -> "$a - $b = ?"
        }

        return Question(
            id = UUID.randomUUID().toString(),
            subject = Subject.SUBTRACTION,
            prompt = promptText,
            visualAid = visual,
            choices = choicesInt.map { it.toString() },
            correctIndex = correctIndex,
            funFact = "$a minus $b equals $diff!"
        )
    }

    private fun generateMultiplication(theme: CharacterTheme): Question {
        val a = listOf(2, 3, 4, 5).random()
        val b = listOf(2, 3, 4, 5).random()
        val product = a * b
        val emoji = if (theme == CharacterTheme.NUMBERBLOCKS) "🟩" else if (theme == CharacterTheme.DOG_MAN) "⭐" else "🍪"

        val groupList = (1..a).map { (1..b).joinToString("") { emoji } }
        val visual = "$a groups of $b:\n" + groupList.joinToString("  |  ")

        val foils = mutableSetOf<Int>()
        while (foils.size < 2) {
            val delta = listOf(-2, -1, 1, 2, 3).random()
            val candidate = product + delta
            if (candidate > 0 && candidate != product) {
                foils.add(candidate)
            }
        }

        val choicesInt = (foils.toList() + product).shuffled()
        val correctIndex = choicesInt.indexOf(product)

        val promptText = when (theme) {
            CharacterTheme.DOG_MAN -> "⚡ Supa Buddies: $a × $b = ?"
            CharacterTheme.NUMBERBLOCKS -> "🟩 Numberblocks: $a × $b = ?"
            else -> "$a × $b = ?"
        }

        return Question(
            id = UUID.randomUUID().toString(),
            subject = Subject.MULTIPLICATION,
            prompt = promptText,
            visualAid = visual,
            choices = choicesInt.map { it.toString() },
            correctIndex = correctIndex,
            funFact = "$a groups of $b equals $product!"
        )
    }

    private fun generatePhonics(theme: CharacterTheme): Question {
        val item = listOf(
            Triple("🦁 LION", "L", listOf("L", "M", "S")),
            Triple("🚀 ROCKET", "R", listOf("R", "P", "B")),
            Triple("🦖 T-REX", "T", listOf("T", "D", "K")),
            Triple("🐕 DOG MAN", "D", listOf("D", "B", "P")),
            Triple("🐱 PETEY", "P", listOf("P", "D", "T")),
            Triple("🤖 80-HD", "E", listOf("E", "A", "H")),
            Triple("⭐ STAR", "S", listOf("S", "C", "T")),
            Triple("🍕 PIZZA", "P", listOf("P", "B", "T"))
        ).random()

        val choices = item.third.shuffled()
        val correctIndex = choices.indexOf(item.second)

        return Question(
            id = UUID.randomUUID().toString(),
            subject = Subject.PHONICS,
            prompt = "What letter makes the starting sound of ${item.first}?",
            visualAid = "Listen to the first sound!",
            choices = choices,
            correctIndex = correctIndex,
            funFact = "${item.first} starts with the letter ${item.second}!"
        )
    }
}
