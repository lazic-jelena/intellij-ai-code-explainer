package rs.jelenalazic.aiexplainer.ai

import com.fasterxml.jackson.databind.JsonNode
import com.fasterxml.jackson.module.kotlin.jacksonObjectMapper
import java.net.URI
import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse
import java.time.Duration

class OpenAiCompatibleClient {
    private val httpClient: HttpClient = HttpClient.newBuilder()
        .connectTimeout(Duration.ofSeconds(20))
        .build()

    private val mapper = jacksonObjectMapper()

    fun explain(config: EnvConfig, prompt: String): String {
        val endpoint = config.baseUrl.trimEnd('/') + "/chat/completions"
        val requestBody = mapOf(
            "model" to config.model,
            "temperature" to 0.2,
            "messages" to listOf(
                mapOf("role" to "system", "content" to config.systemPrompt),
                mapOf("role" to "user", "content" to prompt),
            ),
        )

        val request = HttpRequest.newBuilder()
            .uri(URI.create(endpoint))
            .timeout(Duration.ofSeconds(60))
            .header("Content-Type", "application/json")
            .header("Authorization", "Bearer ${config.apiKey}")
            .POST(HttpRequest.BodyPublishers.ofString(mapper.writeValueAsString(requestBody)))
            .build()

        val response = httpClient.send(request, HttpResponse.BodyHandlers.ofString())
        if (response.statusCode() !in 200..299) {
            throw IllegalStateException(
                "Model request failed with HTTP ${response.statusCode()}: ${response.body().take(500)}"
            )
        }

        val root = mapper.readTree(response.body())
        return extractContent(root)
            ?: throw IllegalStateException("Response did not contain choices[0].message.content")
    }

    private fun extractContent(root: JsonNode): String? {
        val contentNode = root.path("choices").firstOrNull()?.path("message")?.path("content")
            ?: return null

        return when {
            contentNode.isTextual -> contentNode.asText()
            contentNode.isArray -> contentNode.mapNotNull { part ->
                when {
                    part.has("text") -> part.path("text").asText()
                    part.has("content") -> part.path("content").asText()
                    else -> null
                }
            }.joinToString("\n").ifBlank { null }
            else -> null
        }
    }
}
