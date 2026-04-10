package dev.brunodsf05.sweetagenda.core.extension

import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey

/**
 * Navigates to [screen].
 */
fun NavBackStack<NavKey>.goTo(screen: NavKey) {
    add(screen)
}

/**
 * Navigates to the previous screen if possible.
 */
fun NavBackStack<NavKey>.goBack() {
    if (size <= 1) return
    removeLastOrNull()
}