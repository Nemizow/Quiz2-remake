package com.example.quiz20

data class Question(
    val questionText: String,
    val options: List<String>,
    val correctIndex: Int
)