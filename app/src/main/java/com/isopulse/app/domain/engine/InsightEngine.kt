package com.isopulse.app.domain.engine

import com.isopulse.app.domain.model.RecoveryResult

class InsightEngine {
    fun insightFor(result: RecoveryResult): String = result.summary
}
