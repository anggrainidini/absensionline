package com.absen.sederhana

import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.firestore.FirebaseFirestore
import java.text.SimpleDateFormat
import java.util.*

class GuruActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_guru)

        // 1. Inisialisasi Firestore
        val db = FirebaseFirestore.getInstance()

        // 2. Hubungkan variabel dengan ID yang ada di XML
        val etNamaSiswa = findViewById<EditText>(R.id.etNamaSiswa)
        val rgStatus = findViewById<RadioGroup>(R.id.rgStatus)
        val btnSimpanAbsen = findViewById<Button>(R.id.btnSimpanAbsen)

        btnSimpanAbsen.setOnClickListener {
            val nama = etNamaSiswa.text.toString().trim()

            // Validasi Input Nama
            if (nama.isEmpty()) {
                Toast.makeText(this, "Nama siswa harus diisi", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // 3. Logika Mengambil Status dari RadioGroup
            val selectedId = rgStatus.checkedRadioButtonId
            if (selectedId == -1) {
                Toast.makeText(this, "Pilih status absensi terlebih dahulu", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val radioButton = findViewById<RadioButton>(selectedId)
            val statusAbsen = radioButton.text.toString()

            // Format Tanggal untuk Rekapan (String agar mudah difilter)
            val tglHariIni = SimpleDateFormat("dd-MM-yyyy", Locale.getDefault()).format(Date())
            // Timestamp asli untuk keperluan pengurutan (Sorting) di Firebase
            val waktuSekarang = com.google.firebase.Timestamp.now()

            // 4. Membuat objek data sesuai permintaan fitur baru
            val dataAbsen = hashMapOf(
                "nama_siswa" to nama,
                "status" to statusAbsen,
                "tanggal_str" to tglHariIni, // Untuk filter teks
                "tanggal" to waktuSekarang,    // Untuk sorting di Firestore
                "id_guru" to "Admin"
            )

            // 5. Menyimpan ke koleksi "absensi"
            db.collection("absensi")
                .add(dataAbsen)
                .addOnSuccessListener {
                    Toast.makeText(this@GuruActivity, "Berhasil absen: $nama ($statusAbsen)", Toast.LENGTH_SHORT).show()
                    etNamaSiswa.text.clear()
                    rgStatus.clearCheck() // Reset pilihan radio button
                }
                .addOnFailureListener { e ->
                    Toast.makeText(this@GuruActivity, "Gagal simpan: ${e.message}", Toast.LENGTH_SHORT).show()
                }
        }
    }
}