package com.example.legalmind

import android.app.DatePickerDialog
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.legalmind.databinding.ActivityManageDocketBinding
import com.google.firebase.auth.FirebaseAuth
import android.os.Build
import com.google.firebase.database.FirebaseDatabase
import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import java.text.SimpleDateFormat
import java.util.*

class ManageDocketActivity : AppCompatActivity() {

    private lateinit var binding: ActivityManageDocketBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityManageDocketBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.toolbar.setNavigationOnClickListener { finish() }

        binding.etHearingDate.setOnClickListener {
            showDatePicker()
        }

        binding.btnSaveHearing.setOnClickListener {
            saveHearing()
        }
    }

    private fun showDatePicker() {
        val calendar = Calendar.getInstance()
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH)
        val day = calendar.get(Calendar.DAY_OF_MONTH)

        DatePickerDialog(this, { _, y, m, d ->
            val date = String.format("%02d-%02d-%04d", d, m + 1, y)
            binding.etHearingDate.setText(date)
        }, year, month, day).show()
    }

    private fun saveHearing() {
        val caseId = binding.etCaseId.text.toString().trim()
        val hearingDate = binding.etHearingDate.text.toString().trim()
        val lawyerId = FirebaseAuth.getInstance().currentUser?.uid

        if (caseId.isEmpty() || hearingDate.isEmpty() || lawyerId == null) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show()
            return
        }

        val ref = FirebaseDatabase.getInstance().getReference("case_records").push()
        val record = CaseRecord(caseId, hearingDate, lawyerId, System.currentTimeMillis())

        ref.setValue(record).addOnSuccessListener {
            scheduleAlarm(record)
            Toast.makeText(this, "Docket Updated Successfully", Toast.LENGTH_SHORT).show()
            finish()
        }.addOnFailureListener {
            Toast.makeText(this, "Failed to update docket", Toast.LENGTH_SHORT).show()
        }
    }

    private fun scheduleAlarm(record: CaseRecord) {
        val sdf = SimpleDateFormat("dd-MM-yyyy", Locale.getDefault())
        val date = sdf.parse(record.hearingDate) ?: return

        val calendar = Calendar.getInstance()
        calendar.time = date
        // Set alarm for one day before the hearing at 9:00 AM
        calendar.add(Calendar.DAY_OF_YEAR, -1)
        calendar.set(Calendar.HOUR_OF_DAY, 9)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)

        // If the calculated time is already in the past, don't schedule
        if (calendar.timeInMillis <= System.currentTimeMillis()) return

        val alarmManager = getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(this, AlarmReceiver::class.java).apply {
            putExtra("CASE_ID", record.caseId)
            putExtra("HEARING_DATE", record.hearingDate)
        }

        val pendingIntent = PendingIntent.getBroadcast(
            this,
            record.caseId.hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    calendar.timeInMillis,
                    pendingIntent
                )
            } else {
                alarmManager.setExact(
                    AlarmManager.RTC_WAKEUP,
                    calendar.timeInMillis,
                    pendingIntent
                )
            }
        } catch (e: SecurityException) {
            e.printStackTrace()
            Toast.makeText(this, "Permission required to set exact alarm", Toast.LENGTH_SHORT).show()
        }
    }
}
