package com.example.legalmind

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView
import com.google.firebase.auth.FirebaseAuth

class ClientDashboard : AppCompatActivity() {

    private var selectedPdfUri: Uri? = null

    // Modern way to handle activity results
    private val pickPdfLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            selectedPdfUri = result.data?.data
            if (selectedPdfUri != null) {
                Toast.makeText(this, "Document attached successfully", Toast.LENGTH_SHORT).show()
                val intent = Intent(this, MyCasesActivity::class.java).apply {
                    putExtra("pdfUri", selectedPdfUri.toString())
                }
                startActivity(intent)
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_client_dashboard)

        // Professional Edge-to-Edge handling
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, 0, systemBars.right, systemBars.bottom)
            insets
        }

        // Initialize Views
        val btnLogout = findViewById<MaterialButton>(R.id.btnLogout)
        val btnAddCase = findViewById<MaterialButton>(R.id.btnAddCase)
        val cardMyCases = findViewById<MaterialCardView>(R.id.cardMyCases)
        val cardLawyers = findViewById<MaterialCardView>(R.id.cardLawyerList)
        val cardPrediction = findViewById<MaterialCardView>(R.id.cardPrediction)

        // Setup Toolbar
        val toolbar = findViewById<androidx.appcompat.widget.Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayShowTitleEnabled(false)

        // Click Listeners
        cardPrediction.setOnClickListener {
            startActivity(Intent(this, PredictionActivity::class.java))
        }

        cardMyCases.setOnClickListener {
            startActivity(Intent(this, MyCasesActivity::class.java))
        }

        btnLogout.setOnClickListener {
            logoutUser()
        }

        cardLawyers.setOnClickListener {
            startActivity(Intent(this, LawyerListActivity::class.java))
        }

        btnAddCase.setOnClickListener {
            val intent = Intent(Intent.ACTION_GET_CONTENT).apply {
                type = "application/pdf"
                addCategory(Intent.CATEGORY_OPENABLE)
            }
            pickPdfLauncher.launch(intent)
        }
    }

    private fun logoutUser() {
        FirebaseAuth.getInstance().signOut()
        val intent = Intent(this, Signin::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.dashboard_menu, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_profile -> {
                Toast.makeText(this, "Profile feature coming soon", Toast.LENGTH_SHORT).show()
                true
            }
            R.id.action_settings -> {
                Toast.makeText(this, "Settings feature coming soon", Toast.LENGTH_SHORT).show()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }
}