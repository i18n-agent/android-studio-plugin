package ai.i18nagent.plugin.services

import java.io.File

data class ScanResult(
    val sourceFile: File?,
    val existingLocales: List<String>
)

class StringsXmlScanner {

    fun scan(projectRoot: File): ScanResult = ScanResult(
        sourceFile = findSourceFile(projectRoot),
        existingLocales = findExistingLocales(projectRoot)
    )

    fun findSourceFile(projectRoot: File): File? =
        projectRoot.walkTopDown()
            .filter { it.isFile && it.name == "strings.xml" && it.parentFile?.name == "values" }
            .firstOrNull()

    fun findExistingLocales(projectRoot: File): List<String> =
        projectRoot.walkTopDown()
            .filter { it.isDirectory && it.name.startsWith("values-") }
            .mapNotNull { dir ->
                val locale = dir.name.removePrefix("values-")
                if (File(dir, "strings.xml").exists()) locale else null
            }
            .distinct()
            .sorted()
            .toList()
}
