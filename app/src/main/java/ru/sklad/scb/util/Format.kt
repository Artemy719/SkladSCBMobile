package ru.sklad.scb.util

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Форматирование чисел и дат для вывода на экран. */
object Format {

    private val RU: Locale = Locale.forLanguageTag("ru")

    /** Число без лишних нулей: 12 или 2,5. */
    fun number(value: Double): String =
        if (value % 1.0 == 0.0) value.toLong().toString()
        else String.format(RU, "%.2f", value).trimEnd('0').trimEnd(',')

    /** Количество вместе с единицей измерения, например «12 шт». */
    fun qty(value: Double, unit: String): String = "${number(value)} $unit"

    fun date(millis: Long): String = SimpleDateFormat("dd.MM.yyyy", RU).format(Date(millis))
}
