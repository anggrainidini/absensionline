package com.absen.sederhana

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class GuruAdapter(private var listGuru: List<GuruModel>) :
    RecyclerView.Adapter<GuruAdapter.GuruViewHolder>() {

    class GuruViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvNama = view.findViewById<TextView>(R.id.tvNamaGuru)
        val tvEmail = view.findViewById<TextView>(R.id.tvEmailGuru)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): GuruViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_guru, parent, false)
        return GuruViewHolder(view)
    }

    override fun onBindViewHolder(holder: GuruViewHolder, position: Int) {
        val guru = listGuru[position]
        holder.tvNama.text = guru.username // Menggunakan username

    }

    override fun getItemCount(): Int = listGuru.size

    fun updateData(newList: List<GuruModel>) {
        listGuru = newList
        notifyDataSetChanged()
    }
}