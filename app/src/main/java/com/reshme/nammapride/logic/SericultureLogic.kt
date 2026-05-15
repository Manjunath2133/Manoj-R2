package com.reshme.nammapride.logic

enum class InstarStage(val displayName: String, val minTemp: Float, val maxTemp: Float, val minHum: Float, val maxHum: Float) {
    INSTAR_1("Instar 1", 27f, 28f, 85f, 90f),
    INSTAR_2("Instar 2", 27f, 28f, 85f, 90f),
    INSTAR_3("Instar 3", 26f, 27f, 80f, 85f),
    INSTAR_4("Instar 4", 25f, 26f, 75f, 80f),
    INSTAR_5("Instar 5", 24f, 25f, 70f, 75f)
}

enum class ClimateStatus {
    SAFE, CAUTION, DANGER
}

data class ClimateAdvice(
    val status: ClimateStatus,
    val message: String
)

object SericultureLogic {
    // Determine the current stage based on days since batch started
    fun getCurrentStage(daysElapsed: Int): InstarStage {
        return when (daysElapsed) {
            in 0..3 -> InstarStage.INSTAR_1
            in 4..6 -> InstarStage.INSTAR_2
            in 7..11 -> InstarStage.INSTAR_3
            in 12..17 -> InstarStage.INSTAR_4
            else -> InstarStage.INSTAR_5
        }
    }

    fun analyzeClimate(temp: Float, hum: Float, stage: InstarStage): ClimateAdvice {
        val tempDiff = if (temp < stage.minTemp) temp - stage.minTemp else if (temp > stage.maxTemp) temp - stage.maxTemp else 0f
        val humDiff = if (hum < stage.minHum) hum - stage.minHum else if (hum > stage.maxHum) hum - stage.maxHum else 0f

        val isTempSafe = tempDiff == 0f
        val isHumSafe = humDiff == 0f

        val isTempDanger = Math.abs(tempDiff) >= 2f
        val isHumDanger = Math.abs(humDiff) >= 5f

        val status = when {
            isTempDanger || isHumDanger -> ClimateStatus.DANGER
            !isTempSafe || !isHumSafe -> ClimateStatus.CAUTION
            else -> ClimateStatus.SAFE
        }

        val adviceList = mutableListOf<String>()

        if (tempDiff > 0f) {
            adviceList.add(if (isTempDanger) "Temp is critically high! Open windows and spread wet gunny bags immediately." else "Temp is slightly high. Increase ventilation.")
        } else if (tempDiff < 0f) {
            adviceList.add(if (isTempDanger) "Temp is critically low! Turn on room heaters or charcoal stoves." else "Temp is slightly low. Close windows to trap heat.")
        }

        if (humDiff > 0f) {
            adviceList.add(if (isHumDanger) "Humidity is critically high! Increase airflow and use lime powder on the floor." else "Humidity is slightly high. Improve ventilation.")
        } else if (humDiff < 0f) {
            adviceList.add(if (isHumDanger) "Humidity is critically low! Spray water on walls and hang wet clothes." else "Humidity is slightly low. Place water basins in the room.")
        }

        if (status == ClimateStatus.SAFE) {
            adviceList.add("Conditions are ideal for ${stage.displayName}.")
        }

        return ClimateAdvice(status, adviceList.joinToString("\n"))
    }
}
