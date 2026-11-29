package com.aark.novaai.ui

import android.app.Activity
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.widget.LinearLayout
import android.widget.ImageView
import com.aark.novaai.R
import com.aark.novaai.core.NovaPalette
import com.aark.novaai.ui.components.NovaUi

/** Pastel NOVA home dashboard. */
class HomeDashboardScreen(
    private val activity: Activity,
    private val onOpenApiSettings: () -> Unit,
    private val onOpenChat: () -> Unit,
    private val onOpenHistory: () -> Unit
) {
    fun create(): LinearLayout {
        val root = NovaUi.pageRoot(activity)
        val top = LinearLayout(activity).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
        val logo = ImageView(activity).apply {
            setImageResource(R.drawable.nova_logo)
            contentDescription = activity.getString(R.string.nova_logo_description)
            scaleType = ImageView.ScaleType.FIT_CENTER
        }
        top.addView(logo, LinearLayout.LayoutParams(NovaUi.dp(activity, 48), NovaUi.dp(activity, 48)).apply {
            marginEnd = NovaUi.dp(activity, 10)
        })
        val brand = LinearLayout(activity).apply { orientation = LinearLayout.VERTICAL; addView(NovaUi.label(activity, "NOVA", 29f, NovaPalette.cyan, true)); addView(NovaUi.label(activity, "AI CHAT", 10f, NovaPalette.muted, true)) }
        top.addView(brand, LinearLayout.LayoutParams(0, -2, 1f))
        top.addView(NovaUi.pillButton(activity, "⚙", onOpenApiSettings))
        root.addView(top)
        val hero = LinearLayout(activity).apply { orientation = LinearLayout.VERTICAL; gravity = Gravity.CENTER; setPadding(NovaUi.dp(activity, 18), NovaUi.dp(activity, 35), NovaUi.dp(activity, 18), NovaUi.dp(activity, 35)); background = NovaUi.rounded(Color.WHITE, 30f, NovaPalette.stroke); elevation = NovaUi.dp(activity, 2).toFloat() }
        val orb = ImageView(activity).apply {
            setImageResource(R.drawable.nova_logo)
            contentDescription = activity.getString(R.string.nova_logo_description)
            scaleType = ImageView.ScaleType.FIT_CENTER
            background = GradientDrawable(GradientDrawable.Orientation.TL_BR, intArrayOf(0xFFE1B8F1.toInt(), 0xFFA4B4E1.toInt())).apply { shape = GradientDrawable.OVAL }
            setPadding(NovaUi.dp(activity, 9), NovaUi.dp(activity, 9), NovaUi.dp(activity, 9), NovaUi.dp(activity, 9))
        }
        hero.addView(orb, LinearLayout.LayoutParams(NovaUi.dp(activity, 105), NovaUi.dp(activity, 105)))
        hero.addView(NovaUi.centerLabel(activity, "How can I help you?", 23f, NovaPalette.ink, true).apply { setPadding(0, NovaUi.dp(activity, 18), 0, NovaUi.dp(activity, 5)) })
        hero.addView(NovaUi.centerLabel(activity, "Ask me anything. I'm here to help.", 14f, NovaPalette.muted))
        root.addView(hero, LinearLayout.LayoutParams(-1, -2).apply { topMargin = NovaUi.dp(activity, 34) })
        root.addView(NovaUi.label(activity, "YOUR NOVA SPACE", 11f, NovaPalette.muted, true).apply { setPadding(NovaUi.dp(activity, 3), NovaUi.dp(activity, 28), 0, NovaUi.dp(activity, 12)) })
        root.addView(NovaUi.actionTile(activity, "New conversation", "Start a fresh chat with NOVA", "✎", NovaPalette.cyan, onOpenChat), LinearLayout.LayoutParams(-1, -2))
        root.addView(NovaUi.actionTile(activity, "Chat history", "Continue an earlier conversation", "◷", NovaPalette.cyan, onOpenHistory), LinearLayout.LayoutParams(-1, -2).apply { topMargin = NovaUi.dp(activity, 11) })
        root.addView(NovaUi.actionTile(activity, "Settings", "Manage API key and voice preferences", "⚙", NovaPalette.cyan, onOpenApiSettings), LinearLayout.LayoutParams(-1, -2).apply { topMargin = NovaUi.dp(activity, 11) })
        root.addView(NovaUi.centerLabel(activity, "NOVA AI  •  ONE SPACE FOR IDEAS", 10f, NovaPalette.muted).apply { setPadding(0, NovaUi.dp(activity, 28), 0, NovaUi.dp(activity, 8)) })
        return root
    }
    fun show() = NovaUi.installScrollable(activity, create())
}
