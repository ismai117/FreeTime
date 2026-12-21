package schedule.model

import kotlinx.datetime.LocalDate
import routine.model.Routine
import routine.model.weekday

data class Week(
    val routine: Routine,
    val plans: List<Plan>,
)

data class Slot(
    val kind: SlotKind,
    val name: String,
    val start: Int,
    val end: Int,
    val plan: Plan? = null,
    val suggestionId: Int? = null,
) {
    val length: Int get() = end - start
}

enum class SlotKind {
    Quiet,
    Work,
    Fixed,
    Plan,
    Suggested,
    Moved,
    Free,
}

const val MIN_FREE_MINUTES = 45

fun Week.timeline(date: LocalDate, proposal: Proposal? = null): List<Slot> {
    val r = routine
    val w = date.weekday
    val items = mutableListOf<Slot>()
    if (r.getReady > 0) items += Slot(SlotKind.Quiet, "Get ready", r.wake, r.wake + r.getReady)
    if (w in r.work.days) items += Slot(SlotKind.Work, "Work", r.work.start, r.work.end)
    r.fixed.filter { w in it.days }.forEach { items += Slot(SlotKind.Fixed, it.name, it.start, it.end) }
    plans.on(date).forEach { items += Slot(SlotKind.Plan, it.name, it.start, it.end, plan = it) }
    proposal?.items?.filter { it.date == date }?.forEach {
        items += Slot(SlotKind.Suggested, it.name, it.start, it.end, suggestionId = it.id)
    }
    if (proposal is MoveProposal && proposal.from == date) {
        for (i in items.indices) {
            if (items[i].plan?.id == proposal.plan.id) items[i] = items[i].copy(kind = SlotKind.Moved)
        }
    }

    val out = mutableListOf<Slot>()
    var t = r.wake
    fun gap(to: Int) {
        if (to > t) out += Slot(if (to - t >= MIN_FREE_MINUTES) SlotKind.Free else SlotKind.Quiet, "Gap", t, to)
    }
    items.sortedBy { it.start }.forEach {
        gap(it.start)
        out += it
        t = maxOf(t, it.end)
    }
    gap(r.bedtime)
    out += Slot(SlotKind.Quiet, "Sleep", r.bedtime, r.wake + 1440)
    return out
}
