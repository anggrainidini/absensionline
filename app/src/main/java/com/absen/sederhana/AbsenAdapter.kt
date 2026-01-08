package com.absen.sederhana

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import java.text.SimpleDateFormat
import java.util.Locale

class AbsenAdapter(private var listAbsen: MutableList<AbsenModel>) :
    RecyclerView.Adapter<AbsenAdapter.AbsenViewHolder>() {

    class AbsenViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvNo = view.findViewById<TextView>(R.id.tvNo)
        val tvNama = view.findViewById<TextView>(R.id.tvNamaSiswa)
        val tvStatus = view.findViewById<TextView>(R.id.tvStatus)
        val tvTanggal = view.findViewById<TextView>(R.id.tvTanggalItem)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AbsenViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_absen, parent, false)
        return AbsenViewHolder(view)
    }

    override fun onBindViewHolder(holder: AbsenViewHolder, position: Int) {
        val data = listAbsen[position]

        holder.tvNo.text = (position + 1).toString()
        holder.tvNama.text = data.nama_siswa
        holder.tvStatus.text = data.status

        // PERBAIKAN: Konversi Timestamp Firebase ke String Tanggal
        if (data.tanggal != null) {
            val date = data.tanggal.toDate()
            val sdf = SimpleDateFormat("dd-MM-yyyy", Locale.getDefault())
            holder.tvTanggal.text = sdf.format(date)
        } else {
            // Jika di Firebase field 'tanggal' kosong
            holder.tvTanggal.text = "-"
        }

        // Memberikan warna pada teks status
        when (data.status.lowercase()) {
            "hadir" -> holder.tvStatus.setTextColor(Color.parseColor("#2E7D32")) // Hijau
            "alpa" -> holder.tvStatus.setTextColor(Color.parseColor("#C62828"))  // Merah
            "sakit", "izin" -> holder.tvStatus.setTextColor(Color.parseColor("#1565C0")) // Biru
            else -> holder.tvStatus.setTextColor(Color.BLACK)
        }
    }

    override fun getItemCount(): Int = listAbsen.size

    fun setData(newList: List<AbsenModel>) {
        this.listAbsen.clear()
        this.listAbsen.addAll(newList)
        notifyDataSetChanged()
    }
}