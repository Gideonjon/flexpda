package com.flexplus.pda.ui.common

import android.content.Context
import android.content.res.ColorStateList
import android.widget.TextView
import androidx.annotation.ColorRes
import androidx.core.content.ContextCompat
import com.flexplus.pda.R
import java.time.LocalDate
import java.time.temporal.ChronoUnit

enum class DueTone(@ColorRes val background: Int, @ColorRes val foreground: Int) {
    URGENT(R.color.due_red_bg, R.color.due_red_fg),
    SOON(R.color.due_orange_bg, R.color.due_orange_fg),
    LATER(R.color.due_blue_bg, R.color.due_blue_fg),
}

data class DueStatus(val label: String, val tone: DueTone)

fun Context.dueStatus(dueDate: LocalDate, today: LocalDate = LocalDate.now()): DueStatus {
    val days = ChronoUnit.DAYS.between(today, dueDate).toInt()
    return when {
        days < 0 -> DueStatus(resources.getQuantityString(R.plurals.overdue_days, -days, -days), DueTone.URGENT)
        days == 0 -> DueStatus(getString(R.string.due_today), DueTone.URGENT)
        days == 1 -> DueStatus(getString(R.string.due_tomorrow), DueTone.SOON)
        else -> DueStatus(getString(R.string.due_in_days, days), DueTone.LATER)
    }
}

/** Styles a pill TextView (background = bg_due_badge) for the given due date. */
fun TextView.bindDueBadge(dueDate: LocalDate) {
    val status = context.dueStatus(dueDate)
    text = status.label
    setTextColor(ContextCompat.getColor(context, status.tone.foreground))
    backgroundTintList = ColorStateList.valueOf(ContextCompat.getColor(context, status.tone.background))
}
