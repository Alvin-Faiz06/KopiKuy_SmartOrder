package com.example.kopikuysmartorder

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // HUBUNGKAN KE XML
        setContentView(R.layout.activity_main)

        val btnCustomer = findViewById<Button>(R.id.btnCustomer)
        val btnAdmin = findViewById<Button>(R.id.btnAdmin)

        // Diarahkan ke halaman Login Customer terlebih dahulu
        btnCustomer.setOnClickListener {
            startActivity(Intent(this, CustomerLoginActivity::class.java))
        }

        // Diarahkan ke halaman Login Admin terlebih dahulu
        btnAdmin.setOnClickListener {
            startActivity(Intent(this, AdminLoginActivity::class.java))
        }
    }
}