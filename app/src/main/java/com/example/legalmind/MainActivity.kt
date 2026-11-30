package com.example.legalmind

import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.button.MaterialButton
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase

class MainActivity : AppCompatActivity() {
    
    private lateinit var auth: FirebaseAuth
    private val database = FirebaseDatabase.getInstance().reference

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        
        auth = FirebaseAuth.getInstance()
        
        val btnContinue = findViewById<MaterialButton>(R.id.btnContinue)
        
        ViewCompat.setOnApplyWindowInsetsListener(btnContinue.parent as android.view.View) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        
        btnContinue.setOnClickListener {
            checkAuthAndNavigate()
        }
    }

    private fun checkAuthAndNavigate() {
        val user = auth.currentUser
        if (user == null) {
            startActivity(Intent(this, Signin::class.java))
            finish()
        } else {
            database.child("users").child(user.uid).get()
                .addOnSuccessListener { snapshot ->
                    val role = snapshot.child("role").value.toString()
                    val intent = when (role) {
                        "Client" -> Intent(this, ClientDashboard::class.java)
                        "Lawyer" -> Intent(this, LawyerDashboard::class.java)
                        "Judge" -> Intent(this, JudgeDashboard::class.java)
                        else -> Intent(this, Signin::class.java)
                    }
                    startActivity(intent)
                    finish()
                }
                .addOnFailureListener {
                    startActivity(Intent(this, Signin::class.java))
                    finish()
                }
        }
    }
}