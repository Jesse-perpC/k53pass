package com.perpcorp.k53pass

import com.perpcorp.k53pass.data.K53QuestionBank
import com.perpcorp.k53pass.data.K53SignBank
import com.perpcorp.k53pass.model.K53Section
import com.perpcorp.k53pass.model.VehicleCode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class K53QuestionBankTest {

    @Test
    fun mockExamGeneratesExact68QuestionsForAllCodes() {
        VehicleCode.entries.forEach { code ->
            val exam = K53QuestionBank.generateMockExam(code)
            assertEquals("Expected 68 total questions for $code", 68, exam.size)
            assertEquals(30, exam.count { it.section == K53Section.RULES })
            assertEquals(30, exam.count { it.section == K53Section.SIGNS })
            assertEquals(8, exam.count { it.section == K53Section.CONTROLS })
            assertEquals("All 68 questions must have unique IDs", 68, exam.map { it.id }.toSet().size)
            exam.forEach { q ->
                assertTrue(q.correctIndex in q.options.indices)
                q.signId?.let { signId ->
                    assertNotNull("Missing sign $signId", K53SignBank.byId(signId))
                }
            }
        }
    }

    @Test
    fun quickQuizGeneratesExpectedCounts() {
        VehicleCode.entries.forEach { code ->
            assertEquals(12, K53QuestionBank.generateQuickQuiz(code, K53Section.RULES).size)
            assertEquals(12, K53QuestionBank.generateQuickQuiz(code, K53Section.SIGNS).size)
            assertEquals(8, K53QuestionBank.generateQuickQuiz(code, K53Section.CONTROLS).size)
        }
    }
}
