package ru.sklad.scb.ui.main

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.activity.viewModels
import ru.sklad.scb.R
import ru.sklad.scb.Session
import ru.sklad.scb.ui.BaseActivity
import ru.sklad.scb.ui.VmFactory
import ru.sklad.scb.ui.login.LoginActivity
import ru.sklad.scb.ui.request.RequestEditActivity
import ru.sklad.scb.ui.requests.MyRequestsActivity
import ru.sklad.scb.ui.stock.StockActivity

/** Главный экран: переход к остаткам, новой заявке и списку заявок. */
class MainActivity : BaseActivity() {

    private val viewModel: MainViewModel by viewModels {
        VmFactory { MainViewModel(repository, Session.userId) }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (!Session.isLoggedIn) return
        setContentView(R.layout.activity_main)

        findViewById<TextView>(R.id.tvUser).text = Session.fullName
        val tvNewRequests = findViewById<TextView>(R.id.tvNewRequests)
        viewModel.newRequestsCount.observe(this) { count ->
            tvNewRequests.text = "Заявок в обработке: $count"
        }

        findViewById<Button>(R.id.btnStock).setOnClickListener {
            startActivity(Intent(this, StockActivity::class.java))
        }
        findViewById<Button>(R.id.btnNewRequest).setOnClickListener {
            startActivity(Intent(this, RequestEditActivity::class.java))
        }
        findViewById<Button>(R.id.btnMyRequests).setOnClickListener {
            startActivity(Intent(this, MyRequestsActivity::class.java))
        }
        findViewById<Button>(R.id.btnLogout).setOnClickListener {
            Session.clear()
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }
    }
}
