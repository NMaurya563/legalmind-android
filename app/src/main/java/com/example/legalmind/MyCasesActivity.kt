package com.example.legalmind

import android.net.Uri
import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class MyCasesActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_my_cases)

        val toolbar = findViewById<androidx.appcompat.widget.Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        toolbar.setNavigationOnClickListener { onBackPressed() }

        val textView = findViewById<TextView>(R.id.tvCase)
        val pdfUri = intent.getStringExtra("pdfUri")

        if (pdfUri != null) {
            textView.text = "Active Document:\n$pdfUri"
        }
    }
}