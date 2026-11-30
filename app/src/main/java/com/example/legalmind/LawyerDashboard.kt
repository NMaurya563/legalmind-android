package com.example.legalmind

import android.content.Intent
import android.os.Bundle
import android.widget.LinearLayout
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView
import com.google.firebase.auth.FirebaseAuth

class LawyerDashboard : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_lawyer_dashboard)

        // Handle Window Insets
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, 0, systemBars.right, systemBars.bottom)
            insets
        }
        val cardActiveCases = findViewById<LinearLayout>(R.id.cardActiveCases)

        cardActiveCases.setOnClickListener {
            startActivity(Intent(this, ActiveFilesLawyer::class.java))
        }
        val btnLogout = findViewById<MaterialButton>(R.id.btnLogout)
        val btnUpdateCase = findViewById<MaterialButton>(R.id.btnUpdateCase)
        val profileCard = findViewById<MaterialCardView>(R.id.pro_card)
        val cardAssigned = findViewById<MaterialCardView>(R.id.cardAssigned)
        val cardHearings = findViewById<MaterialCardView>(R.id.cardHearings)
        val cardUpdates = findViewById<MaterialCardView>(R.id.cardUpdates)

        // Toolbar setup
        val toolbar = findViewById<androidx.appcompat.widget.Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)

        btnLogout.setOnClickListener {
            // Logout from Firebase
            FirebaseAuth.getInstance().signOut()

            // Clear backstack and go to sign in
            val intent = Intent(this, Signin::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
        }

        profileCard.setOnClickListener {
            startActivity(Intent(this, LawyerProfileActivity::class.java))
        }

        btnUpdateCase.setOnClickListener {
            startActivity(Intent(this, ManageDocketActivity::class.java))
        }

        cardAssigned.setOnClickListener {
            startActivity(Intent(this, ActiveFilesLawyer::class.java))
        }

        cardHearings.setOnClickListener {
            startActivity(Intent(this, CauseListActivity::class.java))
        }

        cardUpdates.setOnClickListener {
            startActivity(Intent(this, MessagesActivity::class.java))
        }
    }
}