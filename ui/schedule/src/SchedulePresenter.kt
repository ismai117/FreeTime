package org.freetime.ui.schedule

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import com.slack.circuit.codegen.annotations.CircuitInject
import com.slack.circuit.retained.rememberRetained
import com.slack.circuit.runtime.Navigator
import dev.zacsweers.metro.AppScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.daysUntil
import kotlinx.datetime.number
import kotlinx.datetime.plus
import org.freetime.core.screenkeys.ScheduleScreenKey
import org.freetime.core.screenkeys.SettingsScreenKey
import org.freetime.designsystem.TimeField
import org.freetime.ui.schedule.components.AgendaUi
import routine.model.Routine
import routine.model.TimeRange
import routine.model.clock
import routine.model.dayName
import routine.model.displayName
import routine.model.duration
import routine.model.weekday
import routine.repository.RoutineRepository
import schedule.model.GoalProposal
import schedule.model.MoveProposal
import schedule.model.NEW_PLAN_ID
import schedule.model.Now
import schedule.model.Plan
import schedule.model.SlotKind
import schedule.model.Week
import schedule.model.accept
import schedule.model.findMove
import schedule.model.propose
import schedule.model.timeline
import schedule.repository.GoalRepository
import schedule.repository.PlanRepository
import settings.repository.SettingsRepository
import kotlin.math.abs

private val GOAL_EXAMPLES = listOf("Muay Thai, 3 times a week", "Learn to code, 3 hours a week", "Read twice a week")

private const val DAYS_BACK = 365
private const val DAYS_AHEAD = 730

private data class Draft(
    val id: Long?,
    val name: String,
    val start: Int,
    val duration: Int,
    val weekly: Boolean,
    val date: LocalDate,
)

private sealed interface Mode {
    data object Browsing : Mode
    data class PickingDate(val year: Int, val month: Int, val showMonths: Boolean) : Mode
    data class Editing(val draft: Draft, val field: TimeField?) : Mode
    data class Asking(val text: String) : Mode
    data class Reviewing(val proposal: GoalProposal) : Mode
    data class Moving(val proposal: MoveProposal) : Mode
}

@CircuitInject(ScheduleScreenKey::class, AppScope::class)
@Composable
fun SchedulePresenter(
    navigator: Navigator,
    routineRepository: RoutineRepository,
    planRepository: PlanRepository,
    goalRepository: GoalRepository,
    settingsRepository: SettingsRepository,
): ScheduleState {
    val scope = rememberCoroutineScope()
    val routine = routineRepository.routine.collectAsState().value ?: Routine()
    val plans = planRepository.plans.collectAsState().value ?: emptyList()
    val week = remember(routine, plans) { Week(routine, plans) }
    val planForMe = settingsRepository.planForMeEnabled.collectAsState().value ?: false

    var today by remember { mutableStateOf(Now.date()) }
    var now by remember { mutableIntStateOf(Now.minutes()) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(30_000)
            today = Now.date()
            now = Now.minutes()
        }
    }

    val firstDate = remember(today) { today.plus(-DAYS_BACK, DateTimeUnit.DAY) }
    val lastDate = remember(today) { today.plus(DAYS_AHEAD, DateTimeUnit.DAY) }

    var mode by rememberRetained { mutableStateOf<Mode>(Mode.Browsing) }

    // Not retained on purpose: if the screen is recreated mid-request the request is gone too,
    // so the sheet must not come back stuck on "Finding time…".
    var finding by remember { mutableStateOf(false) }
    var findJob by remember { mutableStateOf<Job?>(null) }
    val latestWeek by rememberUpdatedState(week)
    val latestToday by rememberUpdatedState(today)
    var visibleDate by rememberRetained { mutableStateOf(today) }
    var aim by remember { mutableStateOf<LocalDate?>(null) }
    var scrollRequest by remember { mutableStateOf<ScrollRequest?>(null) }

    fun goTo(date: LocalDate) {
        val target = date.coerceIn(firstDate, lastDate)
        aim = target
        scrollRequest = ScrollRequest(
            date = target,
            animate = abs(visibleDate.daysUntil(target)) <= 30,
            id = (scrollRequest?.id ?: 0) + 1,
        )
    }

    fun close() {
        findJob?.cancel()
        mode = Mode.Browsing
    }

    fun editing(transform: (Mode.Editing) -> Mode.Editing) {
        (mode as? Mode.Editing)?.let { mode = transform(it) }
    }

    val proposal = when (val m = mode) {
        is Mode.Reviewing -> m.proposal
        is Mode.Moving -> m.proposal
        else -> null
    }
    val agenda = AgendaUi(
        week = week,
        proposal = proposal,
        reviewing = mode is Mode.Reviewing,
        today = today,
        now = now,
        firstDate = firstDate,
        dayCount = firstDate.daysUntil(lastDate) + 1,
        bottomPadding = if (proposal != null) 288 else 116,
    )

    val overlay = when (val m = mode) {
        Mode.Browsing -> ScheduleOverlay.None
        is Mode.PickingDate -> ScheduleOverlay.DatePicker(m.year, m.month, m.showMonths, visibleDate, today)
        is Mode.Editing -> planSheet(m.draft, m.field, week, routine.ideas)
        is Mode.Asking -> ScheduleOverlay.Goal(m.text, GOAL_EXAMPLES, finding = finding)
        is Mode.Reviewing -> review(m.proposal)
        is Mode.Moving -> move(m.proposal)
    }

    return ScheduleState(
        agenda = agenda,
        monthTitle = if (visibleDate.year == today.year) {
            visibleDate.month.displayName
        } else {
            "${visibleDate.month.displayName.take(3)} ${visibleDate.year}"
        },
        visibleDate = visibleDate,
        scrollRequest = scrollRequest,
        overlay = overlay,
        planForMe = planForMe,
    ) { event ->
        when (event) {
            is ScheduleEvent.VisibleDateChanged -> visibleDate = event.date

            ScheduleEvent.ScrollSettled -> aim = null

            ScheduleEvent.PreviousDay -> goTo((aim ?: visibleDate).plus(-1, DateTimeUnit.DAY))

            ScheduleEvent.NextDay -> goTo((aim ?: visibleDate).plus(1, DateTimeUnit.DAY))

            ScheduleEvent.PreviousWeek -> goTo((aim ?: visibleDate).plus(-7, DateTimeUnit.DAY))

            ScheduleEvent.NextWeek -> goTo((aim ?: visibleDate).plus(7, DateTimeUnit.DAY))

            ScheduleEvent.GoToToday -> goTo(today)

            ScheduleEvent.OpenSettings -> navigator.goTo(SettingsScreenKey)

            ScheduleEvent.Close -> close()

            ScheduleEvent.OpenDatePicker ->
                mode =
                    Mode.PickingDate(visibleDate.year, visibleDate.month.number, showMonths = false)

            ScheduleEvent.ToggleMonths -> (mode as? Mode.PickingDate)?.let {
                mode = it.copy(showMonths = !it.showMonths)
            }

            ScheduleEvent.PickerBack -> (mode as? Mode.PickingDate)?.let { mode = it.shifted(-1) }

            ScheduleEvent.PickerForward -> (mode as? Mode.PickingDate)?.let { mode = it.shifted(1) }

            is ScheduleEvent.PickMonth -> (mode as? Mode.PickingDate)?.let {
                mode =
                    it.copy(month = event.month, showMonths = false)
            }

            is ScheduleEvent.PickDate -> {
                close()
                goTo(event.date)
            }

            is ScheduleEvent.TapFreeTime -> mode = Mode.Editing(
                Draft(null, "", event.start, minOf(90, event.end - event.start), weekly = false, date = event.date),
                field = null,
            )

            is ScheduleEvent.TapPlan -> plans.firstOrNull { it.id == event.planId }?.let { plan ->
                mode = Mode.Editing(
                    Draft(plan.id, plan.name, plan.start, plan.duration, plan.isWeekly, event.date),
                    field = null,
                )
            }

            is ScheduleEvent.DraftNameChanged -> editing { it.copy(draft = it.draft.copy(name = event.name)) }

            is ScheduleEvent.SelectDraftField -> editing {
                it.copy(
                    field = if (it.field ==
                        event.field
                    ) {
                        null
                    } else {
                        event.field
                    },
                )
            }

            is ScheduleEvent.ChangeDraftTime -> editing {
                val d = it.draft
                val range = TimeRange(d.start, d.start + d.duration).let { r ->
                    if (event.field ==
                        TimeField.Start
                    ) {
                        r.withStart(event.minutes, keepDuration = true)
                    } else {
                        r.withEnd(event.minutes)
                    }
                }
                it.copy(draft = d.copy(start = range.start, duration = range.duration))
            }

            ScheduleEvent.ToggleWeekly -> editing { it.copy(draft = it.draft.copy(weekly = !it.draft.weekly)) }

            ScheduleEvent.SaveDraft -> (mode as? Mode.Editing)?.draft?.let { d ->
                val name = d.name.trim()
                if (name.isNotEmpty()) {
                    val existing = plans.firstOrNull { it.id == d.id }
                    val plan = Plan(
                        id = d.id ?: NEW_PLAN_ID,
                        name = name,
                        start = d.start,
                        duration = d.duration,
                        weekday = if (d.weekly) d.date.weekday else null,
                        date = if (d.weekly && existing?.isWeekly == true) existing.date else d.date,
                        skipped = if (d.weekly) existing?.skipped.orEmpty() else emptySet(),
                    )
                    planRepository.update { list -> list.filter { it.id != plan.id } + plan }
                    close()
                }
            }

            ScheduleEvent.RemoveDraft -> (mode as? Mode.Editing)?.draft?.id?.let { id ->
                planRepository.update { list -> list.filter { it.id != id } }
                close()
            }

            ScheduleEvent.CantMakeIt -> (mode as? Mode.Editing)?.draft?.let { d ->
                plans.firstOrNull { it.id == d.id }?.let { plan ->
                    mode = Mode.Moving(week.findMove(plan, d.date, attempt = 0))
                    goTo(d.date)
                }
            }

            ScheduleEvent.OpenGoal -> if (planForMe) {
                mode = Mode.Asking("")
                scope.launch { goalRepository.prepare() }
            }

            is ScheduleEvent.GoalChanged -> (mode as? Mode.Asking)
                ?.takeIf { !finding }
                ?.let { mode = Mode.Asking(event.text) }

            ScheduleEvent.FindTime -> (mode as? Mode.Asking)
                ?.takeIf { !finding && it.text.isNotBlank() }
                ?.let { asking ->
                    finding = true
                    findJob = scope.launch {
                        try {
                            val goal = goalRepository.read(asking.text)
                            if (mode != asking) return@launch
                            val found = latestWeek.propose(goal, latestToday)
                            mode = Mode.Reviewing(found)
                            goTo(found.items.firstOrNull()?.date ?: latestToday)
                        } finally {
                            finding = false
                        }
                    }
                }

            is ScheduleEvent.DropSuggestion -> (mode as? Mode.Reviewing)?.let { m ->
                mode = Mode.Reviewing(m.proposal.copy(items = m.proposal.items.filter { it.id != event.id }))
            }

            is ScheduleEvent.ShowDay -> goTo(event.date)

            ScheduleEvent.Accept -> {
                when (val m = mode) {
                    is Mode.Reviewing -> planRepository.update { it.accept(m.proposal) }
                    is Mode.Moving -> planRepository.update { it.accept(m.proposal) }
                    else -> Unit
                }
                close()
            }

            ScheduleEvent.AnotherTime -> (mode as? Mode.Moving)?.proposal?.let { p ->
                val next = week.findMove(p.plan, p.from, p.attempt + 1)
                mode = Mode.Moving(next)
                next.items.firstOrNull()?.let { goTo(it.date) }
            }
        }
    }
}

private fun Mode.PickingDate.shifted(by: Int): Mode.PickingDate =
    if (showMonths) {
        copy(year = year + by)
    } else {
        val index = year * 12 + (month - 1) + by
        copy(year = index.floorDiv(12), month = index.mod(12) + 1)
    }

private fun planSheet(draft: Draft, field: TimeField?, week: Week, ideas: List<String>): ScheduleOverlay.PlanSheet {
    val end = draft.start + draft.duration
    val clash = week.timeline(draft.date)
        .filter { it.kind != SlotKind.Free && it.name != "Gap" && (it.plan == null || it.plan?.id != draft.id) }
        .firstOrNull { draft.start < it.end && end > it.start }
    return ScheduleOverlay.PlanSheet(
        name = draft.name,
        ideas = ideas.take(5),
        start = draft.start,
        end = end,
        activeField = field,
        weekly = draft.weekly,
        repeatLabel = "Every ${draft.date.dayName}",
        clash = clash?.let { "Overlaps with ${it.name.lowercase()} at ${clock(it.start)}" },
        saveLabel = if (draft.id != null) "Save" else "Add to ${draft.date.dayName}",
        editing = draft.id != null,
    )
}

private fun perWeek(proposal: GoalProposal): String {
    val items = proposal.items
    return when {
        proposal.byHours -> "${duration(items.sumOf { it.duration })} a week"
        items.size == 1 -> "once a week"
        items.size == 2 -> "twice a week"
        else -> "${items.size} times a week"
    }
}

private fun review(proposal: GoalProposal): ScheduleOverlay.Review {
    val items = proposal.items
    val untouched = items.withIndex().all { (i, s) -> s.id == i }
    return ScheduleOverlay.Review(
        title = if (items.isEmpty()) "No sessions left" else "${proposal.name}, ${perWeek(proposal)}",
        why = when {
            items.isEmpty() -> "Close this, or try a smaller goal."
            items.size < proposal.sessions && untouched -> "Only these times are free. Add them?"
            proposal.onQuietDays -> "These times are free, on days with nothing else planned. Add them?"
            else -> "These times are free around your plans. Add them?"
        },
        sessions = items.map {
            SessionChip("${it.date.dayName.take(3)} ${clock(it.start)}", "Show ${it.date.dayName}", it.date)
        },
        acceptLabel = when (items.size) {
            0 -> "Done"
            1 -> "Add 1 session"
            else -> "Add ${items.size} sessions"
        },
    )
}

private fun move(proposal: MoveProposal): ScheduleOverlay.Move {
    val to = proposal.items.firstOrNull()
    return ScheduleOverlay.Move(
        title = if (to != null) "Move ${proposal.plan.name} to ${to.date.dayName}?" else "No other time fits this week",
        why = if (to != null) {
            "Same time, ${clock(to.start)} – ${clock(to.end)}, and nothing else is planned then." +
                if (proposal.plan.isWeekly) " Only this week changes." else ""
        } else {
            "You could make room by moving something else first."
        },
    )
}
