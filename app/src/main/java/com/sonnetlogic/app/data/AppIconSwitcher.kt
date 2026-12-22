package com.sonnetlogic.app.data

import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import com.sonnetlogic.app.model.AppIconStyle

fun applyAppIconAlias(ctx: Context, target: AppIconStyle) {
    try {
        val pm = ctx.packageManager
        val pkg = ctx.packageName
        // Enable target alias first so launcher always sees an enabled entry
        pm.setComponentEnabledSetting(
            ComponentName(pkg, "$pkg${target.aliasName}"),
            PackageManager.COMPONENT_ENABLED_STATE_ENABLED,
            PackageManager.DONT_KILL_APP
        )
        AppIconStyle.entries.forEach { opt ->
            if (opt != target) {
                pm.setComponentEnabledSetting(
                    ComponentName(pkg, "$pkg${opt.aliasName}"),
                    PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
                    PackageManager.DONT_KILL_APP
                )
            }
        }
    } catch (_: Exception) {
        // Ignore on restricted launchers/emulators
    }
}
