package com.pancoast.monstermath.data

import com.pancoast.monstermath.model.CharacterTheme
import com.pancoast.monstermath.model.Subject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class QuestionGeneratorTest {

    @Test
    fun generateQuestion_addition_producesValidEquationAndChoices() {
        repeat(20) {
            val q = QuestionGenerator.generateQuestion(
                allowedSubjects = setOf(Subject.ADDITION),
                theme = CharacterTheme.DOG_MAN,
                maxLimit = 5
            )
            assertEquals(Subject.ADDITION, q.subject)
            assertEquals(3, q.choices.size)
            assertEquals(3, q.choices.toSet().size)
            assertTrue(q.correctIndex in 0..2)
            val expected = q.equationLeft!! + q.equationRight!!
            assertEquals(expected.toString(), q.choices[q.correctIndex])
            assertEquals(expected, q.countItems.size)
        }
    }

    @Test
    fun generateQuestion_subtraction_producesValidEquationAndChoices() {
        repeat(20) {
            val q = QuestionGenerator.generateQuestion(
                allowedSubjects = setOf(Subject.SUBTRACTION),
                theme = CharacterTheme.NUMBERBLOCKS,
                maxLimit = 10
            )
            assertEquals(Subject.SUBTRACTION, q.subject)
            assertEquals(3, q.choices.size)
            assertEquals(3, q.choices.toSet().size)
            assertTrue(q.correctIndex in 0..2)
            val expected = q.equationLeft!! - q.equationRight!!
            assertTrue(expected >= 0)
            assertEquals(expected.toString(), q.choices[q.correctIndex])
            assertEquals(expected, q.countItems.size)
        }
    }

    @Test
    fun generateQuestion_counting_producesValidCountAndChoices() {
        repeat(20) {
            val q = QuestionGenerator.generateQuestion(
                allowedSubjects = setOf(Subject.PHONICS),
                theme = CharacterTheme.MONSTER,
                maxLimit = 5
            )
            assertEquals(Subject.PHONICS, q.subject)
            assertEquals(3, q.choices.size)
            assertEquals(3, q.choices.toSet().size)
            assertTrue(q.correctIndex in 0..2)
            val expected = q.countItems.size
            assertTrue(expected in 1..5)
            assertEquals(expected.toString(), q.choices[q.correctIndex])
        }
    }

    @Test
    fun generateQuestion_emptySubjects_fallsBackToAddition() {
        val q = QuestionGenerator.generateQuestion(allowedSubjects = emptySet())
        assertEquals(Subject.ADDITION, q.subject)
        assertEquals(3, q.choices.size)
    }
}
