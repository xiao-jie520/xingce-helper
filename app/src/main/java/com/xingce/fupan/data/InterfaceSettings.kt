package com.xingce.fupan.data

import android.content.Context

/**
 * 界面自定义参数：底栏毛玻璃的模糊强度、透明度、圆角。
 * 用户可在「设置 → 界面自定义」里调节，调好后即持久化；默认值即内置预设。
 */
data class InterfaceSettings(
    val blurRadius: Float,     // 模糊强度（dp，0~40）
    val opacity: Float,        // 底栏底色不透明度（0.3~1.0）
    val cornerRadius: Float,   // 底栏圆角（dp，16~32）
) {
    companion object {
        val DEFAULT = InterfaceSettings(
            blurRadius = 22f,
            opacity = 0.72f,
            cornerRadius = 26f,
        )
    }
}

object InterfaceSettingsStore {
    private const val PREFS = "interface_settings"
    private const val K_BLUR = "blur_radius"
    private const val K_OPACITY = "opacity"
    private const val K_CORNER = "corner_radius"

    fun load(context: Context): InterfaceSettings {
        val sp = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        return InterfaceSettings(
            blurRadius = sp.getFloat(K_BLUR, InterfaceSettings.DEFAULT.blurRadius),
            opacity = sp.getFloat(K_OPACITY, InterfaceSettings.DEFAULT.opacity),
            cornerRadius = sp.getFloat(K_CORNER, InterfaceSettings.DEFAULT.cornerRadius),
        )
    }

    fun save(context: Context, settings: InterfaceSettings) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .putFloat(K_BLUR, settings.blurRadius)
            .putFloat(K_OPACITY, settings.opacity)
            .putFloat(K_CORNER, settings.cornerRadius)
            .apply()
    }

    fun reset(context: Context) = save(context, InterfaceSettings.DEFAULT)
}
