package schedule.repository

import ai.repository.LocalModelRepository
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import kotlinx.coroutines.CancellationException
import schedule.mapper.toGoal
import schedule.model.Goal
import schedule.model.readGoal

@ContributesBinding(AppScope::class)
internal class GoalRepositoryImpl(
    private val model: LocalModelRepository,
) : GoalRepository {
    // Never throws: if the model is missing, fails or gives a bad answer, the text is read the old way.
    override suspend fun read(text: String): Goal {
        val json = try {
            model.generateJson(GOAL_PROMPT, clip(text), GOAL_SCHEMA)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            null
        }
        return json?.toGoal() ?: readGoal(clip(text))
    }

    override suspend fun prepare() {
        try {
            model.prepare()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            // Loading early is only a speed-up; read() falls back to text matching if the model can't load.
        }
    }
}

// Long input only makes the model slower; a goal never needs more than this. The start and the end
// are kept, since the actual ask is often at the end of a long sentence.
private const val MAX_INPUT = 200

internal fun clip(text: String): String {
    val t = text.replace(Regex("\\s+"), " ").trim()
    if (t.length <= MAX_INPUT) return t
    val half = MAX_INPUT / 2
    return t.take(half).trimEnd() + " … " + t.takeLast(half).trimStart()
}

// The model only pulls out what was said; GoalMapper turns that into a Goal. Small models are
// much better at copying facts out of a sentence than at doing the arithmetic themselves.
private val GOAL_PROMPT = """
    Pull out what the person said about something they want to make time for each week.
    Use null for anything they did not say. Never guess.
    activity: only the activity, 1 to 3 words. Leave out days, times and how often.
    timesPerWeek: how many times a week. Every day, daily, a day, every weekday, most days and
    most evenings are 5. Weekends is 2. Once is 1, twice is 2.
    One named day, like "on Saturday" or "on Sundays", is 1.
    minutesEach: how long one session is, in minutes. An hour and a half is 90.
    "2 hours a day" is 5 times a week of 120 minutes, not hours per week.
    hoursPerWeek: only when they give a total for the whole week, like "3 hours a week".
    Examples:
    "Muay Thai, 3 times a week" -> {"activity":"Muay Thai","timesPerWeek":3,"minutesEach":null,"hoursPerWeek":null}
    "4 hours of painting a week" -> {"activity":"Painting","timesPerWeek":null,"minutesEach":null,"hoursPerWeek":4}
""".trimIndent()

private val GOAL_SCHEMA = """
    {"type":"object","additionalProperties":false,
     "properties":{
       "activity":{"type":"string"},
       "timesPerWeek":{"type":["integer","null"]},
       "minutesEach":{"type":["integer","null"]},
       "hoursPerWeek":{"type":["number","null"]}},
     "required":["activity","timesPerWeek","minutesEach","hoursPerWeek"]}
""".trimIndent()
