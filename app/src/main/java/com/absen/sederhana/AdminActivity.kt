package com.absen.sederhana

import android.content.Intent
import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.core.view.GravityCompat
import androidx.drawerlayout.widget.DrawerLayout
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.navigation.NavigationView
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query

class AdminActivity : AppCompatActivity() {

    // Firebase & Data
    private val db = FirebaseFirestore.getInstance()
    private lateinit var adapter: AbsenAdapter
    private val listAbsen = mutableListOf<AbsenModel>()

    // View UI
    private lateinit var drawerLayout: DrawerLayout
    private lateinit var tvStatHadir: TextView
    private lateinit var tvStatSakit: TextView
    private lateinit var tvStatIzin: TextView
    private lateinit var tvStatAlpa: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_admin)

        // 1. Inisialisasi Toolbar & Drawer
        drawerLayout = findViewById(R.id.drawer_layout)
        val toolbar = findViewById<Toolbar>(R.id.toolbar)
        val navView = findViewById<NavigationView>(R.id.nav_view)

        // Tombol Kembali (Sekarang di Kiri sesuai XML terbaru)
        val btnBack = findViewById<ImageView>(R.id.btnBack)
        btnBack.setOnClickListener {
            finish()
        }

        // Tombol Menu (Sekarang di Kanan sesuai XML terbaru)
        val btnMenuKanan = findViewById<ImageView>(R.id.btnMenuKanan)
        btnMenuKanan.setOnClickListener {
            // Membuka drawer dari arah kanan (END)
            drawerLayout.openDrawer(GravityCompat.END)
        }

        // 2. Inisialisasi View Statistik
        tvStatHadir = findViewById(R.id.tvStatHadir)
        tvStatSakit = findViewById(R.id.tvStatSakit)
        tvStatIzin = findViewById(R.id.tvStatIzin)
        tvStatAlpa = findViewById(R.id.tvStatAlpa)

        // 3. Setup Navigation Menu (Drawer)
        navView.setNavigationItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_tambah_guru -> {
                    startActivity(Intent(this, TambahGuruActivity::class.java))
                }
                R.id.nav_lihat_guru -> {
                    startActivity(Intent(this, DaftarGuruActivity::class.java))
                }
                R.id.nav_logout -> {
                    // Logout dan tutup halaman
                    finish()
                }
            }
            drawerLayout.closeDrawers()
            true
        }

        // 4. Setup RecyclerView
        val rvRekap = findViewById<RecyclerView>(R.id.rvRekapAbsen)
        rvRekap.layoutManager = LinearLayoutManager(this)
        adapter = AbsenAdapter(listAbsen)
        rvRekap.adapter = adapter

        ambilDataAbsensi()
    }

    private fun ambilDataAbsensi() {
        db.collection("absensi")
            .orderBy("tanggal", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshots, e ->
                if (e != null) return@addSnapshotListener

                if (snapshots != null) {
                    listAbsen.clear()
                    for (doc in snapshots) {
                        val data = doc.toObject(AbsenModel::class.java)
                        listAbsen.add(data)
                    }
                    adapter.notifyDataSetChanged()
                    updateStatistik(listAbsen)
                }
            }
    }

    private fun updateStatistik(list: List<AbsenModel>) {
        val jmlHadir = list.count { it.status.equals("Hadir", true) }
        val jmlSakit = list.count { it.status.equals("Sakit", true) }
        val jmlIzin = list.count { it.status.equals("Izin", true) }
        val jmlAlpa = list.count { it.status.equals("Alpa", true) }

        tvStatHadir.text = jmlHadir.toString()
        tvStatSakit.text = jmlSakit.toString()
        tvStatIzin.text = jmlIzin.toString()
        tvStatAlpa.text = jmlAlpa.toString()
    }

    // Menutup drawer saat tombol back HP ditekan
    override fun onBackPressed() {
        if (drawerLayout.isDrawerOpen(GravityCompat.END)) {
            drawerLayout.closeDrawer(GravityCompat.END)
        } else {
            super.onBackPressed()
        }
    }
}