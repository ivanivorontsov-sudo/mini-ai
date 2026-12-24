package com.example.llama

/**
 * Reference implementations of the Gemma chat formats, used by unit tests.
 *
 * At runtime the app does not format prompts itself: libai-chat (ai_chat.cpp) calls
 * llama.cpp common_chat_format_single().
 *
 * Gemma 3: the GGUF template contains "<start_of_turn>", which llama.cpp's legacy formatter
 * maps to LLM_CHAT_TEMPLATE_GEMMA (src/llama-chat.cpp). Gemma has no system role, so the system
 * prompt is merged into the first user message. Generation stops at <end_of_turn>, the EOS token
 * of Gemma 3 IT GGUF files (eos_token_id = 106).
 *
 * Gemma 4: the GGUF template uses "<|turn>" / "<turn|>", which the legacy formatter does not know,
 * so ai_chat.cpp formats Gemma 4 with the Jinja path (use_jinja = true). Gemma 4 has a system turn.
 * Generation stops at <turn|> (token 106, EOG in llama.cpp; EOS of the unsloth files) or <eos>.
 */
object GemmaChatFormat {
    const val END_OF_TURN = "<end_of_turn>"
    const val GEMMA4_TURN_END = "<turn|>"

    data class Msg(val role: String, val content: String)

    fun format(messages: List<Msg>, addGenerationPrompt: Boolean = true): String {
        val sb = StringBuilder()
        var system = ""
        for (m in messages) {
            if (m.role == "system") {
                system += m.content.trim()
                continue
            }
            val role = if (m.role == "assistant") "model" else m.role
            sb.append("<start_of_turn>").append(role).append('\n')
            if (system.isNotEmpty() && role != "model") {
                sb.append(system).append("\n\n")
                system = ""
            }
            sb.append(m.content.trim()).append(END_OF_TURN).append('\n')
        }
        if (addGenerationPrompt) sb.append("<start_of_turn>model\n")
        return sb.toString()
    }

    /** Single-turn prompt as the app sends it: system prompt + one user message. */
    fun singleTurn(system: String?, user: String): String {
        val msgs = mutableListOf<Msg>()
        if (!system.isNullOrEmpty()) msgs.add(Msg("system", system))
        msgs.add(Msg("user", user))
        return format(msgs, true)
    }

    /** Gemma 4 without the leading <bos> (the tokenizer adds BOS itself). */
    fun formatGemma4(messages: List<Msg>, addGenerationPrompt: Boolean = true): String {
        val sb = StringBuilder()
        for (m in messages) {
            val role = if (m.role == "assistant") "model" else m.role
            sb.append("<|turn>").append(role).append('\n').append(m.content.trim()).append(GEMMA4_TURN_END).append('\n')
        }
        if (addGenerationPrompt) sb.append("<|turn>model\n")
        return sb.toString()
    }

    fun singleTurnGemma4(system: String?, user: String): String {
        val msgs = mutableListOf<Msg>()
        if (!system.isNullOrEmpty()) msgs.add(Msg("system", system))
        msgs.add(Msg("user", user))
        return formatGemma4(msgs, true)
    }
}
