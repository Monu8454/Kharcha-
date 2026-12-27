package com.example.util

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToLong

object CurrencyFormatter {

    /**
     * Formats an amount using the Indian numbering system (e.g., ₹1,25,000 or ₹450.50).
     */
    fun formatRupee(amount: Double, showSign: Boolean = false, isIncome: Boolean = false): String {
        val absolute = abs(amount)
        val roundedPaise = (absolute * 100.0).roundToLong()
        val rupees = roundedPaise / 100L
        val paise = roundedPaise % 100L

        val formattedRupees = formatIndianGrouping(rupees)
        val numberPart = if (paise == 0L) {
            formattedRupees
        } else {
            "$formattedRupees.${paise.toString().padStart(2, '0')}"
        }

        val prefix = when {
            showSign && isIncome -> "+₹"
            showSign && !isIncome -> "-₹"
            amount < 0.0 -> "-₹"
            else -> "₹"
        }
        return "$prefix$numberPart"
    }

    private fun formatIndianGrouping(value: Long): String {
        val digits = value.toString()
        if (digits.length <= 3) return digits
        val lastThree = digits.takeLast(3)
        val remaining = digits.dropLast(3)
        val grouped = remaining
            .reversed()
            .chunked(2)
            .joinToString(",")
            .reversed()
        return "$grouped,$lastThree"
    }

    fun formatCompact(amount: Double): String {
        val absVal = abs(amount)
        return when {
            absVal >= 1_00_00_000 -> "₹%.1fCr".format(Locale.US, absVal / 1_00_00_000.0)
            absVal >= 1_00_000 -> "₹%.1fL".format(Locale.US, absVal / 1_00_000.0)
            absVal >= 1_000 -> "₹%.1fK".format(Locale.US, absVal / 1_000.0)
            else -> formatRupee(absVal)
        }
    }
}

object DateFormatter {
    private val monthYearFormat = SimpleDateFormat("MMMM yyyy", Locale.ENGLISH)
    private val shortDateFormat = SimpleDateFormat("d MMM yyyy", Locale.ENGLISH)
    private val dayMonthFormat = SimpleDateFormat("d MMM", Locale.ENGLISH)
    private val timeFormat = SimpleDateFormat("h:mm a", Locale.ENGLISH)
    private val weekdayDateFormat = SimpleDateFormat("EEE, d MMM", Locale.ENGLISH)

    fun formatMonthYear(year: Int, monthZeroBased: Int): String {
        val cal = Calendar.getInstance().apply {
            clear()
            set(year, monthZeroBased, 1)
        }
        return monthYearFormat.format(cal.time)
    }

    fun formatDateLabel(timestamp: Long): String {
        val target = Calendar.getInstance().apply { timeInMillis = timestamp }
        val today = Calendar.getInstance()
        val yesterday = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -1) }

        return when {
            isSameDay(target, today) -> "Aaj • ${dayMonthFormat.format(Date(timestamp))}"
            isSameDay(target, yesterday) -> "Kal • ${dayMonthFormat.format(Date(timestamp))}"
            else -> weekdayDateFormat.format(Date(timestamp))
        }
    }

    fun formatShortDate(timestamp: Long): String = shortDateFormat.format(Date(timestamp))

    fun formatTime(timestamp: Long): String = timeFormat.format(Date(timestamp))

    fun monthBounds(year: Int, monthZeroBased: Int): Pair<Long, Long> {
        val start = Calendar.getInstance().apply {
            set(year, monthZeroBased, 1, 0, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis

        val end = Calendar.getInstance().apply {
            timeInMillis = start
            add(Calendar.MONTH, 1)
        }.timeInMillis - 1L

        return start to end
    }

    fun dayBucketKey(timestamp: Long): Int {
        val cal = Calendar.getInstance().apply { timeInMillis = timestamp }
        return cal.get(Calendar.YEAR) * 1000 + cal.get(Calendar.DAY_OF_YEAR)
    }

    private fun isSameDay(a: Calendar, b: Calendar): Boolean =
        a.get(Calendar.YEAR) == b.get(Calendar.YEAR) &&
            a.get(Calendar.DAY_OF_YEAR) == b.get(Calendar.DAY_OF_YEAR)
}
