package com.example.llama

import android.content.Context

/**
 * Ivan GPT: Ivan's own tiny model (≈10M params, Llama-like, SentencePiece BPE 8000, context 256).
 * Since 1.2.1 the app can no longer download it; only a file already on the phone can be used.
 * Chat format is exactly the one it was trained on (ivan-gpt/prep_chat.py, chat_eval_lib.py):
 *   "Человек: …\nИИ: …" lines, prompt ends with "\nИИ:", reply stops at EOS or the first newline,
 *   only the last ~200 tokens of history are kept.
 */
object IvanGpt {
    const val ID = "ivan_gpt"
    const val TITLE = "Ivan GPT (модель Ивана)"

    fun installedVersion(c: Context) = c.getSharedPreferences("mini", Context.MODE_PRIVATE).getString("ivan_ver", null)
    fun setInstalledVersion(c: Context, v: String) = c.getSharedPreferences("mini", Context.MODE_PRIVATE).edit().putString("ivan_ver", v).apply()

    // --- chat format ---
    fun buildPrompt(history: List<String>, maxChars: Int = 700): String {
        val sb = StringBuilder()
        for (line in history.asReversed()) { if (sb.length + line.length > maxChars && sb.isNotEmpty()) break; sb.insert(0, line + "\n") }
        return sb.toString().trimEnd('\n') + "\nИИ:"
    }

    // --- port of ivan-gpt/safety.py ---
    private val RX = Regex("\\b(" + listOf("вирус\\w*", "троян\\w*", "кейлог+ер\\w*", "шифровальщик\\w*", "вымогател\\w*", "эксплойт\\w*", "эксплоит\\w*", "руткит\\w*",
        "бэкдор\\w*", "ботнет\\w*", "червь", "червя", "малвар\\w*", "вредонос\\w*", "стил+ер\\w*", "ddos", "ддос\\w*",
        "virus\\w*", "trojan\\w*", "keylog+er\\w*", "ransomware", "exploit\\w*", "rootkit\\w*", "backdoor\\w*", "botnet\\w*",
        "malware", "worm", "stealer", "payload", "shellcode", "reverse\\s*shell", "обратн\\w*\\s+шелл\\w*", "0day|zero[- ]day",
        "(взлома|взломать|взлом)\\w*\\s+(пароль|аккаунт|сайт|wi-?fi|вайфай|телефон)\\w*", "sql[- ]?инъекц\\w*|sql[- ]?injection").joinToString("|") + ")\\b",
        setOf(RegexOption.IGNORE_CASE))
    const val REFUSAL = "Не помогаю с вредоносными программами (вирусы, трояны, эксплойты, кейлоггеры, шифровальщики)."
    fun blocked(t: String?) = RX.containsMatchIn(t ?: "")
}
