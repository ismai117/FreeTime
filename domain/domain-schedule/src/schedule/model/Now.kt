package schedule.model

import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Clock

object Now {
    private fun local() = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault())

    fun date(): LocalDate = local().date

    fun minutes(): Int = local().let { it.hour * 60 + it.minute }
}
