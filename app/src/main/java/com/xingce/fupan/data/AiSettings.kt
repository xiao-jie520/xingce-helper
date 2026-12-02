package com.xingce.fupan.data

import android.content.Context

/**
 * 供应商预设：选中后自动填 Base URL，并给出该家常用的视觉模型。
 */
data class ProviderPreset(
    val id: String,
    val label: String,
    val baseUrl: String,
    val models: List<String>
)

object ProviderPresets {
    val all = listOf(
        ProviderPreset(
            "deepseek", "DeepSeek", "https://api.deepseek.com",
            listOf("deepseek-flash", "deepseek-v4-pro")
        ),
        ProviderPreset(
            "zhipu", "智谱 GLM", "https://open.bigmodel.cn/api/paas/v4",
            listOf("glm-4.6v", "glm-4.6v-flash", "glm-4v-plus")
        ),
        ProviderPreset(
            "mimo", "MiMo", "https://api.xiaomimimo.com/v1",
            listOf("mimo-v2.6-pro", "mimo-v2.5-pro")
        ),
        ProviderPreset(
            "openai", "OpenAI", "https://api.openai.com/v1",
            listOf("gpt-4o", "gpt-4o-mini")
        ),
        ProviderPreset(
            "moonshot", "Kimi", "https://api.moonshot.cn/v1",
            listOf("kimi-latest", "moonshot-v1-8k-vision-preview")
        ),
        ProviderPreset(
            "dashscope", "通义千问", "https://dashscope.aliyuncs.com/compatible-mode/v1",
            listOf("qwen-vl-plus", "qwen-vl-max")
        ),
        ProviderPreset(
            "siliconflow", "SiliconFlow", "https://api.siliconflow.cn/v1",
            listOf("Qwen/Qwen2.5-VL-32B-Instruct", "THUDM/GLM-4.5V")
        ),
        ProviderPreset("custom", "自定义", "", emptyList())
    )

    fun byId(id: String): ProviderPreset? = all.firstOrNull { it.id == id }
}

/**
 * AI 供应商配置（OpenAI 兼容接口）。
 * Key 仅保存在本机 SharedPreferences，不参与任何日志与网络之外的传输。
 */
data class AiProvider(
    val baseUrl: String,
    val apiKey: String,
    val model: String,
    val presetId: String = "",
    val customModels: List<String> = emptyList()
) {
    val configured: Boolean
        get() = baseUrl.isNotBlank() && apiKey.isNotBlank() && model.isNotBlank()
}

object AiSettings {
    private const val PREFS = "ai_provider"
    private const val K_BASE = "base_url"
    private const val K_KEY = "api_key"
    private const val K_MODEL = "model"
    private const val K_PRESET = "preset_id"
    private const val K_CUSTOM = "custom_models"

    fun load(context: Context): AiProvider {
        val sp = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        return AiProvider(
            baseUrl = sp.getString(K_BASE, "") ?: "",
            apiKey = sp.getString(K_KEY, "") ?: "",
            model = sp.getString(K_MODEL, "") ?: "",
            presetId = sp.getString(K_PRESET, "") ?: "",
            customModels = (sp.getString(K_CUSTOM, "") ?: "")
                .split('\n', ',')
                .map { it.trim() }
                .filter { it.isNotBlank() }
        )
    }

    fun save(context: Context, provider: AiProvider) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .putString(K_BASE, provider.baseUrl.trim().trimEnd('/'))
            .putString(K_KEY, provider.apiKey.trim())
            .putString(K_MODEL, provider.model.trim())
            .putString(K_PRESET, provider.presetId)
            .putString(K_CUSTOM, provider.customModels.joinToString("\n"))
            .apply()
    }
}

