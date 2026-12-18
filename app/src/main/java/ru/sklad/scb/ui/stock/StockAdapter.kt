package ru.sklad.scb.ui.stock

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import ru.sklad.scb.R
import ru.sklad.scb.data.StockItem
import ru.sklad.scb.util.Format
import ru.sklad.scb.util.StockFilter

/** Адаптер списка остатков для RecyclerView. */
class StockAdapter : ListAdapter<StockItem, StockAdapter.Holder>(Diff) {

    class Holder(view: View) : RecyclerView.ViewHolder(view) {
        val tvName: TextView = view.findViewById(R.id.tvName)
        val tvStock: TextView = view.findViewById(R.id.tvStock)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder =
        Holder(LayoutInflater.from(parent.context).inflate(R.layout.item_stock, parent, false))

    override fun onBindViewHolder(holder: Holder, position: Int) {
        val item = getItem(position)
        val context = holder.itemView.context
        holder.tvName.text = item.name
        holder.tvStock.text = "Остаток: ${Format.qty(item.stock, item.unit)} (мин. ${Format.qty(item.minStock, item.unit)})"
        val color = if (StockFilter.isLow(item)) R.color.low_stock else R.color.text_secondary
        holder.tvStock.setTextColor(ContextCompat.getColor(context, color))
    }

    private object Diff : DiffUtil.ItemCallback<StockItem>() {
        override fun areItemsTheSame(oldItem: StockItem, newItem: StockItem) = oldItem.materialId == newItem.materialId
        override fun areContentsTheSame(oldItem: StockItem, newItem: StockItem) = oldItem == newItem
    }
}
