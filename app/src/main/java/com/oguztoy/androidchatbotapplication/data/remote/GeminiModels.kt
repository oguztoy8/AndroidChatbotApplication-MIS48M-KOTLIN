package com.oguztoy.androidchatbotapplication.data.remote

data class Part(val text: String)

data class Content(
    val role: String,
    val parts: List<Part>
)

data class GeminiRequest(val contents: List<Content>)

data class Candidate(val content: Content)

data class GeminiResponse(val candidates: List<Candidate>?)
