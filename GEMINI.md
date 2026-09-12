# Workspace Instructions & Guidelines

## 1. Background Task Progress & Log Links (Mandatory)
Whenever any long-running or background command/task (such as builds, tests, adb installations, scans, or daemon scripts) is launched or executing:
- **Always provide a clickable file link to the task's log file** directly in the chat response.
- Format the link using markdown with the file URI:
  - Example: `[View Task Progress / Log](file:///C:/Users/Vikas/.gemini/antigravity-ide/brain/<conversation-id>/.system_generated/tasks/<task-id>.log)`
- This allows the user to immediately click the link in the chat to monitor real-time output and review task logs.
- When reporting intermediate status or task completion, also provide or reiterate the log link for reference.

## 2. Environment & Build Guidelines
- **Build Command**: Always execute gradle commands via `cmd.exe /c "gradlew.bat <task>"` (to prevent PowerShell CLR startup errors).
- **RAM Constraints**: Host has 8GB RAM; keep Gradle and Kotlin daemon limits constrained.
- **Language**: English only (`resourceConfigurations += listOf("en")`). Do not introduce non-English localization resource folders.
