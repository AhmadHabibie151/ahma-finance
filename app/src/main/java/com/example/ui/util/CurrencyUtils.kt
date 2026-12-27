package com.example.ui.util

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

object CurrencyUtils {
    private val indonesiaLocale: Locale = Locale.Builder()
        .setLanguage("id")
        .setRegion("ID")
        .build()

    fun formatRp(amount: Long): String {
        val negative = amount < 0
        val formattedDigits = formatDigitsWithDots(if (negative) -amount else amount)
        return if (negative) "-Rp $formattedDigits" else "Rp $formattedDigits"
    }

    fun formatDigitsWithDots(value: Long): String {
        val raw = value.toString()
        if (raw.length <= 3) return raw
        val sb = StringBuilder()
        var count = 0
        for (i in raw.length - 1 downTo 0) {
            if (count > 0 && count % 3 == 0) {
                sb.append('.')
            }
            sb.append(raw[i])
            count++
        }
        return sb.reverse().toString()
    }

    fun parseDigits(input: String): Long {
        val digitsOnly = buildString {
            for (ch in input) {
                if (ch.isDigit()) append(ch)
            }
        }
        if (digitsOnly.isEmpty()) return 0L
        return digitsOnly.take(15).toLongOrNull() ?: 0L
    }

    fun formatAmountInput(input: String): String {
        val parsed = parseDigits(input)
        return if (parsed > 0L) formatDigitsWithDots(parsed) else ""
    }

    fun getTodayIso(): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        return sdf.format(Date())
    }

    fun getCurrentYearMonth(): String {
        val sdf = SimpleDateFormat("yyyy-MM", Locale.US)
        return sdf.format(Date())
    }

    fun shiftYearMonth(yearMonth: String, deltaMonths: Int): String {
        return try {
            val fmt = SimpleDateFormat("yyyy-MM", Locale.US)
            val date = fmt.parse(yearMonth) ?: return yearMonth
            val cal = Calendar.getInstance().apply {
                time = date
                add(Calendar.MONTH, deltaMonths)
            }
            fmt.format(cal.time)
        } catch (_: Exception) {
            yearMonth
        }
    }

    fun formatYearMonthDisplay(yearMonth: String): String {
        return try {
            val inFmt = SimpleDateFormat("yyyy-MM", Locale.US)
            val date = inFmt.parse(yearMonth) ?: return yearMonth
            val outFmt = SimpleDateFormat("MMMM yyyy", indonesiaLocale)
            outFmt.format(date)
        } catch (_: Exception) {
            yearMonth
        }
    }

    fun getTodayDisplay(): String {
        val sdf = SimpleDateFormat("EEEE, d MMM yyyy", indonesiaLocale)
        return sdf.format(Date())
    }

    fun formatShortDate(isoDate: String): String {
        return try {
            val inFmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            val date = inFmt.parse(isoDate) ?: return isoDate
            val outFmt = SimpleDateFormat("d MMM yyyy", indonesiaLocale)
            outFmt.format(date)
        } catch (_: Exception) {
            isoDate
        }
    }

    fun millisToIsoDate(utcMillis: Long): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        sdf.timeZone = java.util.TimeZone.getTimeZone("UTC")
        return sdf.format(Date(utcMillis))
    }

    fun isoDateToUtcMillis(isoDate: String): Long? {
        return try {
            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            sdf.timeZone = java.util.TimeZone.getTimeZone("UTC")
            sdf.parse(isoDate)?.time
        } catch (_: Exception) {
            null
        }
    }

    fun daysUntil(isoDate: String): Long? {
        return try {
            val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            val target = fmt.parse(isoDate) ?: return null
            val today = fmt.parse(getTodayIso()) ?: return null
            val diffMillis = target.time - today.time
            TimeUnit.MILLISECONDS.toDays(diffMillis)
        } catch (_: Exception) {
            null
        }
    }

    fun formatTime(hour: Int, minute: Int): String {
        return String.format(Locale.US, "%02d:%02d", hour.coerceIn(0, 23), minute.coerceIn(0, 59))
    }

    fun shiftIsoDate(isoDate: String, deltaDays: Int): String {
        return try {
            val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            val date = fmt.parse(isoDate) ?: return isoDate
            val cal = Calendar.getInstance().apply {
                time = date
                add(Calendar.DAY_OF_YEAR, deltaDays)
            }
            fmt.format(cal.time)
        } catch (_: Exception) {
            isoDate
        }
    }
}
