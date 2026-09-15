package com.liquilabs.vankoo.investor.core.format

import androidx.compose.runtime.Composable
import kotlinx.datetime.TimeZone
import kotlinx.datetime.number
import kotlinx.datetime.toLocalDateTime
import org.jetbrains.compose.resources.stringArrayResource
import org.jetbrains.compose.resources.stringResource
import vankoo.shared.generated.resources.Res
import vankoo.shared.generated.resources.date_long_format
import vankoo.shared.generated.resources.month_long
import vankoo.shared.generated.resources.month_short
import kotlin.time.ExperimentalTime
import kotlin.time.Instant

/**
 * `6 sep` — the day and a three-letter month, in the phone's zone and the app's
 * language.
 *
 * Composable because the month names are string resources, so a screen already
 * showing dates follows a change of language like every other label on it. The
 * ordinal form the mockups use for a single, prominent date («8 de septiembre de
 * 2026, 10:14») is [formatLongDateTime].
 */
@OptIn(ExperimentalTime::class)
@Composable
fun formatShortDate(instant: Instant): String {
    val local = instant.toLocalDateTime(TimeZone.currentSystemDefault())
    val months = stringArrayResource(Res.array.month_short)
    return "${local.day} ${months[local.month.number - 1]}"
}

@OptIn(ExperimentalTime::class)
@Composable
fun formatLongDateTime(instant: Instant): String {
    val local = instant.toLocalDateTime(TimeZone.currentSystemDefault())
    val months = stringArrayResource(Res.array.month_long)
    val minute = local.minute.toString().padStart(2, '0')
    // The order of day, month and year is the language's business, so it lives in
    // the resource as positional arguments and not here.
    return stringResource(
        Res.string.date_long_format,
        local.day.toString(),
        months[local.month.number - 1],
        local.year.toString(),
        "${local.hour}:$minute",
    )
}
