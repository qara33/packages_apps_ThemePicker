/*
 * SPDX-FileCopyrightText: 2026 LOS+ Community Project
 * SPDX-License-Identifier: Apache-2.0
 */

package com.android.customization.picker.clock.ui.binder

import android.provider.Settings
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import androidx.lifecycle.LifecycleOwner
import com.android.themepicker.R
import com.android.wallpaper.picker.customization.ui.binder.ColorUpdateBinder
import com.android.wallpaper.picker.customization.ui.viewmodel.ColorUpdateViewModel

/**
 * Binds LOS+ custom lockscreen clock style picker directly inside Wallpaper & Style's
 * lockscreen clock floating sheet.
 */
object LosPlusClockControlsBinder {

    private const val KEY_CUSTOM_CLOCK_STYLE = "lock_screen_custom_clock_style"

    fun bind(
        root: View,
        colorUpdateViewModel: ColorUpdateViewModel,
        shouldAnimateColor: () -> Boolean,
        lifecycleOwner: LifecycleOwner,
    ) {
        val container = root.findViewById<View>(R.id.losplus_lockscreen_controls) ?: return
        val context = root.context
        val cr = context.contentResolver

        val styleLabel = container.findViewById<TextView>(R.id.losplus_custom_clock_label)
        val styleRow = container.findViewById<LinearLayout>(R.id.losplus_custom_clock_row)

        val entries = context.resources.getStringArray(R.array.losplus_clock_style_entries)
        val values = context.resources.getStringArray(R.array.losplus_clock_style_values)
        var selectedStyle = Settings.Secure.getInt(cr, KEY_CUSTOM_CLOCK_STYLE, 0)

        fun rebuildStyleChips() {
            styleRow?.removeAllViews() ?: return
            val density = context.resources.displayMetrics.density
            val padH = (12 * density).toInt()
            val padV = (6 * density).toInt()
            val marginEnd = (8 * density).toInt()

            for (i in entries.indices) {
                val styleVal = values.getOrNull(i)?.toIntOrNull() ?: continue
                val chip = TextView(context).apply {
                    text = entries[i]
                    setPadding(padH, padV, padH, padV)
                    textSize = 13f
                    isSelected = styleVal == selectedStyle
                    alpha = if (styleVal == selectedStyle) 1f else 0.65f
                    setOnClickListener {
                        selectedStyle = styleVal
                        Settings.Secure.putInt(cr, KEY_CUSTOM_CLOCK_STYLE, styleVal)
                        rebuildStyleChips()
                    }
                }
                val lp = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                ).apply {
                    this.marginEnd = marginEnd
                }
                styleRow.addView(chip, lp)
            }
        }
        rebuildStyleChips()

        ColorUpdateBinder.bind(
            setColor = { color -> styleLabel?.setTextColor(color) },
            color = colorUpdateViewModel.colorOnSurfaceVariant,
            shouldAnimate = shouldAnimateColor,
            lifecycleOwner = lifecycleOwner,
        )
    }
}
