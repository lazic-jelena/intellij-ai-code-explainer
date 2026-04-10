package rs.jelenalazic.aiexplainer

import kotlin.test.Test
import kotlin.test.assertTrue
import rs.jelenalazic.aiexplainer.ai.PromptBuilder

class PromptBuilderTest {
    @Test
    fun `prompt contains expected sections`() {
        val prompt = PromptBuilder.build(
            language = "Kotlin",
            fileName = "Example.kt",
            selectedCode = "println(\"Hello\")",
        )

        assertTrue(prompt.contains("Language: Kotlin"))
        assertTrue(prompt.contains("File name: Example.kt"))
        assertTrue(prompt.contains("Selected code:"))
        assertTrue(prompt.contains("Possible improvement"))
    }
}
