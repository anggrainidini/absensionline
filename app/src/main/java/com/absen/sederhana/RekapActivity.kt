package com.absen.sederhana

import android.app.AlertDialog
import android.app.DatePickerDialog
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.SearchView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.firestore.FirebaseFirestore
import java.text.SimpleDateFormat
import java.util.*

class RekapActivity : AppCompatActivity() {

    private val db = FirebaseFirestore.getInstance()
    private lateinit var adapter: AbsenAdapter

    private lateinit var tvTotalHadir: TextView
    private lateinit var tvTotalAlpa: TextView
    private lateinit var tvTotalSakit: TextView
    private lateinit var tvTotalIzin: TextView
    private lateinit var tvKeteranganFilter: TextView

    private var fullList = mutableListOf<AbsenModel>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_rekap)

        // 1. Inisialisasi View
        val rvRekap = findViewById<RecyclerView>(R.id.rvRekap)
        val searchView = findViewById<SearchView>(R.id.searchView)
        val btnFilterTanggal = findViewById<Button>(R.id.btnFilterTanggal)
        val btnResetData = findViewById<Button>(R.id.btnResetData)

        tvTotalHadir = findViewById(R.id.tvTotalHadir)
        tvTotalAlpa = findViewById(R.id.tvTotalAlpa)
        tvTotalSakit = findViewById(R.id.tvTotalSakit)
        tvTotalIzin = findViewById(R.id.tvTotalIzin)
        tvKeteranganFilter = findViewById(R.id.tvKeteranganFilter)

        // 2. Setup RecyclerView
        rvRekap.layoutManager = LinearLayoutManager(this)
        adapter = AbsenAdapter(mutableListOf())
        rvRekap.adapter = adapter

        // 3. Filter Nama
        searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean = false
            override fun onQueryTextChange(newText: String?): Boolean {
                val filteredList = fullList.filter {
                    it.nama_siswa.contains(newText ?: "", ignoreCase = true)
                }
                adapter.setData(filteredList)
                updateStatistik(filteredList)
                return true
            }
        })

        // 4. Perbaikan Filter Tanggal (Menghilangkan error image_b14d68)
        btnFilterTanggal.setOnClickListener {
            val calendar = Calendar.getInstance()
            DatePickerDialog(this, { _, year, month, day ->
                val selectedDate = String.format("%02d-%02d-%d", day, month + 1, year)
                val sdf = SimpleDateFormat("dd-MM-yyyy", Locale.getDefault())

                val filteredList = fullList.filter {
                    val dateFromFirebase = it.tanggal?.toDate()
                    val formattedDate = if (dateFromFirebase != null) sdf.format(dateFromFirebase) else ""
                    formattedDate == selectedDate
                }

                adapter.setData(filteredList)
                updateStatistik(filteredList)
                tvKeteranganFilter.text = "Filter: $selectedDate"
            }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH)).show()
        }

        // 5. Tombol Reset
        btnResetData.setOnClickListener {
            adapter.setData(fullList)
            updateStatistik(fullList)
            tvKeteranganFilter.text = "Menampilkan: Semua Data"
        }

        loadDataRekap()
    }

    private fun loadDataRekap() {
        db.collection("absensi").get()
            .addOnSuccessListener { documents ->
                val listAbsen = mutableListOf<AbsenModel>()
                for (doc in documents) {
                    val data = doc.toObject(AbsenModel::class.java)
                    if (data != null) {
                        listAbsen.add(data)
                    }
                }
                fullList = listAbsen
                adapter.setData(listAbsen)
                updateStatistik(listAbsen)
            }
    }

    private fun updateStatistik(list: List<AbsenModel>) {
        val hadir = list.count { it.status.equals("Hadir", true) }
        val alpa = list.count { it.status.equals("Alpa", true) }
        val sakit = list.count { it.status.equals("Sakit", true) }
        val izin = list.count { it.status.equals("Izin", true) }

        tvTotalHadir.text = "H: $hadir"
        tvTotalAlpa.text = "A: $alpa"
        tvTotalSakit.text = "S: $sakit"
        tvTotalIzin.text = "I: $izin"
    }
}