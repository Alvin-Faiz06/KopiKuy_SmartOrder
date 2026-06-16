package com.example.kopikuysmartorder

import android.app.AlertDialog
import android.content.Context
import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.ListView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

class AdminActivity : AppCompatActivity() {

    private lateinit var tvTotalCup: TextView
    private lateinit var tvTotalPenghasilan: TextView
    private val databaseRef = FirebaseDatabase.getInstance().getReference("daftar_pesanan")

    // List penampung data dari Firebase berikut ID unik baris datanya
    private val listPesananFirebase = mutableListOf<DataPesanan>()
    private val listKeysFirebase = mutableListOf<String>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_admin)

        if (Build.VERSION.SDK_INT >= 33) {
            requestPermissions(arrayOf(android.Manifest.permission.POST_NOTIFICATIONS), 1)
        }

        tvTotalCup = findViewById(R.id.tvTotalCup)
        tvTotalPenghasilan = findViewById(R.id.tvTotalPenghasilan)

        val listView = findViewById<ListView>(R.id.listPesanan)
        val adapter = PesananAdapter(listPesananFirebase, this)
        listView.adapter = adapter

        // Memasang Radar Realtime Listener ke Firebase
        databaseRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                listPesananFirebase.clear()
                listKeysFirebase.clear()

                var totalCup = 0
                var totalPendapatan = 0

                for (child in snapshot.children) {
                    val pesanan = child.getValue(DataPesanan::class.java)
                    val key = child.key

                    if (pesanan != null && key != null) {
                        listPesananFirebase.add(pesanan)
                        listKeysFirebase.add(key)

                        // Kalkulasi Statistik Otomatis secara Realtime
                        totalCup += pesanan.jumlah

                        val items = pesanan.kopi.split(", ")
                        for (item in items) {
                            val qty = "\\((\\d+)\\s*x\\)".toRegex().find(item)?.groupValues?.get(1)?.toIntOrNull() ?: 1
                            val hargaSatuan = when {
                                item.contains("Americano", ignoreCase = true) -> 10000
                                item.contains("Coffee Latte", ignoreCase = true) -> 12000
                                item.contains("Signature #KUY", ignoreCase = true) -> 17000
                                item.contains("Signature #YUK", ignoreCase = true) -> 17000
                                else -> 15000
                            }
                            totalPendapatan += (qty * hargaSatuan)
                        }
                    }
                }

                // Perbarui visual teks dashboard admin
                tvTotalCup.text = "$totalCup Cup"
                tvTotalPenghasilan.text = "Rp $totalPendapatan"
                adapter.notifyDataSetChanged()
            }

            override fun onCancelled(error: DatabaseError) {
                Toast.makeText(this@AdminActivity, "Gagal memuat data: ${error.message}", Toast.LENGTH_SHORT).show()
            }
        })

        // Ubah Status Pesanan dan Update langsung ke Firebase Cloud
        listView.setOnItemClickListener { _, _, position, _ ->
            val pilihan = arrayOf("Sedang dibuat", "Sudah jadi")
            val keyTarget = listKeysFirebase[position]
            val pesananTarget = listPesananFirebase[position]

            AlertDialog.Builder(this)
                .setTitle("Ubah Status")
                .setItems(pilihan) { _, which ->
                    val statusBaru = pilihan[which]

                    // Menembak data spesifik berdasarkan KEY ID uniknya di Firebase
                    databaseRef.child(keyTarget).child("status").setValue(statusBaru)
                        .addOnSuccessListener {
                            val notif = NotificationHelper(this)
                            notif.showNotification(
                                "Status Pesanan",
                                "Pesanan ${pesananTarget.kopi} sekarang $statusBaru"
                            )
                        }
                }
                .show()
        }
    }
}

class PesananAdapter(
    private val list: List<DataPesanan>,
    private val context: Context
) : BaseAdapter() {

    override fun getCount(): Int = list.size
    override fun getItem(position: Int): Any = list[position]
    override fun getItemId(position: Int): Long = position.toLong()

    override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View {
        val view = LayoutInflater.from(context).inflate(R.layout.item_pesanan, parent, false)

        val tvNama = view.findViewById<TextView>(R.id.tvNama)
        val tvKopi = view.findViewById<TextView>(R.id.tvKopi)
        val tvStatus = view.findViewById<TextView>(R.id.tvStatus)

        val data = list[position]

        tvNama.text = "Nama: ${data.nama}"
        tvKopi.text = "Kopi: ${data.kopi}"
        tvStatus.text = "Status: ${data.status}"

        if (data.status == "Sudah jadi") {
            tvStatus.setTextColor(android.graphics.Color.GREEN)
        } else {
            tvStatus.setTextColor(android.graphics.Color.parseColor("#FFA500"))
        }

        return view
    }
}