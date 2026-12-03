package com.example.concertx.ui.home

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.concertx.R
import com.example.concertx.data.local.ItemTransaction
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout

class TransactionAdapter (
    private var items: List<ItemTransaction>,
    private val onUpdate: (ItemTransaction, Int) -> Unit,
    private val onDelete: (ItemTransaction) -> Unit

) : RecyclerView.Adapter<TransactionAdapter.ViewHolder>(){

    class ViewHolder(view: View): RecyclerView.ViewHolder(view){
        val img: ImageView = view.findViewById(R.id.imgPoster)
        val tvTitle: TextView = view.findViewById(R.id.tvTitle)
        val tvVenue: TextView = view.findViewById(R.id.tvVenue)
        val tvDate: TextView = view.findViewById(R.id.tvDate)
        val tvQuantity: TextView = view.findViewById(R.id.tvQuantity)
        val tilQuantity: TextInputLayout = view.findViewById(R.id.tilQuantity)
        val etQuantity: TextInputEditText = view.findViewById(R.id.etQuantity)
        val btnUpdate: Button = view.findViewById(R.id.btnUpdate)
        val btnDelete: Button = view.findViewById(R.id.btnDelete)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder{
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_transaction, parent, false)

        return ViewHolder(view)
    }

    override fun getItemCount() = items.size

    override fun onBindViewHolder(holder: ViewHolder, position: Int){
        holder.tvTitle.text = items[position].title
        holder.tvVenue.text = "${items[position].venue}, ${items[position].city}"
        holder.tvDate.text = items[position].date
        holder.tvQuantity.text = "${items[position].quantity} ticket(s)"

        val context = holder.itemView.context
        val resId = context.resources.getIdentifier(items[position].image, "drawable", context.packageName)
        holder.img.setImageResource(if(resId != 0) resId else R.drawable.ic_logo)
        holder.etQuantity.text?.clear()
        holder.tilQuantity.error = null

        holder.btnUpdate.setOnClickListener {
            val text = holder.etQuantity.text.toString().trim()
            val qty = text.toIntOrNull()

            if(text.isEmpty()){
                holder.tilQuantity.error = "Quantity cannot be empty"

            } else if(qty == null || qty <= 0){
                holder.tilQuantity.error = "Must be integer more than 0"
            }else{
                holder.tilQuantity.error = null
                onUpdate(items[position], qty)
            }
        }

        holder.btnDelete.setOnClickListener { onDelete(items[position]) }
    }

    fun submit(newItems: List<ItemTransaction>){
        items = newItems
        notifyDataSetChanged()
    }
}