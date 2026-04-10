package rs.jelenalazic.aiexplainer.ai

data class EnvConfig(
    val baseUrl: String,
    val model: String,
    val apiKey: String,
    val systemPrompt: String,
) {
    companion object {
        fun fromEnvironment(): EnvConfig = EnvConfig(
            baseUrl = System.getenv("AI_EXPLAINER_BASE_URL")?.trim().orEmpty()
                .ifBlank { "http://localhost:11434/v1" },
            model = System.getenv("AI_EXPLAINER_MODEL")?.trim().orEmpty()
                .ifBlank { "llama3.1" },
            apiKey = System.getenv("AI_EXPLAINER_API_KEY")?.trim().orEmpty()
                .ifBlank { "ollama" },
            systemPrompt = System.getenv("AI_EXPLAINER_SYSTEM_PROMPT")?.trim().orEmpty().ifBlank {
                """
                You are an AI coding assistant inside IntelliJ IDEA.
                Explain the selected code clearly and briefly.
                Be concrete and avoid unnecessary jargon.
                Return your answer using exactly these sections:
                1. What it does
                2. Potential issues
                3. Possible improvement
                """.trimIndent()
            },
        )
    }
}
