package ru.sklad.scb

/**
 * Повторяет проверку, пока она не выполнится или не истечёт время ожидания.
 * Нужна потому, что запросы к базе данных выполняются в фоновом потоке.
 */
fun waitUntil(timeoutMs: Long = 5000, check: () -> Unit) {
    val end = System.currentTimeMillis() + timeoutMs
    while (true) {
        try {
            check()
            return
        } catch (e: Throwable) {
            if (System.currentTimeMillis() > end) throw e
            Thread.sleep(100)
        }
    }
}
