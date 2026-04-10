package rs.jelenalazic.aiexplainer.ui

import com.intellij.openapi.project.Project
import com.intellij.openapi.ui.DialogWrapper
import com.intellij.ui.components.JBScrollPane
import java.awt.BorderLayout
import java.awt.Dimension
import javax.swing.JComponent
import javax.swing.JLabel
import javax.swing.JPanel
import javax.swing.JTextArea

class ExplanationDialog(
    project: Project,
    private val language: String,
    private val fileName: String,
    private val explanation: String,
) : DialogWrapper(project) {

    init {
        title = "AI Explanation"
        init()
    }

    override fun createCenterPanel(): JComponent {
        val panel = JPanel(BorderLayout(0, 8))
        val header = JLabel("<html><b>File:</b> $fileName&nbsp;&nbsp;&nbsp;<b>Language:</b> $language</html>")

        val textArea = JTextArea(explanation).apply {
            lineWrap = true
            wrapStyleWord = true
            isEditable = false
            caretPosition = 0
        }

        panel.add(header, BorderLayout.NORTH)
        panel.add(JBScrollPane(textArea), BorderLayout.CENTER)
        panel.preferredSize = Dimension(760, 520)
        return panel
    }
}
