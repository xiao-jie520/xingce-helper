package com.xingce.fupan.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Analytics
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xingce.fupan.data.InterfaceSettings
import com.xingce.fupan.ui.components.AcrylicCard
import com.xingce.fupan.ui.components.GroupLabel
import com.xingce.fupan.ui.components.ScreenTopBar
import com.xingce.fupan.ui.theme.LocalFluent
import top.yukonga.miuix.kmp.basic.Slider
import top.yukonga.miuix.kmp.basic.Button as MiuixButton
import top.yukonga.miuix.kmp.basic.ButtonDefaults as MiuixButtonDefaults
import top.yukonga.miuix.kmp.theme.MiuixTheme

/**
 * 界面自定义：调节底栏毛玻璃的模糊强度、透明度、圆角。
 * 参数实时生效，离开后即持久化。
 */
@Composable
fun InterfaceCustomizeScreen(
    initial: InterfaceSettings,
    onChanged: (InterfaceSettings) -> Unit,
    onReset: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val p = LocalFluent.current
    val cs = MiuixTheme.colorScheme

    var blur by remember { mutableStateOf(initial.blurRadius) }
    var opacity by remember { mutableStateOf(initial.opacity) }
    var corner by remember { mutableStateOf(initial.cornerRadius) }

    fun emit() = onChanged(
        InterfaceSettings(blurRadius = blur, opacity = opacity, cornerRadius = corner)
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
    ) {
        Column(modifier = Modifier.padding(horizontal = 20.dp)) {
            Spacer(Modifier.height(10.dp))
            ScreenTopBar(title = "界面自定义", onBack = onBack)
        }

        // 实时预览
        Column(modifier = Modifier.padding(horizontal = 20.dp)) {
            Spacer(Modifier.height(8.dp))
            Text(
                text = "底栏预览",
                color = p.textTertiary,
                fontSize = 11.sp,
                modifier = Modifier.padding(start = 4.dp, bottom = 8.dp)
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(cs.secondaryContainer)
            ) {
                // 模拟背后的内容
                Box(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .size(120.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(cs.primary.copy(alpha = 0.35f))
                )
                // 模拟底栏
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 14.dp)
                        .height(52.dp)
                        .clip(RoundedCornerShape(corner.dp))
                        .background(cs.surface.copy(alpha = opacity)),
                    horizontalArrangement = androidx.compose.foundation.layout.Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    listOf(Icons.Rounded.Home, Icons.Rounded.History, Icons.Rounded.Analytics, Icons.Rounded.Settings)
                        .forEachIndexed { i, ic ->
                            Icon(
                                imageVector = ic,
                                contentDescription = null,
                                tint = if (i == 0) cs.primary else cs.onSurfaceVariantSummary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                }
            }
        }

        Column(modifier = Modifier.padding(horizontal = 20.dp)) {
            GroupLabel("底栏外观")

            AcrylicCard(modifier = Modifier.fillMaxWidth(), corner = 20.dp) {
                SliderRow("模糊强度", "${blur.toInt()} dp", value = blur, range = 0f..40f) {
                    blur = it
                    emit()
                }
                SliderRow("不透明度", "${(opacity * 100).toInt()}%", value = opacity, range = 0.3f..1f) {
                    opacity = it
                    emit()
                }
                SliderRow("圆角", "${corner.toInt()} dp", value = corner, range = 16f..32f) {
                    corner = it
                    emit()
                }
            }

            Spacer(Modifier.height(20.dp))
            MiuixButton(
                onClick = {
                    val d = InterfaceSettings.DEFAULT
                    blur = d.blurRadius
                    opacity = d.opacity
                    corner = d.cornerRadius
                    onReset()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                cornerRadius = 18.dp,
                minWidth = 0.dp,
                colors = MiuixButtonDefaults.buttonColors(),
                content = {
                    Text(
                        text = "重置为默认",
                        color = cs.onSecondaryVariant,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            )
            Spacer(Modifier.height(12.dp))
            Text(
                text = "调整后返回首页即可看到底栏效果；参数会自动保存。",
                color = p.textTertiary,
                fontSize = 10.sp,
                lineHeight = 15.sp
            )
            Spacer(Modifier.height(40.dp))
        }
    }
}

@Composable
private fun SliderRow(
    label: String,
    valueText: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    onChange: (Float) -> Unit
) {
    val p = LocalFluent.current
    Column(modifier = Modifier.padding(vertical = 8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = label,
                color = p.textPrimary,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = valueText,
                color = p.accent,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
        Spacer(Modifier.height(2.dp))
        Slider(
            value = value,
            onValueChange = onChange,
            valueRange = range,
            modifier = Modifier.fillMaxWidth()
        )
    }
}
