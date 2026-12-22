package org.freetime.ui.onboarding

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.slack.circuit.codegen.annotations.CircuitInject
import com.slack.circuit.runtime.Navigator
import dev.zacsweers.metro.AppScope
import kotlinx.coroutines.launch
import org.freetime.core.screenkeys.OnboardingScreenKey
import org.freetime.core.screenkeys.ScheduleScreenKey
import org.freetime.designsystem.TimeField
import routine.model.FixedItem
import routine.model.Routine
import routine.model.TimeRange
import routine.model.WEEKDAYS
import routine.model.clock
import routine.model.describeDays
import routine.model.duration
import routine.model.withBedtime
import routine.model.withWake
import routine.repository.RoutineRepository

@CircuitInject(OnboardingScreenKey::class, AppScope::class)
@Composable
fun OnboardingPresenter(
    screen: OnboardingScreenKey,
    navigator: Navigator,
    routineRepository: RoutineRepository,
): OnboardingState {
    val step = OnboardingStep.of(screen.step)
    val routine = routineRepository.routine.collectAsState().value ?: Routine()
    val scope = rememberCoroutineScope()

    var activeField by rememberSaveable { mutableStateOf(TimeField.Start) }
    var openFixedId by rememberSaveable { mutableStateOf<Long?>(null) }
    var fixedField by rememberSaveable { mutableStateOf(TimeField.Start) }
    var ownText by rememberSaveable { mutableStateOf("") }

    // Phones show this on the last step; desktop shows it beside every step.
    val freeDay = remember(routine) { freeDay(routine) }
    val openFixed = routine.fixed.firstOrNull { it.id == openFixedId }

    fun update(transform: (Routine) -> Routine) = routineRepository.update(transform)

    fun updateFixed(id: Long, transform: (FixedItem) -> FixedItem) =
        update { r -> r.copy(fixed = r.fixed.map { if (it.id == id) transform(it) else it }) }

    fun addFixed(name: String) {
        val commute = name == "Commute"
        ownText = ""
        scope.launch {
            val id = routineRepository.addFixedItem(
                FixedItem(
                    id = 0,
                    name = name,
                    start = if (commute) 8 * 60 + 30 else 18 * 60,
                    duration = if (commute) 30 else 60,
                    days = WEEKDAYS,
                ),
            )
            fixedField = TimeField.Start
            openFixedId = id
        }
    }

    fun toggleIdea(name: String) = update { r ->
        r.copy(ideas = if (name in r.ideas) r.ideas - name else r.ideas + name)
    }

    fun leave() {
        if (navigator.peekBackStack().size > 1) navigator.pop() else navigator.resetRoot(ScheduleScreenKey)
    }

    val times = when (step) {
        OnboardingStep.WORK -> TimesUi("From", "To", routine.work.start, routine.work.end, activeField)
        OnboardingStep.SLEEP -> TimesUi("Asleep", "Awake", routine.bedtime, routine.wake, activeField)
        else -> null
    }

    val chips = when (step) {
        OnboardingStep.FIXED_ROUTINE ->
            Routine.SUGGESTED_FIXED
                .filter { name -> routine.fixed.none { it.name == name } }
                .map { ChipUi(it, selected = false) }

        OnboardingStep.IDEAS -> routine.allIdeas.map { ChipUi(it, selected = it in routine.ideas) }

        else -> emptyList()
    }

    return OnboardingState(
        step = step,
        stepLabel = if (screen.fromSettings) "Settings" else "${step.number} of ${OnboardingStep.entries.size}",
        continueLabel = when {
            screen.fromSettings -> "Save"
            step == OnboardingStep.IDEAS -> "See my schedule"
            else -> "Continue"
        },
        times = times,
        workDays = routine.work.days,
        getReady = routine.getReady.takeIf { step == OnboardingStep.SLEEP && screen.fromSettings },
        fixedItems = routine.fixed.map {
            FixedRow(it.id, it.name, "${clock(it.start)} – ${clock(it.end)}, ${describeDays(it.days)}")
        },
        chips = chips,
        ownText = ownText,
        freeDay = freeDay,
        fixedSheet = openFixed?.let {
            FixedSheetUi(it.name, TimesUi("From", "To", it.start, it.end, fixedField), it.days)
        },
    ) { event ->
        when (event) {
            is OnboardingEvent.SelectTimeField -> activeField = event.field

            is OnboardingEvent.ChangeTime -> when (step) {
                OnboardingStep.WORK -> update { r ->
                    val range = TimeRange(r.work.start, r.work.end).let {
                        if (event.field ==
                            TimeField.Start
                        ) {
                            it.withStart(event.minutes, keepDuration = false)
                        } else {
                            it.withEnd(event.minutes)
                        }
                    }
                    r.copy(work = r.work.copy(start = range.start, end = range.end))
                }

                OnboardingStep.SLEEP -> update {
                    if (event.field == TimeField.Start) it.withBedtime(event.minutes) else it.withWake(event.minutes)
                }

                else -> Unit
            }

            is OnboardingEvent.ToggleWorkDay -> update { r ->
                val days = r.work.days
                r.copy(work = r.work.copy(days = if (event.day in days) days - event.day else days + event.day))
            }

            is OnboardingEvent.SetGetReady -> update { it.copy(getReady = event.minutes) }

            is OnboardingEvent.OpenFixedItem -> {
                fixedField = TimeField.Start
                openFixedId = event.id
            }

            is OnboardingEvent.PickChip ->
                if (step == OnboardingStep.FIXED_ROUTINE) addFixed(event.name) else toggleIdea(event.name)

            is OnboardingEvent.OwnTextChanged -> ownText = event.text

            OnboardingEvent.AddOwn -> {
                val name = ownText.trim()
                if (name.isNotEmpty()) {
                    if (step == OnboardingStep.FIXED_ROUTINE) {
                        addFixed(name)
                    } else {
                        update { it.copy(customIdeas = it.customIdeas + name, ideas = it.ideas + name) }
                        ownText = ""
                    }
                }
            }

            is OnboardingEvent.SelectFixedTimeField -> fixedField = event.field

            is OnboardingEvent.ChangeFixedTime -> openFixed?.let { item ->
                updateFixed(item.id) {
                    val range = TimeRange(it.start, it.end).let { r ->
                        if (event.field ==
                            TimeField.Start
                        ) {
                            r.withStart(event.minutes, keepDuration = true)
                        } else {
                            r.withEnd(event.minutes)
                        }
                    }
                    it.copy(start = range.start, duration = range.duration)
                }
            }

            is OnboardingEvent.ToggleFixedDay -> openFixed?.let { item ->
                updateFixed(item.id) {
                    it.copy(
                        days = if (event.day in
                            it.days
                        ) {
                            it.days - event.day
                        } else {
                            it.days + event.day
                        },
                    )
                }
            }

            OnboardingEvent.CloseFixedItem -> openFixedId = null

            OnboardingEvent.RemoveFixedItem -> {
                val id = openFixedId
                openFixedId = null
                update { r -> r.copy(fixed = r.fixed.filter { it.id != id }) }
            }

            OnboardingEvent.Continue -> when {
                screen.fromSettings -> navigator.pop()

                step == OnboardingStep.IDEAS -> {
                    update { it.copy(setupDone = true) }
                    navigator.resetRoot(ScheduleScreenKey)
                }

                else -> navigator.goTo(OnboardingScreenKey(step.number + 1))
            }

            OnboardingEvent.NavigateBack -> leave()
        }
    }
}

// A workday from midnight to midnight in quarter hours, coloured by what fills it.
private fun freeDay(routine: Routine): FreeDayUi {
    val paint = Array(96) { SegmentKind.Free }
    fun fill(from: Int, to: Int, kind: SegmentKind) {
        var m = from
        while (m < to) {
            paint[(m.floorDiv(15) % 96 + 96) % 96] = kind
            m += 15
        }
    }
    val workday = routine.work.days.minOrNull() ?: 0
    fill(routine.bedtime, routine.wake + routine.getReady + 1440, SegmentKind.Sleep)
    routine.fixed.filter { workday in it.days }.forEach { fill(it.start, it.end, SegmentKind.Fixed) }
    if (routine.work.days.isNotEmpty()) fill(routine.work.start, routine.work.end, SegmentKind.Work)

    val segments = mutableListOf<DaySegment>()
    paint.forEach { kind ->
        val last = segments.lastOrNull()
        if (last != null && last.kind == kind) {
            segments[segments.lastIndex] = last.copy(quarters = last.quarters + 1)
        } else {
            segments += DaySegment(kind, 1)
        }
    }
    val shown = segments.map {
        if (it.kind == SegmentKind.Free &&
            it.quarters < 3
        ) {
            it.copy(kind = SegmentKind.TooShort)
        } else {
            it
        }
    }
    val free = shown.filter { it.kind == SegmentKind.Free }.sumOf { it.quarters * 15 }
    return FreeDayUi("${duration(free)} free on a workday", shown)
}
