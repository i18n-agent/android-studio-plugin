package ai.i18nagent.plugin.services

import ai.i18nagent.plugin.I18nAgentBundle
import ai.i18nagent.plugin.settings.I18nAgentSettings
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.io.File

data class TranslateResult(
    val jobId: String,
    val outputDir: String?,
    val filesWritten: List<String>
)

data class UploadResult(
    val pairsStored: Int,
    val pairsUpdated: Int
)

// Gson is bundled with IntelliJ Platform — do NOT add to build.gradle.kts
class CLIRunner(private val overrideWhichPath: String? = null) {

    private val gson = Gson()

    fun findCLIPath(): String? {
        // 1. User-configured path in settings
        try {
            val settings = I18nAgentSettings.getInstance()
            if (settings.cliPath.isNotBlank()) {
                val f = File(settings.cliPath)
                if (f.canExecute()) return settings.cliPath
            }
        } catch (_: Exception) {
            // Running outside IntelliJ (unit tests) — skip service lookup
        }

        // 2. which i18nagent
        val whichPath = overrideWhichPath ?: "/usr/bin/which"
        runSync(whichPath, listOf("i18nagent"))?.trim()?.takeIf { it.isNotEmpty() }?.let { return it }

        // 3. Well-known paths
        val candidates = listOf(
            "/usr/local/bin/i18nagent",
            "/opt/homebrew/bin/i18nagent",
            "${System.getProperty("user.home")}/.npm/bin/i18nagent"
        )
        return candidates.firstOrNull { File(it).canExecute() }
    }

    fun readApiKey(): String? {
        val configPath = "${System.getProperty("user.home")}/.config/i18nagent/config.json"
        val file = File(configPath)
        if (!file.exists()) return null
        return try {
            val type = object : TypeToken<Map<String, Any>>() {}.type
            val map: Map<String, Any> = gson.fromJson(file.readText(), type)
            map["apiKey"] as? String
        } catch (_: Exception) {
            null
        }
    }

    fun runTranslate(
        filePath: String,
        languages: List<String>,
        namespace: String,
        outputDir: String
    ): TranslateResult {
        val cli = findCLIPath() ?: throw IllegalStateException(I18nAgentBundle.message("cli.notFound"))
        val args = listOf(
            "translate", filePath,
            "--lang", languages.joinToString(","),
            "--namespace", namespace,
            "--output", outputDir,
            "--json"
        )
        return parseTranslateResult(runCommand(cli, args))
    }

    fun runUpload(
        filePath: String,
        sourceLanguage: String,
        targetLanguage: String,
        namespace: String
    ): UploadResult {
        val cli = findCLIPath() ?: throw IllegalStateException(I18nAgentBundle.message("cli.notFound"))
        val args = listOf(
            "upload", filePath,
            "--source", sourceLanguage,
            "--target", targetLanguage,
            "--namespace", namespace,
            "--json"
        )
        return parseUploadResult(runCommand(cli, args))
    }

    fun parseTranslateResult(json: String): TranslateResult {
        val type = object : TypeToken<Map<String, Any>>() {}.type
        val map: Map<String, Any> = gson.fromJson(json, type)
        if (map.containsKey("error")) throw IllegalStateException(map["error"] as String)
        val jobId = map["jobId"] as? String ?: throw IllegalStateException("Missing jobId in CLI response")
        val outputDir = map["outputDir"] as? String
        @Suppress("UNCHECKED_CAST")
        val filesWritten = (map["filesWritten"] as? List<String>) ?: emptyList()
        return TranslateResult(jobId, outputDir, filesWritten)
    }

    fun parseUploadResult(json: String): UploadResult {
        val type = object : TypeToken<Map<String, Any>>() {}.type
        val map: Map<String, Any> = gson.fromJson(json, type)
        if (map.containsKey("error")) throw IllegalStateException(map["error"] as String)
        val stored = (map["pairsStored"] as? Double)?.toInt() ?: 0
        val updated = (map["pairsUpdated"] as? Double)?.toInt() ?: 0
        return UploadResult(stored, updated)
    }

    private fun runCommand(executable: String, args: List<String>): String {
        val process = ProcessBuilder(listOf(executable) + args)
            .redirectErrorStream(true)
            .start()
        val output = process.inputStream.bufferedReader().readText()
        val exitCode = process.waitFor()
        if (exitCode != 0) throw IllegalStateException(output.trim())
        return output
    }

    private fun runSync(executable: String, args: List<String>): String? = try {
        val process = ProcessBuilder(listOf(executable) + args).start()
        process.inputStream.bufferedReader().readText().also { process.waitFor() }
    } catch (_: Exception) {
        null
    }
}
