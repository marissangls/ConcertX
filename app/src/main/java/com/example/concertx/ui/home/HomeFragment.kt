package com.example.concertx.ui.home

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.concertx.R
import com.example.concertx.data.local.DatabaseHelper
import com.example.concertx.data.remote.ConcertApi

class HomeFragment : Fragment(R.layout.home_fragment) {
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val db = DatabaseHelper(requireContext())

        val adapter = ConcertAdapter(db.getAllConcerts()){ concert ->
            val intent = Intent(requireContext(), DetailActivity::class.java)
            intent.putExtra("concertId", concert.id)
            startActivity(intent)
        }

        val rv = view.findViewById<RecyclerView>(R.id.rvConcerts)
        rv.layoutManager = LinearLayoutManager(requireContext())
        rv.adapter = adapter

        view.findViewById<View>(R.id.btnSearch).setOnClickListener {
            startActivity(Intent(requireContext(), SearchActivity::class.java))
        }

        ConcertApi.fetchAndSave(requireContext()){
            if(isAdded) adapter.submit(db.getAllConcerts())
        }
    }
}