package ai.i18nagent.plugin

import ai.i18nagent.plugin.services.CLIRunner
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test

class CLIRunnerTest {

    private val runner = CLIRunner()

    @Test
    fun `parseTranslateResult parses valid JSON`() {
        val json = """{"jobId":"abc123","outputDir":"/tmp/out","filesWritten":["/tmp/out/fr/strings.xml"]}"""
        val result = runner.parseTranslateResult(json)
        assertEquals("abc123", result.jobId)
        assertEquals("/tmp/out", result.outputDir)
        assertEquals(listOf("/tmp/out/fr/strings.xml"), result.filesWritten)
    }

    @Test
    fun `parseTranslateResult throws on error field`() {
        val json = """{"error":"Invalid API key"}"""
        assertThrows(IllegalStateException::class.java) { runner.parseTranslateResult(json) }
    }

    @Test
    fun `parseTranslateResult handles missing filesWritten`() {
        val json = """{"jobId":"abc123"}"""
        val result = runner.parseTranslateResult(json)
        assertEquals(emptyList<String>(), result.filesWritten)
    }

    @Test
    fun `parseUploadResult parses valid JSON`() {
        val json = """{"pairsStored":10,"pairsUpdated":3}"""
        val result = runner.parseUploadResult(json)
        assertEquals(10, result.pairsStored)
        assertEquals(3, result.pairsUpdated)
    }

    @Test
    fun `parseUploadResult throws on error field`() {
        val json = """{"error":"Not found"}"""
        assertThrows(IllegalStateException::class.java) { runner.parseUploadResult(json) }
    }

    @Test
    fun `parseUploadResult defaults to zero on missing fields`() {
        val json = """{}"""
        val result = runner.parseUploadResult(json)
        assertEquals(0, result.pairsStored)
        assertEquals(0, result.pairsUpdated)
    }

    @Test
    fun `findCLIPath returns null when CLI not installed`() {
        val runner2 = CLIRunner(overrideWhichPath = "/nonexistent/which")
        assertNull(runner2.findCLIPath())
    }
}
