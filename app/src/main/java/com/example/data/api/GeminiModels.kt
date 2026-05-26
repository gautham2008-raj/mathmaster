package com.example.data.api

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class GenerateContentRequest(
    val contents: List<Content>,
    val generationConfig: GenerationConfig? = null,
    val systemInstruction: Content? = null
)

@JsonClass(generateAdapter = true)
data class Content(
    val parts: List<Part>
)

@JsonClass(generateAdapter = true)
data class Part(
    val text: String? = null
)

@JsonClass(generateAdapter = true)
data class GenerationConfig(
    val temperature: Float? = null,
    val topP: Float? = null,
    val topK: Int? = null,
    val responseMimeType: String? = null
)

@JsonClass(generateAdapter = true)
data class GenerateContentResponse(
    val candidates: List<Candidate>?
)

@JsonClass(generateAdapter = true)
data class Candidate(
    val content: Content?
)

// --- Secondary Models for parsing the JSON Solver response ---
@JsonClass(generateAdapter = true)
data class SolverResponse(
    val solved: Boolean,
    val category: String,
    val result: String,
    val steps: String, // Step by step solution in bullet/detailed text
    val graphPoints: List<GraphPoint>? = null
)

@JsonClass(generateAdapter = true)
data class GraphPoint(
    val x: Double,
    val y: Double
)
