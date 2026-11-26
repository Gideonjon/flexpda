package com.flexplus.pda.ui.dashboard

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.flexplus.pda.data.model.PendingSale
import com.flexplus.pda.flexApp
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import java.time.LocalDate

data class DashboardUiState(
    val storeName: String,
    val phone: String,
    val accountYear: Int,
    val pendingPreview: List<PendingSale>,
    val pendingCount: Int,
)

class DashboardViewModel(app: Application) : AndroidViewModel(app) {

    private val session = app.flexApp.session
    private val sales = app.flexApp.salesRepository

    private val accountYear = MutableStateFlow(session.accountYear)

    /** Current year plus the two before it, newest first. */
    val availableYears: List<Int> = LocalDate.now().year.let { year -> (year downTo year - 2).toList() }

    val uiState: StateFlow<DashboardUiState> = combine(sales.pendingSales, accountYear) { pending, year ->
        buildState(pending, year)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = buildState(sales.pendingSales.value, accountYear.value),
    )

    fun selectAccountYear(year: Int) {
        session.accountYear = year
        accountYear.value = year
    }

    fun logout() {
        session.logout()
        sales.reset()
    }

    private fun buildState(pending: List<PendingSale>, year: Int) = DashboardUiState(
        storeName = session.storeName.orEmpty(),
        phone = session.phone.orEmpty(),
        accountYear = year,
        pendingPreview = pending.sortedBy { it.dueDate }.take(PREVIEW_COUNT),
        pendingCount = pending.size,
    )

    private companion object {
        const val PREVIEW_COUNT = 3
    }
}
