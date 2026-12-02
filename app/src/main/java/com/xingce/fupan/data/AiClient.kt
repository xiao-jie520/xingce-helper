package com.xingce.fupan.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

data class RecognizedSection(
    val name: String,
    val total: Int,
    val correct: Int,
    val seconds: Int? = null
)

data class RecognizedExam(
    val paperName: String?,
    val category: String?,
    val dateText: String?,
    val durationMinutes: Int?,
    val sections: List<RecognizedSection>
)

/**
 * OpenAI 兼容的视觉识别客户端：POST {base}/chat/completions，图片走 image_url 的 base64。
 * 适配 DeepSeek / 智谱 GLM-4V / 通义 Qwen-VL / Moonshot / OpenAI 等。
 */
object AiClient {

    private const val RECOGNIZE_PROMPT = """
你是考试成绩识别助手。请仔细识别这张考试或练习报告的截图，提取所有模块的题数与答对数，只输出 JSON，不要输出任何其他文字。

JSON 格式：
{
  "paperName": "截图页面标题或试卷名称（例如「图书练习报告」）；没有则为空字符串",
  "category": "国考/省考/事业单位/其他；无法判断则为空字符串",
  "date": "YYYY-MM-DD；没有则为空字符串",
  "durationMinutes": 总用时的分钟数（整数），没有则 null,
  "sections": [
    {"name": "模块原文名", "total": 总题数, "correct": 答对数, "seconds": 该模块用时秒数，没有则 null}
  ]
}

注意：
1. 模块名用截图里的原文，例如「数量关系」「言语理解与表达」「政治理论」
2. 如果截图给的是答错数或正确率，请自行换算成答对数（答对 = 总题数 - 答错数；只有正确率时按四舍五入反推）
3. total 和 correct 必须是整数
4. 不要把「答题卡」「错题解析」这类非模块信息放进 sections
5. 有多个考试/练习时只识别最主要的一组
"""

    fun endpoint(base: String, path: String): String =
        base.trim().trimEnd('/') + "/" + path

    suspend fun listModels(provider: AiProvider): Result<List<String>> =
        withContext(Dispatchers.IO) {
            runCatching {
                val body = request(provider, endpoint(provider.baseUrl, "models"), method = "GET")
                val arr = JSONObject(body).getJSONArray("data")
                buildList {
                    for (i in 0 until arr.length()) {
                        val id = arr.getJSONObject(i).optString("id")
                        if (id.isNotBlank()) add(id)
                    }
                }.sorted()
            }
        }

    suspend fun testChat(provider: AiProvider): Result<String> =
        withContext(Dispatchers.IO) {
            runCatching {
                val payload = JSONObject().apply {
                    put("model", provider.model)
                    put("max_tokens", 200)
                    put("messages", JSONArray().put(
                        JSONObject().put("role", "user").put("content", "收到请回复：OK")
                    ))
                }
                val body = request(provider, endpoint(provider.baseUrl, "chat/completions"), payload.toString())
                JSONObject(body)
                    .getJSONArray("choices")
                    .getJSONObject(0)
                    .getJSONObject("message")
                    .optString("content")
                    .trim()
                    .ifBlank { "OK" }
            }
        }

    suspend fun recognize(
        provider: AiProvider,
        imageBase64: String,
        mimeType: String = "image/jpeg"
    ): Result<RecognizedExam> =
        withContext(Dispatchers.IO) {
            runCatching {
                val payload = JSONObject().apply {
                    put("model", provider.model)
                    put("temperature", 0.1)
                    // 不限制 max_tokens：推理型模型的思考过程也会占用额度
                    put("messages", JSONArray().put(JSONObject().apply {
                        put("role", "user")
                        put("content", JSONArray().apply {
                            put(JSONObject().put("type", "text").put("text", RECOGNIZE_PROMPT))
                            put(JSONObject().put("type", "image_url").put(
                                "image_url",
                                JSONObject().put("url", "data:$mimeType;base64,$imageBase64")
                            ))
                        })
                    }))
                }
                val body = request(provider, endpoint(provider.baseUrl, "chat/completions"), payload.toString())
                val content = JSONObject(body)
                    .getJSONArray("choices")
                    .getJSONObject(0)
                    .getJSONObject("message")
                    .optString("content")
                parseExam(content)
            }
        }

    private fun request(provider: AiProvider, url: String, body: String? = null, method: String = "POST"): String {
        val conn = URL(url).openConnection() as HttpURLConnection
        conn.requestMethod = method
        conn.connectTimeout = 20_000
        conn.readTimeout = 180_000
        conn.setRequestProperty("Authorization", "Bearer ${provider.apiKey}")
        conn.setRequestProperty("Accept", "application/json")
        if (body != null) {
            conn.doOutput = true
            conn.setRequestProperty("Content-Type", "application/json")
            conn.outputStream.use { it.write(body.toByteArray(Charsets.UTF_8)) }
        }
        val code = conn.responseCode
        val text = (if (code in 200..299) conn.inputStream else conn.errorStream)
            ?.bufferedReader()?.use { it.readText() }.orEmpty()
        if (code !in 200..299) error("HTTP $code：${text.take(300)}")
        return text
    }

    /** 从模型回复里抠出 JSON（容忍 ```json 包裹、前后废话、全角引号） */
    fun parseExam(raw: String): RecognizedExam {
        val json = extractJson(raw) ?: error("模型没有返回可解析的 JSON")
        val sections = ArrayList<RecognizedSection>()
        val arr = json.optJSONArray("sections") ?: JSONArray()
        for (i in 0 until arr.length()) {
            val o = arr.optJSONObject(i) ?: continue
            val name = o.optString("name").trim()
            val total = o.optInt("total", -1)
            val correct = o.optInt("correct", -1)
            if (name.isNotBlank() && total > 0 && correct >= 0) {
                sections += RecognizedSection(
                    name = name,
                    total = total,
                    correct = correct.coerceAtMost(total),
                    seconds = if (o.has("seconds") && !o.isNull("seconds")) o.optInt("seconds", -1).takeIf { it > 0 } else null
                )
            }
        }
        if (sections.isEmpty()) error("没有识别到任何板块的题数")

        val secondsSum = sections.mapNotNull { it.seconds }.sum()
        val duration = when {
            json.has("durationMinutes") && !json.isNull("durationMinutes") ->
                json.optInt("durationMinutes", -1).takeIf { it > 0 }
            secondsSum > 0 -> (secondsSum + 59) / 60
            else -> null
        }

        return RecognizedExam(
            paperName = json.optString("paperName").trim().ifBlank { null },
            category = json.optString("category").trim().ifBlank { null },
            dateText = json.optString("date").trim().ifBlank { null },
            durationMinutes = duration,
            sections = sections
        )
    }

    private fun extractJson(raw: String): JSONObject? {
        val cleaned = raw.replace('“', '"').replace('”', '"').replace('，', ',').replace('：', ':')
        val fenced = Regex("```(?:json)?\\s*([\\s\\S]*?)```", RegexOption.IGNORE_CASE).find(cleaned)
        val candidates = listOfNotNull(
            fenced?.groupValues?.getOrNull(1),
            cleaned.substringAfter('{', missingDelimiterValue = "").let { if (it.isEmpty()) null else "{$it" },
            cleaned
        )
        for (c in candidates) {
            val start = c.indexOf('{')
            val end = c.lastIndexOf('}')
            if (start >= 0 && end > start) {
                try {
                    return JSONObject(c.substring(start, end + 1))
                } catch (_: Exception) {
                    // 尝试下一个候选
                }
            }
        }
        return null
    }
}
