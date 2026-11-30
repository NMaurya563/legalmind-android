package com.example.legalmind

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.legalmind.databinding.ActivityCauseListBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

class CauseListActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCauseListBinding
    private val list = ArrayList<CaseRecord>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCauseListBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.toolbar.setNavigationOnClickListener { finish() }

        binding.rvCauseList.layoutManager = LinearLayoutManager(this)
        
        fetchCauseList()
    }

    private fun fetchCauseList() {
        val userId = FirebaseAuth.getInstance().currentUser?.uid ?: return
        val db = FirebaseDatabase.getInstance().getReference("case_records")
        
        db.orderByChild("lawyerId").equalTo(userId).addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                list.clear()
                for (snap in snapshot.children) {
                    val record = snap.getValue(CaseRecord::class.java)
                    if (record != null) {
                        list.add(record)
                    }
                }
                binding.rvCauseList.adapter = CauseListAdapter(list)
            }

            override fun onCancelled(error: DatabaseError) {
                Toast.makeText(this@CauseListActivity, "Failed to load cause list", Toast.LENGTH_SHORT).show()
            }
        })
    }
}
