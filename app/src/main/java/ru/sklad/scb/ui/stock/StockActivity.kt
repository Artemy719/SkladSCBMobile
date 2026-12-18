package ru.sklad.scb.ui.stock

import android.os.Bundle
import android.widget.TextView
import androidx.activity.viewModels
import androidx.core.view.isVisible
import androidx.core.widget.doAfterTextChanged
import androidx.recyclerview.widget.DividerItemDecoration
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.textfield.TextInputEditText
import ru.sklad.scb.R
import ru.sklad.scb.Session
import ru.sklad.scb.ui.BaseActivity
import ru.sklad.scb.ui.VmFactory

/** Экран остатков на складе с поиском по названию. */
class StockActivity : BaseActivity() {

    private val viewModel: StockViewModel by viewModels { VmFactory { StockViewModel(repository) } }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (!Session.isLoggedIn) return
        setContentView(R.layout.activity_stock)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        val adapter = StockAdapter()
        val rvStock = findViewById<RecyclerView>(R.id.rvStock)
        rvStock.adapter = adapter
        rvStock.addItemDecoration(DividerItemDecoration(this, DividerItemDecoration.VERTICAL))
        val tvEmpty = findViewById<TextView>(R.id.tvEmpty)

        viewModel.items.observe(this) { items ->
            adapter.submitList(items)
            tvEmpty.isVisible = items.isEmpty()
        }
        findViewById<TextInputEditText>(R.id.etSearch).doAfterTextChanged { text ->
            viewModel.setQuery(text?.toString().orEmpty())
        }
    }
}
