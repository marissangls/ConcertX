package com.example.concertx.ui.home

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.ImageButton
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.widget.doAfterTextChanged
import androidx.recyclerview.widget.RecyclerView
import com.example.concertx.R
import com.example.concertx.data.local.DatabaseHelper

class SearchActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_search)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)){ v, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            insets
        }

        findViewById<ImageButton>(R.id.btnBack).setOnClickListener { finish() }

        val db = DatabaseHelper(this)
        val etSearch = findViewById<EditText>(R.id.etSearch)
        val rv = findViewById<RecyclerView>(R.id.rvResults)
        val tvEmpty = findViewById<TextView>(R.id.tvEmpty)

        val adapter = ConcertAdapter(db.getAllConcerts()){ concert ->
            val intent = Intent(this, DetailActivity::class.java)
            intent.putExtra("concertId", concert.id)
            startActivity(intent)
        }

        rv.adapter = adapter

        etSearch.doAfterTextChanged {
            val results = db.getAllConcerts(it.toString())
            adapter.submit(results)
            tvEmpty.visibility = if(results.isEmpty()) View.VISIBLE else View.GONE
        }
    }
}