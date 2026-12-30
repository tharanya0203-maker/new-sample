package com.foodprep.readiness.ui.util

import com.foodprep.readiness.domain.model.UnitSystem
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.abs

object Formatters {
    private val dateFormatter = DateTimeFormatter.ofPattern("MMM d, yyyy", Locale.US)
    private val shortDateFormatter = DateTimeFormatter.ofPattern("MMM d", Locale.US)
    private val logTimeFormatter = DateTimeFormatter.ofPattern("MMM d, HH:mm", Locale.US)

    private const val LITERS_PER_GALLON = 3.78541

    fun formatDate(date: LocalDate): String = date.format(dateFormatter)

    fun formatShortDate(date: LocalDate): String = date.format(shortDateFormatter)

    fun formatTimestamp(instant: Instant): String =
        instant.atZone(ZoneId.systemDefault()).format(logTimeFormatter)

    fun formatCalories(kcal: Long): String = when {
        abs(kcal) >= 1_000_000 -> String.format(Locale.US, "%.2fM kcal", kcal / 1_000_000.0)
        abs(kcal) >= 10_000 -> String.format(Locale.US, "%,.1fk kcal", kcal / 1_000.0)
        else -> String.format(Locale.US, "%,d kcal", kcal)
    }

    fun formatDays(days: Double): String = when {
        days >= 100 -> String.format(Locale.US, "%.0f days", days)
        days == 1.0 -> "1.0 day"
        else -> String.format(Locale.US, "%.1f days", days)
    }

    fun formatVolume(liters: Double, unitSystem: UnitSystem): String {
        return when (unitSystem) {
            UnitSystem.METRIC -> String.format(Locale.US, "%.1f L", liters)
            UnitSystem.IMPERIAL -> String.format(Locale.US, "%.1f gal", liters / LITERS_PER_GALLON)
        }
    }

    fun formatExpiryRelative(daysUntilExpiry: Long): String = when {
        daysUntilExpiry < -1 -> "${abs(daysUntilExpiry)}d overdue"
        daysUntilExpiry == -1L -> "1d overdue"
        daysUntilExpiry == 0L -> "Expires today"
        daysUntilExpiry == 1L -> "Tomorrow"
        daysUntilExpiry < 60 -> "In ${daysUntilExpiry}d"
        daysUntilExpiry < 730 -> "In ${daysUntilExpiry / 30} mo"
        else -> String.format(Locale.US, "In %.1f yr", daysUntilExpiry / 365.0)
    }
}
