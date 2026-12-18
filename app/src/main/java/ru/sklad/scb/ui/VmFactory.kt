package ru.sklad.scb.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider

/** Фабрика ViewModel: передаёт в ViewModel репозиторий и другие параметры. */
class VmFactory(private val creator: () -> ViewModel) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T = creator() as T
}
