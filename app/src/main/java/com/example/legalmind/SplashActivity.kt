package com.example.legalmind

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.ImageView
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase

class SplashActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_splash)

        // 🔥 Animation (optional)
        val logo = findViewById<ImageView>(R.id.logo)
        logo.alpha = 0f
        logo.animate().alpha(1f).setDuration(1500)

        // 🔥 Delay for splash
        Handler(Looper.getMainLooper()).postDelayed({

            val user = FirebaseAuth.getInstance().currentUser

            if (user != null) {

                val uid = user.uid

                FirebaseDatabase.getInstance().getReference("users")
                    .child(uid)
                    .get()
                    .addOnSuccessListener { snapshot ->

                        val role = snapshot.child("role").value?.toString()

                        when (role) {
                            "Client" -> startActivity(Intent(this, ClientDashboard::class.java))
                            "Lawyer" -> startActivity(Intent(this, LawyerDashboard::class.java))
                            "Judge" -> startActivity(Intent(this, JudgeDashboard::class.java))
                            else -> startActivity(Intent(this, Signin::class.java))
                        }

                        finish()
                    }
                    .addOnFailureListener {
                        startActivity(Intent(this, Signin::class.java))
                        finish()
                    }

            } else {
                startActivity(Intent(this, Signin::class.java))
                finish()
            }

        }, 2000) // 2 sec splash

    }
}