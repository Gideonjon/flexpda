package com.flexplus.pda.data.model

import java.time.LocalDate

data class SaleLine(
    val name: String,
    val quantity: Int,
    val unitPrice: Long,
) {
    val total: Long get() = quantity * unitPrice
}

data class PendingSale(
    val id: String,
    val customer: String,
    val dueDate: LocalDate,
    val lines: List<SaleLine>,
) {
    val total: Long get() = lines.sumOf { it.total }
}
