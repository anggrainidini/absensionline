package com.absen.sederhana

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.firestore.FirebaseFirestore

class MainActivity : AppCompatActivity() {

    private val db = FirebaseFirestore.getInstance()
    private lateinit var etUsername: EditText
    private lateinit var etPassword: EditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        etUsername = findViewById(R.id.etUsername)
        etPassword = findViewById(R.id.etPassword)
        val btnLogin = findViewById<Button>(R.id.btnLogin)

        btnLogin.setOnClickListener {
            loginUser()
        }
    }

    private fun loginUser() {
        val userIn = etUsername.text.toString().trim()
        val passIn = etPassword.text.toString().trim()

        if (userIn.isEmpty() || passIn.isEmpty()) {
            Toast.makeText(this, "Username dan Password tidak boleh kosong", Toast.LENGTH_SHORT).show()
            return
        }

        // SESUAIKAN: Menggunakan koleksi 'users'
        db.collection("users")
            .whereEqualTo("username", userIn) //
            .whereEqualTo("password", passIn) //
            .get()
            .addOnSuccessListener { documents ->
                if (documents != null && !documents.isEmpty) {
                    val doc = documents.documents[0]

                    // SESUAIKAN: Mengambil field 'role' (bukan 'peran')
                    val role = doc.getString("role")

                    if (role == "admin") {
                        startActivity(Intent(this, AdminActivity::class.java))
                    } else if (role == "guru") {
                        startActivity(Intent(this, GuruActivity::class.java))
                    }
                    finish()
                } else {
                    Toast.makeText(this, "Username atau Password Salah!", Toast.LENGTH_SHORT).show()
                }
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }
}