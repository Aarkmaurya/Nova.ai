package com.aark.novaai.ui.components

import android.app.Activity
import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.RippleDrawable
import android.view.Gravity
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import com.aark.novaai.core.NovaPalette

/** Shared Android View styling helpers used by every NOVA screen. */
object NovaUi {
    fun dp(activity: Activity, value: Int): Int = (value * activity.resources.displayMetrics.density).toInt()
    fun rounded(color: Int, radius: Float = 26f, stroke: Int = Color.TRANSPARENT): GradientDrawable = GradientDrawable().apply {
        setColor(color); cornerRadius = radius
        if (stroke != Color.TRANSPARENT) setStroke( dpStroke(), stroke)
    }
    private fun GradientDrawable.dpStroke() = 1
    fun gradient(start: Int, end: Int, radius: Float = 30f): GradientDrawable = GradientDrawable(GradientDrawable.Orientation.TL_BR, intArrayOf(start, end)).apply { cornerRadius = radius }
    fun label(activity: Activity, value: String, size: Float, color: Int = NovaPalette.ink, bold: Boolean = false): TextView = TextView(activity).apply {
        text = value; textSize = size; setTextColor(color); gravity = Gravity.CENTER_VERTICAL
        if (bold) setTypeface(typeface, Typeface.BOLD); includeFontPadding = true
    }
    fun centerLabel(activity: Activity, value: String, size: Float, color: Int = NovaPalette.ink, bold: Boolean = false): TextView = label(activity, value, size, color, bold).apply { gravity = Gravity.CENTER }
    fun card(activity: Activity, padding: Int = 18): LinearLayout = LinearLayout(activity).apply {
        orientation = LinearLayout.VERTICAL; val v = dp(activity, padding); setPadding(v, v, v, v)
        background = rounded(NovaPalette.surface, 24f, NovaPalette.stroke); elevation = dp(activity, 2).toFloat()
    }
    fun actionTile(activity: Activity, title: String, subtitle: String, symbol: String, accent: Int, onTap: () -> Unit): LinearLayout = LinearLayout(activity).apply {
        orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL
        val v = dp(activity, 15); setPadding(v, dp(activity, 13), v, dp(activity, 13))
        background = rounded(NovaPalette.surface, 22f, NovaPalette.stroke); elevation = dp(activity, 1).toFloat()
        isClickable = true; isFocusable = true; setOnClickListener { onTap() }
        addView(centerLabel(activity, symbol, 22f, Color.BLACK, true).apply { background = rounded(NovaPalette.surface2, 17f) }, LinearLayout.LayoutParams(dp(activity, 50), dp(activity, 50)))
        val textBox = LinearLayout(activity).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(activity, 13), 0, 0, 0);
            addView(label(activity, title, 15f, NovaPalette.ink, true)); addView(label(activity, subtitle, 12f, NovaPalette.muted).apply { setPadding(0, dp(activity, 4), 0, 0) }) }
        addView(textBox, LinearLayout.LayoutParams(0, -2, 1f)); addView(centerLabel(activity, "›", 25f, Color.BLACK, true))
    }
    fun pageRoot(activity: Activity): LinearLayout = LinearLayout(activity).apply {
        orientation = LinearLayout.VERTICAL; setPadding(dp(activity, 20), dp(activity, 16), dp(activity, 20), dp(activity, 28))
        background = gradient(NovaPalette.backgroundAlt, NovaPalette.background, 32f)
    }
    fun installScrollable(activity: Activity, content: LinearLayout) {
        val scroll = ScrollView(activity).apply { isFillViewport = true; clipToPadding = false; setBackgroundColor(NovaPalette.background); addView(content) }
        activity.setContentView(scroll)
    }
    fun pillButton(activity: Activity, text: String, onTap: () -> Unit): TextView = centerLabel(activity, text, 15f, Color.BLACK, true).apply {
        minWidth = dp(activity, 48); minHeight = dp(activity, 48); background = RippleDrawable(ColorStateList.valueOf(0x22000000), rounded(NovaPalette.surface, 25f), null)
        isClickable = true; isFocusable = true; setOnClickListener { onTap() }
    }
}
