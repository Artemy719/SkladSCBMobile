package ru.sklad.scb.ui.request

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.core.view.isVisible
import androidx.core.widget.doAfterTextChanged
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import ru.sklad.scb.R
import ru.sklad.scb.Session
import ru.sklad.scb.data.StockItem
import ru.sklad.scb.ui.BaseActivity
import ru.sklad.scb.ui.VmFactory
import ru.sklad.scb.util.Format

/** Экран создания новой заявки и изменения (отмены) заявки в состоянии «Новая». */
class RequestEditActivity : BaseActivity() {

    companion object {
        private const val EXTRA_REQUEST_ID = "request_id"

        fun editIntent(context: Context, requestId: Long): Intent =
            Intent(context, RequestEditActivity::class.java).putExtra(EXTRA_REQUEST_ID, requestId)
    }

    private val viewModel: RequestEditViewModel by viewModels {
        VmFactory {
            RequestEditViewModel(repository, Session.userId, intent.getLongExtra(EXTRA_REQUEST_ID, 0L))
        }
    }

    private var materials: List<StockItem> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (!Session.isLoggedIn) return
        setContentView(R.layout.activity_request_edit)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        val spMaterial = findViewById<Spinner>(R.id.spMaterial)
        val tvStock = findViewById<TextView>(R.id.tvStock)
        val tilQuantity = findViewById<TextInputLayout>(R.id.tilQuantity)
        val etQuantity = findViewById<TextInputEditText>(R.id.etQuantity)
        val btnSave = findViewById<Button>(R.id.btnSave)
        val btnDelete = findViewById<Button>(R.id.btnDelete)

        if (viewModel.isEdit) {
            btnSave.setText(R.string.btn_save)
            btnDelete.isVisible = true
        }
        etQuantity.doAfterTextChanged { tilQuantity.error = null }

        viewModel.form.observe(this) { form ->
            if (viewModel.isEdit && form.request == null) {
                Toast.makeText(this, "Заявка не найдена", Toast.LENGTH_LONG).show()
                finish()
                return@observe
            }
            form.request?.let { title = "Заявка № ${it.id}" }
            materials = form.materials
            val names = listOf(getString(R.string.choose_material)) + materials.map { it.name }
            spMaterial.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, names)

            if (!viewModel.formFilled) {
                form.request?.let { r ->
                    viewModel.selectedPosition = materials.indexOfFirst { it.materialId == r.materialId } + 1
                    etQuantity.setText(Format.number(r.quantity))
                }
                viewModel.formFilled = true
            }
            if (viewModel.selectedPosition > 0) spMaterial.setSelection(viewModel.selectedPosition)
        }

        spMaterial.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                viewModel.selectedPosition = position
                tvStock.text = if (position == 0) "" else {
                    val m = materials[position - 1]
                    "На складе: ${Format.qty(m.stock, m.unit)}"
                }
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        btnSave.setOnClickListener {
            when (val check = viewModel.check(spMaterial.selectedItemPosition, etQuantity.text.toString())) {
                is EditCheck.MaterialError -> showMessage(check.message)
                is EditCheck.QuantityError -> {
                    tilQuantity.error = check.message
                    etQuantity.requestFocus()
                }
                is EditCheck.Ok -> confirmSave(check.material, check.quantity)
            }
        }

        btnDelete.setOnClickListener {
            AlertDialog.Builder(this)
                .setMessage("Отменить заявку? Она будет удалена.")
                .setPositiveButton("Отменить заявку") { _, _ -> viewModel.delete() }
                .setNegativeButton("Нет", null)
                .show()
        }

        viewModel.result.observe(this) { event ->
            when (val result = event.getContentIfNotHandled()) {
                is EditResult.Done -> {
                    Toast.makeText(this, result.message, Toast.LENGTH_LONG).show()
                    finish()
                }
                is EditResult.Failed -> showMessage(result.message)
                null -> Unit
            }
        }
    }

    private fun confirmSave(material: StockItem, quantity: Double) {
        var text = "${material.name}, ${Format.qty(quantity, material.unit)}"
        if (quantity > material.stock) {
            text += "\n\nНа складе сейчас только ${Format.qty(material.stock, material.unit)}, заявка может быть отклонена."
        }
        AlertDialog.Builder(this)
            .setTitle(if (viewModel.isEdit) "Сохранить изменения?" else "Отправить заявку?")
            .setMessage(text)
            .setPositiveButton(if (viewModel.isEdit) "Сохранить" else "Отправить") { _, _ ->
                viewModel.save(material, quantity)
            }
            .setNegativeButton("Отмена", null)
            .show()
    }
}
