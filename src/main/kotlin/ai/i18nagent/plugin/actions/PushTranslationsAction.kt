package ai.i18nagent.plugin.actions

import ai.i18nagent.plugin.I18nAgentBundle
import ai.i18nagent.plugin.services.CLIRunner
import ai.i18nagent.plugin.services.StringsXmlScanner
import com.intellij.notification.NotificationGroupManager
import com.intellij.notification.NotificationType
import com.intellij.openapi.actionSystem.ActionUpdateThread
import com.intellij.openapi.actionSystem.AnAction
import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.progress.ProgressIndicator
import com.intellij.openapi.progress.ProgressManager
import com.intellij.openapi.progress.Task
import com.intellij.openapi.project.Project
import java.io.File

class PushTranslationsAction : AnAction() {

    private val scanner = StringsXmlScanner()
    private val runner = CLIRunner()

    // Run update() on a background thread to avoid spawning processes on the EDT
    override fun getActionUpdateThread(): ActionUpdateThread = ActionUpdateThread.BGT

    override fun update(e: AnActionEvent) {
        e.presentation.text = I18nAgentBundle.message("action.push.text")
        e.presentation.description = I18nAgentBundle.message("action.push.description")
        e.presentation.isEnabled = e.project != null
            && runner.findCLIPath() != null
            && runner.readApiKey() != null
    }

    override fun actionPerformed(e: AnActionEvent) {
        val project = e.project ?: return
        val projectRoot = File(project.basePath ?: return)

        val scanResult = scanner.scan(projectRoot)
        if (scanResult.existingLocales.isEmpty()) {
            notify(project, I18nAgentBundle.message("notification.push.noFile"), NotificationType.WARNING)
            return
        }

        ProgressManager.getInstance().run(object : Task.Backgroundable(project, "Uploading translations…", true) {
            override fun run(indicator: ProgressIndicator) {
                indicator.isIndeterminate = true
                var uploaded = 0
                var lastError: String? = null

                for (locale in scanResult.existingLocales) {
                    val translationFile = findTranslationFile(projectRoot, locale) ?: continue
                    try {
                        runner.runUpload(
                            filePath = translationFile.absolutePath,
                            sourceLanguage = "en",
                            targetLanguage = locale,
                            namespace = project.name
                        )
                        uploaded++
                    } catch (ex: Exception) {
                        lastError = ex.message
                    }
                }

                if (uploaded == 0 && lastError != null) {
                    notify(project,
                        I18nAgentBundle.message("notification.push.error", lastError!!),
                        NotificationType.ERROR)
                } else {
                    notify(project,
                        I18nAgentBundle.message("notification.push.success", uploaded),
                        NotificationType.INFORMATION)
                }
            }
        })
    }

    private fun findTranslationFile(root: File, locale: String): File? =
        root.walkTopDown()
            .firstOrNull { it.isFile && it.name == "strings.xml" && it.parentFile?.name == "values-$locale" }

    private fun notify(project: Project, message: String, type: NotificationType) {
        NotificationGroupManager.getInstance()
            .getNotificationGroup("i18n Agent")
            .createNotification(message, type)
            .notify(project)
    }
}
