package com.example.concertx.ui.home

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.widget.doAfterTextChanged
import com.example.concertx.R
import com.example.concertx.data.local.DatabaseHelper
import com.example.concertx.data.local.SessionManager
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MarkerOptions
import java.text.NumberFormat
import java.util.Locale

class DetailActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_detail)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) {v, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(bars.left, 0, bars.right, bars.bottom)
            insets
        }

        val db = DatabaseHelper(this)
        val concertId = intent.getIntExtra("concertId", -1)
        val concert = db.getConcertById(concertId)
        if(concert == null){
            Toast.makeText(this, "Concert not found", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        val tvStock = findViewById<TextView>(R.id.tvStock)
        val etQuantity = findViewById<EditText>(R.id.etQuantity)
        val btnBuy = findViewById<Button>(R.id.btnBuy)

        findViewById<TextView>(R.id.tvTitle).text = concert.title
        findViewById<TextView>(R.id.tvLocation).text = "${concert.venue}, ${concert.city}"
        findViewById<TextView>(R.id.tvDate).text = concert.date
        findViewById<TextView>(R.id.tvDescription).text = concert.description
        findViewById<TextView>(R.id.tvPrice).text = "Rp " + NumberFormat.getInstance(
            Locale(
                "id",
                "ID"
            )
        ).format(concert.price)
        tvStock.text = "${concert.stock} tickets remaining"

        val resId = resources.getIdentifier(concert.image, "drawable", packageName)
        findViewById<ImageView>(R.id.imgPoster).setImageResource(if(resId != 0) resId else R.drawable.ic_logo)
        findViewById<ImageButton>(R.id.btnBack).setOnClickListener { finish() }

        val mapFragment = supportFragmentManager.findFragmentById(R.id.map) as SupportMapFragment
        mapFragment.getMapAsync { map ->
            val position = LatLng(concert.latitude, concert.longitude)
            val marker = map.addMarker(MarkerOptions().position(position).title(concert.venue))
            marker?.showInfoWindow()
            map.moveCamera(CameraUpdateFactory.newLatLngZoom(position, 15f))

            map.uiSettings.isScrollGesturesEnabled = false
            map.uiSettings.isZoomControlsEnabled = true
        }

        etQuantity.doAfterTextChanged {
            val qty = it.toString().toIntOrNull() ?: 0
            btnBuy.isEnabled = qty > 0
        }

        btnBuy.setOnClickListener {
            val text = etQuantity.text.toString().trim()
            val qty = text.toIntOrNull()
            val stock = db.getConcertById(concertId)?.stock ?: 0   // baca stok terbaru

            if (text.isEmpty()) {
                Toast.makeText(this, "Quantity must be filled", Toast.LENGTH_SHORT).show()
            } else if (qty == null || qty <= 0) {
                Toast.makeText(this, "Quantity must be a number more than 0", Toast.LENGTH_SHORT).show()
            } else if (stock <= 0) {
                Toast.makeText(this, "Ticket is sold out", Toast.LENGTH_SHORT).show()
            } else if (qty > stock) {
                Toast.makeText(this, "Quantity exceeds available stock ($stock)", Toast.LENGTH_SHORT).show()
            } else {
                val userId = SessionManager(this).getUsername()?.let { db.getUserIdByUsername(it) }
                if (userId == null) {
                    Toast.makeText(this, "Please log in again", Toast.LENGTH_SHORT).show()
                } else if (db.buyTicket(userId, concertId, qty)) {
                    Toast.makeText(this, "Ticket purchased successfully", Toast.LENGTH_SHORT).show()
                    tvStock.text = "${stock - qty} tickets remaining"
                    etQuantity.text?.clear()
                } else {
                    Toast.makeText(this, "Purchase failed", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
}