package com.isopulse.app.domain.model

data class UserSettings(
    val insightTone: InsightTone = InsightTone.WARM,
    val syncIntervalMinutes: Int = 45,
    val notificationsEnabled: Boolean = true,
    val onboardingComplete: Boolean = false
)

enum class InsightTone {
    WARM,
    CALM,
    MOTIVATIONAL,
    MINIMAL
}
