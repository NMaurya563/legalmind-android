package com.example.legalmind

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView
import com.google.firebase.auth.FirebaseAuth

class JudgeDashboard : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_judge_dashboard)

        // Handle Window Insets
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, 0, systemBars.right, systemBars.bottom)
            insets
        }

        val btnLogout = findViewById<MaterialButton>(R.id.btnLogout)
        val cardDocket = findViewById<MaterialCardView>(R.id.cardDocket)
        val cardPriority = findViewById<MaterialCardView>(R.id.cardPriority)
        val cardCalendar = findViewById<MaterialCardView>(R.id.cardCalendar)
        val cardJudgments = findViewById<MaterialCardView>(R.id.cardJudgments)

        btnLogout.setOnClickListener {
            FirebaseAuth.getInstance().signOut()
            val intent = Intent(this, Signin::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
        }

        cardDocket.setOnClickListener {
            Toast.makeText(this, "Case Docket coming soon", Toast.LENGTH_SHORT).show()
        }

        cardPriority.setOnClickListener {
            val intent = Intent(this, SimilaritySearchActivity::class.java)
            startActivity(intent)
        }

        cardCalendar.setOnClickListener {
            Toast.makeText(this, "Judicial Calendar coming soon", Toast.LENGTH_SHORT).show()
        }

        cardJudgments.setOnClickListener {
            Toast.makeText(this, "Orders & Decrees coming soon", Toast.LENGTH_SHORT).show()
        }
    }
}