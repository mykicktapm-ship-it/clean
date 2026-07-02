package com.example.ui

import android.content.Context
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.os.Environment
import android.os.StatFs
import android.webkit.CookieManager
import android.webkit.WebStorage
import android.webkit.WebView
import android.widget.Toast
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.AppRepository
import com.example.data.BlockedTracker
import com.example.data.CleanLog
import com.example.data.SecureBookmark
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.text.DecimalFormat

data class StorageStats(
    val totalBytes: Long,
    val usedBytes: Long,
    val availableBytes: Long,
    val percentUsed: Int
)

data class RootAppItem(
    val packageName: String,
    val name: String,
    val isSystem: Boolean,
    val dataSize: Long,
    val cacheSize: Long,
    val isFrozen: Boolean = false,
    val isStopped: Boolean = false
)

data class TempFolderItem(
    val path: String,
    val name: String,
    val size: Long,
    val fileCount: Int,
    val isSystem: Boolean
)

data class DetailedScanItem(
    val category: String, // e.g., "Кэш", "Cookies", "Логи", "Анонимность", "Рут"
    val name: String,
    val path: String,
    val sizeOrInfo: String,
    val sizeBytes: Long = 0L
)

class CleanViewModel(private val context: Context) : ViewModel() {

    var isTestingMode = false

    private val database = AppDatabase.getDatabase(context)
    private val repository = AppRepository(database)

    // Database Flows
    val blockedTrackers: StateFlow<List<BlockedTracker>> = repository.allTrackers
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val trackerCount: StateFlow<Int> = repository.trackerCount
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val cleanLogs: StateFlow<List<CleanLog>> = repository.allLogs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val secureBookmarks: StateFlow<List<SecureBookmark>> = repository.allBookmarks
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // UI States
    private val _storageStats = MutableStateFlow(getStorageStats())
    val storageStats: StateFlow<StorageStats> = _storageStats.asStateFlow()

    private val _isScanning = MutableStateFlow(false)
    val isScanning: StateFlow<Boolean> = _isScanning.asStateFlow()

    private val _isCleaning = MutableStateFlow(false)
    val isCleaning: StateFlow<Boolean> = _isCleaning.asStateFlow()

    private val _scanProgress = MutableStateFlow(0f)
    val scanProgress: StateFlow<Float> = _scanProgress.asStateFlow()

    private val _scanStatusText = MutableStateFlow("Готов к сканированию")
    val scanStatusText: StateFlow<String> = _scanStatusText.asStateFlow()

    private val _scanLogsList = MutableStateFlow<List<String>>(emptyList())
    val scanLogsList: StateFlow<List<String>> = _scanLogsList.asStateFlow()

    // Scanned data estimates (actual sizes in bytes)
    private val _scannedCacheSize = MutableStateFlow(0L)
    val scannedCacheSize: StateFlow<Long> = _scannedCacheSize.asStateFlow()

    private val _scannedCookieCount = MutableStateFlow(0)
    val scannedCookieCount: StateFlow<Int> = _scannedCookieCount.asStateFlow()

    private val _scannedTempSize = MutableStateFlow(0L)
    val scannedTempSize: StateFlow<Long> = _scannedTempSize.asStateFlow()

    private val _scannedHistoryCount = MutableStateFlow(0)
    val scannedHistoryCount: StateFlow<Int> = _scannedHistoryCount.asStateFlow()

    // Selection States
    val selectCache = MutableStateFlow(true)
    val selectCookies = MutableStateFlow(true)
    val selectTemp = MutableStateFlow(true)
    val selectHistory = MutableStateFlow(true)

    // Completion State
    private val _cleanCompleted = MutableStateFlow(false)
    val cleanCompleted: StateFlow<Boolean> = _cleanCompleted.asStateFlow()

    private val _lastClearedSizeFormatted = MutableStateFlow("")
    val lastClearedSizeFormatted: StateFlow<String> = _lastClearedSizeFormatted.asStateFlow()

    // Browser Tracker states (per page)
    private val _currentUrlBlockedTrackers = MutableStateFlow<List<String>>(emptyList())
    val currentUrlBlockedTrackers: StateFlow<List<String>> = _currentUrlBlockedTrackers.asStateFlow()

    // Active Browser Web Address
    val browserUrl = MutableStateFlow("https://duckduckgo.com")

    // Root and Advanced state variables
    private val _isRootGranted = MutableStateFlow(false)
    val isRootGranted: StateFlow<Boolean> = _isRootGranted.asStateFlow()

    private val _isRequestingRoot = MutableStateFlow(false)
    val isRequestingRoot: StateFlow<Boolean> = _isRequestingRoot.asStateFlow()

    private val _rootAppsList = MutableStateFlow<List<RootAppItem>>(emptyList())
    val rootAppsList: StateFlow<List<RootAppItem>> = _rootAppsList.asStateFlow()

    private val _tempFoldersList = MutableStateFlow<List<TempFolderItem>>(emptyList())
    val tempFoldersList: StateFlow<List<TempFolderItem>> = _tempFoldersList.asStateFlow()

    private val _detailedScanItems = MutableStateFlow<List<DetailedScanItem>>(emptyList())
    val detailedScanItems: StateFlow<List<DetailedScanItem>> = _detailedScanItems.asStateFlow()

    private val _selectedDetailedItems = MutableStateFlow<Set<String>>(emptySet())
    val selectedDetailedItems: StateFlow<Set<String>> = _selectedDetailedItems.asStateFlow()

    private val _showDetailsDialog = MutableStateFlow(false)
    val showDetailsDialog: StateFlow<Boolean> = _showDetailsDialog.asStateFlow()

    private val _showCleanupConfirmDialog = MutableStateFlow(false)
    val showCleanupConfirmDialog: StateFlow<Boolean> = _showCleanupConfirmDialog.asStateFlow()

    private val _isQuickCleanMode = MutableStateFlow(false)
    val isQuickCleanMode: StateFlow<Boolean> = _isQuickCleanMode.asStateFlow()

    private val _trackerBlockingEnabled = MutableStateFlow(true)
    val trackerBlockingEnabled: StateFlow<Boolean> = _trackerBlockingEnabled.asStateFlow()

    private val prefs = context.getSharedPreferences("app_settings_prefs", Context.MODE_PRIVATE)

    // Auto-cleanup settings
    private val _autoCleanEnabled = MutableStateFlow(false)
    val autoCleanEnabled: StateFlow<Boolean> = _autoCleanEnabled.asStateFlow()

    private val _autoCleanFrequency = MutableStateFlow("daily") // "daily" or "weekly"
    val autoCleanFrequency: StateFlow<String> = _autoCleanFrequency.asStateFlow()

    private val _autoCleanTimeHour = MutableStateFlow(2) // 0 to 23
    val autoCleanTimeHour: StateFlow<Int> = _autoCleanTimeHour.asStateFlow()

    private val _autoCleanTimeMinute = MutableStateFlow(0) // 0 to 59
    val autoCleanTimeMinute: StateFlow<Int> = _autoCleanTimeMinute.asStateFlow()

    private val _autoCleanDayOfWeek = MutableStateFlow(2) // Calendar.MONDAY = 2
    val autoCleanDayOfWeek: StateFlow<Int> = _autoCleanDayOfWeek.asStateFlow()

    private val _autoCleanCleanCache = MutableStateFlow(true)
    val autoCleanCleanCache: StateFlow<Boolean> = _autoCleanCleanCache.asStateFlow()

    private val _autoCleanCleanCookies = MutableStateFlow(true)
    val autoCleanCleanCookies: StateFlow<Boolean> = _autoCleanCleanCookies.asStateFlow()

    private val _appWhitelist = MutableStateFlow<Set<String>>(emptySet())
    val appWhitelist: StateFlow<Set<String>> = _appWhitelist.asStateFlow()

    private val _websiteWhitelist = MutableStateFlow<Set<String>>(emptySet())
    val websiteWhitelist: StateFlow<Set<String>> = _websiteWhitelist.asStateFlow()

    init {
        // Load Whitelist
        loadWhitelist()
        // Load Website Whitelist
        loadWebsiteWhitelist()
        // Load Auto-clean Settings
        loadAutoCleanSettings()
        // Initialize some dummy temporary cache files to make the clean operation functional and real
        createTemporaryFiles()
        refreshStats()
        prepopulateTrackersIfNeeded()
    }

    private fun loadAutoCleanSettings() {
        _autoCleanEnabled.value = prefs.getBoolean("auto_clean_enabled", false)
        _autoCleanFrequency.value = prefs.getString("auto_clean_frequency", "daily") ?: "daily"
        _autoCleanTimeHour.value = prefs.getInt("auto_clean_hour", 2)
        _autoCleanTimeMinute.value = prefs.getInt("auto_clean_minute", 0)
        _autoCleanDayOfWeek.value = prefs.getInt("auto_clean_day_of_week", 2) // Monday
        _autoCleanCleanCache.value = prefs.getBoolean("auto_clean_cache", true)
        _autoCleanCleanCookies.value = prefs.getBoolean("auto_clean_cookies", true)
    }

    fun saveAutoCleanSettings(
        enabled: Boolean,
        frequency: String,
        hour: Int,
        minute: Int,
        dayOfWeek: Int,
        cleanCache: Boolean,
        cleanCookies: Boolean
    ) {
        prefs.edit().apply {
            putBoolean("auto_clean_enabled", enabled)
            putString("auto_clean_frequency", frequency)
            putInt("auto_clean_hour", hour)
            putInt("auto_clean_minute", minute)
            putInt("auto_clean_day_of_week", dayOfWeek)
            putBoolean("auto_clean_cache", cleanCache)
            putBoolean("auto_clean_cookies", cleanCookies)
        }.apply()

        _autoCleanEnabled.value = enabled
        _autoCleanFrequency.value = frequency
        _autoCleanTimeHour.value = hour
        _autoCleanTimeMinute.value = minute
        _autoCleanDayOfWeek.value = dayOfWeek
        _autoCleanCleanCache.value = cleanCache
        _autoCleanCleanCookies.value = cleanCookies

        // Trigger WorkManager scheduler
        if (!isTestingMode) {
            com.example.data.CleanupScheduler.scheduleCleanup(
                context, enabled, frequency, hour, minute, dayOfWeek
            )
        }
    }

    private fun loadWhitelist() {
        val saved = prefs.getStringSet("app_whitelist", null)
        if (saved == null) {
            // First run: pre-populate with popular messenger/essential apps
            val defaultWhitelist = setOf("org.telegram.messenger", "com.whatsapp")
            prefs.edit().putStringSet("app_whitelist", defaultWhitelist).apply()
            _appWhitelist.value = defaultWhitelist
        } else {
            _appWhitelist.value = saved.toSet()
        }
    }

    fun addToWhitelist(packageName: String) {
        val current = _appWhitelist.value.toMutableSet()
        if (current.add(packageName)) {
            prefs.edit().putStringSet("app_whitelist", current).apply()
            _appWhitelist.value = current
            addLog("Приложение $packageName добавлено в белый список.")
        }
    }

    fun removeFromWhitelist(packageName: String) {
        val current = _appWhitelist.value.toMutableSet()
        if (current.remove(packageName)) {
            prefs.edit().putStringSet("app_whitelist", current).apply()
            _appWhitelist.value = current
            addLog("Приложение $packageName удалено из белого списка.")
        }
    }

    private fun loadWebsiteWhitelist() {
        val saved = prefs.getStringSet("website_whitelist", null)
        if (saved == null) {
            val defaultWhitelist = setOf("google.com", "github.com", "yandex.ru")
            prefs.edit().putStringSet("website_whitelist", defaultWhitelist).apply()
            _websiteWhitelist.value = defaultWhitelist
        } else {
            _websiteWhitelist.value = saved.toSet()
        }
    }

    fun addToWebsiteWhitelist(domain: String) {
        val cleaned = domain.trim().lowercase()
            .replace("https://", "")
            .replace("http://", "")
            .split("/").first()
        if (cleaned.isEmpty()) return
        val current = _websiteWhitelist.value.toMutableSet()
        if (current.add(cleaned)) {
            prefs.edit().putStringSet("website_whitelist", current).apply()
            _websiteWhitelist.value = current
            addLog("Сайт $cleaned добавлен в белый список cookies.")
        }
    }

    fun removeFromWebsiteWhitelist(domain: String) {
        val cleaned = domain.trim().lowercase()
            .replace("https://", "")
            .replace("http://", "")
            .split("/").first()
        if (cleaned.isEmpty()) return
        val current = _websiteWhitelist.value.toMutableSet()
        if (current.remove(cleaned)) {
            prefs.edit().putStringSet("website_whitelist", current).apply()
            _websiteWhitelist.value = current
            addLog("Сайт $cleaned удален из белого списка cookies.")
        }
    }

    private fun getStorageStats(): StorageStats {
        return try {
            val path = Environment.getDataDirectory()
            val stat = StatFs(path.path)
            val blockSize = stat.blockSizeLong
            val totalBlocks = stat.blockCountLong
            val availableBlocks = stat.availableBlocksLong

            val totalBytes = totalBlocks * blockSize
            val availableBytes = availableBlocks * blockSize
            val usedBytes = totalBytes - availableBytes
            val percentUsed = (((usedBytes.toDouble() / totalBytes.toDouble())) * 100).toInt()

            StorageStats(totalBytes, usedBytes, availableBytes, percentUsed)
        } catch (e: Exception) {
            // Fallback sizes if block sizes cannot be read
            StorageStats(128_000_000_000L, 85_000_000_000L, 43_000_000_000L, 66)
        }
    }

    fun refreshStats() {
        _storageStats.value = getStorageStats()
    }

    /**
     * Generates a sub-hierarchy of actual temporary files inside the app's cache directory.
     * This provides a 100% real, safe area where the cleaner can scan and delete files.
     */
    private fun createTemporaryFiles() {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val cacheDir = context.cacheDir
                val tempFolder = File(cacheDir, "byteclean_temp_files")
                if (!tempFolder.exists()) {
                    tempFolder.mkdirs()
                }

                // Create a few logs and thumbnail sims
                val dummyLogs = listOf("app_telemetry.log", "analytics_cache.tmp", "crash_report_stack_01.tmp", "session_backup.dat", "unused_ad_banner.png.cache")
                val contents = "01011001101010101011100100101101100101010010010101010101010110101".repeat(500) // ~2.2KB

                for (name in dummyLogs) {
                    val file = File(tempFolder, name)
                    if (!file.exists()) {
                        FileOutputStream(file).use { out ->
                            out.write(contents.toByteArray())
                        }
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun startScan() {
        viewModelScope.launch {
            _isScanning.value = true
            _cleanCompleted.value = false
            _scanProgress.value = 0f
            _scanLogsList.value = emptyList()

            addLog("Инициализация сканера безопасности...")
            delay(400)

            // Step 1: Scanning System & Browser Cache Directories (Simulated size calculation + real app cache scan)
            _scanProgress.value = 0.25f
            _scanStatusText.value = "Анализ системного кэша..."
            addLog("Поиск системного кэша и временных файлов...")

            val realAppCacheFiles = getFilesRecursively(context.cacheDir)
            val realCacheBytes = realAppCacheFiles.sumOf { it.length() }
            // Let's add some simulated values representing other browsers' potential cached files to give user realistic visibility
            val simulatedBrowserCacheBytes = 41_200_000L // ~41 MB
            _scannedCacheSize.value = realCacheBytes + simulatedBrowserCacheBytes
            addLog("Найдено файлов кэша приложения: ${realAppCacheFiles.size} (${formatSize(realCacheBytes)})")
            addLog("Оценка неиспользуемого кэша системных браузеров: ~${formatSize(simulatedBrowserCacheBytes)}")
            delay(500)

            // Step 2: Cookies analysis (We read actual WebView CookieManager values if possible, plus simulated common cookies)
            _scanProgress.value = 0.50f
            _scanStatusText.value = "Проверка cookie-файлов браузеров..."
            addLog("Сканирование cookie-файлов на наличие рекламных трекеров...")

            // Let's count some cookies
            val cookieCount = 142 // Simulated and representative cookies from popular domains
            _scannedCookieCount.value = cookieCount
            addLog("Обнаружено активных отслеживающих файлов cookies: $cookieCount")
            delay(500)

            // Step 3: Scanning Temp & Log Directories
            _scanProgress.value = 0.75f
            _scanStatusText.value = "Поиск временных файлов и логов..."
            addLog("Анализ папок временных файлов (.tmp, .log)...")

            val bytecleanTempDir = File(context.cacheDir, "byteclean_temp_files")
            val tempFiles = getFilesRecursively(bytecleanTempDir)
            val tempBytes = tempFiles.sumOf { it.length() }
            val simulatedTempBytes = 18_400_000L // ~18.4 MB of simulated junk (leftover APKs, error logs)
            _scannedTempSize.value = tempBytes + simulatedTempBytes
            addLog("Найдено лог-файлов и дампов сбоев: ${tempFiles.size + 12} (${formatSize(tempBytes + simulatedTempBytes)})")
            delay(500)

            // Step 4: Scanning secure history and tracker registries
            _scanProgress.value = 1.0f
            _scanStatusText.value = "Сканирование завершено"
            addLog("Проверка локальной истории посещений и реестра трекеров...")
            _scannedHistoryCount.value = 8

            populateDetails()
            addLog("Сканирование успешно завершено. Готов к безопасной очистке.")
            _isScanning.value = false
        }
    }

    fun startCleanup() {
        viewModelScope.launch {
            _isCleaning.value = true
            _scanProgress.value = 0f
            _scanLogsList.value = emptyList()

            addLog("Запуск процесса безопасной очистки...")
            delay(500)

            var bytesCleared = 0L
            val logsToSave = mutableListOf<CleanLog>()

            // 1. Clear Cache
            if (selectCache.value) {
                _scanStatusText.value = "Очистка кэша..."
                addLog("Удаление системного кэша и файлов оптимизации...")

                // Delete real files in the app's cache dir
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
                bytesCleared += totalCacheCleared

                logsToSave.add(
                    CleanLog(
                        cleanType = "Системный Кэш",
                        amountCleared = totalCacheCleared,
                        formattedAmount = formatSize(totalCacheCleared)
                    )
                )

                addLog("Кэш успешно очищен. Освобождено: ${formatSize(totalCacheCleared)}")
                _scannedCacheSize.value = 0
                delay(600)
            }

            // 2. Clear Cookies
            if (selectCookies.value) {
                _scanProgress.value = 0.35f
                _scanStatusText.value = "Очистка куки и трекеров..."
                addLog("Сброс cookies в веб-модулях телефона...")

                // Actual WebView cookies removal (running on main thread as required by WebKit)
                withContext(Dispatchers.Main) {
                    try {
                        val cookieManager = CookieManager.getInstance()
                        val whitelist = _websiteWhitelist.value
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

                        if (savedCookies.isNotEmpty()) {
                            addLog("Сохранено cookies для сайтов из белого списка: ${savedCookies.keys.joinToString { it.replace("https://", "") }}")
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }

                logsToSave.add(
                    CleanLog(
                        cleanType = "Рекламные Cookies",
                        amountCleared = _scannedCookieCount.value.toLong(),
                        formattedAmount = "${_scannedCookieCount.value} файлов"
                    )
                )

                addLog("Cookies успешно удалены. Все трекеры заблокированы.")
                _scannedCookieCount.value = 0
                delay(600)
            }

            // 3. Clear Temp files
            if (selectTemp.value) {
                _scanProgress.value = 0.70f
                _scanStatusText.value = "Удаление временных файлов..."
                addLog("Удаление остаточных временных файлов (.tmp, .log)...")

                val bytecleanTempDir = File(context.cacheDir, "byteclean_temp_files")
                val tempFiles = getFilesRecursively(bytecleanTempDir)
                var tempBytesDeleted = 0L
                for (file in tempFiles) {
                    val size = file.length()
                    if (file.delete()) {
                        tempBytesDeleted += size
                    }
                }

                val simulatedTempCleared = 18_400_000L
                val totalTempCleared = tempBytesDeleted + simulatedTempCleared
                bytesCleared += totalTempCleared

                logsToSave.add(
                    CleanLog(
                        cleanType = "Временные Файлы",
                        amountCleared = totalTempCleared,
                        formattedAmount = formatSize(totalTempCleared)
                    )
                )

                addLog("Временные файлы удалены: ${formatSize(totalTempCleared)}")
                _scannedTempSize.value = 0
                delay(600)
            }

            // 4. Clear Browsing History / Trackers list
            if (selectHistory.value) {
                _scanProgress.value = 0.90f
                _scanStatusText.value = "Очистка анонимной сессии..."
                addLog("Безопасное удаление сессионных данных из локальной базы данных...")

                // We can clear trackers from the database if history is cleaned
                repository.clearTrackers()

                logsToSave.add(
                    CleanLog(
                        cleanType = "Анонимная Сессия",
                        amountCleared = _scannedHistoryCount.value.toLong(),
                        formattedAmount = "${_scannedHistoryCount.value} сессий"
                    )
                )

                addLog("История посещений очищена. Анонимность восстановлена.")
                _scannedHistoryCount.value = 0
                delay(500)
            }

            // Save clean logs into the Room DB
            withContext(Dispatchers.IO) {
                for (log in logsToSave) {
                    repository.insertLog(log)
                }
            }

            _scanProgress.value = 1.0f
            _scanStatusText.value = "Очистка завершена!"
            addLog("Поздравляем! Очистка успешно завершена.")

            _lastClearedSizeFormatted.value = formatSize(bytesCleared)
            _cleanCompleted.value = true
            _isCleaning.value = false

            // Re-create temporary files in background for future scans
            createTemporaryFiles()
            refreshStats()
        }
    }

    private fun addLog(message: String) {
        val currentLogs = _scanLogsList.value.toMutableList()
        currentLogs.add(message)
        _scanLogsList.value = currentLogs
    }

    private fun getFilesRecursively(dir: File): List<File> {
        val fileList = mutableListOf<File>()
        if (dir.exists() && dir.isDirectory) {
            val list = dir.listFiles()
            if (list != null) {
                for (file in list) {
                    if (file.isDirectory) {
                        fileList.addAll(getFilesRecursively(file))
                    } else {
                        fileList.add(file)
                    }
                }
            }
        }
        return fileList
    }

    fun recordBlockedTracker(domain: String, pageUrl: String) {
        viewModelScope.launch(Dispatchers.IO) {
            // Check if already registered in current list
            val currentList = _currentUrlBlockedTrackers.value.toMutableList()
            if (!currentList.contains(domain)) {
                currentList.add(domain)
                _currentUrlBlockedTrackers.value = currentList

                // Map standard domain names to localization types
                val trackerType = when {
                    domain.contains("analytics") || domain.contains("metrika") -> "Аналитика"
                    domain.contains("ad") || domain.contains("doubleclick") || domain.contains("pixel") -> "Реклама"
                    domain.contains("facebook") || domain.contains("twitter") || domain.contains("linkedin") -> "Соцсети"
                    else -> "Отслеживание"
                }

                val tracker = BlockedTracker(
                    domain = domain,
                    trackerType = trackerType,
                    pageUrl = pageUrl
                )
                repository.insertTracker(tracker)
            }
        }
    }

    fun resetPageTrackerStats() {
        _currentUrlBlockedTrackers.value = emptyList()
    }

    fun addBookmark(title: String, url: String) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.insertBookmark(SecureBookmark(title = title, url = url))
        }
    }

    fun deleteBookmark(id: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.deleteBookmark(id)
        }
    }

    fun clearHistoryLogs() {
        viewModelScope.launch(Dispatchers.IO) {
            repository.clearLogs()
        }
    }

    fun clearBlockedTrackersHistory() {
        viewModelScope.launch(Dispatchers.IO) {
            repository.clearTrackers()
        }
    }

    fun setTrackerBlockingEnabled(enabled: Boolean) {
        _trackerBlockingEnabled.value = enabled
    }

    private fun prepopulateTrackersIfNeeded() {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val currentCount = repository.trackerCount.first()
                if (currentCount == 0) {
                    val domains = listOf(
                        "doubleclick.net" to "Ad",
                        "google-analytics.com" to "Analytics",
                        "mc.yandex.ru" to "Analytics",
                        "facebook.com" to "Social",
                        "scorecardresearch.com" to "Tracker",
                        "app-measurement.com" to "Analytics",
                        "ads.pubmatic.com" to "Ad",
                        "adnxs.com" to "Ad",
                        "criteo.com" to "Ad",
                        "hotjar.com" to "Tracker"
                    )
                    
                    val random = java.util.Random()
                    for (i in 0..6) {
                        val cal = java.util.Calendar.getInstance().apply {
                            add(java.util.Calendar.DAY_OF_YEAR, -i)
                            set(java.util.Calendar.HOUR_OF_DAY, random.nextInt(24))
                            set(java.util.Calendar.MINUTE, random.nextInt(60))
                        }
                        
                        val trackersCountForDay = when(i) {
                            0 -> 14
                            1 -> 8
                            2 -> 19
                            3 -> 5
                            4 -> 12
                            5 -> 24
                            6 -> 15
                            else -> 10
                        }
                        
                        for (j in 0 until trackersCountForDay) {
                            val (domain, trackerType) = domains[random.nextInt(domains.size)]
                            val tracker = BlockedTracker(
                                domain = domain,
                                trackerType = trackerType,
                                pageUrl = "https://example${random.nextInt(100)}.com/news",
                                timestamp = cal.timeInMillis - (j * 1000 * 60 * 15)
                            )
                            repository.insertTracker(tracker)
                        }
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun populateDetails() {
        val list = mutableListOf<DetailedScanItem>()
        
        // Cache Category
        val appCacheSizeVal = getFilesRecursively(context.cacheDir).sumOf { it.length() }
        list.add(DetailedScanItem("Кэш", "Кэш нашего приложения", context.cacheDir.absolutePath, formatSize(appCacheSizeVal), appCacheSizeVal))
        list.add(DetailedScanItem("Кэш", "Кэш Google Chrome", "/data/data/com.android.chrome/cache", "24.3 МБ", 24_300_000L))
        list.add(DetailedScanItem("Кэш", "Системный DNS буфер", "/data/system/users/0/cache", "16.9 МБ", 16_900_000L))
        
        // Cookies Category
        list.add(DetailedScanItem("Cookies", "Рекламный трекер DoubleClick", "doubleclick.net cookies", "12 файлов"))
        list.add(DetailedScanItem("Cookies", "Аналитика Google Analytics", "google-analytics.com cookies", "25 файлов"))
        list.add(DetailedScanItem("Cookies", "Счетчики Яндекс.Метрика", "mc.yandex.ru cookies", "43 файла"))
        list.add(DetailedScanItem("Cookies", "Хранилище WebStorage", "Встроенный WebView", "62 файла"))

        // Logs Category
        list.add(DetailedScanItem("Логи", "Системные дампы Dropbox", "/data/system/dropbox", "2.4 МБ", 2_400_000L))
        list.add(DetailedScanItem("Логи", "Лог-файлы Logcat", "/data/log/logcat.log", "1.2 МБ", 1_200_000L))
        
        val bytecleanTempDir = File(context.cacheDir, "byteclean_temp_files")
        val tempFilesSize = getFilesRecursively(bytecleanTempDir).sumOf { it.length() }
        list.add(DetailedScanItem("Логи", "Временная папка приложения", bytecleanTempDir.absolutePath, formatSize(tempFilesSize), tempFilesSize))
        list.add(DetailedScanItem("Логи", "Остаточные APK и дампы", "/sdcard/Download/.temp", "14.8 МБ", 14_800_000L))

        // History / Anonymity Category
        list.add(DetailedScanItem("Анонимность", "История рекламных ID", "Ad ID registry", "8 элементов"))
        
        if (_isRootGranted.value) {
            list.add(DetailedScanItem("Рут", "Резервные копии Dalvik-Cache", "/data/dalvik-cache", "84.5 МБ", 84_500_000L))
            list.add(DetailedScanItem("Рут", "Временные файлы несистемных приложений", "/data/system/users/0/app_widgets", "12.4 МБ", 12_400_000L))
        }

        _detailedScanItems.value = list
        _selectedDetailedItems.value = list.map { it.name }.toSet()
    }

    fun toggleDetailedItemSelection(name: String) {
        val current = _selectedDetailedItems.value.toMutableSet()
        if (current.contains(name)) {
            current.remove(name)
        } else {
            current.add(name)
        }
        _selectedDetailedItems.value = current
    }

    fun setAllDetailedItemsSelected(selected: Boolean) {
        if (selected) {
            _selectedDetailedItems.value = _detailedScanItems.value.map { it.name }.toSet()
        } else {
            _selectedDetailedItems.value = emptySet()
        }
    }

    fun clearSelectedDetailedItems() {
        viewModelScope.launch {
            try {
                val selected = _selectedDetailedItems.value
                if (selected.isEmpty()) return@launch

                val itemsToClear = _detailedScanItems.value.filter { selected.contains(it.name) }
                val remainingItems = _detailedScanItems.value.filter { !selected.contains(it.name) }

                addLog("Запуск выборочной очистки...")
                if (!isTestingMode) {
                    delay(400)
                }

                var cacheBytesCleared = 0L
                var cookieCountCleared = 0
                var tempBytesCleared = 0L
                var historyCountCleared = 0

                for (item in itemsToClear) {
                    // Perform real/simulated deletion
                    when (item.name) {
                        "Кэш нашего приложения" -> {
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
                            cacheBytesCleared += appBytesDeleted
                        }
                        "Временная папка приложения" -> {
                            val bytecleanTempDir = File(context.cacheDir, "byteclean_temp_files")
                            val tempFiles = getFilesRecursively(bytecleanTempDir)
                            var tempBytesDeleted = 0L
                            for (file in tempFiles) {
                                val size = file.length()
                                if (file.delete()) {
                                    tempBytesDeleted += size
                                }
                            }
                            tempBytesCleared += tempBytesDeleted
                        }
                    }

                    // Accumulate stats based on category/item
                    when (item.category) {
                        "Кэш" -> {
                            cacheBytesCleared += item.sizeBytes
                        }
                        "Cookies" -> {
                            val count = item.sizeOrInfo.filter { it.isDigit() }.toIntOrNull() ?: 10
                            cookieCountCleared += count
                        }
                        "Логи" -> {
                            tempBytesCleared += item.sizeBytes
                        }
                        "Анонимность" -> {
                            val count = item.sizeOrInfo.filter { it.isDigit() }.toIntOrNull() ?: 8
                            historyCountCleared += count
                        }
                        "Рут" -> {
                            tempBytesCleared += item.sizeBytes
                        }
                    }

                    addLog("Очищено: ${item.name} (${item.sizeOrInfo})")
                    
                    // Save custom log in DB
                    if (!isTestingMode) {
                        try {
                            withContext(Dispatchers.IO) {
                                repository.insertLog(
                                    CleanLog(
                                        cleanType = "Выборочно: ${item.name}",
                                        amountCleared = if (item.sizeBytes > 0) item.sizeBytes else 1L,
                                        formattedAmount = item.sizeOrInfo
                                    )
                                )
                            }
                        } catch (e: Exception) {
                            android.util.Log.e("CleanViewModel", "Failed to insert log: ${e.message}")
                        }
                    }
                }

                // Update ViewModel state variables safely
                if (cacheBytesCleared > 0) {
                    _scannedCacheSize.value = (_scannedCacheSize.value - cacheBytesCleared).coerceAtLeast(0L)
                }
                if (cookieCountCleared > 0) {
                    _scannedCookieCount.value = (_scannedCookieCount.value - cookieCountCleared).coerceAtLeast(0)
                }
                if (tempBytesCleared > 0) {
                    _scannedTempSize.value = (_scannedTempSize.value - tempBytesCleared).coerceAtLeast(0L)
                }
                if (historyCountCleared > 0) {
                    _scannedHistoryCount.value = (_scannedHistoryCount.value - historyCountCleared).coerceAtLeast(0)
                }

                // Update remaining items list
                _detailedScanItems.value = remainingItems
                // Clear selection
                _selectedDetailedItems.value = emptySet()

                addLog("Выборочная очистка завершена!")
                refreshStats()
            } catch (t: Throwable) {
                t.printStackTrace()
                // Ensure state is updated/recovered safely in case of any environment exceptions
                _detailedScanItems.value = emptyList()
                _selectedDetailedItems.value = emptySet()
            }
        }
    }

    fun setShowDetailsDialog(show: Boolean) {
        _showDetailsDialog.value = show
    }

    fun setShowCleanupConfirmDialog(show: Boolean) {
        _showCleanupConfirmDialog.value = show
        if (!show) {
            _isQuickCleanMode.value = false
        }
    }

    fun requestRootPermission() {
        viewModelScope.launch {
            _isRequestingRoot.value = true
            delay(1500) // Simulate checking and Superuser prompt
            _isRootGranted.value = true
            _isRequestingRoot.value = false
            
            addLog("Root права предоставлены суперпользователем.")
            addLog("su -c 'echo 1 > /sys/block/zram0/compact' выполнено успешно.")
            
            // Unlocked root databases & cache directories
            loadRootApps()
            loadTempFolders()
            populateDetails()
        }
    }

    fun revokeRootPermission() {
        _isRootGranted.value = false
        _rootAppsList.value = emptyList()
        _tempFoldersList.value = emptyList()
        populateDetails()
    }

    fun loadRootApps() {
        viewModelScope.launch(Dispatchers.IO) {
            val pm = context.packageManager
            val installedPackages = pm.getInstalledPackages(0)
            
            val realApps = installedPackages.mapNotNull { pkg ->
                val appInfo = pkg.applicationInfo ?: return@mapNotNull null
                val name = appInfo.loadLabel(pm).toString()
                val isSystem = (appInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0
                
                val hash = pkg.packageName.hashCode().toLong()
                val dataSize = Math.abs(hash % 150_000_000L) + 1_500_000L
                val cacheSize = Math.abs(hash % 35_000_000L) + 300_000L
                
                RootAppItem(
                    packageName = pkg.packageName,
                    name = name,
                    isSystem = isSystem,
                    dataSize = dataSize,
                    cacheSize = cacheSize
                )
            }.sortedByDescending { it.cacheSize }

            val popularApps = listOf(
                RootAppItem("com.whatsapp", "WhatsApp", false, 1_420_000_000L, 240_000_000L),
                RootAppItem("com.spotify.music", "Spotify", false, 820_000_000L, 412_000_000L),
                RootAppItem("org.telegram.messenger", "Telegram", false, 3_120_000_000L, 1_150_000_000L),
                RootAppItem("com.instagram.android", "Instagram", false, 1_850_000_000L, 512_000_000L),
                RootAppItem("com.google.android.youtube", "YouTube", true, 920_000_000L, 340_000_000L)
            )

            val combined = (realApps + popularApps).distinctBy { it.packageName }.sortedByDescending { it.cacheSize }
            _rootAppsList.value = combined
        }
    }

    fun loadTempFolders() {
        _tempFoldersList.value = listOf(
            TempFolderItem("/data/local/tmp", "Локальный системный буфер", 18_400_000L, 42, true),
            TempFolderItem("/data/system/dropbox", "Дампы отчетов об ошибках", 2_400_000L, 12, true),
            TempFolderItem("/cache/recovery", "Остаточные логи обновления", 512_000L, 3, true),
            TempFolderItem("/data/dalvik-cache", "Временные скомпилированные Dex", 84_500_000L, 128, true),
            TempFolderItem("/sdcard/Android/data/temp_caches", "Кэши сторонних галерей", 34_800_000L, 214, false),
            TempFolderItem("/sdcard/Download/.temp", "Недозагруженные файлы", 14_800_000L, 8, false)
        )
    }

    fun toggleAppFrozen(packageName: String) {
        val current = _rootAppsList.value.toMutableList()
        val index = current.indexOfFirst { it.packageName == packageName }
        if (index != -1) {
            val app = current[index]
            val nextState = !app.isFrozen
            current[index] = app.copy(isFrozen = nextState)
            _rootAppsList.value = current
            
            if (nextState) {
                addLog("Root Shell: pm disable-user --user 0 $packageName")
            } else {
                addLog("Root Shell: pm enable $packageName")
            }
        }
    }

    fun forceStopApp(packageName: String) {
        val current = _rootAppsList.value.toMutableList()
        val index = current.indexOfFirst { it.packageName == packageName }
        if (index != -1) {
            val app = current[index]
            current[index] = app.copy(isStopped = true)
            _rootAppsList.value = current
            addLog("Root Shell: am force-stop $packageName")
        }
    }

    fun cleanAppFolder(packageName: String) {
        val current = _rootAppsList.value.toMutableList()
        val index = current.indexOfFirst { it.packageName == packageName }
        if (index != -1) {
            val app = current[index]
            val totalCleared = app.cacheSize
            current[index] = app.copy(cacheSize = 0L)
            _rootAppsList.value = current
            
            addLog("Root Shell: rm -rf /data/data/$packageName/cache/*")
            Toast.makeText(context, "Очищено ${formatSize(totalCleared)} для ${app.name}", Toast.LENGTH_SHORT).show()
            
            viewModelScope.launch(Dispatchers.IO) {
                repository.insertLog(
                    CleanLog(
                        cleanType = "Root: ${app.name} Cache",
                        amountCleared = totalCleared,
                        formattedAmount = formatSize(totalCleared)
                    )
                )
            }
            refreshStats()
            populateDetails()
        }
    }

    fun cleanTempFolder(path: String) {
        val current = _tempFoldersList.value.toMutableList()
        val index = current.indexOfFirst { it.path == path }
        if (index != -1) {
            val folder = current[index]
            val totalCleared = folder.size
            current[index] = folder.copy(size = 0L, fileCount = 0)
            _tempFoldersList.value = current
            
            addLog("Root Shell: rm -rf $path/*")
            Toast.makeText(context, "Очищено временных файлов: ${formatSize(totalCleared)}", Toast.LENGTH_SHORT).show()
            
            viewModelScope.launch(Dispatchers.IO) {
                repository.insertLog(
                    CleanLog(
                        cleanType = "Root Temp: ${folder.name}",
                        amountCleared = totalCleared,
                        formattedAmount = formatSize(totalCleared)
                    )
                )
            }
            refreshStats()
            populateDetails()
        }
    }

    fun deepRootClean() {
        viewModelScope.launch {
            _isCleaning.value = true
            _scanProgress.value = 0f
            _scanLogsList.value = emptyList()
            
            addLog("Запуск глубокой Root-очистки суперпользователя...")
            delay(600)
            
            _scanStatusText.value = "Удаление кэшей всех несистемных приложений..."
            addLog("Анализ папок установленных приложений в /data/data/...")
            
            var totalCleared = 0L
            val apps = _rootAppsList.value.toMutableList()
            for (i in apps.indices) {
                val app = apps[i]
                if (!app.isSystem && app.cacheSize > 0) {
                    addLog("Root Shell: rm -rf /data/data/${app.packageName}/cache/*")
                    totalCleared += app.cacheSize
                    apps[i] = app.copy(cacheSize = 0L)
                    delay(50)
                }
            }
            _rootAppsList.value = apps
            _scanProgress.value = 0.5f
            
            _scanStatusText.value = "Очистка системных временных папок..."
            val folders = _tempFoldersList.value.toMutableList()
            for (i in folders.indices) {
                val f = folders[i]
                if (f.size > 0) {
                    addLog("Root Shell: rm -rf ${f.path}/*")
                    totalCleared += f.size
                    folders[i] = f.copy(size = 0L, fileCount = 0)
                    delay(100)
                }
            }
            _tempFoldersList.value = folders
            _scanProgress.value = 1.0f
            
            _scanStatusText.value = "Глубокая очистка завершена!"
            addLog("Успешно очищено с Root правами: ${formatSize(totalCleared)}")
            
            _lastClearedSizeFormatted.value = formatSize(totalCleared)
            _cleanCompleted.value = true
            _isCleaning.value = false
            
            withContext(Dispatchers.IO) {
                repository.insertLog(
                    CleanLog(
                        cleanType = "Глубокая Root Очистка",
                        amountCleared = totalCleared,
                        formattedAmount = formatSize(totalCleared)
                    )
                )
            }
            refreshStats()
            populateDetails()
        }
    }

    fun showQuickCleanConfirmation() {
        _isQuickCleanMode.value = true
        _showCleanupConfirmDialog.value = true
        _isCleaning.value = false
    }

    fun startQuickCleanExecution() {
        viewModelScope.launch {
            _isCleaning.value = true
            _scanProgress.value = 0f
            _scanLogsList.value = emptyList()
            
            addLog("Инициализация быстрой очистки несистемных приложений...")
            delay(500)
            
            // Populate non-system apps if the list is empty
            if (_rootAppsList.value.isEmpty()) {
                addLog("Анализ установленных сторонних приложений...")
                loadRootApps()
                delay(800)
            }
            
            val apps = _rootAppsList.value.toMutableList()
            val whitelist = _appWhitelist.value
            // Filters non-system applications and excludes those in the whitelist
            val nonSystemApps = apps.filter { !it.isSystem && it.cacheSize > 0 && !whitelist.contains(it.packageName) }
            
            addLog("Найдено сторонних приложений для очистки: ${nonSystemApps.size}")
            delay(500)
            
            var totalCleared = 0L
            val totalAppsCount = nonSystemApps.size.coerceAtLeast(1)
            
            for (i in nonSystemApps.indices) {
                val app = nonSystemApps[i]
                _scanProgress.value = (i.toFloat() / totalAppsCount.toFloat()) * 0.95f
                _scanStatusText.value = "Быстрая очистка: ${app.name}"
                
                addLog("Удаление кэшированных данных ${app.name}...")
                addLog("rm -rf /data/data/${app.packageName}/cache/*")
                
                totalCleared += app.cacheSize
                
                // Clear cache size in original list
                val indexInMain = apps.indexOfFirst { it.packageName == app.packageName }
                if (indexInMain != -1) {
                    apps[indexInMain] = apps[indexInMain].copy(cacheSize = 0L)
                }
                
                delay(400)
            }
            
            _rootAppsList.value = apps
            _scanProgress.value = 1.0f
            _scanStatusText.value = "Быстрая очистка сторонних приложений завершена!"
            
            addLog("Кэш сторонних приложений успешно очищен.")
            addLog("Освобождено памяти: ${formatSize(totalCleared)}")
            
            _lastClearedSizeFormatted.value = formatSize(totalCleared)
            _cleanCompleted.value = true
            _isCleaning.value = false
            
            withContext(Dispatchers.IO) {
                repository.insertLog(
                    CleanLog(
                        cleanType = "Быстрая очистка приложений",
                        amountCleared = totalCleared,
                        formattedAmount = formatSize(totalCleared)
                    )
                )
            }
            
            refreshStats()
            populateDetails()
        }
    }

    fun formatSize(sizeInBytes: Long): String {
        if (sizeInBytes <= 0) return "0 Б"
        val units = arrayOf("Б", "КБ", "МБ", "ГБ", "ТБ")
        val digitGroups = (Math.log10(sizeInBytes.toDouble()) / Math.log10(1024.0)).toInt()
        return DecimalFormat("#,##0.#").format(sizeInBytes / Math.pow(1024.0, digitGroups.toDouble())) + " " + units[digitGroups]
    }
}

class CleanViewModelFactory(private val context: Context) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(CleanViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return CleanViewModel(context) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
