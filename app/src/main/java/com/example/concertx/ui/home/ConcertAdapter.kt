package com.example.concertx.ui.home

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.concertx.R
import com.example.concertx.data.local.Concert

class ConcertAdapter (
    private var items: List<Concert>,
    private val onClick: (Concert) -> Unit

) : RecyclerView.Adapter<ConcertAdapter.ViewHolder>(){

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view){
        val img: ImageView = view.findViewById(R.id.imgPoster)
        val tvTitle: TextView = view.findViewById(R.id.tvTitle)
        val tvLocation: TextView = view.findViewById(R.id.tvLocation)
        val tvDate: TextView = view.findViewById(R.id.tvDate)

    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_concert, parent, false)
        return ViewHolder(view)
    }

    override fun getItemCount() = items.size


    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.tvTitle.text = items[position].title
        holder.tvLocation.text = "${items[position].venue}, ${items[position].city}"
        holder.tvDate.text = items[position].date

        val context = holder.itemView.context
        val resId = context.resources.getIdentifier(items[position].image, "drawable", context.packageName)
        holder.img.setImageResource(if(resId != 0) resId else R.drawable.ic_logo)

        holder.itemView.setOnClickListener { onClick(items[position]) }
    }

    fun submit(newItems: List<Concert>){
        items = newItems
        notifyDataSetChanged()
    }
}