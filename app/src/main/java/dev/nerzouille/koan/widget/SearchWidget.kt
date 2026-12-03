package dev.nerzouille.koan.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.speech.RecognizerIntent
import android.util.SizeF
import android.view.View
import android.widget.RemoteViews
import dev.nerzouille.koan.MainActivity
import dev.nerzouille.koan.R

/**
 * Koan's home-screen search widget: a pill with the K, "Search or type URL", the mic and the QR
 * scanner. Static: it is drawn when added, resized or after a reboot, and nothing runs while it
 * sits on the home screen (no updates, no network). On Android 12+ the launcher picks one of the
 * prepared sizes by itself ([WidgetLayout]).
 */
class SearchWidget : AppWidgetProvider() {
    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        val hasMic = hasRecognizer(context)
        ids.forEach { manager.updateAppWidget(it, views(context, manager.getAppWidgetOptions(it), hasMic)) }
    }

    override fun onAppWidgetOptionsChanged(context: Context, manager: AppWidgetManager, id: Int, options: Bundle) {
        // Android 12+ keeps the sized views it already has; Android 11 needs the new width.
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) manager.updateAppWidget(id, views(context, options, hasRecognizer(context)))
    }

    companion object {
        /** Draws every widget again (the recogniser went away, say). */
        fun refresh(context: Context) {
            val manager = AppWidgetManager.getInstance(context)
            val ids = manager.getAppWidgetIds(ComponentName(context, SearchWidget::class.java))
            if (ids.isNotEmpty()) SearchWidget().onUpdate(context, manager, ids)
        }

        private fun hasRecognizer(context: Context): Boolean =
            context.packageManager.queryIntentActivities(Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH), 0).isNotEmpty()

        private fun views(context: Context, options: Bundle?, hasMic: Boolean): RemoteViews {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                return RemoteViews(WidgetLayout.breakpoints.associate { w -> SizeF(w, MIN_HEIGHT_DP) to sized(context, w, hasMic) })
            }
            // Android 11: the portrait width (its minimum width) decides.
            val width = options?.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH)?.takeIf { it > 0 }?.toFloat()
            return sized(context, width ?: WidgetLayout.BOTH_ICONS_DP, hasMic)
        }

        private fun sized(context: Context, widthDp: Float, hasMic: Boolean): RemoteViews {
            val look = WidgetLayout.lookFor(widthDp, hasMic)
            return RemoteViews(context.packageName, R.layout.widget_search).apply {
                val placeholder = if (look.short) R.string.widget_placeholder_short else R.string.widget_placeholder
                setTextViewText(R.id.widget_text, context.getString(placeholder))
                setViewVisibility(R.id.widget_mic, if (look.mic) View.VISIBLE else View.GONE)
                setViewVisibility(R.id.widget_scan, if (look.scan) View.VISIBLE else View.GONE)
                setOnClickPendingIntent(R.id.widget_bar, toKoan(context))
                setOnClickPendingIntent(R.id.widget_mic, toWidgetActivity(context, WidgetRoute.ACTION_VOICE, REQUEST_VOICE))
                setOnClickPendingIntent(R.id.widget_scan, toWidgetActivity(context, WidgetRoute.ACTION_SCAN, REQUEST_SCAN))
            }
        }

        private fun toKoan(context: Context): PendingIntent {
            val intent = Intent(WidgetRoute.ACTION_SEARCH)
                .setClass(context, MainActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            return PendingIntent.getActivity(context, REQUEST_SEARCH, intent, PENDING_FLAGS)
        }

        private fun toWidgetActivity(context: Context, action: String, request: Int): PendingIntent {
            val intent = Intent(action)
                .setClass(context, WidgetActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
            return PendingIntent.getActivity(context, request, intent, PENDING_FLAGS)
        }

        private const val PENDING_FLAGS = PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT

        /** The layouts' height key: any one-row cell is taller. */
        private const val MIN_HEIGHT_DP = 40f
        private const val REQUEST_SEARCH = 1
        private const val REQUEST_VOICE = 2
        private const val REQUEST_SCAN = 3
    }
}
