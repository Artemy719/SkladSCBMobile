package ru.sklad.scb.ui.requests

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import ru.sklad.scb.R
import ru.sklad.scb.data.RequestItem
import ru.sklad.scb.data.RequestStatus
import ru.sklad.scb.util.Format

/** Адаптер списка заявок для RecyclerView. */
class RequestAdapter(private val onClick: (RequestItem) -> Unit) :
    ListAdapter<RequestItem, RequestAdapter.Holder>(Diff) {

    class Holder(view: View) : RecyclerView.ViewHolder(view) {
        val tvTitle: TextView = view.findViewById(R.id.tvTitle)
        val tvStatus: TextView = view.findViewById(R.id.tvStatus)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder =
        Holder(LayoutInflater.from(parent.context).inflate(R.layout.item_request, parent, false))

    override fun onBindViewHolder(holder: Holder, position: Int) {
        val r = getItem(position)
        holder.tvTitle.text =
            "№ ${r.id} от ${Format.date(r.createdAt)} — ${r.materialName}, ${Format.qty(r.quantity, r.unit)}"
        val (text, color) = when (r.status) {
            RequestStatus.NEW -> "Новая — нажмите, чтобы изменить или отменить" to R.color.status_new
            RequestStatus.ISSUED -> "Выдана" to R.color.status_issued
            RequestStatus.REJECTED ->
                (if (r.rejectReason.isNullOrEmpty()) "Отклонена" else "Отклонена: ${r.rejectReason}") to R.color.low_stock
            else -> RequestStatus.name(r.status) to R.color.text_secondary
        }
        holder.tvStatus.text = text
        holder.tvStatus.setTextColor(ContextCompat.getColor(holder.itemView.context, color))
        holder.itemView.setOnClickListener { onClick(r) }
    }

    private object Diff : DiffUtil.ItemCallback<RequestItem>() {
        override fun areItemsTheSame(oldItem: RequestItem, newItem: RequestItem) = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: RequestItem, newItem: RequestItem) = oldItem == newItem
    }
}
