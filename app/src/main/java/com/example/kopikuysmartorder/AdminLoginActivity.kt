package com.example.kopikuysmartorder

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class AdminLoginActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Hubungkan dengan XML login admin
        setContentView(R.layout.activity_admin_login)

        val etAdminUsername = findViewById<EditText>(R.id.etAdminUsername)
        val etAdminPassword = findViewById<EditText>(R.id.etAdminPassword)
        val btnAdminLogin = findViewById<Button>(R.id.btnSubmitAdminLogin)

        btnAdminLogin.setOnClickListener {
            val username = etAdminUsername.text.toString()
            val password = etAdminPassword.text.toString()

            // Kredensial statis untuk masuk dashboard Admin utama
            if (username == "admin" && password == "admin123") {
                Toast.makeText(this, "Selamat Datang Admin!", Toast.LENGTH_SHORT).show()
                // Pindah ke halaman AdminActivity
                startActivity(Intent(this, AdminActivity::class.java))
                finish()
            } else {
                Toast.makeText(this, "Akses Ditolak! Kredensial Admin Salah.", Toast.LENGTH_SHORT).show()
            }
        }
    }
}