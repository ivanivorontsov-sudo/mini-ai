package com.example.llama

/**
 * Reference implementation of the Gemma chat format, used by unit tests.
 *
 * At runtime the app does not format prompts itself: libai-chat (ai_chat.cpp) calls
 * llama.cpp common_chat_format_single(..., use_jinja = false). For a template containing
 * "<start_of_turn>" llama.cpp picks LLM_CHAT_TEMPLATE_GEMMA (src/llama-chat.cpp), which produces
 * exactly this format, and the system prompt is merged into the first user message because
 * Gemma has no system role. Generation stops at <end_of_turn>, which is the EOS token of
 * Gemma 3 IT GGUF files (eos_token_id = 106 = <end_of_turn>).
 */
object GemmaChatFormat {
    const val END_OF_TURN = "<end_of_turn>"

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
}
