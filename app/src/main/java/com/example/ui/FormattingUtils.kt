package com.example.ui

import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToLong

object FormattingUtils {
    private val symbols = DecimalFormatSymbols(Locale.ENGLISH)
    private val decimalFormat = DecimalFormat("#,##0.##", symbols)
    private val dateFormat = SimpleDateFormat("dd MMM yyyy", Locale.ENGLISH)

    fun formatDate(timestamp: Long): String {
        return dateFormat.format(Date(timestamp))
    }

    /**
     * Formats numbers with South Asian grouping (e.g., 1,25,000) and Taka symbol ৳.
     */
    fun formatTaka(amount: Double): String {
        val isNegative = amount < 0
        val absVal = abs(amount)
        val roundedTwoDecimals = (absVal * 100.0).roundToLong() / 100.0
        val wholePart = roundedTwoDecimals.toLong()
        val fracPart = ((roundedTwoDecimals - wholePart) * 100.0).roundToLong()

        val groupedWhole = formatSouthAsianGrouping(wholePart)
        val formattedNumber = if (fracPart > 0) {
            val fracStr = fracPart.toString().padStart(2, '0').trimEnd('0')
            "$groupedWhole.$fracStr"
        } else {
            groupedWhole
        }
        return if (isNegative) "-৳ $formattedNumber" else "৳ $formattedNumber"
    }

    fun formatCompactTaka(amount: Double): String {
        val absVal = abs(amount)
        val prefix = if (amount < 0) "-৳ " else "৳ "
        return when {
            absVal >= 10_000_000.0 -> "$prefix${formatNumber(absVal / 10_000_000.0)} কোটি"
            absVal >= 100_000.0 -> "$prefix${formatNumber(absVal / 100_000.0)} লক্ষ"
            else -> formatTaka(amount)
        }
    }

    fun formatNumber(value: Double): String {
        return decimalFormat.format(value)
    }

    fun formatEditableNumber(value: Double): String {
        if (value == 0.0) return ""
        val asLong = value.toLong()
        return if (value == asLong.toDouble()) asLong.toString() else value.toString()
    }

    private fun formatSouthAsianGrouping(number: Long): String {
        val str = number.toString()
        if (str.length <= 3) return str
        val lastThree = str.takeLast(3)
        val remaining = str.dropLast(3)
        val sb = StringBuilder()
        var count = 0
        for (i in remaining.length - 1 downTo 0) {
            sb.append(remaining[i])
            count++
            if (count == 2 && i != 0) {
                sb.append(',')
                count = 0
            }
        }
        return sb.reverse().toString() + "," + lastThree
    }
}
