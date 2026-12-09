package com.example

import android.app.Application
import android.util.Log
import coil.ImageLoader
import coil.ImageLoaderFactory
import coil.disk.DiskCache
import coil.memory.MemoryCache
import coil.request.CachePolicy
import java.io.File

/**
 * Application class for Divya Kathalu providing:
 * - Global Coil ImageLoader with memory + disk caching and graceful error placeholder fallback
 * - Non-intrusive global uncaught exception diagnostics (delegates cleanly to default handler)
 * - Zero main-thread blocking during cold start (Firebase App Check remains strictly in MainActivity.onCreate)
 */
class DivyaKathaluApplication : Application(), ImageLoaderFactory {

    companion object {
        private const val TAG = "DivyaKathaluApp"
    }

    override fun onCreate() {
        super.onCreate()
        installSafeCrashDiagnostics()
    }

    private fun installSafeCrashDiagnostics() {
        val previousHandler = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
            try {
                Log.e(TAG, "Uncaught exception on thread ${thread.name}: ${throwable.message}", throwable)
            } catch (_: Throwable) {
            }
            previousHandler?.uncaughtException(thread, throwable)
        }
    }

    override fun newImageLoader(): ImageLoader {
        return ImageLoader.Builder(this)
            .memoryCache {
                MemoryCache.Builder(this)
                    .maxSizePercent(0.20)
                    .build()
            }
            .diskCache {
                DiskCache.Builder()
                    .directory(File(cacheDir, "divya_image_cache"))
                    .maxSizeBytes(32L * 1024L * 1024L)
                    .build()
            }
            .memoryCachePolicy(CachePolicy.ENABLED)
            .diskCachePolicy(CachePolicy.ENABLED)
            .error(R.drawable.img_ramayanam_hero_1795150308731)
            .placeholder(R.drawable.img_ramayanam_hero_1795150308731)
            .crossfade(true)
            .build()
    }
}
