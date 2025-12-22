package com.procedure.mobile.data

data class SearchHit(
    val index: Int,
    val page: Int,
    val startChar: Int,
    val endChar: Int
)

data class SearchIndexLine(
    val page: Int,
    val normalizedText: String
)