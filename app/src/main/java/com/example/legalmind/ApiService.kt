package com.example.legalmind

import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.POST

interface ApiService {

    @POST("predict")
    fun getPrediction(@Body request: CaseRequest): Call<PredictionResponse>

    @POST("related-cases")
    fun getRelatedCases(@Body request: RelatedCasesInput): Call<RelatedCasesResponse>
}
