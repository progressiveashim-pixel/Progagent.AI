package com.progressive.gmailautomation

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LearningContentCatalogTest {
    @Test
    fun studentModeHasStudentSpecificResources() {
        val ids = LearningContentCatalog.resourcesFor(LearningMode.STUDENT).map { it.id }
        assertTrue(ids.contains("student_english"))
        assertTrue(ids.contains("student_scholarship"))
        assertTrue(ids.contains("student_skills"))
        assertFalse(ids.contains("general_academics"))
        assertFalse(ids.contains("general_technology"))
    }

    @Test
    fun generalModeHasBroadResourcesAndNoStudentEarningCard() {
        val ids = LearningContentCatalog.resourcesFor(LearningMode.GENERAL).map { it.id }
        assertTrue(ids.contains("general_english"))
        assertTrue(ids.contains("general_scholarship"))
        assertTrue(ids.contains("general_academics"))
        assertTrue(ids.contains("general_technology"))
        assertFalse(ids.contains("student_skills"))
        assertFalse(ids.contains("student_scholarship"))
    }

    @Test
    fun theTwoModesHaveDifferentContent() {
        val studentIds = LearningContentCatalog.resourcesFor(LearningMode.STUDENT).map { it.id }.toSet()
        val generalIds = LearningContentCatalog.resourcesFor(LearningMode.GENERAL).map { it.id }.toSet()
        assertNotEquals(studentIds, generalIds)
        assertTrue(studentIds.intersect(generalIds).isEmpty())
    }

    @Test
    fun studyAbroadRemainsASeparateCollection() {
        val ids = LearningContentCatalog.studyAbroad.map { it.id }
        assertEquals(listOf("study_usa", "study_uk"), ids)
        assertTrue(LearningContentCatalog.resourcesFor(LearningMode.STUDENT).none { it.id.startsWith("study_") })
        assertTrue(LearningContentCatalog.resourcesFor(LearningMode.GENERAL).none { it.id.startsWith("study_") })
    }

    @Test
    fun everyResourceHasAnOfficialHttpsDestination() {
        (LearningContentCatalog.student + LearningContentCatalog.general + LearningContentCatalog.studyAbroad)
            .forEach { resource ->
                assertTrue(resource.url.startsWith("https://"))
                assertTrue(resource.title.isNotBlank())
                assertTrue(resource.description.isNotBlank())
            }
    }
}
