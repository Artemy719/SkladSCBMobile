package ru.sklad.scb.ui.stock

import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.asLiveData
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import ru.sklad.scb.data.SkladRepository
import ru.sklad.scb.data.StockItem
import ru.sklad.scb.util.StockFilter

/** Логика экрана остатков: список материалов и поиск по названию. */
class StockViewModel(repository: SkladRepository) : ViewModel() {

    private val query = MutableStateFlow("")

    val items: LiveData<List<StockItem>> =
        combine(repository.observeStock(), query) { list, text -> StockFilter.filter(list, text) }
            .asLiveData()

    fun setQuery(text: String) {
        query.value = text
    }
}
