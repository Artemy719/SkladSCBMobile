package ru.sklad.scb.util

/** Одноразовое событие для LiveData (сообщение, переход между экранами). */
class Event<out T>(private val content: T) {
    private var handled = false

    fun getContentIfNotHandled(): T? =
        if (handled) null else {
            handled = true
            content
        }
}
