package com.absen.sederhana

import com.google.firebase.Timestamp

data class AbsenModel(
    val nama_siswa: String = "",
    val status: String = "",
    val tanggal: Timestamp? = null // Ganti 'tanggal_str' menjadi 'tanggal'
)