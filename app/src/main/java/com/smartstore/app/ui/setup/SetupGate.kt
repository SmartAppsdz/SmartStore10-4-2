package com.smartstore.app.ui.setup

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext

/** Sauvegarde locale de la configuration initiale (premier lancement uniquement). */
object SetupPrefs {
    private const val P = "smartstore_setup"
    private const val K_DONE = "done_v10_4"

    fun isDone(ctx: Context): Boolean =
        ctx.getSharedPreferences(P, Context.MODE_PRIVATE).getBoolean(K_DONE, false)

    fun save(ctx: Context, s: StoreSetup) {
        ctx.getSharedPreferences(P, Context.MODE_PRIVATE).edit()
            .putString("name", s.storeName)
            .putString("type", s.businessType)
            .putString("currency", s.currencyCode)
            .putString("language", s.languageTag)
            .putString("phone", s.phone)
            .putString("address", s.address)
            .putFloat("lat", (s.latitude ?: 0.0).toFloat())
            .putFloat("lng", (s.longitude ?: 0.0).toFloat())
            .putBoolean(K_DONE, true)
            .apply()
    }
}

/** Affiche la configuration au premier lancement, puis le contenu normal de l'application. */
@Composable
fun SetupGate(content: @Composable () -> Unit) {
    val ctx = LocalContext.current
    var done by remember { mutableStateOf(SetupPrefs.isDone(ctx)) }
    if (done) {
        content()
    } else {
        SetupStoreScreen(onFinish = { s ->
            SetupPrefs.save(ctx, s)
            done = true
        })
    }
}
