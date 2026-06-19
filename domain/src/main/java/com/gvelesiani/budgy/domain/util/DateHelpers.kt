package com.gvelesiani.budgy.domain.util

import java.util.Calendar

fun ordinal(day: Int): String {
    val suffix = when {
        day in 11..13 -> "th"
        day % 10 == 1 -> "st"
        day % 10 == 2 -> "nd"
        day % 10 == 3 -> "rd"
        else -> "th"
    }
    return "$day$suffix"
}

fun relativeDate(timestamp: Long): String {
    val now = Calendar.getInstance()
    val txCal = Calendar.getInstance().apply { timeInMillis = timestamp }

    val nowYear  = now.get(Calendar.YEAR)
    val nowMonth = now.get(Calendar.MONTH)
    val nowDay   = now.get(Calendar.DAY_OF_YEAR)

    val txYear   = txCal.get(Calendar.YEAR)
    val txMonth  = txCal.get(Calendar.MONTH)
    val txDay    = txCal.get(Calendar.DAY_OF_YEAR)

    return when {
        txYear == nowYear && txDay == nowDay       -> "Today"
        txYear == nowYear && txDay == nowDay - 1   -> "Yesterday"
        txYear == nowYear && txMonth == nowMonth   -> "This month"
        txYear == nowYear && txMonth == nowMonth - 1 -> "Last month"
        else -> {
            val month = txCal.getDisplayName(Calendar.MONTH, Calendar.SHORT, java.util.Locale.getDefault()) ?: ""
            "$month ${txCal.get(Calendar.YEAR)}"
        }
    }
}
