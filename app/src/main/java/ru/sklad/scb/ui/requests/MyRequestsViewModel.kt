package ru.sklad.scb.ui.requests

import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.asLiveData
import ru.sklad.scb.data.RequestItem
import ru.sklad.scb.data.SkladRepository

/** Логика экрана «Мои заявки»: список заявок текущего электромеханика. */
class MyRequestsViewModel(repository: SkladRepository, employeeId: Long) : ViewModel() {
    val requests: LiveData<List<RequestItem>> = repository.observeRequests(employeeId).asLiveData()
}
