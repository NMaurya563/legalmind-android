package com.example.legalmind

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

import android.view.View
import java.util.Locale
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView

import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class PredictionActivity : AppCompatActivity() {

    private val PICK_PDF = 1
    private var pdfUri: Uri? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_prediction)

        val toolbar = findViewById<androidx.appcompat.widget.Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        toolbar.setNavigationOnClickListener { finish() }

        val btnUpload = findViewById<MaterialButton>(R.id.btnUploadPdf)
        val btnPredict = findViewById<MaterialButton>(R.id.btnPredict)
        val tvResult = findViewById<TextView>(R.id.tvResult)
        val resultCard = findViewById<MaterialCardView>(R.id.resultCard)

        // 📄 Upload PDF
        btnUpload.setOnClickListener {
            val intent = Intent(Intent.ACTION_GET_CONTENT)
            intent.type = "application/pdf"
            startActivityForResult(intent, PICK_PDF)
        }

        // 🤖 Predict
        btnPredict.setOnClickListener {

            if (pdfUri == null) {
                Toast.makeText(this, "Please upload a case brief first", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            resultCard.visibility = View.VISIBLE
            tvResult.text = "Reading PDF and analyzing documents..."

            // Use Coroutines to avoid blocking UI thread while reading PDF
            lifecycleScope.launch {
                try {
                    val extractedText = withContext(Dispatchers.IO) {
                        extractTextFromPdf(this@PredictionActivity, pdfUri!!)
                    }

                    tvResult.text = "Sending data to AI model..."

                    val request = CaseRequest(case_info = extractedText, judgement = "")

                    RetrofitClient.instance.getPrediction(request)
                        .enqueue(object : Callback<PredictionResponse> {

                            override fun onResponse(
                                call: Call<PredictionResponse>,
                                response: Response<PredictionResponse>
                            ) {
                                if (response.isSuccessful) {
                                    val data = response.body()
                                    // Get confidence from the map for the predicted label
                                    val confidence = data?.probabilities_percent?.get(data.predicted_strength) ?: 0.0
                                    
                                    tvResult.text = String.format(
                                        Locale.getDefault(),
                                        "Predicted Case Strength: %s\nConfidence: %.2f%%\nModel Accuracy: %.2f%%",
                                        data?.predicted_strength ?: "N/A",
                                        confidence * 100,
                                        (data?.model_test_score ?: 0.0) * 100
                                    )
                                } else {
                                    tvResult.text = "Analysis failed. Server Error: ${response.code()}"
                                }
                            }

                            override fun onFailure(call: Call<PredictionResponse>, t: Throwable) {
                                tvResult.text = "Connection Error: ${t.message}\nMake sure your FastAPI server is running and URL is correct."
                            }
                        })
                } catch (e: Exception) {
                    tvResult.text = "Error processing PDF: ${e.message}"
                }
            }
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == PICK_PDF && resultCode == Activity.RESULT_OK) {
            pdfUri = data?.data
            Toast.makeText(this, "PDF Selected", Toast.LENGTH_SHORT).show()
        }
    }
}