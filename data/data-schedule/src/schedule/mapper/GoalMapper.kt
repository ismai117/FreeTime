package schedule.mapper

import kotlin.math.roundToInt
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.doubleOrNull
import kotlinx.serialization.json.intOrNull
import schedule.model.Goal

// Turns what the model pulled out of the sentence into a Goal. The model leaves a field null when
// the person didn't say it, and the defaults are filled in here. Anything malformed gives null, so
// the caller can fall back to reading the text itself.
internal fun String.toGoal(): Goal? {
    val o = runCatching { Json.parseToJsonElement(this) }.getOrNull() as? JsonObject ?: return null
    val name = (o["activity"] as? JsonPrimitive)?.takeIf { it.isString }?.content.orEmpty()
        .replace(Regex("\\s+"), " ")
        .trim { it.isWhitespace() || it in "\"'.,!?-" }
        .take(MAX_NAME)
        .trim()
    if (name.none { it.isLetter() } || name.lowercase() in NOT_AN_ACTIVITY) return null

    val times = (o["timesPerWeek"] as? JsonPrimitive)?.intOrNull?.takeIf { it > 0 }
    val minutes = (o["minutesEach"] as? JsonPrimitive)?.intOrNull?.takeIf { it > 0 }
    val hours = (o["hoursPerWeek"] as? JsonPrimitive)?.doubleOrNull?.takeIf { it > 0 }

    // "Twice a week for 90 minutes" already says everything; small models sometimes add a total
    // as well, so how often and how long win over hours a week.
    if (hours != null && (times == null || minutes == null)) {
        val total = minOf(hours, MAX_HOURS) * 60
        val sessions = (times ?: (total / 60).roundToInt()).coerceIn(1, MAX_SESSIONS)
        return Goal(
            name = name.replaceFirstChar { it.uppercase() },
            sessions = sessions,
            duration = quarterHour(minutes?.toDouble() ?: (total / sessions)),
            byHours = true,
        )
    }
    return Goal(
        name = name.replaceFirstChar { it.uppercase() },
        sessions = (times ?: DEFAULT_SESSIONS).coerceIn(1, MAX_SESSIONS),
        duration = quarterHour((minutes ?: DEFAULT_MINUTES).toDouble()),
        byHours = false,
    )
}

private fun quarterHour(minutes: Double): Int = ((minutes / 15).roundToInt() * 15).coerceIn(30, 180)

private const val MAX_NAME = 40
private val NOT_AN_ACTIVITY = setOf("null", "none", "nothing", "unknown", "n/a", "na", "activity")
private const val MAX_SESSIONS = 5
private const val MAX_HOURS = 12.0
private const val DEFAULT_SESSIONS = 2
private const val DEFAULT_MINUTES = 60
