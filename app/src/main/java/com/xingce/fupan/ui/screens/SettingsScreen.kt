package com.xingce.fupan.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Palette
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xingce.fupan.ui.components.AcrylicCard
import com.xingce.fupan.ui.components.GroupLabel
import com.xingce.fupan.ui.components.ScreenTopBar
import com.xingce.fupan.ui.theme.LocalFluent

/**
 * 设置页（底部导航的第 4 个 tab）：AI 识别配置入口 + 关于。
 */
@Composable
fun SettingsScreen(
    onOpenAiSettings: () -> Unit,
    onOpenAbout: () -> Unit,
    onOpenInterface: () -> Unit,
    modifier: Modifier = Modifier
) {
    val p = LocalFluent.current
    val context = LocalContext.current
    val versionName = remember {
        runCatching {
            context.packageManager.getPackageInfo(context.packageName, 0).versionName
        }.getOrNull() ?: "1.3.0"
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
    ) {
        Column(modifier = Modifier.padding(horizontal = 20.dp)) {
            Spacer(Modifier.height(10.dp))
            ScreenTopBar(title = "设置", subtitle = "AI 识别 · 界面 · 关于")
        }

        Column(modifier = Modifier.padding(horizontal = 20.dp)) {
            GroupLabel("AI 助手")
            AcrylicCard(
                modifier = Modifier.fillMaxWidth(),
                corner = 20.dp,
                padding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                onClick = onOpenAiSettings
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier.size(38.dp).clip(RoundedCornerShape(12.dp)).background(p.accent.copy(alpha = 0.12f)), contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.AutoAwesome, null, tint = p.accent, modifier = Modifier.size(18.dp))
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("AI 识别设置", color = p.textPrimary, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                        Text("截图识别用的模型供应商与密钥", color = p.textTertiary, fontSize = 11.sp, modifier = Modifier.padding(top = 2.dp))
                    }
                    Text("›", color = p.accent, fontSize = 18.sp)
                }
            }

            GroupLabel("界面")
            AcrylicCard(
                modifier = Modifier.fillMaxWidth(),
                corner = 20.dp,
                padding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                onClick = onOpenInterface
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier.size(38.dp).clip(RoundedCornerShape(12.dp)).background(p.accentAlt.copy(alpha = 0.14f)), contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.Palette, null, tint = p.accent, modifier = Modifier.size(18.dp))
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("界面自定义", color = p.textPrimary, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                        Text("底栏毛玻璃的模糊、透明度与圆角", color = p.textTertiary, fontSize = 11.sp, modifier = Modifier.padding(top = 2.dp))
                    }
                    Text("›", color = p.accent, fontSize = 18.sp)
                }
            }

            GroupLabel("关于")
            AcrylicCard(
                modifier = Modifier.fillMaxWidth(),
                corner = 20.dp,
                padding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                onClick = onOpenAbout
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier.size(38.dp).clip(RoundedCornerShape(12.dp)).background(p.track), contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.Info, null, tint = p.textSecondary, modifier = Modifier.size(18.dp))
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("关于行测复盘", color = p.textPrimary, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                        Text("v$versionName", color = p.textTertiary, fontSize = 11.sp, modifier = Modifier.padding(top = 2.dp))
                    }
                    Text("›", color = p.accent, fontSize = 18.sp)
                }
            }

            Spacer(Modifier.height(24.dp))
            Text(
                text = "我不是冰墩墩   ·   Hu_Tao111",
                color = p.textTertiary.copy(alpha = 0.55f),
                fontSize = 9.sp,
                modifier = Modifier.fillMaxWidth(),
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
            Spacer(Modifier.height(96.dp))
        }
    }
}
