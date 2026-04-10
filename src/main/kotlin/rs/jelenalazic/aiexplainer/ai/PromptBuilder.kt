package rs.jelenalazic.aiexplainer.ai

object PromptBuilder {
    fun build(language: String, fileName: String, selectedCode: String): String = """
        Explain the selected code.

        Language: $language
        File name: $fileName

        Selected code:
        ```$language
        $selectedCode
        ```

        Keep the explanation concise but useful.
        Mention likely bugs or edge cases only if they are grounded in the code.
        Return the answer using these section titles: What it does, Potential issues, Possible improvement.
    """.trimIndent()
}
