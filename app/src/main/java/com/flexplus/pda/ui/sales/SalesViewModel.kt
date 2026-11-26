package com.flexplus.pda.ui.sales

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.flexplus.pda.data.model.PendingSale
import com.flexplus.pda.flexApp
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map

class SalesViewModel(app: Application) : AndroidViewModel(app) {

    private val repository = app.flexApp.salesRepository

    val pendingSales: StateFlow<List<PendingSale>> = repository.pendingSales

    /** Emits null once the sale is completed (removed from the pending list). */
    fun sale(id: String): Flow<PendingSale?> = repository.pendingSales.map { list -> list.find { it.id == id } }

    fun complete(id: String) = repository.completeSale(id)
}
