package schedule.model

import kotlinx.datetime.DatePeriod
import kotlinx.datetime.LocalDate
import kotlinx.datetime.plus

data class Suggestion(
    val id: Int,
    val date: LocalDate,
    val start: Int,
    val duration: Int,
    val name: String,
) {
    val end: Int get() = start + duration
}

data class MoveProposal(
    val plan: Plan,
    val from: LocalDate,
    val attempt: Int,
    val items: List<Suggestion>,
)

fun Week.findMove(plan: Plan, from: LocalDate, attempt: Int): MoveProposal {
    val fits = (1..9).map { from.plus(DatePeriod(days = it)) }.filter { date ->
        plans.on(date).none { it.name == plan.name } &&
            timeline(date).any { it.kind == SlotKind.Free && it.start <= plan.start && it.end >= plan.end }
    }
    val at = if (fits.isEmpty()) null else fits[attempt % fits.size]
    val items = if (at == null) emptyList() else listOf(Suggestion(0, at, plan.start, plan.duration, plan.name))
    return MoveProposal(plan, from, attempt, items)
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
