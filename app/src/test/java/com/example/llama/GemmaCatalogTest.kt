package com.example.llama

import org.junit.Assert.*
import org.junit.Test

class GemmaCatalogTest {
    private val gemma = Models.list.filter { it.id.startsWith("gemma") }

    @Test fun catalogContainsGemma() {
        assertEquals(listOf("gemma3_1b", "gemma3_4b"), gemma.map { it.id })
        for (m in gemma) {
            assertTrue(m.title.contains("Gemma"))
            assertTrue(m.note.contains("ОЗУ"))
            assertTrue(m.note.contains("Gemma Terms of Use"))
            assertTrue(m.ramGb >= 3)
        }
    }

    @Test fun gemmaUrlsSizesAndHashes() {
        val g1 = Models.byId("gemma3_1b")!!
        assertEquals("https://huggingface.co/unsloth/gemma-3-1b-it-GGUF/resolve/main/gemma-3-1b-it-Q4_K_M.gguf", g1.url)
        assertEquals("gemma-3-1b-it-Q4_K_M.gguf", g1.fileName)
        assertEquals(806058272L, g1.size)
        assertEquals("8270790f3ab69fdfe860b7b64008d9a19986d8df7e407bb018184caa08798ebd", g1.sha256)

        val g4 = Models.byId("gemma3_4b")!!
        assertEquals("https://huggingface.co/unsloth/gemma-3-4b-it-GGUF/resolve/main/gemma-3-4b-it-Q4_K_M.gguf", g4.url)
        assertEquals("gemma-3-4b-it-Q4_K_M.gguf", g4.fileName)
        assertEquals(2489894016L, g4.size)
        assertEquals("04a43a22e8d2003deda5acc262f68ec1005fa76c735a9962a8c77042a74a7d19", g4.sha256)
    }

    @Test fun catalogIsConsistent() {
        val ids = Models.list.map { it.id }
        assertEquals(ids.size, ids.toSet().size)
        val names = Models.list.map { it.fileName }
        assertEquals(names.size, names.toSet().size)
        for (m in Models.list) {
            assertTrue(m.id, m.url.startsWith("https://"))
            assertTrue(m.id, m.url.endsWith("/" + m.fileName))
            assertTrue(m.id, m.fileName.endsWith(".gguf"))
            assertTrue(m.id, m.size > 0)
            assertTrue(m.id, m.sha256.matches(Regex("[0-9a-f]{64}")))
            assertFalse(m.id, m.githubAuth)
        }
        // earlier models are still there
        for (id in listOf("qwen7b", "qwen3_4b", "qwen1_5b", "qwen05b")) assertNotNull(id, Models.byId(id))
    }

    @Test fun gemmaSingleTurnWithSystem() {
        assertEquals(
            "<start_of_turn>user\nТы — помощник.\n\nПривет<end_of_turn>\n<start_of_turn>model\n",
            GemmaChatFormat.singleTurn("Ты — помощник.", "Привет")
        )
    }

    @Test fun gemmaSingleTurnWithoutSystem() {
        assertEquals(
            "<start_of_turn>user\nПривет<end_of_turn>\n<start_of_turn>model\n",
            GemmaChatFormat.singleTurn(null, "Привет")
        )
    }

    @Test fun gemmaMultiTurnSystemOnlyInFirstUserMessage() {
        val out = GemmaChatFormat.format(listOf(
            GemmaChatFormat.Msg("system", "Система"),
            GemmaChatFormat.Msg("user", "Раз"),
            GemmaChatFormat.Msg("assistant", "Один"),
            GemmaChatFormat.Msg("user", "Два"),
        ))
        assertEquals(
            "<start_of_turn>user\nСистема\n\nРаз<end_of_turn>\n" +
            "<start_of_turn>model\nОдин<end_of_turn>\n" +
            "<start_of_turn>user\nДва<end_of_turn>\n" +
            "<start_of_turn>model\n",
            out
        )
        assertEquals("<end_of_turn>", GemmaChatFormat.END_OF_TURN)
        assertFalse(out.contains("<start_of_turn>system"))
    }
}
