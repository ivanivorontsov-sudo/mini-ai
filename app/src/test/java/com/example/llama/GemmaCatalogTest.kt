package com.example.llama

import org.junit.Assert.*
import org.junit.Test

class GemmaCatalogTest {
    private val gemma = Models.list.filter { it.id.startsWith("gemma") }

    @Test fun catalogContainsGemma() {
        assertEquals(listOf("gemma3_1b", "gemma4_e2b", "gemma4_e4b"), gemma.map { it.id })
        for (m in gemma) {
            assertTrue(m.title.contains("Gemma"))
            assertTrue(m.note.contains("ОЗУ"))
            assertTrue(m.note.contains(if (m.id.startsWith("gemma4")) "Apache 2.0" else "Gemma Terms of Use"))
            assertTrue(m.ramGb >= 3)
        }
    }

    @Test fun gemmaUrlsSizesAndHashes() {
        val g1 = Models.byId("gemma3_1b")!!
        assertEquals("https://huggingface.co/unsloth/gemma-3-1b-it-GGUF/resolve/main/gemma-3-1b-it-Q4_K_M.gguf", g1.url)
        assertEquals("gemma-3-1b-it-Q4_K_M.gguf", g1.fileName)
        assertEquals(806058272L, g1.size)
        assertEquals("8270790f3ab69fdfe860b7b64008d9a19986d8df7e407bb018184caa08798ebd", g1.sha256)

        val e2 = Models.byId("gemma4_e2b")!!
        assertEquals("https://huggingface.co/unsloth/gemma-4-E2B-it-GGUF/resolve/main/gemma-4-E2B-it-Q4_K_M.gguf", e2.url)
        assertEquals("gemma-4-E2B-it-Q4_K_M.gguf", e2.fileName)
        assertEquals(3106738272L, e2.size)
        assertEquals("740185b21d22ceb83a11c3aa62ad5842ef32c70f6096d756bbee85a1e4ec34b8", e2.sha256)

        val e4 = Models.byId("gemma4_e4b")!!
        assertEquals("https://huggingface.co/unsloth/gemma-4-E4B-it-GGUF/resolve/main/gemma-4-E4B-it-Q4_K_M.gguf", e4.url)
        assertEquals("gemma-4-E4B-it-Q4_K_M.gguf", e4.fileName)
        assertEquals(4977171584L, e4.size)
        assertEquals("85a896a047553e842f25297ee5b031d64ff30147d9c4af17b1e4b394cd1fab87", e4.sha256)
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

    @Test fun gemma4SingleTurnWithSystem() {
        assertEquals(
            "<|turn>system\nТы — помощник.<turn|>\n<|turn>user\nПривет<turn|>\n<|turn>model\n",
            GemmaChatFormat.singleTurnGemma4("Ты — помощник.", "Привет")
        )
    }

    @Test fun gemma4MultiTurn() {
        val out = GemmaChatFormat.formatGemma4(listOf(
            GemmaChatFormat.Msg("system", "Система"),
            GemmaChatFormat.Msg("user", "Раз"),
            GemmaChatFormat.Msg("assistant", "Один"),
            GemmaChatFormat.Msg("user", "Два"),
        ))
        assertEquals(
            "<|turn>system\nСистема<turn|>\n" +
            "<|turn>user\nРаз<turn|>\n" +
            "<|turn>model\nОдин<turn|>\n" +
            "<|turn>user\nДва<turn|>\n" +
            "<|turn>model\n",
            out
        )
        assertEquals("<turn|>", GemmaChatFormat.GEMMA4_TURN_END)
    }
}
