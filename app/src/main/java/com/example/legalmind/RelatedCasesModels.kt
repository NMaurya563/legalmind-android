package com.example.legalmind

data class RelatedCasesInput(
    val case_info: String,
    val judgement: String? = null,
    val top_k: Int = 5
)

data class RelatedCasesResponse(
    val query: RelatedQueryInfo,
    val count: Int,
    val related_cases: List<SimilarCase>
)

data class RelatedQueryInfo(
    val case_info: String,
    val judgement: String,
    val top_k: Int
)

data class SimilarCase(
    val case_name: String,
    val case_type: String,
    val case_category: String,
    val court: String,
    val similarity_percent: Double
)
