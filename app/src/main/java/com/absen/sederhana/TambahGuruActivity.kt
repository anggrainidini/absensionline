package com.absen.sederhana

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.firestore.FirebaseFirestore

class TambahGuruActivity : AppCompatActivity() {

    private val db = FirebaseFirestore.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_tambah_guru)

        val etUsernameGuru = findViewById<EditText>(R.id.etUsernameGuru)
        val tvPasswordBaru = findViewById<TextView>(R.id.tvPasswordBaru)
        val btnGeneratePass = findViewById<Button>(R.id.btnGeneratePass)
        val btnSimpanGuru = findViewById<Button>(R.id.btnSimpanGuru)

        btnGeneratePass.setOnClickListener {
            val passwordAcak = generateRandomPassword()
            tvPasswordBaru.text = passwordAcak
        }

        btnSimpanGuru.setOnClickListener {
            val username = etUsernameGuru.text.toString().trim()
            val password = tvPasswordBaru.text.toString()

            if (username.isEmpty()) {
                etUsernameGuru.error = "Nama guru tidak boleh kosong"
                return@setOnClickListener
            }

            if (password == "Password akan muncul di sini" || password.isEmpty()) {
                Toast.makeText(this, "Buat password dulu!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // PERBAIKAN: Gunakan 'role' bukan 'peran' agar sinkron dengan koleksi 'users'
            val data = hashMapOf(
                "username" to username,
                "password" to password,
                "role" to "guru"
            )

            // PERBAIKAN: Simpan ke koleksi 'users'
            db.collection("users").document(username).set(data)
                .addOnSuccessListener {
                    Toast.makeText(this, "Guru $username Berhasil Ditambahkan!", Toast.LENGTH_SHORT).show()
                    finish()
                }
                .addOnFailureListener { e ->
                    Toast.makeText(this, "Gagal: ${e.message}", Toast.LENGTH_SHORT).show()
                }
        }
    }

    private fun generateRandomPassword(): String {
        val chars = "ABCDEFGH12345678"
        return (1..6).map { chars.random() }.joinToString("")
    }
}