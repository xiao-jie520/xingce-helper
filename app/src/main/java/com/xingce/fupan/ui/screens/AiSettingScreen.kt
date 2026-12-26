package com.xingce.fupan.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xingce.fupan.data.AiClient
import com.xingce.fupan.data.AiProvider
import com.xingce.fupan.data.AiSettings
import com.xingce.fupan.data.ProviderPresets
import com.xingce.fupan.ui.components.AcrylicCard
import com.xingce.fupan.ui.components.GradientButton
import com.xingce.fupan.ui.components.GroupLabel
import com.xingce.fupan.ui.components.PillChip
import com.xingce.fupan.ui.components.RowDivider
import com.xingce.fupan.ui.components.ScreenTopBar
import com.xingce.fupan.ui.theme.LocalFluent
import kotlinx.coroutines.launch
import top.yukonga.miuix.kmp.basic.TextField as MiuixTextField
import top.yukonga.miuix.kmp.basic.TextFieldDefaults as MiuixTextFieldDefaults

/**
 * AI 供应商配置：预设一键填 Base URL，模型 ID 支持拉取列表 + 手动添加。
 */
@Composable
fun AiSettingScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val p = LocalFluent.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val saved = remember { AiSettings.load(context) }
    var presetId by remember { mutableStateOf(saved.presetId.ifBlank { "custom" }) }
    var baseUrl by remember { mutableStateOf(saved.baseUrl) }
    var apiKey by remember { mutableStateOf(saved.apiKey) }
    var model by remember { mutableStateOf(saved.model) }
    var customModels by remember { mutableStateOf(saved.customModels) }
    var fetchedModels by remember { mutableStateOf<List<String>>(emptyList()) }
    var modelDraft by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var status by remember { mutableStateOf<String?>(null) }

    val preset = ProviderPresets.byId(presetId)
    // 展示顺序：预设推荐 → 手动添加 → 接口拉取，去重
    val allModels = (preset?.models.orEmpty() + customModels + fetchedModels).distinct()

    val provider: () -> AiProvider = {
        AiProvider(
            baseUrl = baseUrl,
            apiKey = apiKey,
            model = model,
            presetId = presetId,
            customModels = customModels
        )
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
    ) {
        Spacer(Modifier.height(10.dp))
        ScreenTopBar(
            title = "AI 识别设置",
            subtitle = "选供应商 → 填 Key → 选模型",
            onBack = onBack
        )

        GroupLabel("供应商预设")
        AcrylicCard(modifier = Modifier.fillMaxWidth(), padding = PaddingValues(16.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ProviderPresets.all.forEach { item ->
                    PillChip(
                        text = item.label,
                        selected = item.id == presetId,
                        onClick = {
                            presetId = item.id
                            if (item.baseUrl.isNotBlank()) {
                                baseUrl = item.baseUrl
                                model = item.models.firstOrNull().orEmpty()
                            }
                            status = null
                        }
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
            Text(
                text = when {
                    preset == null -> ""
                    preset.baseUrl.isBlank() -> "Base URL 请自行填写（OpenAI 兼容）"
                    else -> "已填入 ${preset.label} 的接口地址，Key 到对应平台创建"
                },
                color = p.textTertiary,
                fontSize = 10.sp
            )
        }

        GroupLabel("凭证")
        AcrylicCard(modifier = Modifier.fillMaxWidth(), padding = PaddingValues(16.dp)) {
            MiuixTextField(
                value = baseUrl,
                onValueChange = { baseUrl = it.trim().trimEnd('/') },
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 14.dp,
                label = "Base URL",
                useLabelAsPlaceholder = true,
                singleLine = true,
                colors = MiuixTextFieldDefaults.textFieldColors(borderColor = p.strokeBottom.copy(alpha = 0.5f)),
                textStyle = TextStyle(fontSize = 13.sp)
            )
            Spacer(Modifier.height(10.dp))
            MiuixTextField(
                value = apiKey,
                onValueChange = { apiKey = it.trim() },
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 14.dp,
                label = "API Key",
                useLabelAsPlaceholder = true,
                singleLine = true,
                colors = MiuixTextFieldDefaults.textFieldColors(borderColor = p.strokeBottom.copy(alpha = 0.5f)),
                visualTransformation = PasswordVisualTransformation(),
                textStyle = TextStyle(fontSize = 13.sp)
            )
        }

        GroupLabel("模型")
        AcrylicCard(modifier = Modifier.fillMaxWidth(), padding = PaddingValues(16.dp)) {
            GradientButton(
                text = if (busy) "请求中…" else "获取模型列表",
                onClick = {
                    if (busy) return@GradientButton
                    busy = true
                    status = null
                    scope.launch {
                        AiClient.listModels(provider()).fold(
                            onSuccess = {
                                fetchedModels = it
                                status = if (it.isEmpty()) "接口返回了空列表" else "已获取 ${it.size} 个模型"
                                busy = false
                            },
                            onFailure = {
                                status = "获取失败：${it.message?.take(120)}"
                                busy = false
                            }
                        )
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = !busy && baseUrl.isNotBlank() && apiKey.isNotBlank()
            )

            Spacer(Modifier.height(12.dp))
            RowDivider()
            Spacer(Modifier.height(12.dp))

            Text(text = "添加自定义模型 ID", color = p.textSecondary, fontSize = 11.5.sp)
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                MiuixTextField(
                    value = modelDraft,
                    onValueChange = { modelDraft = it.trim() },
                    modifier = Modifier
                        .weight(1f)
                        .height(42.dp),
                    cornerRadius = 12.dp,
                    label = "输入模型 ID",
                    useLabelAsPlaceholder = true,
                    singleLine = true,
                    colors = MiuixTextFieldDefaults.textFieldColors(borderColor = p.strokeBottom.copy(alpha = 0.5f)),
                    textStyle = TextStyle(fontSize = 12.5.sp)
                )
                Spacer(Modifier.width(10.dp))
                PillChip(
                    text = "添加",
                    selected = true,
                    onClick = {
                        val v = modelDraft.trim()
                        if (v.isNotBlank() && v !in customModels) {
                            customModels = customModels + v
                            model = v
                            modelDraft = ""
                        }
                    }
                )
            }

            if (allModels.isNotEmpty()) {
                Spacer(Modifier.height(14.dp))
                Text(
                    text = "点击选择模型" + if (fetchedModels.isNotEmpty()) "（接口返回 ${fetchedModels.size} 个）" else "",
                    color = p.textTertiary,
                    fontSize = 10.sp
                )
                Spacer(Modifier.height(8.dp))
                allModels.chunked(3).forEach { rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        rowItems.forEach { m ->
                            val isCustom = m in customModels
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                PillChip(
                                    text = m,
                                    selected = m == model,
                                    onClick = { model = m },
                                    modifier = Modifier.weight(1f, fill = false)
                                )
                                if (isCustom) {
                                    Spacer(Modifier.width(2.dp))
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = "删除 $m",
                                        tint = p.textTertiary,
                                        modifier = Modifier
                                            .size(13.dp)
                                            .clickable {
                                                customModels = customModels - m
                                                if (model == m) model = ""
                                            }
                                    )
                                }
                            }
                        }
                        repeat(3 - rowItems.size) {
                            Spacer(Modifier.weight(1f))
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                }
            }

            Spacer(Modifier.height(6.dp))
            Text(
                text = "当前模型：" + (if (model.isBlank()) "未选择" else model),
                color = if (model.isBlank()) p.textTertiary else p.textPrimary,
                fontSize = 11.5.sp
            )
        }

        GroupLabel("连通性")
        AcrylicCard(modifier = Modifier.fillMaxWidth(), padding = PaddingValues(16.dp)) {
            GradientButton(
                text = if (busy) "测试中…" else "测试连接",
                onClick = {
                    if (busy) return@GradientButton
                    busy = true
                    status = null
                    scope.launch {
                        AiClient.testChat(provider()).fold(
                            onSuccess = {
                                status = "连接正常 · 模型回复「${it.take(20)}」"
                                busy = false
                            },
                            onFailure = {
                                status = "连接失败：${it.message?.take(120)}"
                                busy = false
                            }
                        )
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = !busy && provider().configured
            )
            status?.let {
                Spacer(Modifier.height(10.dp))
                Text(text = it, color = p.textSecondary, fontSize = 11.5.sp, lineHeight = 17.sp)
            }
        }

        Spacer(Modifier.height(14.dp))
        Text(
            text = "说明：\n" +
                "· API Key 与模型配置只保存在本机，卸载即清除\n" +
                "· 识别时只会把所选截图发给你配置的接口，不会发送成绩数据\n" +
                "· 需要支持图片输入（视觉）的模型，如 deepseek-flash、glm-4.6v、mimo-v2.6-pro、gpt-4o、qwen-vl-max\n" +
                "· DeepSeek 的 deepseek-v4-pro 是纯文本模型，不能识别截图",
            color = p.textTertiary,
            fontSize = 10.5.sp,
            lineHeight = 16.sp
        )
        Spacer(Modifier.height(12.dp))
        GradientButton(
            text = "保存配置",
            onClick = {
                AiSettings.save(context, provider())
                status = "已保存"
            },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(36.dp))
    }
}
