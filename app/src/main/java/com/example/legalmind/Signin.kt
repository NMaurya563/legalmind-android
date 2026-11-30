package com.example.legalmind

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.ProgressBar
import android.widget.RadioGroup
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialException
import androidx.lifecycle.lifecycleScope
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.database.FirebaseDatabase
import kotlinx.coroutines.launch
import java.security.MessageDigest
import java.util.UUID

class Signin : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private val database = FirebaseDatabase.getInstance().reference
    private lateinit var credentialManager: CredentialManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_signin)

        credentialManager = CredentialManager.create(this)
        auth = FirebaseAuth.getInstance()

        // Handle Window Insets
        val mainView = findViewById<View>(R.id.main)
        if (mainView != null) {
            ViewCompat.setOnApplyWindowInsetsListener(mainView) { v, insets ->
                val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
                v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
                insets
            }
        }

        // Check if user is already logged in
        if (auth.currentUser != null) {
            navigateToDashboard()
        }

        val email = findViewById<TextInputEditText>(R.id.etEmail)
        val password = findViewById<TextInputEditText>(R.id.etPassword)
        val btnLogin = findViewById<MaterialButton>(R.id.btnLogin)
        val btnGoogleSignIn = findViewById<MaterialButton>(R.id.btnGoogleSignIn)
        val btnGoToSignup = findViewById<MaterialButton>(R.id.btnGoToSignup)
        val progressBar = findViewById<ProgressBar>(R.id.progressBar)
        val roleGroup = findViewById<RadioGroup>(R.id.roleGroup)

        btnGoogleSignIn.setOnClickListener {
            val selectedRoleId = roleGroup.checkedRadioButtonId
            if (selectedRoleId == -1) {
                Toast.makeText(this, "Please select a role first", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            val role = when (selectedRoleId) {
                R.id.rbLawyer -> "Lawyer"
                R.id.rbClient -> "Client"
                R.id.rbJudge -> "Judge"
                else -> "Client"
            }
            signInWithGoogle(role)
        }

        btnLogin.setOnClickListener {
            val emailText = email.text.toString().trim()
            val passwordText = password.text.toString().trim()

            if (emailText.isEmpty()) {
                email.error = "Email is required"
                return@setOnClickListener
            }
            if (passwordText.isEmpty()) {
                password.error = "Password is required"
                return@setOnClickListener
            }

            progressBar.visibility = View.VISIBLE
            btnLogin.isEnabled = false

            auth.signInWithEmailAndPassword(emailText, passwordText)
                .addOnCompleteListener { task ->
                    if (task.isSuccessful) {
                        navigateToDashboard()
                    } else {
                        progressBar.visibility = View.GONE
                        btnLogin.isEnabled = true
                        Toast.makeText(this, "Authentication failed: ${task.exception?.message}", Toast.LENGTH_LONG).show()
                    }
                }
        }

        btnGoToSignup.setOnClickListener {
            startActivity(Intent(this, Signup::class.java))
        }
    }

    private fun signInWithGoogle(role: String) {
        val progressBar = findViewById<ProgressBar>(R.id.progressBar)
        progressBar.visibility = View.VISIBLE

        val googleIdOption: GetGoogleIdOption = GetGoogleIdOption.Builder()
            .setFilterByAuthorizedAccounts(false)
            .setServerClientId(getString(R.string.default_web_client_id))
            .setAutoSelectEnabled(true)
            .build()

        val request: GetCredentialRequest = GetCredentialRequest.Builder()
            .addCredentialOption(googleIdOption)
            .build()

        lifecycleScope.launch {
            try {
                val result = credentialManager.getCredential(
                    context = this@Signin,
                    request = request
                )
                val credential = result.credential
                if (credential is GoogleIdTokenCredential) {
                    val firebaseCredential = GoogleAuthProvider.getCredential(credential.idToken, null)
                    auth.signInWithCredential(firebaseCredential)
                        .addOnCompleteListener { task ->
                            if (task.isSuccessful) {
                                handleGoogleUser(role)
                            } else {
                                progressBar.visibility = View.GONE
                                Toast.makeText(this@Signin, "Firebase auth failed", Toast.LENGTH_SHORT).show()
                            }
                        }
                }
            } catch (e: GetCredentialException) {
                progressBar.visibility = View.GONE
                Log.e("Signin", "Error: ${e.message}")
                Toast.makeText(this@Signin, "Google Sign In failed", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun handleGoogleUser(role: String) {
        val user = auth.currentUser ?: return
        val userId = user.uid
        val progressBar = findViewById<ProgressBar>(R.id.progressBar)

        database.child("users").child(userId).get().addOnSuccessListener { snapshot ->
            if (!snapshot.exists()) {
                val userMap = hashMapOf(
                    "name" to (user.displayName ?: ""),
                    "email" to (user.email ?: ""),
                    "role" to role
                )
                database.child("users").child(userId).setValue(userMap)
                    .addOnSuccessListener {
                        progressBar.visibility = View.GONE
                        navigateToDashboard()
                    }
            } else {
                progressBar.visibility = View.GONE
                navigateToDashboard()
            }
        }
    }

    private fun navigateToDashboard() {
        val userId = auth.currentUser?.uid ?: return
        val progressBar = findViewById<ProgressBar>(R.id.progressBar)
        progressBar.visibility = View.VISIBLE

        database.child("users").child(userId).get()
            .addOnSuccessListener { snapshot ->
                progressBar.visibility = View.GONE
                val role = snapshot.child("role").value.toString()

                val intent = when (role) {
                    "Client" -> Intent(this, ClientDashboard::class.java)
                    "Lawyer" -> Intent(this, LawyerDashboard::class.java)
                    "Judge" -> Intent(this, JudgeDashboard::class.java)
                    else -> null
                }

                if (intent != null) {
                    startActivity(intent)
                    finish()
                } else {
                    Toast.makeText(this, "User role not recognized", Toast.LENGTH_SHORT).show()
                    auth.signOut()
                    findViewById<MaterialButton>(R.id.btnLogin).isEnabled = true
                }
            }
            .addOnFailureListener {
                progressBar.visibility = View.GONE
                findViewById<MaterialButton>(R.id.btnLogin).isEnabled = true
                Toast.makeText(this, "Failed to retrieve user data", Toast.LENGTH_SHORT).show()
            }
    }
}