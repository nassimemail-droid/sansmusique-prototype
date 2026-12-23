package fr.seyali.sansmusique

import android.app.Activity
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.view.inputmethod.EditorInfo
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Toast
import org.mozilla.geckoview.GeckoRuntime
import org.mozilla.geckoview.GeckoSession
import org.mozilla.geckoview.GeckoView

class MainActivity : Activity() {
    private val session = GeckoSession()
    private var canGoBack = false

    override fun onCreate(state: Bundle?) {
        super.onCreate(state)
        val bar = EditText(this).apply {
            hint = "Adresse ou recherche"
            setSingleLine()
            imeOptions = EditorInfo.IME_ACTION_GO
        }
        val web = GeckoView(this)
        setContentView(LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            fitsSystemWindows = true
            addView(bar)
            addView(web, LinearLayout.LayoutParams(-1, 0, 1f))
        })

        val runtime = runtime ?: GeckoRuntime.create(applicationContext).also { runtime = it }
        session.navigationDelegate = object : GeckoSession.NavigationDelegate {
            override fun onCanGoBack(s: GeckoSession, value: Boolean) { canGoBack = value }
        }
        session.open(runtime)
        web.setSession(session)

        // Le filtre doit être installé avant de charger la première page
        runtime.webExtensionController
            .ensureBuiltIn("resource://android/assets/filtre/", "filtre@seyali.fr")
            .accept(
                { session.loadUri("https://m.youtube.com") },
                { e ->
                    Log.e("SansMusique", "Filtre non chargé", e)
                    Toast.makeText(this, "Filtre musique non chargé : $e", Toast.LENGTH_LONG).show()
                })

        bar.setOnEditorActionListener { _, _, _ ->
            val t = bar.text.toString().trim()
            session.loadUri(
                if (t.contains('.') && !t.contains(' ')) (if (t.startsWith("http")) t else "https://$t")
                else "https://duckduckgo.com/?q=" + Uri.encode(t))
            web.requestFocus()
            true
        }
    }

    @Deprecated("Suffisant pour le prototype")
    override fun onBackPressed() {
        if (canGoBack) session.goBack() else super.onBackPressed()
    }

    override fun onDestroy() { session.close(); super.onDestroy() }

    companion object { private var runtime: GeckoRuntime? = null }
}
