package com.example.concertx.ui.home

import android.os.Bundle
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.RecyclerView
import com.example.concertx.R
import com.example.concertx.data.local.DatabaseHelper
import com.example.concertx.data.local.SessionManager
import com.google.android.material.dialog.MaterialAlertDialogBuilder

class TransactionFragment : Fragment(R.layout.transaction_fragment) {
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val db = DatabaseHelper(requireContext())
        val userId = SessionManager(requireContext()).getUsername()
            ?.let{db.getUserIdByUsername(it)} ?: -1

        val rv = view.findViewById<RecyclerView>(R.id.rvTransactions)
        val tvEmpty = view.findViewById<TextView>(R.id.tvEmpty)

        fun refresh(){
            val list = db.getTransactionByUser(userId)
            (rv.adapter as TransactionAdapter).submit(list)
            tvEmpty.visibility = if(list.isEmpty()) View.VISIBLE else View.GONE
            rv.visibility = if(list.isEmpty()) View.GONE else View.VISIBLE
        }

        rv.adapter = TransactionAdapter(
            items = emptyList(),
            onUpdate = {item, qty ->
                db.updateTransactionQuantity(item.transactionId, qty)
                Toast.makeText(requireContext(), "Quantity updated", Toast.LENGTH_SHORT).show()
                refresh()
            },

            onDelete = {item ->
                MaterialAlertDialogBuilder(requireContext())
                    .setTitle("Delete Transaction")
                    .setMessage("Are you sure to delete this transaction?")
                    .setPositiveButton("Delete") {_, _ ->
                        db.deleteTransaction(item.transactionId)
                        refresh()
                    }
                    .setNegativeButton("Cancel", null)
                    .show()
            }
        )

        refresh()
    }
}