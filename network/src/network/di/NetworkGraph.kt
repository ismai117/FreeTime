package network.di

import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.BindingContainer
import dev.zacsweers.metro.ContributesTo
import dev.zacsweers.metro.Provides
import dev.zacsweers.metro.SingleIn
import io.ktor.client.HttpClient
import io.ktor.client.plugins.HttpTimeout

@ContributesTo(AppScope::class)
@BindingContainer
object NetworkGraph {
    // The engine comes from the platform: OkHttp on Android, URLSession on iOS.
    @Provides
    @SingleIn(AppScope::class)
    fun provideHttpClient(): HttpClient = HttpClient {
        expectSuccess = false
        install(HttpTimeout) {
            connectTimeoutMillis = 15_000
            // No limit on the whole request, since a model takes minutes, but give up if it stalls.
            socketTimeoutMillis = 30_000
        }
    }
}
