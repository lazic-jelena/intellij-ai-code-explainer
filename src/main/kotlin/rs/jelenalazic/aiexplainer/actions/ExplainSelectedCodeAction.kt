package rs.jelenalazic.aiexplainer.actions

import com.intellij.openapi.actionSystem.ActionUpdateThread
import com.intellij.openapi.actionSystem.AnAction
import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.actionSystem.CommonDataKeys
import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.progress.ProgressIndicator
import com.intellij.openapi.progress.ProgressManager
import com.intellij.openapi.progress.Task
import com.intellij.openapi.ui.Messages
import rs.jelenalazic.aiexplainer.ai.EnvConfig
import rs.jelenalazic.aiexplainer.ai.OpenAiCompatibleClient
import rs.jelenalazic.aiexplainer.ai.PromptBuilder
import rs.jelenalazic.aiexplainer.ui.ExplanationDialog

class ExplainSelectedCodeAction : AnAction() {
    private val client = OpenAiCompatibleClient()

    override fun getActionUpdateThread(): ActionUpdateThread = ActionUpdateThread.BGT

    override fun update(e: AnActionEvent) {
        val project = e.project
        val editor = e.getData(CommonDataKeys.EDITOR)
        val selectedText = editor?.selectionModel?.selectedText

        e.presentation.isEnabledAndVisible = project != null && editor != null && !selectedText.isNullOrBlank()
    }

    override fun actionPerformed(e: AnActionEvent) {
        val project = e.project ?: return
        val editor = e.getData(CommonDataKeys.EDITOR) ?: return
        val selectedText = editor.selectionModel.selectedText?.trim()

        if (selectedText.isNullOrBlank()) {
            Messages.showInfoMessage(project, "Please select a piece of code first.", "Explain Selected Code")
            return
        }

        val psiFile = e.getData(CommonDataKeys.PSI_FILE)
        val language = psiFile?.language?.displayName ?: "Unknown"
        val fileName = psiFile?.name ?: "Unknown"
        val config = EnvConfig.fromEnvironment()

        ProgressManager.getInstance().run(object : Task.Backgroundable(project, "Explaining Selected Code", false) {
            override fun run(indicator: ProgressIndicator) {
                indicator.text = "Sending selected code to the model..."

                try {
                    val prompt = PromptBuilder.build(language = language, fileName = fileName, selectedCode = selectedText)
                    val response = client.explain(config, prompt)

                    ApplicationManager.getApplication().invokeLater {
                        ExplanationDialog(
                            project = project,
                            language = language,
                            fileName = fileName,
                            explanation = response,
                        ).show()
                    }
                } catch (ex: Exception) {
                    ApplicationManager.getApplication().invokeLater {
                        Messages.showErrorDialog(
                            project,
                            buildString {
                                appendLine("The request to the AI model failed.")
                                appendLine()
                                appendLine("Base URL: ${config.baseUrl}")
                                appendLine("Model: ${config.model}")
                                appendLine()
                                appendLine("Error:")
                                append(ex.message ?: ex::class.java.simpleName)
                            },
                            "Explain Selected Code",
                        )
                    }
                }
            }
        })
    }
}
