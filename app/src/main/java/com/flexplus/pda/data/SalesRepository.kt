package com.flexplus.pda.data

import com.flexplus.pda.data.model.PendingSale
import com.flexplus.pda.data.model.SaleLine
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.time.LocalDate

/** In-memory pending sales. Due dates are relative to today so the badges always look right. */
class SalesRepository {

    private val _pendingSales = MutableStateFlow(sampleSales())
    val pendingSales: StateFlow<List<PendingSale>> = _pendingSales.asStateFlow()

    fun completeSale(id: String) {
        _pendingSales.update { sales -> sales.filterNot { it.id == id } }
    }

    fun reset() {
        _pendingSales.value = sampleSales()
    }

    private fun sampleSales(): List<PendingSale> {
        val today = LocalDate.now()
        return listOf(
            PendingSale(
                id = "PS-000124", customer = "John Doe", dueDate = today,
                lines = listOf(SaleLine("Rice 50kg", 1, 28_000), SaleLine("Vegetable Oil 1L", 2, 2_250)),
            ),
            PendingSale(
                id = "PS-000125", customer = "Faith Stores", dueDate = today.plusDays(1),
                lines = listOf(SaleLine("Noodles (carton)", 3, 5_500), SaleLine("Sugar 1kg", 1, 2_250)),
            ),
            PendingSale(
                id = "PS-000126", customer = "Adewale Ltd", dueDate = today.plusDays(2),
                lines = listOf(SaleLine("Cement 50kg", 6, 8_200), SaleLine("Roofing Nails (box)", 2, 2_500)),
            ),
            PendingSale(
                id = "PS-000127", customer = "Chidi & Sons", dueDate = today.plusDays(4),
                lines = listOf(SaleLine("Milk Tin 400g", 8, 1_300), SaleLine("Bar Soap", 4, 500)),
            ),
            PendingSale(
                id = "PS-000128", customer = "Bola Ventures", dueDate = today.plusDays(6),
                lines = listOf(SaleLine("Rice 50kg", 2, 28_000), SaleLine("Beans 25kg", 1, 20_300)),
            ),
        )
    }
}
