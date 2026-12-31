package com.ziadsyahrul.mahadapps.activities.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.ziadsyahrul.mahadapps.R
import com.ziadsyahrul.mahadapps.activities.model.ModelDzikir

class AdapterDzikir(private val items: List<ModelDzikir>) :
    RecyclerView.Adapter<AdapterDzikir.ListViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ListViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_dzikir, parent, false)
        return ListViewHolder(view)
    }

    override fun onBindViewHolder(holder: ListViewHolder, position: Int) {
        val item = items[position]
        holder.title.text = holder.itemView.context.getString(R.string.dzikir_title, item.number, item.title)
        holder.count.text = item.count
        holder.arabic.text = item.arabic
        holder.latin.text = item.latin
        holder.translation.text = item.translation
        holder.benefit.text = item.benefit
        holder.source.text = item.source
    }

    override fun getItemCount(): Int = items.size

    class ListViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val title: TextView = view.findViewById(R.id.tvTitleDzikir)
        val count: TextView = view.findViewById(R.id.tvCountDzikir)
        val arabic: TextView = view.findViewById(R.id.tvArabicDzikir)
        val latin: TextView = view.findViewById(R.id.tvLatinDzikir)
        val translation: TextView = view.findViewById(R.id.tvTerjemahanDzikir)
        val benefit: TextView = view.findViewById(R.id.tvBenefitDzikir)
        val source: TextView = view.findViewById(R.id.tvSourceDzikir)
    }
}
