package com.example.kopikuysmartorder

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity

class CustomerLoginActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Hubungkan kelas ini dengan layout XML login customer
        setContentView(R.layout.activity_customer_login)

        // 1. Kenalkan komponen-komponen yang ada di XML
        val etUsername = findViewById<EditText>(R.id.etCustomerUsername)
        val etPassword = findViewById<EditText>(R.id.etCustomerPassword)
        val cbRememberMe = findViewById<CheckBox>(R.id.cbRememberMe)
        val btnLogin = findViewById<Button>(R.id.btnSubmitCustomerLogin)
        val tvRegister = findViewById<TextView>(R.id.tvRegisterLink)

        // Penyimpanan lokal internal untuk fitur 'Ingat Saya' & pendaftaran akun
        val sharedPref = getSharedPreferences("KopiKuyPref", Context.MODE_PRIVATE)

        // 2. FITUR INGAT SAYA (Cek otomatis saat halaman dibuka)
        val isRemembered = sharedPref.getBoolean("isRemembered", false)
        if (isRemembered) {
            etUsername.setText(sharedPref.getString("savedUsername", ""))
            etPassword.setText(sharedPref.getString("savedPassword", ""))
            cbRememberMe.isChecked = true
        }

        // 3. LOGIKA TOMBOL LOGIN
        btnLogin.setOnClickListener {
            val usernameInput = etUsername.text.toString()
            val passwordInput = etPassword.text.toString()

            // Ambil password terdaftar berdasarkan username yang diketik
            val registeredPass = sharedPref.getString("registered_pass_$usernameInput", null)

            if (usernameInput.isEmpty() || passwordInput.isEmpty()) {
                Toast.makeText(this, "Harap isi semua kolom!", Toast.LENGTH_SHORT).show()
            } else if (registeredPass != null && registeredPass == passwordInput) {

                // Jika login sukses, cek apakah "Ingat Saya" dicentang
                val editor = sharedPref.edit()
                if (cbRememberMe.isChecked) {
                    editor.putBoolean("isRemembered", true)
                    editor.putString("savedUsername", usernameInput)
                    editor.putString("savedPassword", passwordInput)
                } else {
                    editor.putBoolean("isRemembered", false)
                }
                editor.apply()

                Toast.makeText(this, "Login Berhasil!", Toast.LENGTH_SHORT).show()
                // Pindah ke halaman Order (Pemesanan)
                startActivity(Intent(this, OrderActivity::class.java))
                finish()
            } else {
                Toast.makeText(this, "Username atau Password salah/belum terdaftar!", Toast.LENGTH_LONG).show()
            }
        }

        // 4. LOGIKA LINK DAFTAR (Membuat Pop-Up Input Pendaftaran)
        tvRegister.setOnClickListener {
            val regUsername = EditText(this).apply { hint = "Buat Username Baru" }
            val regPassword = EditText(this).apply { hint = "Buat Password Baru" }

            val containerLayout = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(50, 40, 50, 10)
                addView(regUsername)
                addView(regPassword)
            }

            AlertDialog.Builder(this)
                .setTitle("Daftar Akun Baru KopiKuy")
                .setView(containerLayout)
                .setPositiveButton("Daftar") { _, _ ->
                    val newUser = regUsername.text.toString()
                    val newPass = regPassword.text.toString()

                    if (newUser.isNotEmpty() && newPass.isNotEmpty()) {
                        // Simpan akun baru ke memori lokal hp dengan key unik
                        sharedPref.edit().putString("registered_pass_$newUser", newPass).apply()
                        Toast.makeText(this, "Pendaftaran Sukses! Silakan Login.", Toast.LENGTH_LONG).show()
                        etUsername.setText(newUser) // Isikan otomatis ke kolom username login
                    } else {
                        Toast.makeText(this, "Gagal! Data tidak boleh kosong.", Toast.LENGTH_SHORT).show()
                    }
                }
                .setNegativeButton("Batal", null)
                .show()
        }
    }
}