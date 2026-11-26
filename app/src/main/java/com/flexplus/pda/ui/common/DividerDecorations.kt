package com.flexplus.pda.ui.common

import android.content.Context
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.flexplus.pda.R
import com.flexplus.pda.util.dp
import com.google.android.material.divider.MaterialDividerItemDecoration

fun Context.listDivider() = MaterialDividerItemDecoration(this, LinearLayoutManager.VERTICAL).apply {
    dividerColor = ContextCompat.getColor(this@listDivider, R.color.stroke_light)
    dividerInsetStart = dp(16)
    dividerInsetEnd = dp(16)
    isLastItemDecorated = false
}
