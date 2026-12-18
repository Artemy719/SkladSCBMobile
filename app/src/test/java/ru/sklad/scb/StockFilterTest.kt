package ru.sklad.scb

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import ru.sklad.scb.data.StockItem
import ru.sklad.scb.util.Format
import ru.sklad.scb.util.StockFilter

/** Модульные тесты поиска по остаткам и форматирования количества. */
class StockFilterTest {

    private val items = listOf(
        StockItem(1, "Реле НМШ1-1440", "шт", 5.0, 3.0),
        StockItem(2, "Реле АНШ2-1230", "шт", 3.0, 6.0),
        StockItem(3, "Кабель СЦБ СБПу 7х1,0", "м", 100.0, 120.0)
    )

    @Test
    fun search_ignoresCase() {
        val result = StockFilter.filter(items, "реле")
        assertEquals(2, result.size)
    }

    @Test
    fun emptySearch_returnsAll() {
        assertEquals(3, StockFilter.filter(items, "  ").size)
    }

    @Test
    fun lowStock_isDetected() {
        assertTrue(StockFilter.isLow(items[0]))
        assertFalse(StockFilter.isLow(items[1]))
    }

    @Test
    fun quantity_isFormattedWithUnit() {
        assertEquals("12 шт", Format.qty(12.0, "шт"))
        assertEquals("2,5 м", Format.qty(2.5, "м"))
        assertEquals("0,25 кг", Format.qty(0.25, "кг"))
    }
}
