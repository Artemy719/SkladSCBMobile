package ru.sklad.scb.util

import ru.sklad.scb.data.StockItem

/** Поиск по списку остатков и проверка минимального остатка. */
object StockFilter {

    fun filter(items: List<StockItem>, query: String): List<StockItem> {
        val text = query.trim()
        if (text.isEmpty()) return items
        return items.filter { it.name.contains(text, ignoreCase = true) }
    }

    fun isLow(item: StockItem): Boolean = item.stock < item.minStock
}
