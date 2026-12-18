package ru.sklad.scb.ui.request

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import ru.sklad.scb.data.Request
import ru.sklad.scb.data.SkladRepository
import ru.sklad.scb.data.StockItem
import ru.sklad.scb.util.Event
import ru.sklad.scb.util.Validator

/** Данные формы: список материалов и редактируемая заявка (null — новая заявка). */
data class RequestForm(val materials: List<StockItem>, val request: Request?)

/** Результат проверки введённых данных. */
sealed class EditCheck {
    data class MaterialError(val message: String) : EditCheck()
    data class QuantityError(val message: String) : EditCheck()
    data class Ok(val material: StockItem, val quantity: Double) : EditCheck()
}

/** Результат сохранения или удаления заявки. */
sealed class EditResult {
    data class Done(val message: String) : EditResult()
    data class Failed(val message: String) : EditResult()
}

/** Логика экрана создания и изменения заявки. */
class RequestEditViewModel(
    private val repository: SkladRepository,
    private val employeeId: Long,
    private val requestId: Long
) : ViewModel() {

    private val _form = MutableLiveData<RequestForm>()
    val form: LiveData<RequestForm> = _form

    private val _result = MutableLiveData<Event<EditResult>>()
    val result: LiveData<Event<EditResult>> = _result

    /** Выбранная позиция списка и признак заполнения формы (сохраняются при повороте экрана). */
    var selectedPosition = -1
    var formFilled = false

    val isEdit: Boolean get() = requestId != 0L

    init {
        viewModelScope.launch {
            val materials = repository.getStock()
            val request = if (isEdit) {
                repository.getRequest(requestId)?.takeIf { it.employeeId == employeeId }
            } else null
            _form.value = RequestForm(materials, request)
        }
    }

    /** Проверка формы. position — позиция в выпадающем списке (0 — подсказка). */
    fun check(position: Int, quantityText: String): EditCheck {
        val materials = _form.value?.materials.orEmpty()
        if (position <= 0 || position > materials.size) {
            return EditCheck.MaterialError("Выберите материал из списка.")
        }
        Validator.quantityError(quantityText)?.let { return EditCheck.QuantityError(it) }
        return EditCheck.Ok(materials[position - 1], Validator.parseNumber(quantityText)!!)
    }

    fun save(material: StockItem, quantity: Double) {
        val existing = _form.value?.request
        viewModelScope.launch {
            val result = if (existing == null) {
                val id = repository.addRequest(material.materialId, employeeId, quantity)
                EditResult.Done("Заявка № $id отправлена")
            } else {
                val changed = existing.copy(materialId = material.materialId, quantity = quantity)
                if (repository.updateRequest(changed)) EditResult.Done("Заявка № ${existing.id} изменена")
                else EditResult.Failed("Заявка уже обработана кладовщиком, изменить её нельзя.")
            }
            _result.value = Event(result)
        }
    }

    fun delete() {
        val existing = _form.value?.request ?: return
        viewModelScope.launch {
            val result = if (repository.deleteRequest(existing)) EditResult.Done("Заявка № ${existing.id} отменена")
            else EditResult.Failed("Заявка уже обработана кладовщиком, отменить её нельзя.")
            _result.value = Event(result)
        }
    }
}
