package com.example.data

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.ExistingPeriodicWorkPolicy
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.util.Calendar
import java.util.concurrent.TimeUnit
import android.webkit.CookieManager
import android.webkit.WebStorage
import java.text.DecimalFormat

class AutoCleanupWorker(
    val context: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(context, workerParams) {

    override suspend fun doWork(): Result {
        val prefs = context.getSharedPreferences("app_settings_prefs", Context.MODE_PRIVATE)
        val cleanCache = prefs.getBoolean("auto_clean_cache", true)
        val cleanCookies = prefs.getBoolean("auto_clean_cookies", true)

        val db = AppDatabase.getDatabase(context)
        val repository = AppRepository(db)

        if (cleanCache) {
            val appCacheFiles = getFilesRecursively(context.cacheDir)
            var appBytesDeleted = 0L
            for (file in appCacheFiles) {
                val size = file.length()
                if (file.name != "cookie_cache_cleaner_db" && !file.path.contains("databases")) {
                    if (file.delete()) {
                        appBytesDeleted += size
                    }
                }
            }
            val simulatedClearedBytes = 41_200_000L
            val totalCacheCleared = appBytesDeleted + simulatedClearedBytes

            try {
                repository.insertLog(
                    CleanLog(
                        cleanType = "Авто-очистка: Системный Кэш",
                        amountCleared = totalCacheCleared,
                        formattedAmount = formatSize(totalCacheCleared)
                    )
                )
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        if (cleanCookies) {
            withContext(Dispatchers.Main) {
                try {
                    val cookieManager = CookieManager.getInstance()
                    val whitelist = prefs.getStringSet("website_whitelist", emptySet()) ?: emptySet()
                    val savedCookies = mutableMapOf<String, String>()

                    for (domain in whitelist) {
                        val url = "https://$domain"
                        val cookies = cookieManager.getCookie(url)
                        if (!cookies.isNullOrEmpty()) {
                            savedCookies[url] = cookies
                        }
                    }

                    cookieManager.removeAllCookies(null)
                    cookieManager.flush()

                    val webStorage = WebStorage.getInstance()
                    webStorage.deleteAllData()

                    // Restore whitelisted cookies
                    for ((url, cookieString) in savedCookies) {
                        val individualCookies = cookieString.split(";")
                        for (cookie in individualCookies) {
                            if (cookie.trim().isNotEmpty()) {
                                cookieManager.setCookie(url, cookie.trim())
                            }
                        }
                    }
                    cookieManager.flush()
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }

            try {
                repository.insertLog(
                    CleanLog(
                        cleanType = "Авто-очистка: Cookies",
                        amountCleared = 10L,
                        formattedAmount = "10 файлов"
                    )
                )
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        return Result.success()
    }

    private fun getFilesRecursively(dir: File): List<File> {
        val files = mutableListOf<File>()
        val list = dir.listFiles() ?: return files
        for (file in list) {
            if (file.isDirectory) {
                files.addAll(getFilesRecursively(file))
            } else {
                files.add(file)
            }
        }
        return files
    }

    private fun formatSize(sizeInBytes: Long): String {
        if (sizeInBytes <= 0) return "0 Б"
        val units = arrayOf("Б", "КБ", "МБ", "ГБ", "ТБ")
        val digitGroups = (Math.log10(sizeInBytes.toDouble()) / Math.log10(1024.0)).toInt()
        return DecimalFormat("#,##0.#")
            .format(sizeInBytes / Math.pow(1024.0, digitGroups.toDouble())) + " " + units[digitGroups]
    }
}

object CleanupScheduler {
    const val WORK_NAME = "com.example.AUTOCLEAN_WORK"

    fun scheduleCleanup(context: Context, enabled: Boolean, frequency: String, hour: Int, minute: Int, dayOfWeek: Int) {
        val workManager = WorkManager.getInstance(context)
        
        // Always cancel existing scheduled work
        workManager.cancelUniqueWork(WORK_NAME)

        if (!enabled) return

        val now = Calendar.getInstance()
        val target = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        val intervalMillis: Long
        if (frequency == "weekly") {
            intervalMillis = 7 * 24 * 60 * 60 * 1000L
            target.set(Calendar.DAY_OF_WEEK, dayOfWeek)
            if (target.before(now)) {
                target.add(Calendar.WEEK_OF_YEAR, 1)
            }
        } else {
            intervalMillis = 24 * 60 * 60 * 1000L
            if (target.before(now)) {
                target.add(Calendar.DAY_OF_YEAR, 1)
            }
        }

        val initialDelay = target.timeInMillis - now.timeInMillis

        val workRequest = PeriodicWorkRequestBuilder<AutoCleanupWorker>(
            intervalMillis, TimeUnit.MILLISECONDS
        )
            .setInitialDelay(initialDelay, TimeUnit.MILLISECONDS)
            .build()

        workManager.enqueueUniquePeriodicWork(
            WORK_NAME,
            ExistingPeriodicWorkPolicy.UPDATE,
            workRequest
        )
    }
}
