package com.isopulse.app.domain.engine

import com.isopulse.app.domain.model.InsightTone

class PersonalityEngine {
    fun shape(message: String, tone: InsightTone): String = when (tone) {
        InsightTone.WARM -> message
        InsightTone.CALM -> message.replace("fuller", "steady")
        InsightTone.MOTIVATIONAL -> "$message Keep the rhythm kind."
        InsightTone.MINIMAL -> message.substringBefore(".").trim()
    }
}
