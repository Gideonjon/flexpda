package com.flexplus.pda.ui.common

import androidx.annotation.ColorRes
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.flexplus.pda.R

/** The dashboard grid, in display order. */
enum class QuickAction(
    @StringRes val label: Int,
    @DrawableRes val icon: Int,
    @ColorRes val tint: Int,
) {
    SELL(R.string.qa_sell, R.drawable.ic_cart, R.color.qa_blue),
    STOCK_ITEM(R.string.qa_stock_item, R.drawable.ic_cube, R.color.qa_teal),
    CUSTOMERS(R.string.qa_customers, R.drawable.ic_customers, R.color.qa_green),
    SALES_REPORT(R.string.qa_sales_report, R.drawable.ic_chart, R.color.qa_coral),
    CUSTOMER_BALANCES(R.string.qa_customer_balances, R.drawable.ic_id_card, R.color.qa_green),
    RECEIVE_GOODS(R.string.qa_receive_goods, R.drawable.ic_trolley, R.color.qa_purple),
    STOCK_BALANCES(R.string.qa_stock_balances, R.drawable.ic_cube, R.color.qa_sky),
    CUSTOMER_PAYMENTS(R.string.qa_customer_payments, R.drawable.ic_payment, R.color.qa_blue),
    CREDIT_SALES(R.string.qa_credit_sales, R.drawable.ic_card, R.color.qa_red),
    PRICE_LIST(R.string.qa_price_list, R.drawable.ic_tag, R.color.qa_amber),
}
