package com.example.llama

import org.junit.Assert.*
import org.junit.Test
import java.io.File

class NoIvanDownloadTest {
    private fun source(name: String): String {
        val candidates = listOf(
            File("src/main/java/com/example/llama/$name"),
            File("app/src/main/java/com/example/llama/$name"),
        )
        return candidates.first { it.exists() }.readText()
    }

    @Test fun catalogHasNoIvanModels() {
        for (m in Models.list) {
            assertFalse(m.id, m.id.contains("ivan", true))
            assertFalse(m.id, m.title.contains("ivan", true) || m.title.contains("иван", true))
            assertFalse(m.id, m.fileName.contains("ivan", true))
            assertFalse(m.id, m.url.contains("ivan", true))
            assertFalse(m.id, m.githubAuth)
        }
        assertNull(Models.byId("ivan_gpt"))
    }

    @Test fun thirdPartyModelsStay() {
        for (id in listOf("qwen7b", "qwen3_4b", "gemma3_1b", "gemma4_e2b", "gemma4_e4b", "qwen1_5b", "qwen05b"))
            assertNotNull(id, Models.byId(id))
        assertEquals(7, Models.list.size)
    }

    @Test fun downloadScreenHasNoIvanDownloadOrTokenEntry() {
        val src = source("MainActivity.kt")
        assertFalse(src.contains("ivanAction"))
        assertFalse(src.contains("askToken"))
        assertFalse(src.contains("resolveLatest"))
        assertFalse(src.contains("GitHub-токен для Ivan GPT"))
        assertFalse(src.contains("IvanGpt.resolveLatest"))
        // local file choice is still there
        assertTrue(src.contains("Файл с телефона"))
    }

    @Test fun ivanDownloadResolverRemoved() {
        val src = source("IvanGpt.kt")
        assertFalse(src.contains("resolveLatest"))
        assertFalse(src.contains("api.github.com"))
    }
}
