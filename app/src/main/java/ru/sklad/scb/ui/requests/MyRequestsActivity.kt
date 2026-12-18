package ru.sklad.scb.ui.requests

import android.os.Bundle
import android.widget.TextView
import androidx.activity.viewModels
import androidx.core.view.isVisible
import androidx.recyclerview.widget.DividerItemDecoration
import androidx.recyclerview.widget.RecyclerView
import ru.sklad.scb.R
import ru.sklad.scb.Session
import ru.sklad.scb.data.RequestStatus
import ru.sklad.scb.ui.BaseActivity
import ru.sklad.scb.ui.VmFactory
import ru.sklad.scb.ui.request.RequestEditActivity

/** Экран списка заявок текущего электромеханика и их состояния. */
class MyRequestsActivity : BaseActivity() {

    private val viewModel: MyRequestsViewModel by viewModels {
        VmFactory { MyRequestsViewModel(repository, Session.userId) }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (!Session.isLoggedIn) return
        setContentView(R.layout.activity_my_requests)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        val adapter = RequestAdapter { item ->
            if (item.status == RequestStatus.NEW) {
                startActivity(RequestEditActivity.editIntent(this, item.id))
            } else {
                showMessage("Заявка уже обработана, изменить её нельзя.")
            }
        }
        val rvRequests = findViewById<RecyclerView>(R.id.rvRequests)
        rvRequests.adapter = adapter
        rvRequests.addItemDecoration(DividerItemDecoration(this, DividerItemDecoration.VERTICAL))
        val tvEmpty = findViewById<TextView>(R.id.tvEmpty)

        viewModel.requests.observe(this) { items ->
            adapter.submitList(items)
            tvEmpty.isVisible = items.isEmpty()
        }
    }
}
