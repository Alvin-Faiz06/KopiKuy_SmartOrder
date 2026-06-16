package com.example.kopikuysmartorder

import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.database.FirebaseDatabase

class OrderActivity : AppCompatActivity() {

    private val keranjangBelanja = mutableListOf<String>()
    private var grandTotalHarga = 0
    // Mengarahkan referensi database ke folder "daftar_pesanan" di Firebase
    private val databaseRef = FirebaseDatabase.getInstance().getReference("daftar_pesanan")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_order)

        val etNama = findViewById<EditText>(R.id.etNama)
        val tvStatus = findViewById<TextView>(R.id.tvStatus)
        val tvDeskripsi = findViewById<TextView>(R.id.tvDeskripsi)
        val tvKuantitas = findViewById<TextView>(R.id.tvKuantitas)
        val tvTotalHarga = findViewById<TextView>(R.id.tvTotalHarga)

        val btnMinus = findViewById<Button>(R.id.btnMinus)
        val btnPlus = findViewById<Button>(R.id.btnPlus)
        val btnPesan = findViewById<Button>(R.id.btnPesan)
        val btnBayar = findViewById<Button>(R.id.btnBayar)
        val btnCekStatus = findViewById<Button>(R.id.btnCekStatus)

        val btnSigKuy = findViewById<Button>(R.id.btnSigKuy)
        val btnSigYuk = findViewById<Button>(R.id.btnSigYuk)
        val btnAmericano = findViewById<Button>(R.id.btnAmericano)
        val btnCoffeeLatte = findViewById<Button>(R.id.btnCoffeeLatte)
        val btnHazelnutLatte = findViewById<Button>(R.id.btnHazelnutLatte)
        val btnButterscotch = findViewById<Button>(R.id.btnButterscotch)
        val btnCottonCandy = findViewById<Button>(R.id.btnCottonCandy)
        val btnChocolate = findViewById<Button>(R.id.btnChocolate)
        val btnGreentea = findViewById<Button>(R.id.btnGreentea)
        val btnRedVelvet = findViewById<Button>(R.id.btnRedVelvet)

        var menuDipilih = "Signature #KUY"
        var hargaSatuan = 17000
        var kuantitasItemAktif = 1

        val listTombolMenu = arrayOf(
            btnSigKuy, btnSigYuk, btnAmericano, btnCoffeeLatte, btnHazelnutLatte,
            btnButterscotch, btnCottonCandy, btnChocolate, btnGreentea, btnRedVelvet
        )

        fun resetWarnaMenu() {
            for (btn in listTombolMenu) {
                btn.setBackgroundColor(Color.LTGRAY)
            }
        }

        fun perbaruiTampilanTotal() {
            val totalItemAktif = hargaSatuan * kuantitasItemAktif
            val totalKeseluruhan = grandTotalHarga + totalItemAktif
            tvTotalHarga.text = "Total Semua: Rp $totalKeseluruhan"
        }

        fun pilihMenu(namaMenu: String, harga: Int, deskripsi: String, tombol: Button) {
            menuDipilih = namaMenu
            hargaSatuan = harga
            kuantitasItemAktif = 1
            tvKuantitas.text = "1"

            resetWarnaMenu()
            tombol.setBackgroundColor(Color.parseColor("#3F51B5"))
            tvDeskripsi.text = deskripsi

            perbaruiTampilanTotal()
        }

        btnSigKuy.setOnClickListener { pilihMenu("Signature #KUY", 17000, "Espresso premium dengan blend susu rahasia Kuy Coffee dan sirup karamel gurih khas yang bikin nagih!", btnSigKuy) }
        btnSigYuk.setOnClickListener { pilihMenu("Signature #YUK", 17000, "Perpaduan kopi susu creamy yang lembut berpadu sempurna dengan legitnya gula aren asli nusantara.", btnSigYuk) }
        btnAmericano.setOnClickListener { pilihMenu("Americano", 10000, "Double shot espresso arabika pilihan dengan air murni. Kuat, bersih, dan siap booster harimu!", btnAmericano) }
        btnCoffeeLatte.setOnClickListener { pilihMenu("Coffee Latte", 12000, "Racikan espresso murni yang di-steam bersama foam susu lembut bertekstur velvet nan seimbang.", btnCoffeeLatte) }
        btnHazelnutLatte.setOnClickListener { pilihMenu("Hazelnut Latte", 15000, "Sentuhan manis nutty dari sirup hazelnut berpadu dengan espresso and susu hangat yang menenangkan.", btnHazelnutLatte) }
        btnButterscotch.setOnClickListener { pilihMenu("Butterscotch", 15000, "Sensasi manis legit mentega karamel berpadu susu creamy, tanpa kopi tapi tetap bikin happy!", btnButterscotch) }
        btnCottonCandy.setOnClickListener { pilihMenu("Cotton Candy", 15000, "Membawa memori masa kecil lewat kelembutan susu rasa permen kapas yang manis dan penuh warna.", btnCottonCandy) }
        btnChocolate.setOnClickListener { pilihMenu("Chocolate", 15000, "Cokelat premium pekat yang diolah khusus menghasilkan rasa manis-pahit yang mewah dan kental.", btnChocolate) }
        btnGreentea.setOnClickListener { pilihMenu("Greentea", 15000, "Bubuk matcha autentik Jepang yang diseduh dengan susu segar, menghasilkan cita rasa earthy yang menenangkan.", btnGreentea) }
        btnRedVelvet.setOnClickListener { pilihMenu("Red Velvet", 15000, "Kelembutan kue red velvet dalam bentuk minuman susu gurih, creamy, dan berkelas.", btnRedVelvet) }

        btnPlus.setOnClickListener {
            kuantitasItemAktif++
            tvKuantitas.text = kuantitasItemAktif.toString()
            perbaruiTampilanTotal()
        }

        btnMinus.setOnClickListener {
            if (kuantitasItemAktif > 1) {
                kuantitasItemAktif--
                tvKuantitas.text = kuantitasItemAktif.toString()
                perbaruiTampilanTotal()
            }
        }

        btnPesan.setOnClickListener {
            val nama = etNama.text.toString()
            if (nama.isEmpty()) {
                Toast.makeText(this, "Masukkan nama dulu", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val itemFormat = "$menuDipilih ($kuantitasItemAktif x)"
            keranjangBelanja.add(itemFormat)
            grandTotalHarga += (hargaSatuan * kuantitasItemAktif)

            btnBayar.isEnabled = true
            btnBayar.setBackgroundColor(Color.parseColor("#4CAF50"))

            Toast.makeText(this, "$itemFormat berhasil dimasukkan ke daftar pesan!", Toast.LENGTH_SHORT).show()

            kuantitasItemAktif = 1
            tvKuantitas.text = "1"
            perbaruiTampilanTotal()
        }

        fun kirimKeFirebase(pesanan: DataPesanan, pesanSukses: String) {
            // Push() digunakan untuk membuat ID unik otomatis di Firebase agar data tidak saling menimpa
            databaseRef.push().setValue(pesanan)
                .addOnSuccessListener {
                    tvStatus.text = "Status: Sedang dibuat"
                    Toast.makeText(this, pesanSukses, Toast.LENGTH_SHORT).show()
                    keranjangBelanja.clear()
                    grandTotalHarga = 0
                    btnBayar.isEnabled = false
                    btnBayar.setBackgroundColor(Color.GRAY)
                }
                .addOnFailureListener {
                    Toast.makeText(this, "Gagal terhubung ke Firebase: ${it.message}", Toast.LENGTH_SHORT).show()
                }
        }

        fun tampilkanSimulasiQRIS(namaPelanggan: String, gabunganMenu: String, total: Int) {
            val inflater = LayoutInflater.from(this)
            val dialogView = inflater.inflate(R.layout.dialog_qris, null)

            val tvTotalBayar = dialogView.findViewById<TextView>(R.id.tvTotalBayar)
            val btnSimulasiBayar = dialogView.findViewById<Button>(R.id.btnSimulasiBayar)

            tvTotalBayar.text = "Total: Rp $total"

            val builder = AlertDialog.Builder(this)
            builder.setView(dialogView)
            builder.setCancelable(true)
            val dialog = builder.create()

            btnSimulasiBayar.setOnClickListener {
                var totalCupDiKeranjang = 0
                for (item in keranjangBelanja) {
                    val angkaCup = "\\((\\d+)\\s*x\\)".toRegex().find(item)?.groupValues?.get(1)?.toIntOrNull() ?: 1
                    totalCupDiKeranjang += angkaCup
                }

                val pesanan = DataPesanan(namaPelanggan, gabunganMenu, "Dibayar", totalCupDiKeranjang)
                kirimKeFirebase(pesanan, "Pembayaran QRIS Berhasil & Dikirim!")
                dialog.dismiss()
            }
            dialog.show()
        }

        fun tampilkanPilihanPembayaran(namaPelanggan: String, gabunganMenu: String) {
            val pilihan = arrayOf("Tunai (Cash)", "QRIS")
            val builder = AlertDialog.Builder(this)
            builder.setTitle("Pilih Pembayaran")
            builder.setItems(pilihan) { dialog, i ->
                var totalCupDiKeranjang = 0
                for (item in keranjangBelanja) {
                    val angkaCup = "\\((\\d+)\\s*x\\)".toRegex().find(item)?.groupValues?.get(1)?.toIntOrNull() ?: 1
                    totalCupDiKeranjang += angkaCup
                }

                when (i) {
                    0 -> {
                        val pesanan = DataPesanan(namaPelanggan, gabunganMenu, "Pembayaran cash", totalCupDiKeranjang)
                        kirimKeFirebase(pesanan, "Pesanan Cash Dikirim ke Kasir!")
                        dialog.dismiss()
                    }
                    1 -> {
                        dialog.dismiss()
                        tampilkanSimulasiQRIS(namaPelanggan, gabunganMenu, grandTotalHarga)
                    }
                }
            }
            builder.show()
        }

        btnBayar.setOnClickListener {
            val nama = etNama.text.toString()
            if (nama.isEmpty() || keranjangBelanja.isEmpty()) {
                Toast.makeText(this, "Periksa nama atau isi keranjang belanja Anda", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val gabunganMenu = keranjangBelanja.joinToString(", ")
            tampilkanPilihanPembayaran(nama, gabunganMenu)
        }

        btnCekStatus.setOnClickListener {
            // Mengambil 1 data terakhir milik customer ini dari Firebase untuk dicek statusnya
            databaseRef.orderByChild("nama").equalTo(etNama.text.toString()).limitToLast(1)
                .get().addOnSuccessListener { snapshot ->
                    if (snapshot.exists()) {
                        for (child in snapshot.children) {
                            val statusTerbaru = child.child("status").getValue(String::class.java) ?: "Diproses"
                            tvStatus.text = "Status: $statusTerbaru"
                        }
                    } else {
                        tvStatus.text = "Belum ada pesanan terdaftar"
                    }
                }
        }

        pilihMenu("Signature #KUY", 17000, "Espresso premium dengan blend susu rahasia Kuy Coffee dan sirup karamel gurih khas yang bikin nagih!", btnSigKuy)
    }
}