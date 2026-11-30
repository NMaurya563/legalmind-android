package com.example.legalmind

import android.os.Bundle
import android.view.View
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class SimilaritySearchActivity : AppCompatActivity() {

    private lateinit var etCaseDescription: TextInputEditText
    private lateinit var btnFindSimilarity: MaterialButton
    private lateinit var progressBar: ProgressBar
    private lateinit var rvSimilarCases: RecyclerView
    private lateinit var tvResultsTitle: TextView
    private lateinit var adapter: SimilarCasesAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_similarity_search)

        val toolbar = findViewById<Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        toolbar.setNavigationOnClickListener { finish() }

        etCaseDescription = findViewById(R.id.etCaseDescription)
        btnFindSimilarity = findViewById(R.id.btnFindSimilarity)
        progressBar = findViewById(R.id.progressBar)
        rvSimilarCases = findViewById(R.id.rvSimilarCases)
        tvResultsTitle = findViewById(R.id.tvResultsTitle)

        rvSimilarCases.layoutManager = LinearLayoutManager(this)
        adapter = SimilarCasesAdapter(emptyList())
        rvSimilarCases.adapter = adapter

        btnFindSimilarity.setOnClickListener {
            val description = etCaseDescription.text.toString().trim()
            if (description.isEmpty()) {
                Toast.makeText(this, "Please enter a case description", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            searchSimilarCases(description)
        }
    }

    private fun searchSimilarCases(description: String) {
        progressBar.visibility = View.VISIBLE
        btnFindSimilarity.isEnabled = false

        val request = RelatedCasesInput(case_info = description, top_k = 5)

        RetrofitClient.instance.getRelatedCases(request).enqueue(object : Callback<RelatedCasesResponse> {
            override fun onResponse(call: Call<RelatedCasesResponse>, response: Response<RelatedCasesResponse>) {
                progressBar.visibility = View.GONE
                btnFindSimilarity.isEnabled = true

                if (response.isSuccessful) {
                    val relatedCases = response.body()?.related_cases ?: emptyList()
                    if (relatedCases.isNotEmpty()) {
                        tvResultsTitle.visibility = View.VISIBLE
                        adapter.updateData(relatedCases)
                    } else {
                        Toast.makeText(this@SimilaritySearchActivity, "No similar cases found", Toast.LENGTH_SHORT).show()
                    }
                } else {
                    Toast.makeText(this@SimilaritySearchActivity, "Search failed: ${response.code()}", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onFailure(call: Call<RelatedCasesResponse>, t: Throwable) {
                progressBar.visibility = View.GONE
                btnFindSimilarity.isEnabled = true
                Toast.makeText(this@SimilaritySearchActivity, "Error: ${t.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }
}
