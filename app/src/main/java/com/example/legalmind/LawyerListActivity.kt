package com.example.legalmind

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.database.FirebaseDatabase

class LawyerListActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private val list = ArrayList<Lawyer>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_lawyer_list)

        recyclerView = findViewById(R.id.recyclerLawyers)
        recyclerView.layoutManager = LinearLayoutManager(this)

        fetchLawyers()
    }

    private fun fetchLawyers() {

        val db = FirebaseDatabase.getInstance().getReference("users")

        db.get().addOnSuccessListener {

            list.clear()

            for (snap in it.children) {

                val role = snap.child("role").value.toString()

                if (role == "Lawyer") {
                    val lawyer = Lawyer(
                        snap.child("name").value.toString(),
                        snap.child("specialization").value.toString(),
                        snap.child("experience").value.toString(),
                        snap.child("imageUrl").value.toString()
                    )
                    list.add(lawyer)
                }
            }

            recyclerView.adapter = LawyerAdapter(list)
        }
            .addOnFailureListener {
                Toast.makeText(this, "Error loading lawyers", Toast.LENGTH_SHORT).show()
            }
    }
}