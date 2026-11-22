package com.example.service

import android.content.Context
import android.content.Intent
import com.example.BuildConfig
import com.google.firebase.Firebase
import com.google.firebase.appcheck.appCheck
import com.google.firebase.appcheck.debug.DebugAppCheckProviderFactory
import com.google.firebase.appcheck.recaptcha.RecaptchaAppCheckProviderFactory
import com.google.firebase.initialize

/**
 * Configures Firebase App Check before any Firebase AI Logic or Firestore calls.
 * Must be called as the FIRST call in MainActivity.onCreate() after super.onCreate().
 *
 * - Debug builds: reads FIREBASE_APPCHECK_DEBUG_TOKEN from launch Intent extra (or BuildConfig fallback),
 *   writes it synchronously via .commit() to Firebase App Check debug SharedPreferences, and installs
 *   DebugAppCheckProviderFactory.
 * - Release builds: installs RecaptchaAppCheckProviderFactory using R.string.recaptcha_site_key.
 */
fun configureAppCheck(context: Context, intent: Intent? = null) {
    val app = Firebase.initialize(context) ?: return
    val providerFactory = if (BuildConfig.DEBUG) {
        val token = intent?.getStringExtra("FIREBASE_APPCHECK_DEBUG_TOKEN")?.takeIf { it.isNotBlank() }
        if (token != null) {
            val prefsName = "com.google.firebase.appcheck.debug.store.${app.persistenceKey}"
            context.getSharedPreferences(prefsName, Context.MODE_PRIVATE)
                .edit()
                .putString("com.google.firebase.appcheck.debug.DEBUG_SECRET", token)
                .commit()
        }
        DebugAppCheckProviderFactory.getInstance()
    } else {
        val keyId = context.resources.getIdentifier("recaptcha_site_key", "string", context.packageName)
        val siteKey = if (keyId != 0) context.getString(keyId) else ""
        if (siteKey.isBlank()) return
        RecaptchaAppCheckProviderFactory(siteKey)
    }
    Firebase.appCheck.installAppCheckProviderFactory(providerFactory)
}
