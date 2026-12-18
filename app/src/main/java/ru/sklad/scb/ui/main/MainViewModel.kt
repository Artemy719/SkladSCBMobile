package ru.sklad.scb.ui.main

import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.asLiveData
import ru.sklad.scb.data.SkladRepository

/** Логика главного экрана: количество заявок в обработке. */
class MainViewModel(repository: SkladRepository, employeeId: Long) : ViewModel() {
    val newRequestsCount: LiveData<Int> = repository.observeNewCount(employeeId).asLiveData()
}
