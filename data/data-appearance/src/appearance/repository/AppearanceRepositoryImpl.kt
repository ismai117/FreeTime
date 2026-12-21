package appearance.repository

import appearance.model.ThemeMode
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.SingleIn
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

@SingleIn(AppScope::class)
@ContributesBinding(AppScope::class)
internal class AppearanceRepositoryImpl : AppearanceRepository {
    private val state = MutableStateFlow<ThemeMode?>(null)

    override val themeMode: StateFlow<ThemeMode?> = state.asStateFlow()

    override fun setThemeMode(mode: ThemeMode) {
        state.value = mode
    }
}
