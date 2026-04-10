For the technical task, I built a small IntelliJ plugin called **Explain Selected Code**.

The plugin lets the user select a piece of code in the editor, trigger an action, and receive a short AI-generated explanation. The response is structured into three parts: what the code does, potential issues, and one possible improvement.

I intentionally kept the scope small. My goal was not to build a full assistant, but to show a clear and practical AI-assisted workflow inside the IDE: selected code, structured prompt construction, one model request, and concise result presentation.

From a technical perspective, the project is split into a small action layer, a prompt builder, an OpenAI-compatible model client, and a minimal dialog UI. I chose this structure to keep the code easy to follow and easy to extend.

Source code: [add your GitHub repository link here]
