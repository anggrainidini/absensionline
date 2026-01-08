package com.absen.sederhana

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.firestore.FirebaseFirestore

class DaftarGuruActivity : AppCompatActivity() {

    private val db = FirebaseFirestore.getInstance()
    private lateinit var adapter: GuruAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_daftar_guru) // Error ini akan hilang setelah step 1

        val rvGuru = findViewById<RecyclerView>(R.id.rvGuru) // Error ini akan hilang setelah step 1
        rvGuru.layoutManager = LinearLayoutManager(this)

        adapter = GuruAdapter(mutableListOf())
        rvGuru.adapter = adapter

        loadDataGuru()
    }

    private fun loadDataGuru() {
        // Query mencari user dengan role guru
        db.collection("users")
            .whereEqualTo("role", "guru")
            .get()
            .addOnSuccessListener { documents ->
                val list = mutableListOf<GuruModel>()
                for (doc in documents) {
                    val guru = doc.toObject(GuruModel::class.java)
                    if (guru != null) list.add(guru)
                }
                adapter.updateData(list)
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }
}