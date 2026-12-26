package com.xingce.fupan.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Analytics
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.xingce.fupan.data.InterfaceSettings
import com.xingce.fupan.data.InterfaceSettingsStore
import com.xingce.fupan.data.PaperRecord
import com.xingce.fupan.data.RecordStore
import com.xingce.fupan.ui.screens.AboutScreen
import com.xingce.fupan.ui.screens.AddRecordScreen
import com.xingce.fupan.ui.screens.AiSettingScreen
import com.xingce.fupan.ui.screens.AnalysisScreen
import com.xingce.fupan.ui.screens.HistoryScreen
import com.xingce.fupan.ui.screens.HomeScreen
import com.xingce.fupan.ui.screens.InterfaceCustomizeScreen
import com.xingce.fupan.ui.screens.ReportScreen
import com.xingce.fupan.ui.screens.SettingsScreen
import com.xingce.fupan.ui.theme.LocalFluent
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import top.yukonga.miuix.kmp.blur.layerBackdrop
import top.yukonga.miuix.kmp.blur.rememberLayerBackdrop
import top.yukonga.miuix.kmp.glass.GlassFloatingActionButton
import top.yukonga.miuix.kmp.glass.GlassFloatingActionButtonDefaults
import top.yukonga.miuix.kmp.glass.GlassNavigationBar
import top.yukonga.miuix.kmp.glass.GlassNavigationItem
import top.yukonga.miuix.kmp.material.GlassColorBlendMode
import top.yukonga.miuix.kmp.material.GlassColorLayer
import top.yukonga.miuix.kmp.material.GlassMaterials
import top.yukonga.miuix.kmp.material.GlassShape
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.utils.MiuixPopupUtils.Companion.MiuixPopupHost

/** 底部导航的四个顶层目的地 */
private enum class Tab { Home, History, Analysis, Settings }

/** 覆盖在 tab 之上的子页面（全屏，隐藏底部导航） */
private sealed interface Overlay {
    data class Add(val editId: String? = null) : Overlay
    data class Report(val id: String) : Overlay
    data object AiSettings : Overlay
    data object About : Overlay
    data object InterfaceCustomize : Overlay
}

@Composable
fun AppRoot(records: List<PaperRecord>) {
    var tab by remember { mutableStateOf(Tab.Home) }
    var overlay by remember { mutableStateOf<Overlay?>(null) }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val p = LocalFluent.current

    var uiSettings by remember { mutableStateOf(InterfaceSettingsStore.load(context)) }
    val backdrop = rememberLayerBackdrop()

    val open: (Overlay) -> Unit = { overlay = it }
    val close: () -> Unit = { overlay = null }

    BackHandler(enabled = overlay != null) { close() }

    Box(modifier = Modifier.fillMaxSize()) {
        // 背景采样源：记录不透明页面内容，玻璃底栏据此做背景模糊
        Box(
            modifier = Modifier
                .matchParentSize()
                .layerBackdrop(backdrop)
                .background(p.canvasTop)
        ) {
            AnimatedContent(
                targetState = overlay,
                transitionSpec = { overlayTransition() },
                label = "overlay",
                modifier = Modifier.fillMaxSize()
            ) { o ->
                when (o) {
                    null -> AnimatedContent(
                        targetState = tab,
                        transitionSpec = { tabTransition() },
                        label = "tab",
                        modifier = Modifier.fillMaxSize()
                    ) { t ->
                        when (t) {
                            Tab.Home -> HomeScreen(
                                records = records,
                                onOpenReport = { id -> open(Overlay.Report(id)) },
                                onOpenAbout = { open(Overlay.About) }
                            )

                            Tab.History -> HistoryScreen(
                                records = records,
                                onBack = null,
                                onOpen = { id -> open(Overlay.Report(id)) },
                                onEdit = { id -> open(Overlay.Add(id)) },
                                onDelete = { id -> RecordStore.delete(id) }
                            )

                            Tab.Analysis -> AnalysisScreen(
                                records = records,
                                onBack = null
                            )

                            Tab.Settings -> SettingsScreen(
                                onOpenAiSettings = { open(Overlay.AiSettings) },
                                onOpenAbout = { open(Overlay.About) },
                                onOpenInterface = { open(Overlay.InterfaceCustomize) }
                            )
                        }
                    }

                    is Overlay.Add -> AddRecordScreen(
                        existing = o.editId?.let { id -> records.firstOrNull { it.id == id } },
                        onBack = close,
                        onSaved = { id -> overlay = Overlay.Report(id) },
                        onOpenAiSettings = { open(Overlay.AiSettings) }
                    )

                    is Overlay.AiSettings -> AiSettingScreen(onBack = close)

                    is Overlay.About -> AboutScreen(onBack = close)

                    is Overlay.InterfaceCustomize -> InterfaceCustomizeScreen(
                        initial = uiSettings,
                        onChanged = { s ->
                            uiSettings = s
                            InterfaceSettingsStore.save(context, s)
                        },
                        onReset = {
                            uiSettings = InterfaceSettings.DEFAULT
                            InterfaceSettingsStore.reset(context)
                        },
                        onBack = close
                    )

                    is Overlay.Report -> ReportScreen(
                        record = records.firstOrNull { it.id == o.id },
                        all = records,
                        onBack = close,
                        onEdit = { id -> open(Overlay.Add(id)) },
                        onDelete = { id ->
                            close()
                            scope.launch {
                                delay(360)
                                RecordStore.delete(id)
                            }
                        },
                        onAdd = { open(Overlay.Add()) }
                    )
                }
            }

            MiuixPopupHost()
        }

        // 悬浮玻璃底栏（miuix GlassNavigationBar）
        AnimatedVisibility(
            visible = overlay == null,
            enter = slideInVertically(initialOffsetY = { it }) + fadeIn(tween(220)),
            exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(tween(180)),
            modifier = Modifier.align(Alignment.BottomCenter)
        ) {
            val baseMaterial = GlassMaterials.puredThinGlass(p.dark)
            GlassNavigationBar(
                items = listOf(
                    GlassNavigationItem(Icons.Rounded.Home, label = "首页"),
                    GlassNavigationItem(Icons.Rounded.History, label = "历史"),
                    GlassNavigationItem(Icons.Rounded.Analytics, label = "分析"),
                    GlassNavigationItem(Icons.Rounded.Settings, label = "设置"),
                ),
                selectedIndex = tab.ordinal,
                onSelect = { tab = Tab.entries[it] },
                backdrop = backdrop,
                modifier = Modifier.padding(start = 14.dp, end = 14.dp, bottom = 10.dp),
                alpha = uiSettings.opacity,
                height = 64.dp,
                material = baseMaterial.copy(blurRadius = uiSettings.blurRadius.dp),
                shape = GlassShape(uiSettings.cornerRadius.dp),
                trailingAction = if (tab == Tab.Home) {
                    {
                        GlassFloatingActionButton(
                            onClick = { open(Overlay.Add()) },
                            backdrop = backdrop,
                            fill = p.success,
                            material = GlassFloatingActionButtonDefaults.material().copy(
                                third = GlassColorLayer(
                                    p.success.copy(alpha = 0.92f),
                                    GlassColorBlendMode.SrcOver
                                )
                            ),
                            size = 56.dp,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = "添加试卷记录",
                                tint = Color.White,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                    }
                } else {
                    null
                }
            )
        }
    }
}

/** 子页面切换：从右侧滑入（push）/ 滑出到右侧（pop） */
private fun AnimatedContentTransitionScope<Overlay?>.overlayTransition(): ContentTransform {
    return if (targetState != null) {
        (slideInHorizontally(animationSpec = tween(300)) { it } + fadeIn(tween(220))) togetherWith
            (slideOutHorizontally(animationSpec = tween(240)) { -it / 4 } + fadeOut(tween(160)))
    } else {
        (slideInHorizontally(animationSpec = tween(280)) { -it / 4 } + fadeIn(tween(200))) togetherWith
            (slideOutHorizontally(animationSpec = tween(260)) { it } + fadeOut(tween(160)))
    }
}

/** 底部 tab 切换：轻微淡入 + 缩放 */
private fun tabTransition(): ContentTransform {
    val enter = fadeIn(tween(220)) + scaleIn(initialScale = 0.97f, animationSpec = tween(220))
    val exit = fadeOut(tween(130))
    return enter togetherWith exit
}
