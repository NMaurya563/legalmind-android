package com.example.legalmind

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.legalmind.databinding.ActivityMessagesBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import java.text.SimpleDateFormat
import java.util.*
import kotlin.collections.ArrayList

class MessagesActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMessagesBinding
    private val messageList = ArrayList<CaseRecord>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMessagesBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.toolbar.setNavigationOnClickListener { finish() }
        binding.rvMessages.layoutManager = LinearLayoutManager(this)

        fetchReminders()
    }

    private fun fetchReminders() {
        val userId = FirebaseAuth.getInstance().currentUser?.uid ?: return
        val db = FirebaseDatabase.getInstance().getReference("case_records")

        db.orderByChild("lawyerId").equalTo(userId).addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                messageList.clear()
                val sdf = SimpleDateFormat("dd-MM-yyyy", Locale.getDefault())
                val today = Calendar.getInstance()
                
                // Set to start of today
                today.set(Calendar.HOUR_OF_DAY, 0)
                today.set(Calendar.MINUTE, 0)
                today.set(Calendar.SECOND, 0)
                today.set(Calendar.MILLISECOND, 0)

                for (snap in snapshot.children) {
                    val record = snap.getValue(CaseRecord::class.java)
                    if (record != null) {
                        try {
                            val hearingDate = sdf.parse(record.hearingDate)
                            if (hearingDate != null) {
                                val hearingCal = Calendar.getInstance()
                                hearingCal.time = hearingDate
                                
                                // Calculate difference in days
                                val diff = hearingCal.timeInMillis - today.timeInMillis
                                val days = diff / (24 * 60 * 60 * 1000)

                                // If hearing is tomorrow (exactly 1 day away)
                                if (days == 1L) {
                                    messageList.add(record)
                                }
                            }
                        } catch (e: Exception) {
                            e.printStackTrace()
                        }
                    }
                }
                binding.rvMessages.adapter = MessagesAdapter(messageList)
            }

            override fun onCancelled(error: DatabaseError) {
                Toast.makeText(this@MessagesActivity, "Failed to load messages", Toast.LENGTH_SHORT).show()
            }
        })
    }
}
