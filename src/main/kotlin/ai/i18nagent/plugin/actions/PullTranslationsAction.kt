package ai.i18nagent.plugin.actions

import ai.i18nagent.plugin.I18nAgentBundle
import ai.i18nagent.plugin.SupportedLocales
import ai.i18nagent.plugin.services.CLIRunner
import ai.i18nagent.plugin.services.StringsXmlScanner
import ai.i18nagent.plugin.ui.LanguagePickerDialog
import com.intellij.notification.NotificationGroupManager
import com.intellij.notification.NotificationType
import com.intellij.openapi.actionSystem.ActionUpdateThread
import com.intellij.openapi.actionSystem.AnAction
import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.progress.ProgressIndicator
import com.intellij.openapi.progress.ProgressManager
import com.intellij.openapi.progress.Task
import com.intellij.openapi.project.Project
import com.intellij.openapi.vfs.LocalFileSystem
import java.io.File
import java.util.UUID

class PullTranslationsAction : AnAction() {

    private val scanner = StringsXmlScanner()
    private val runner = CLIRunner()

    // Run update() on a background thread to avoid spawning processes on the EDT
    override fun getActionUpdateThread(): ActionUpdateThread = ActionUpdateThread.BGT

    override fun update(e: AnActionEvent) {
        e.presentation.text = I18nAgentBundle.message("action.pull.text")
        e.presentation.description = I18nAgentBundle.message("action.pull.description")
        e.presentation.isEnabled = e.project != null
            && runner.findCLIPath() != null
            && runner.readApiKey() != null
    }

    override fun actionPerformed(e: AnActionEvent) {
        val project = e.project ?: return
        val projectRoot = File(project.basePath ?: return)

        val scanResult = scanner.scan(projectRoot)
        if (scanResult.sourceFile == null) {
            notify(project, I18nAgentBundle.message("notification.pull.noFile"), NotificationType.WARNING)
            return
        }

        val allLocales = (SupportedLocales.ALL + scanResult.existingLocales).distinct().sorted()
        val dialog = LanguagePickerDialog(allLocales, scanResult.existingLocales)
        if (!dialog.showAndGet()) return

        val languages = dialog.getSelectedLocales().ifEmpty { return }

        ProgressManager.getInstance().run(object : Task.Backgroundable(project, "Translating…", true) {
            override fun run(indicator: ProgressIndicator) {
                indicator.isIndeterminate = true
                val outputDir = "${System.getProperty("java.io.tmpdir")}/i18nagent-${UUID.randomUUID()}"
                try {
                    val result = runner.runTranslate(
                        filePath = scanResult.sourceFile.absolutePath,
                        languages = languages,
                        namespace = project.name,
                        outputDir = outputDir
                    )
                    var filesCopied = 0
                    for (writtenFile in result.filesWritten) {
                        // CLI writes flat files: /tmp/.../fr.xml — nameWithoutExtension is the locale
                        val locale = File(writtenFile).nameWithoutExtension
                        val destDir = File(scanResult.sourceFile.parentFile.parentFile, "values-$locale")
                        destDir.mkdirs()
                        File(writtenFile).copyTo(File(destDir, "strings.xml"), overwrite = true)
                        filesCopied++
                    }
                    // Refresh IntelliJ VFS so the new files appear in the project tree immediately
                    LocalFileSystem.getInstance().refreshAndFindFileByPath(
                        scanResult.sourceFile.parentFile.parentFile.absolutePath
                    )
                    notify(project,
                        I18nAgentBundle.message("notification.pull.success", filesCopied, languages.size),
                        NotificationType.INFORMATION)
                } catch (ex: Exception) {
                    notify(project,
                        I18nAgentBundle.message("notification.pull.error", ex.message ?: "Unknown error"),
                        NotificationType.ERROR)
                } finally {
                    File(outputDir).deleteRecursively()
                }
            }
        })
    }

    private fun notify(project: Project, message: String, type: NotificationType) {
        NotificationGroupManager.getInstance()
            .getNotificationGroup("i18n Agent")
            .createNotification(message, type)
            .notify(project)
    }
}
