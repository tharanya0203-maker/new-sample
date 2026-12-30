package com.foodprep.readiness.domain.model

data class PreparationGuide(
    val id: String,
    val title: String,
    val subtitle: String,
    val readTimeMinutes: Int,
    val categoryTag: String,
    val steps: List<String>,
    val keyTip: String,
    val targetRoute: String,
    val actionLabel: String
)
