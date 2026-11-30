package com.example.legalmind

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.*
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.android.material.textfield.TextInputEditText
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.storage.FirebaseStorage
import com.google.firebase.storage.StorageException
import java.util.*

class LawyerProfileActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private val database = FirebaseDatabase.getInstance().reference
    private val storage by lazy { 
        FirebaseStorage.getInstance("gs://letschat-97952.firebasestorage.app").reference 
    }
    
    private lateinit var ivProfile: ImageView
    private lateinit var fabEditImage: FloatingActionButton
    private lateinit var etName: TextInputEditText
    private lateinit var etSpecialization: TextInputEditText
    private lateinit var etExperience: TextInputEditText
    private lateinit var btnSave: MaterialButton

    private var imageUri: Uri? = null

    private val pickImageLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            imageUri = result.data?.data
            ivProfile.setImageURI(imageUri)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_lawyer_profile)

        auth = FirebaseAuth.getInstance()

        // Initialize Views
        ivProfile = findViewById(R.id.ivProfile)
        fabEditImage = findViewById(R.id.fabEditImage)
        etName = findViewById(R.id.etName)
        etSpecialization = findViewById(R.id.etSpecialization)
        etExperience = findViewById(R.id.etExperience)
        btnSave = findViewById(R.id.btnSave)

        val toolbar = findViewById<androidx.appcompat.widget.Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        toolbar.setNavigationOnClickListener { finish() }

        fabEditImage.setOnClickListener {
            pickImage()
        }

        ivProfile.setOnClickListener {
            pickImage()
        }

        btnSave.setOnClickListener {
            val name = etName.text.toString()
            val spec = etSpecialization.text.toString()
            val exp = etExperience.text.toString()

            if (name.isEmpty() || spec.isEmpty() || exp.isEmpty()) {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (imageUri != null) {
                uploadImageAndSaveProfile(name, spec, exp)
            } else {
                saveProfileToDatabase(name, spec, exp, "")
            }
        }
    }

    private fun pickImage() {
        val intent = Intent(Intent.ACTION_PICK)
        intent.type = "image/*"
        pickImageLauncher.launch(intent)
    }

    private fun uploadImageAndSaveProfile(name: String, spec: String, exp: String) {
        val currentUser = auth.currentUser
        if (currentUser == null) {
            Toast.makeText(this, "User not authenticated. Please sign in again.", Toast.LENGTH_SHORT).show()
            return
        }
        val userId = currentUser.uid
        val fileName = UUID.randomUUID().toString()
        val ref = storage.child("profile_images/$fileName")

        Toast.makeText(this, "Uploading image...", Toast.LENGTH_SHORT).show()

        ref.putFile(imageUri!!).addOnSuccessListener {
            ref.downloadUrl.addOnSuccessListener { uri: Uri ->
                saveProfileToDatabase(name, spec, exp, uri.toString())
            }
        }.addOnFailureListener { e ->
            if (e is StorageException) {
                val errorCode = e.errorCode
                val httpCode = e.httpResultCode
                android.util.Log.e("StorageError", "Firebase Storage Error: $errorCode, HTTP: $httpCode")
                
                when (errorCode) {
                    StorageException.ERROR_NOT_AUTHORIZED -> {
                        Toast.makeText(this, "Upload failed: Check Security Rules in Firebase Console", Toast.LENGTH_LONG).show()
                    }
                    StorageException.ERROR_RETRY_LIMIT_EXCEEDED -> {
                        Toast.makeText(this, "Upload failed: Network unstable", Toast.LENGTH_LONG).show()
                    }
                    else -> {
                        Toast.makeText(this, "Upload failed: ${e.message}", Toast.LENGTH_LONG).show()
                    }
                }
            } else {
                Toast.makeText(this, "Upload failed: ${e.message}", Toast.LENGTH_LONG).show()
            }
            android.util.Log.e("StorageError", "Upload failed", e)
        }
    }

    private fun saveProfileToDatabase(name: String, spec: String, exp: String, imageUrl: String) {
        val userId = auth.currentUser?.uid ?: return

        val map = HashMap<String, Any>()
        map["name"] = name
        map["specialization"] = spec
        map["experience"] = exp
        map["imageUrl"] = imageUrl
        map["role"] = "Lawyer"

        database.child("users").child(userId)
            .updateChildren(map)
            .addOnSuccessListener {
                Toast.makeText(this, "Profile Saved", Toast.LENGTH_SHORT).show()
                finish()
            }
            .addOnFailureListener {
                Toast.makeText(this, "Failed to save profile", Toast.LENGTH_SHORT).show()
            }
    }
}