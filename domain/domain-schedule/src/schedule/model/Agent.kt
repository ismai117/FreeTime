package schedule.model

import kotlinx.datetime.DatePeriod
import kotlinx.datetime.LocalDate
import kotlinx.datetime.plus
import routine.model.weekday
import kotlin.math.roundToInt

data class Suggestion(
    val id: Int,
    val date: LocalDate,
    val start: Int,
    val duration: Int,
    val name: String,
) {
    val end: Int get() = start + duration
}

sealed interface Proposal {
    val items: List<Suggestion>
}

data class GoalProposal(
    val name: String,
    val sessions: Int,
    override val items: List<Suggestion>,
    val onQuietDays: Boolean,
    val byHours: Boolean,
) : Proposal

data class MoveProposal(
    val plan: Plan,
    val from: LocalDate,
    val attempt: Int,
    override val items: List<Suggestion>,
) : Proposal

data class Goal(val name: String, val sessions: Int, val duration: Int, val byHours: Boolean)

private const val MAX_GOAL_NAME = 40

private val hoursPattern = Regex("""(\d+(?:\.\d+)?)\s*h""", RegexOption.IGNORE_CASE)
private val timesPattern = Regex("""(\d+|once|twice)\s*(?:x|times|a week|sessions)?""", RegexOption.IGNORE_CASE)
private val leadIn = Regex("""^i\s+(want|would like)\s+to\s+""", RegexOption.IGNORE_CASE)
private val frequency = Regex("""[,\s]*(about|for)?\s*(\d+|once|twice)\b.*$""", RegexOption.IGNORE_CASE)

fun readGoal(text: String): Goal {
    val t = text.trim()
    val hours = hoursPattern.find(t)?.groupValues?.get(1)?.toDouble()
    val times = timesPattern.find(t)?.groupValues?.get(1)
    val total = if (hours != null) minOf(12.0, hours) * 60 else 0.0
    val sessions = when {
        hours != null -> (total / 60).roundToInt()

        times != null -> when (times.lowercase()) {
            "once" -> 1
            "twice" -> 2
            else -> times.toInt()
        }

        else -> 2
    }.coerceIn(1, 5)
    val name = t.replace(leadIn, "").replace(frequency, "").trim().ifEmpty { t }.take(MAX_GOAL_NAME).trim()
    val duration = if (total > 0) maxOf(30, (total / sessions / 15).roundToInt() * 15) else 60
    return Goal(name.replaceFirstChar { it.uppercase() }, sessions, duration, byHours = hours != null)
}

fun Week.propose(text: String, today: LocalDate): GoalProposal = propose(readGoal(text), today)

fun Week.propose(goal: Goal, today: LocalDate): GoalProposal {
    class Open(val date: LocalDate, val busy: Boolean, val start: Int)

    val open = (1..7).mapNotNull { o ->
        val date = today.plus(DatePeriod(days = o))
        val slot = timeline(date)
            .filter { it.kind == SlotKind.Free && it.length >= goal.duration + 30 }
            .maxByOrNull { it.length } ?: return@mapNotNull null
        val start = minOf(maxOf(slot.start + 30, if (slot.start < 600) 600 else 0), slot.end - goal.duration)
        Open(date, busy = plans.on(date).isNotEmpty(), start = start)
    }
    val quiet = open.filter { !it.busy }
    val from = if (quiet.size >= goal.sessions) quiet else open
    val n = minOf(goal.sessions, from.size)
    val items = List(n) { i ->
        val pick = from[if (n > 1) (i * (from.size - 1).toDouble() / (n - 1)).roundToInt() else 0]
        Suggestion(id = i, date = pick.date, start = pick.start, duration = goal.duration, name = goal.name)
    }
    return GoalProposal(
        name = goal.name,
        sessions = goal.sessions,
        items = items,
        onQuietDays = from === quiet && open.any { it.busy },
        byHours = goal.byHours,
    )
}

fun Week.findMove(plan: Plan, from: LocalDate, attempt: Int): MoveProposal {
    val fits = (1..9).map { from.plus(DatePeriod(days = it)) }.filter { date ->
        plans.on(date).none { it.name == plan.name } &&
            timeline(date).any { it.kind == SlotKind.Free && it.start <= plan.start && it.end >= plan.end }
    }
    val at = if (fits.isEmpty()) null else fits[attempt % fits.size]
    val items = if (at == null) emptyList() else listOf(Suggestion(0, at, plan.start, plan.duration, plan.name))
    return MoveProposal(plan, from, attempt, items)
}

fun List<Plan>.accept(proposal: GoalProposal): List<Plan> =
    this + proposal.items.map { s ->
        Plan(NEW_PLAN_ID, s.name, s.start, s.duration, weekday = s.date.weekday, date = s.date)
    }

fun List<Plan>.accept(proposal: MoveProposal): List<Plan> {
    val to = proposal.items.firstOrNull() ?: return this
    val kept = if (proposal.plan.isWeekly) {
        map { if (it.id == proposal.plan.id) it.copy(skipped = it.skipped + proposal.from) else it }
    } else {
        filter { it.id != proposal.plan.id }
    }
    return kept + Plan(NEW_PLAN_ID, to.name, to.start, to.duration, weekday = null, date = to.date)
}
