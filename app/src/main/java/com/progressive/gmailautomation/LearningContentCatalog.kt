package com.progressive.gmailautomation

/**
 * The two learning modes deliberately expose different audiences and resources.
 * Keep Study Abroad as its own collection instead of mixing it into either mode.
 */
internal enum class LearningMode { STUDENT, GENERAL }

internal data class LearningResource(
    val id: String,
    val title: String,
    val description: String,
    val action: String,
    val url: String
)

internal object LearningContentCatalog {
    val student: List<LearningResource> = listOf(
        LearningResource(
            id = "student_english",
            title = "English Course",
            description = "Free British Council English practice for learners aged 13–17: reading, writing, listening, grammar, vocabulary and exam support.",
            action = "Open LearnEnglish Teens",
            url = "https://learnenglishteens.britishcouncil.org/"
        ),
        LearningResource(
            id = "student_scholarship",
            title = "Scholarship",
            description = "Official high-school and secondary-school application information. Check the provider's current eligibility, application requirements and deadline before applying.",
            action = "View official high-school application",
            url = "https://scholar.lu-memorial.org/apply/high-school/"
        ),
        LearningResource(
            id = "student_skills",
            title = "Earning & Skills",
            description = "Build digital skills through supervised, age-appropriate student projects and portfolios. This resource is for learning—not a job offer or a promise of income. Any future paid opportunity needs parent or guardian review.",
            action = "Explore student projects",
            url = "https://scratch.mit.edu/"
        )
    )

    val general: List<LearningResource> = listOf(
        LearningResource(
            id = "general_english",
            title = "English Course",
            description = "Free British Council LearnEnglish materials for broader English practice. Browsing learning materials is free; the provider limits account registration to adults aged 18 or over.",
            action = "Open LearnEnglish",
            url = "https://learnenglish.britishcouncil.org/"
        ),
        LearningResource(
            id = "general_scholarship",
            title = "Scholarship",
            description = "Official scholarship information with separate application routes for high-school, undergraduate and graduate applicants. Review the current track, eligibility and deadline on the provider's website.",
            action = "View official scholarship routes",
            url = "https://scholar.lu-memorial.org/apply/"
        ),
        LearningResource(
            id = "general_academics",
            title = "Academic Learning",
            description = "Free lessons and practice across subjects including mathematics, science, computing, economics and humanities.",
            action = "Explore Khan Academy",
            url = "https://www.khanacademy.org/"
        ),
        LearningResource(
            id = "general_technology",
            title = "Technology & Digital Skills",
            description = "Self-paced Microsoft learning paths and modules for technology topics. Check each module for its own prerequisites and any optional certification costs.",
            action = "Explore Microsoft Learn",
            url = "https://learn.microsoft.com/training/"
        )
    )

    val studyAbroad: List<LearningResource> = listOf(
        LearningResource(
            id = "study_usa",
            title = "Study in the USA",
            description = "Official EducationUSA guidance on planning, applications, funding and study options.",
            action = "Visit EducationUSA",
            url = "https://educationusa.state.gov/"
        ),
        LearningResource(
            id = "study_uk",
            title = "Study in the UK",
            description = "Official British Council guidance for international students exploring UK study.",
            action = "Visit Study UK",
            url = "https://study-uk.britishcouncil.org/"
        )
    )

    fun resourcesFor(mode: LearningMode): List<LearningResource> =
        if (mode == LearningMode.STUDENT) student else general
}
