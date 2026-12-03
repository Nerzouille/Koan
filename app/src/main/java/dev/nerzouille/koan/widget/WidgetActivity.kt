package dev.nerzouille.koan.widget

import android.content.ActivityNotFoundException
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.speech.RecognizerIntent
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.core.net.toUri
import dev.nerzouille.koan.KoanApp
import dev.nerzouille.koan.MainActivity
import dev.nerzouille.koan.data.ThemeMode
import dev.nerzouille.koan.engine.Incoming
import dev.nerzouille.koan.ui.kit.copyText
import dev.nerzouille.koan.ui.theme.KoanTheme

/**
 * The widget's mic and QR buttons, in their own task (not in Recents). The mic: Android's speech
 * recogniser, then the text goes to Koan. The QR icon: [WidgetScanScreen]. Whatever comes out goes
 * to [MainActivity] as an explicit intent, so it opens like a link from another app: a normal tab
 * in the current space, never in Private.
 */
class WidgetActivity : ComponentActivity() {
    private val listen = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        val heard = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
        WidgetRoute.voiceResult(heard)?.let(::send)
        finish()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        when (WidgetRoute.actionFor(intent?.action)) {
            WidgetRoute.Action.Voice -> if (savedInstanceState == null) startListening()
            WidgetRoute.Action.Scan -> showScanner()
            else -> finish()
        }
    }

    private fun startListening() {
        val ask = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
            .putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_WEB_SEARCH)
        try {
            listen.launch(ask)
        } catch (_: ActivityNotFoundException) {
            // The recogniser went away since the widget drew its mic: the widget redraws without it.
            SearchWidget.refresh(this)
            finish()
        }
    }

    private fun showScanner() {
        enableEdgeToEdge(statusBarStyle = SystemBarStyle.dark(0), navigationBarStyle = SystemBarStyle.dark(0))
        val mode = (application as KoanApp).components.settings.themeMode
        setContent {
            val theme by mode.collectAsState(initial = null)
            val resolved = theme ?: return@setContent
            val dark = when (resolved) {
                ThemeMode.System -> isSystemInDarkTheme()
                ThemeMode.Light -> false
                ThemeMode.Dark -> true
            }
            KoanTheme(dark) {
                WidgetScanScreen(
                    onLink = { url ->
                        send(Incoming(url, Incoming.Kind.Url))
                        finish()
                    },
                    onOpen = { text ->
                        WidgetRoute.webTarget(text)?.let(::send)
                        finish()
                    },
                    onCopy = { text ->
                        copyText(this, "QR code", text, sensitive = false)
                        // Android 13+ confirms a copy itself.
                        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) Toast.makeText(this, "Copied", Toast.LENGTH_SHORT).show()
                        finish()
                    },
                    onClose = ::finish,
                )
            }
        }
    }

    /** To Koan's own task, as a link (opened as is) or a text to search. */
    private fun send(incoming: Incoming) {
        val koan = when (incoming.kind) {
            Incoming.Kind.Url -> Intent(Intent.ACTION_VIEW, incoming.text.toUri())
            else -> Intent(WidgetRoute.ACTION_QUERY).putExtra(WidgetRoute.EXTRA_QUERY, incoming.text)
        }
        koan.setClass(this, MainActivity::class.java)
            .putExtra(WidgetRoute.EXTRA_FROM_WIDGET, true)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        startActivity(koan)
    }
}
