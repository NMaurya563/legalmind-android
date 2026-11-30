package com.example.legalmind

import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*

class ActiveFilesLawyer : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private val database = FirebaseDatabase.getInstance().reference

    private lateinit var recyclerView: RecyclerView
    private val caseList = ArrayList<ActiveCase>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_active_files_lawyer)

        auth = FirebaseAuth.getInstance()

        val etCaseTitle = findViewById<EditText>(R.id.etCaseTitle)
        val etClientName = findViewById<EditText>(R.id.etClientName)
        val etCaseType = findViewById<EditText>(R.id.etCaseType)
        val etDescription = findViewById<EditText>(R.id.etDescription)
        val btnSave = findViewById<Button>(R.id.btnSaveCase)

        recyclerView = findViewById(R.id.recyclerCases)
        recyclerView.layoutManager = LinearLayoutManager(this)

        loadCases()

        btnSave.setOnClickListener {

            val title = etCaseTitle.text.toString()
            val client = etClientName.text.toString()
            val type = etCaseType.text.toString()
            val desc = etDescription.text.toString()

            val lawyerId = auth.currentUser?.uid ?: return@setOnClickListener

            val caseId = database.child("active_cases").push().key!!

            val map = HashMap<String, Any>()
            map["caseTitle"] = title
            map["clientName"] = client
            map["caseType"] = type
            map["description"] = desc
            map["lawyerId"] = lawyerId

            database.child("active_cases").child(caseId).setValue(map)
                .addOnSuccessListener {
                    Toast.makeText(this, "Saved", Toast.LENGTH_SHORT).show()
                }
        }
    }

    // 🔥 LOAD CASES
    private fun loadCases() {

        val lawyerId = auth.currentUser?.uid ?: return

        database.child("active_cases")
            .addValueEventListener(object : ValueEventListener {

                override fun onDataChange(snapshot: DataSnapshot) {

                    caseList.clear()

                    for (snap in snapshot.children) {

                        val id = snap.child("lawyerId").value.toString()

                        if (id == lawyerId) {

                            val case = snap.getValue(ActiveCase::class.java)
                            if (case != null) caseList.add(case)
                        }
                    }

                    recyclerView.adapter = ActiveCaseAdapter(caseList)
                }

                override fun onCancelled(error: DatabaseError) {}
            })
    }
}