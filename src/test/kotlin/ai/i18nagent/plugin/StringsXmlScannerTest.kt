package ai.i18nagent.plugin

import ai.i18nagent.plugin.services.StringsXmlScanner
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.io.File

class StringsXmlScannerTest {

    private val scanner = StringsXmlScanner()

    @Test
    fun `findSourceFile finds res_values_strings xml`(@TempDir root: File) {
        val valuesDir = File(root, "app/src/main/res/values").also { it.mkdirs() }
        val stringsFile = File(valuesDir, "strings.xml").also { it.createNewFile() }

        val result = scanner.findSourceFile(root)
        assertEquals(stringsFile.absolutePath, result?.absolutePath)
    }

    @Test
    fun `findSourceFile returns null when no strings xml exists`(@TempDir root: File) {
        assertNull(scanner.findSourceFile(root))
    }

    @Test
    fun `findSourceFile ignores strings xml in values-XX dirs`(@TempDir root: File) {
        val frDir = File(root, "res/values-fr").also { it.mkdirs() }
        File(frDir, "strings.xml").createNewFile()

        assertNull(scanner.findSourceFile(root))
    }

    @Test
    fun `findExistingLocales finds values-XX directories with strings xml`(@TempDir root: File) {
        File(root, "res/values-fr").also { it.mkdirs() }.let {
            File(it, "strings.xml").createNewFile()
        }
        File(root, "res/values-de").also { it.mkdirs() }.let {
            File(it, "strings.xml").createNewFile()
        }

        val locales = scanner.findExistingLocales(root)
        assertEquals(listOf("de", "fr"), locales)
    }

    @Test
    fun `findExistingLocales skips values-XX dirs without strings xml`(@TempDir root: File) {
        File(root, "res/values-es").also { it.mkdirs() }
        // no strings.xml inside

        assertTrue(scanner.findExistingLocales(root).isEmpty())
    }

    @Test
    fun `scan returns combined result`(@TempDir root: File) {
        val valuesDir = File(root, "res/values").also { it.mkdirs() }
        File(valuesDir, "strings.xml").createNewFile()
        File(root, "res/values-ja").also { it.mkdirs() }.let {
            File(it, "strings.xml").createNewFile()
        }

        val result = scanner.scan(root)
        assertNotNull(result.sourceFile)
        assertEquals(listOf("ja"), result.existingLocales)
    }
}
