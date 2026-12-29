package com.kamalahmed.prayerapp.core.i18n

import androidx.annotation.PluralsRes
import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.platform.LocalConfiguration

/**
 * Drop-in replacements for Compose's stringResource that read from [L], so every screen uses the same
 * language as notifications and widgets even if a host context still carries another locale.
 */
@Composable
@ReadOnlyComposable
fun stringResource(@StringRes id: Int): String {
    LocalConfiguration.current
    return L.s(id)
}

@Composable
@ReadOnlyComposable
fun stringResource(@StringRes id: Int, vararg formatArgs: Any): String {
    LocalConfiguration.current
    return L.s(id, *formatArgs)
}

@Composable
@ReadOnlyComposable
fun pluralStringResource(@PluralsRes id: Int, count: Int): String {
    LocalConfiguration.current
    return L.rawPlural(id, count)
}

@Composable
@ReadOnlyComposable
fun pluralStringResource(@PluralsRes id: Int, count: Int, vararg formatArgs: Any): String {
    LocalConfiguration.current
    return L.p(id, count, *formatArgs)
}
