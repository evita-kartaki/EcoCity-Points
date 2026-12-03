package com.example.ecocitypointsclean.data.model

data class SustainablePoint(
    val id: Int = 0,
    val title: String,
    val category: String,
    val rating: Int,
    val status: String,
    val latitude: Double,
    val longitude: Double,
    val photoUri: String?,
    val comments: String
)