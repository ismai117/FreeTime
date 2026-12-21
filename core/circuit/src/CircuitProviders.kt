package org.freetime.core.circuit

import com.slack.circuit.foundation.Circuit
import com.slack.circuit.runtime.presenter.Presenter
import com.slack.circuit.runtime.screen.CircuitSaver
import com.slack.circuit.runtime.ui.Ui
import com.slack.circuit.serialization.CircuitSerializerRegistration
import com.slack.circuit.serialization.SerializableCircuitSaver
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesTo
import dev.zacsweers.metro.Multibinds
import dev.zacsweers.metro.Provides
import dev.zacsweers.metro.SingleIn

/**
 * Builds the app's [Circuit] from everything the ui modules contribute.
 *
 * Metro generates a presenter and UI factory for each `@CircuitInject` function, and a
 * serializer registration for each `@CircuitSerializable` screen key, and collects them into
 * the sets below.
 */
@ContributesTo(AppScope::class)
interface CircuitProviders {
    @Multibinds
    fun circuitSerializerRegistrations(): Set<CircuitSerializerRegistration>

    /** Saves the back stack with kotlinx.serialization, so it survives process death on Android. */
    @Provides
    fun provideCircuitSaver(
        registrations: Set<CircuitSerializerRegistration>,
    ): CircuitSaver = SerializableCircuitSaver(registrations)

    @Provides
    @SingleIn(AppScope::class)
    fun provideCircuit(
        presenterFactories: Set<Presenter.Factory>,
        uiFactories: Set<Ui.Factory>,
        circuitSaver: CircuitSaver,
    ): Circuit = Circuit.Builder()
        .addPresenterFactories(presenterFactories)
        .addUiFactories(uiFactories)
        .setCircuitSaver(circuitSaver)
        .build()
}
