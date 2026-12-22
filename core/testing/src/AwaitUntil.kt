package org.freetime.core.testing

import app.cash.turbine.ReceiveTurbine

// Skips states until one matches, e.g. until the saved data has loaded.
suspend fun <T> ReceiveTurbine<T>.awaitUntil(predicate: (T) -> Boolean): T {
    var item = awaitItem()
    while (!predicate(item)) item = awaitItem()
    return item
}
