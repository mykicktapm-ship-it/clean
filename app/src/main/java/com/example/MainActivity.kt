package com.example

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.webkit.CookieManager
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebStorage
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.BrowserNotSupported
import androidx.compose.material.icons.filled.CleanHands
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Smartphone
import androidx.compose.material.icons.filled.Web
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.foundation.interaction.MutableInteractionSource
import java.util.Calendar
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.CleanLog
import com.example.ui.CleanViewModel
import com.example.ui.CleanViewModelFactory
import com.example.ui.theme.CardStroke
import com.example.ui.theme.CoralRed
import com.example.ui.theme.DarkGraphite
import com.example.ui.theme.DeepObsidian
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.LaserBlue
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.NeonTeal
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.RoyalPurple
import com.example.ui.theme.LavenderSoft
import com.example.ui.theme.DarkPurple
import com.example.ui.theme.DarkLavenderText
import com.example.ui.theme.DeepNavyText
import com.example.ui.theme.StealthDarkBg
import androidx.compose.material.icons.filled.Cookie
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Android
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.ArrowDropUp
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material3.TextButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material.icons.filled.Warning
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.Person
import kotlinx.coroutines.launch
import java.io.ByteArrayInputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                val context = LocalContext.current
                val viewModel: CleanViewModel = viewModel(
                    factory = CleanViewModelFactory(context.applicationContext)
                )
                MainAppScreen(viewModel)
            }
        }
    }
}

@Composable
fun MainAppScreen(viewModel: CleanViewModel) {
    var selectedTab by remember { mutableStateOf(0) }
    val tabs = listOf("Очистка", "Браузер", "Анонимность", "История")

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .background(DeepObsidian),
        contentWindowInsets = WindowInsets(0),
        bottomBar = {
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = DarkGraphite,
                contentColor = TextPrimary,
                indicator = { tabPositions ->
                    TabRowDefaults.SecondaryIndicator(
                        Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                        color = NeonTeal
                    )
                },
                modifier = Modifier
                    .navigationBarsPadding()
                    .testTag("app_navigation_tabs")
            ) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        text = {
                            Text(
                                text = title,
                                fontSize = 14.sp,
                                fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Medium
                            )
                        },
                        icon = {
                            Icon(
                                imageVector = when (index) {
                                    0 -> Icons.Default.CleanHands
                                    1 -> Icons.Default.Web
                                    2 -> Icons.Default.Shield
                                    else -> Icons.Default.History
                                },
                                contentDescription = title,
                                tint = if (selectedTab == index) NeonTeal else TextSecondary
                            )
                        }
                    )
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .background(DeepObsidian)
        ) {
            // Screen Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(DarkGraphite)
                    .statusBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Security,
                        contentDescription = "Shield Logo",
                        tint = NeonTeal,
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "SYSTEM GUARD",
                            color = RoyalPurple,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(bottom = 2.dp)
                        )
                        Text(
                            text = "Cookie & Cache Cleaner",
                            color = TextPrimary,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .background(LavenderSoft, shape = RoundedCornerShape(20.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = "Profile",
                        tint = DarkPurple,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            // Tab contents
            Box(modifier = Modifier.fillMaxSize()) {
                when (selectedTab) {
                    0 -> CleanerTabScreen(viewModel)
                    1 -> PrivateBrowserTabScreen(viewModel)
                    2 -> PrivacyCenterTabScreen(viewModel)
                    3 -> CleanupHistoryTabScreen(viewModel, onNavigateToScan = { selectedTab = 0 })
                }
            }
        }
    }
}

@Composable
fun CleanerTabScreen(viewModel: CleanViewModel) {
    val stats by viewModel.storageStats.collectAsState()
    val isScanning by viewModel.isScanning.collectAsState()
    val isCleaning by viewModel.isCleaning.collectAsState()
    val progress by viewModel.scanProgress.collectAsState()
    val statusText by viewModel.scanStatusText.collectAsState()
    val logsList by viewModel.scanLogsList.collectAsState()

    val scannedCacheSize by viewModel.scannedCacheSize.collectAsState()
    val scannedCookieCount by viewModel.scannedCookieCount.collectAsState()
    val scannedTempSize by viewModel.scannedTempSize.collectAsState()
    val scannedHistoryCount by viewModel.scannedHistoryCount.collectAsState()

    val selectCache by viewModel.selectCache.collectAsState()
    val selectCookies by viewModel.selectCookies.collectAsState()
    val selectTemp by viewModel.selectTemp.collectAsState()
    val selectHistory by viewModel.selectHistory.collectAsState()

    val cleanCompleted by viewModel.cleanCompleted.collectAsState()
    val lastClearedSizeFormatted by viewModel.lastClearedSizeFormatted.collectAsState()

    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()

    // Auto-scroll the log console to the bottom on new messages
    LaunchedEffect(logsList.size) {
        if (logsList.isNotEmpty()) {
            coroutineScope.launch {
                listState.animateScrollToItem(logsList.size - 1)
            }
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item { Spacer(modifier = Modifier.height(20.dp)) }

        // Telemetry Ring
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                colors = CardDefaults.cardColors(containerColor = DarkGraphite),
                border = BorderStroke(1.dp, CardStroke),
                shape = RoundedCornerShape(28.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(180.dp)
                            .padding(10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        val progressAngle = (stats.percentUsed.toFloat() / 100f) * 360f
                        val sweepColor = if (stats.percentUsed > 80) CoralRed else NeonTeal

                        Canvas(modifier = Modifier.fillMaxSize()) {
                            // Outer decorative track ring with 30% opacity
                            drawCircle(
                                color = LaserBlue.copy(alpha = 0.3f),
                                style = Stroke(width = 12.dp.toPx(), cap = StrokeCap.Round)
                            )
                            // Active sweep arc
                            drawArc(
                                color = sweepColor,
                                startAngle = -90f,
                                sweepAngle = progressAngle,
                                useCenter = false,
                                style = Stroke(width = 12.dp.toPx(), cap = StrokeCap.Round),
                                size = Size(size.width, size.height)
                            )
                        }

                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "${stats.percentUsed}%",
                                color = NeonTeal,
                                fontSize = 42.sp,
                                fontWeight = FontWeight.Light,
                                fontFamily = FontFamily.SansSerif
                            )
                            Text(
                                text = "Память занята",
                                color = TextSecondary,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Свободно: ${viewModel.formatSize(stats.availableBytes)}",
                                color = NeonTeal,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Badges under the ring
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Badge 1
                        Box(
                            modifier = Modifier
                                .background(LaserBlue, shape = RoundedCornerShape(20.dp))
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = if (stats.percentUsed > 80) "Хранилище заполнено" else "Хранилище в норме",
                                color = DeepNavyText,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        // Badge 2
                        Box(
                            modifier = Modifier
                                .background(LavenderSoft, shape = RoundedCornerShape(20.dp))
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = "Макс. Оптимизация",
                                color = DarkLavenderText,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(10.dp)) }

        item {
            StorageBreakdownDashboard(
                viewModel = viewModel,
                scannedCacheSize = scannedCacheSize,
                scannedCookieCount = scannedCookieCount,
                scannedTempSize = scannedTempSize,
                cleanCompleted = cleanCompleted
            )
        }

        item { Spacer(modifier = Modifier.height(10.dp)) }

        // Stealth Mode / Privacy Block
        item {
            if (!isScanning && !isCleaning && !cleanCompleted) {
                var stealthModeActive by remember { mutableStateOf(true) }
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp)
                        .clickable { stealthModeActive = !stealthModeActive },
                    colors = CardDefaults.cardColors(containerColor = StealthDarkBg),
                    shape = RoundedCornerShape(28.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .background(NeonTeal, shape = RoundedCornerShape(24.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Shield,
                                    contentDescription = "Shield with Heart",
                                    tint = Color.White,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(16.dp))
                            Column {
                                Text(
                                    text = "Режим Скрытности",
                                    color = Color.White,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = if (stealthModeActive) "Блокировщик трекеров активен" else "Блокировщик трекеров выключен",
                                    color = Color.White.copy(alpha = 0.7f),
                                    fontSize = 12.sp
                                )
                            }
                        }
                        
                        // Custom switch track
                        Box(
                            modifier = Modifier
                                .width(48.dp)
                                .height(26.dp)
                                .background(
                                    color = if (stealthModeActive) LaserBlue else Color.Gray.copy(alpha = 0.5f),
                                    shape = RoundedCornerShape(13.dp)
                                )
                                .padding(2.dp),
                            contentAlignment = if (stealthModeActive) Alignment.CenterEnd else Alignment.CenterStart
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(22.dp)
                                    .background(
                                        color = if (stealthModeActive) DeepNavyText else Color.White,
                                        shape = RoundedCornerShape(11.dp)
                                    )
                            )
                        }
                    }
                }
            }
        }

        // Root Management Sections
        item {
            RootStatusPanel(viewModel = viewModel)
        }
        item {
            RootAppsManagementSection(viewModel = viewModel)
        }
        item {
            RootTempFoldersSection(viewModel = viewModel)
        }

        // Scan Action Panel
        item {
            if (!isScanning && !isCleaning && !cleanCompleted) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                    Button(
                        onClick = { viewModel.startScan() },
                        colors = ButtonDefaults.buttonColors(containerColor = NeonTeal, contentColor = Color.White),
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                            .testTag("scan_button")
                    ) {
                        Icon(imageVector = Icons.Default.Security, contentDescription = "Scan")
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("АНАЛИЗ И ПОИСК ШАБЛОНОВ", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "ПОСЛЕДНЕЕ СКАНИРОВАНИЕ: ТОЛЬКО ЧТО",
                        color = TextSecondary,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(bottom = 20.dp)
                    )
                }
            }
        }

        // Processing Console
        if (isScanning || isCleaning) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = DarkGraphite),
                    border = BorderStroke(1.dp, NeonTeal),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = statusText,
                                color = TextPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                            CircularProgressIndicator(
                                progress = { progress },
                                modifier = Modifier.size(20.dp),
                                color = NeonTeal,
                                strokeWidth = 2.dp,
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        LinearProgressIndicator(
                            progress = { progress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(3.dp)),
                            color = NeonTeal,
                            trackColor = CardStroke,
                        )

                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = "КОНСОЛЬ АНАЛИЗА:",
                            color = TextSecondary,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(6.dp))

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(120.dp)
                                .background(DeepObsidian, shape = RoundedCornerShape(6.dp))
                                .border(1.dp, CardStroke, shape = RoundedCornerShape(6.dp))
                                .padding(8.dp)
                        ) {
                            LazyColumn(
                                state = listState,
                                modifier = Modifier.fillMaxSize()
                            ) {
                                items(logsList) { log ->
                                    Text(
                                        text = "> $log",
                                        color = EmeraldGreen,
                                        fontFamily = FontFamily.Monospace,
                                        fontSize = 11.sp,
                                        modifier = Modifier.padding(bottom = 2.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Summary findings and Cleaner selection checkboxes
        if (!isScanning && !isCleaning && (scannedCacheSize > 0 || scannedCookieCount > 0 || scannedTempSize > 0 || scannedHistoryCount > 0) && !cleanCompleted) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Результаты Сканирования",
                        color = TextPrimary,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                    TextButton(
                        onClick = { viewModel.setShowDetailsDialog(true) },
                        colors = ButtonDefaults.textButtonColors(contentColor = NeonTeal)
                    ) {
                        Icon(imageVector = Icons.Default.List, contentDescription = "Details", modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("ДЕТАЛИ", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            // Cache Option Card
            item {
                CleanerOptionRow(
                    title = "Системный и браузерный кэш",
                    info = viewModel.formatSize(scannedCacheSize),
                    desc = "Удаление временных медиа-кэшей и файлов макета браузера.",
                    checked = selectCache,
                    onCheckedChange = { viewModel.selectCache.value = it },
                    icon = Icons.Default.CleaningServices,
                    iconBg = LavenderSoft,
                    iconColor = DarkPurple
                )
                Spacer(modifier = Modifier.height(10.dp))
            }

            // Cookies Option Card
            item {
                CleanerOptionRow(
                    title = "Куки и рекламные трекеры",
                    info = "$scannedCookieCount файлов",
                    desc = "Рекомендуется. Удаляет файлы cookie для сброса следов и блокировки рекламы.",
                    checked = selectCookies,
                    onCheckedChange = { viewModel.selectCookies.value = it },
                    icon = Icons.Default.Cookie,
                    iconBg = LaserBlue,
                    iconColor = DeepNavyText,
                    isWarning = true
                )
                Spacer(modifier = Modifier.height(10.dp))
            }

            // Temp Logs Card
            item {
                CleanerOptionRow(
                    title = "Временные логи и дампы",
                    info = viewModel.formatSize(scannedTempSize),
                    desc = "Файлы отчетов о сбоях, недозагрузки и временные хранилища системных приложений.",
                    checked = selectTemp,
                    onCheckedChange = { viewModel.selectTemp.value = it },
                    icon = Icons.Default.FolderOpen,
                    iconBg = LavenderSoft,
                    iconColor = DarkPurple
                )
                Spacer(modifier = Modifier.height(10.dp))
            }

            // Anonymity logs Card
            item {
                CleanerOptionRow(
                    title = "Реестр блокировки анонимности",
                    info = "$scannedHistoryCount элементов",
                    desc = "Сброс реестра недавних заблокированных фоновых трекеров.",
                    checked = selectHistory,
                    onCheckedChange = { viewModel.selectHistory.value = it },
                    icon = Icons.Default.History,
                    iconBg = LaserBlue,
                    iconColor = DeepNavyText
                )
                Spacer(modifier = Modifier.height(20.dp))
            }

            // Proceed cleaning button
            item {
                Button(
                    onClick = { viewModel.setShowCleanupConfirmDialog(true) },
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldGreen, contentColor = DeepObsidian),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .testTag("clean_button")
                ) {
                    Icon(imageVector = Icons.Default.CleanHands, contentDescription = "Clean")
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("НАЧАТЬ БЕЗОПАСНУЮ ОЧИСТКУ", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                }
                Spacer(modifier = Modifier.height(30.dp))
            }
        }

        // Celebration screen upon successful completion
        if (cleanCompleted) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 10.dp),
                    colors = CardDefaults.cardColors(containerColor = DarkGraphite),
                    border = BorderStroke(1.dp, EmeraldGreen),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.CheckCircle,
                            contentDescription = "Success",
                            tint = EmeraldGreen,
                            modifier = Modifier.size(64.dp)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "УСТРОЙСТВО ОПТИМИЗИРОВАНО",
                            color = TextPrimary,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Успешно освобождено памяти:",
                            color = TextSecondary,
                            fontSize = 13.sp
                        )
                        Text(
                            text = lastClearedSizeFormatted,
                            color = EmeraldGreen,
                            fontSize = 32.sp,
                            fontWeight = FontWeight.Black
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        HorizontalDivider(color = CardStroke)
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "Все cookie удалены. Вы находитесь в режиме полной анонимности. Любые трекеры в фоновом режиме будут автоматически заблокированы.",
                            color = TextSecondary,
                            fontSize = 12.sp,
                            textAlign = TextAlign.Center,
                            lineHeight = 18.sp
                        )
                        Spacer(modifier = Modifier.height(20.dp))
                        Button(
                            onClick = { viewModel.startScan() },
                            colors = ButtonDefaults.buttonColors(containerColor = NeonTeal, contentColor = DeepObsidian),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("ПОВТОРИТЬ СКАН", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(40.dp)) }
    }

    AnalysisDetailsDialog(viewModel = viewModel)
    CleanupConfirmDialog(viewModel = viewModel)
}

@Composable
fun CleanerOptionRow(
    title: String,
    info: String,
    desc: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconBg: Color,
    iconColor: Color,
    isWarning: Boolean = false
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = DarkGraphite),
        border = BorderStroke(1.dp, if (checked) NeonTeal else CardStroke),
        shape = RoundedCornerShape(24.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = checked,
                onCheckedChange = onCheckedChange,
                colors = CheckboxDefaults.colors(
                    checkedColor = if (isWarning) CoralRed else NeonTeal,
                    uncheckedColor = TextSecondary
                )
            )
            Spacer(modifier = Modifier.width(4.dp))
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(iconBg, shape = RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = iconColor,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = title,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = info,
                        color = if (isWarning) CoralRed else NeonTeal,
                        fontWeight = FontWeight.Black,
                        fontSize = 13.sp
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = desc,
                    color = TextSecondary,
                    fontSize = 11.sp,
                    lineHeight = 15.sp
                )
            }
        }
    }
}

@Composable
fun PrivateBrowserTabScreen(viewModel: CleanViewModel) {
    val currentUrl by viewModel.browserUrl.collectAsState()
    val blockedDomainsList by viewModel.currentUrlBlockedTrackers.collectAsState()
    val totalBlockedSessionCount by viewModel.trackerCount.collectAsState()

    var textInputUrl by remember { mutableStateOf(currentUrl) }
    var webViewInstance: WebView? by remember { mutableStateOf(null) }
    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current
    val keyboardController = LocalSoftwareKeyboardController.current

    // Update input field if browserUrl changes programmatically
    LaunchedEffect(currentUrl) {
        textInputUrl = currentUrl
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DeepObsidian)
    ) {
        // Address Bar and Control Dashboard
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(DarkGraphite)
                .padding(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = textInputUrl,
                    onValueChange = { textInputUrl = it },
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .testTag("browser_address_input"),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = {
                        keyboardController?.hide()
                        var destination = textInputUrl.trim()
                        if (destination.isNotEmpty()) {
                            if (!destination.startsWith("http://") && !destination.startsWith("https://")) {
                                destination = if (destination.contains(".") && !destination.contains(" ")) {
                                    "https://$destination"
                                } else {
                                    "https://duckduckgo.com/?q=${Uri.encode(destination)}"
                                }
                            }
                            viewModel.resetPageTrackerStats()
                            viewModel.browserUrl.value = destination
                            webViewInstance?.loadUrl(destination)
                        }
                    }),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        focusedBorderColor = NeonTeal,
                        unfocusedBorderColor = CardStroke,
                        focusedContainerColor = DeepObsidian,
                        unfocusedContainerColor = DeepObsidian
                    ),
                    shape = RoundedCornerShape(8.dp),
                    singleLine = true,
                    placeholder = { Text("Введите адрес или поисковый запрос...", color = TextSecondary, fontSize = 12.sp) }
                )
                Spacer(modifier = Modifier.width(8.dp))
                IconButton(
                    onClick = {
                        keyboardController?.hide()
                        var destination = textInputUrl.trim()
                        if (destination.isNotEmpty()) {
                            if (!destination.startsWith("http://") && !destination.startsWith("https://")) {
                                destination = if (destination.contains(".") && !destination.contains(" ")) {
                                    "https://$destination"
                                } else {
                                    "https://duckduckgo.com/?q=${Uri.encode(destination)}"
                                }
                            }
                            viewModel.resetPageTrackerStats()
                            viewModel.browserUrl.value = destination
                            webViewInstance?.loadUrl(destination)
                        }
                    },
                    modifier = Modifier
                        .size(48.dp)
                        .background(NeonTeal, shape = RoundedCornerShape(8.dp))
                ) {
                    Icon(imageVector = Icons.Default.Language, contentDescription = "Go", tint = DeepObsidian)
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Navigation Controls and Tracker Block Status Banner
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row {
                    IconButton(
                        onClick = {
                            if (webViewInstance?.canGoBack() == true) {
                                viewModel.resetPageTrackerStats()
                                webViewInstance?.goBack()
                            }
                        },
                        enabled = webViewInstance?.canGoBack() == true
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = if (webViewInstance?.canGoBack() == true) NeonTeal else TextSecondary
                        )
                    }
                    IconButton(
                        onClick = {
                            if (webViewInstance?.canGoForward() == true) {
                                viewModel.resetPageTrackerStats()
                                webViewInstance?.goForward()
                            }
                        },
                        enabled = webViewInstance?.canGoForward() == true
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = "Forward",
                            tint = if (webViewInstance?.canGoForward() == true) NeonTeal else TextSecondary
                        )
                    }
                    IconButton(onClick = {
                        viewModel.resetPageTrackerStats()
                        webViewInstance?.reload()
                    }) {
                        Icon(imageVector = Icons.Default.Refresh, contentDescription = "Reload", tint = TextPrimary)
                    }
                }

                // Tracker Blocker Badge
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .background(
                            color = if (blockedDomainsList.isNotEmpty()) CoralRed.copy(alpha = 0.2f) else EmeraldGreen.copy(alpha = 0.2f),
                            shape = RoundedCornerShape(16.dp)
                        )
                        .border(
                            1.dp,
                            if (blockedDomainsList.isNotEmpty()) CoralRed else EmeraldGreen,
                            shape = RoundedCornerShape(16.dp)
                        )
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Shield,
                        contentDescription = "Shield Active",
                        tint = if (blockedDomainsList.isNotEmpty()) CoralRed else EmeraldGreen,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (blockedDomainsList.isNotEmpty()) "Заблокировано: ${blockedDomainsList.size}" else "Защищено",
                        color = if (blockedDomainsList.isNotEmpty()) CoralRed else EmeraldGreen,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                // SECURE WIPE BUTTON (Стереть сессию)
                Button(
                    onClick = {
                        // Secure clear
                        CookieManager.getInstance().removeAllCookies(null)
                        CookieManager.getInstance().flush()
                        WebStorage.getInstance().deleteAllData()
                        webViewInstance?.clearCache(true)
                        webViewInstance?.clearHistory()
                        webViewInstance?.loadUrl("https://duckduckgo.com")
                        viewModel.resetPageTrackerStats()
                        Toast.makeText(context, "Сессия анонимности стерта! Кэш и куки очищены.", Toast.LENGTH_SHORT).show()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CoralRed, contentColor = TextPrimary),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.height(34.dp)
                ) {
                    Text("СБРОС СЕССИИ", fontSize = 11.sp, fontWeight = FontWeight.Black)
                }
            }
        }

        // Live list of trackers found on this page
        AnimatedVisibility(
            visible = blockedDomainsList.isNotEmpty(),
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(DeepObsidian)
                    .border(1.dp, CoralRed.copy(alpha = 0.5f))
                    .padding(8.dp)
            ) {
                Text(
                    text = "ОБНАРУЖЕНЫ РЕКЛАМНЫЕ ТРЕКЕРЫ НА ЭТОЙ СТРАНИЦЕ (БЛОКИРОВАНО):",
                    color = CoralRed,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 4.dp)
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    blockedDomainsList.take(3).forEach { domain ->
                        Box(
                            modifier = Modifier
                                .background(CardStroke, shape = RoundedCornerShape(4.dp))
                                .padding(horizontal = 6.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = domain,
                                color = TextPrimary,
                                fontSize = 9.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    if (blockedDomainsList.size > 3) {
                        Box(
                            modifier = Modifier
                                .background(CardStroke, shape = RoundedCornerShape(4.dp))
                                .padding(horizontal = 6.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = "+${blockedDomainsList.size - 3}",
                                color = NeonTeal,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        // WebView Holder
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .border(1.dp, CardStroke)
        ) {
            AndroidView(
                modifier = Modifier.fillMaxSize(),
                factory = { ctx ->
                    WebView(ctx).apply {
                        webViewInstance = this
                        settings.javaScriptEnabled = true
                        settings.domStorageEnabled = true
                        settings.builtInZoomControls = true
                        settings.displayZoomControls = false

                        webViewClient = object : WebViewClient() {
                            override fun shouldInterceptRequest(
                                view: WebView,
                                request: WebResourceRequest
                            ): WebResourceResponse? {
                                val url = request.url.toString()
                                val host = request.url.host?.lowercase() ?: ""

                                val trackerKeywords = listOf(
                                    "tracker", "analytics", "telemetry", "adsense", "adsystem", "doubleclick",
                                    "pixel", "metrics", "mc.yandex", "google-analytics", "googletagmanager",
                                    "facebook.net", "facebook.com/tr", "scorecardresearch", "hotjar", "mixpanel",
                                    "amplitude", "adnxs", "casalemedia", "rubiconproject", "crazyegg", "yandex.ru/metrika"
                                )
                                val isTracker = trackerKeywords.any { host.contains(it) }

                                val isTrackerBlockingEnabled = viewModel.trackerBlockingEnabled.value
                                if (isTracker && isTrackerBlockingEnabled) {
                                    viewModel.recordBlockedTracker(host, view.url ?: "unknown")
                                    return WebResourceResponse(
                                        "text/plain",
                                        "UTF-8",
                                        ByteArrayInputStream("".toByteArray())
                                    )
                                }
                                return super.shouldInterceptRequest(view, request)
                            }

                            override fun onPageStarted(view: WebView?, url: String?, favicon: android.graphics.Bitmap?) {
                                super.onPageStarted(view, url, favicon)
                                url?.let {
                                    viewModel.browserUrl.value = it
                                }
                            }
                        }

                        webChromeClient = WebChromeClient()
                        loadUrl(viewModel.browserUrl.value)
                    }
                },
                update = {
                    // Avoid trigger cycles. Navigation is handled manually.
                }
            )
        }
    }
}

@Composable
fun AutoCleanScheduleCard(viewModel: CleanViewModel) {
    val autoCleanEnabled by viewModel.autoCleanEnabled.collectAsState()
    val autoCleanFrequency by viewModel.autoCleanFrequency.collectAsState()
    val autoCleanHour by viewModel.autoCleanTimeHour.collectAsState()
    val autoCleanMinute by viewModel.autoCleanTimeMinute.collectAsState()
    val autoCleanDayOfWeek by viewModel.autoCleanDayOfWeek.collectAsState()
    val autoCleanCleanCache by viewModel.autoCleanCleanCache.collectAsState()
    val autoCleanCleanCookies by viewModel.autoCleanCleanCookies.collectAsState()

    var isEditingTime by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 20.dp)
            .testTag("auto_clean_schedule_card"),
        colors = CardDefaults.cardColors(containerColor = DarkGraphite),
        border = BorderStroke(1.dp, CardStroke),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Header Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .background(
                                if (autoCleanEnabled) NeonTeal.copy(alpha = 0.15f) else TextSecondary.copy(alpha = 0.15f),
                                shape = RoundedCornerShape(10.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = "Schedule",
                            tint = if (autoCleanEnabled) NeonTeal else TextSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "Автоматическая очистка",
                            color = TextPrimary,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (autoCleanEnabled) "Активна" else "Отключена",
                            color = if (autoCleanEnabled) NeonTeal else TextSecondary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                Switch(
                    checked = autoCleanEnabled,
                    onCheckedChange = { isEnabled ->
                        viewModel.saveAutoCleanSettings(
                            enabled = isEnabled,
                            frequency = autoCleanFrequency,
                            hour = autoCleanHour,
                            minute = autoCleanMinute,
                            dayOfWeek = autoCleanDayOfWeek,
                            cleanCache = autoCleanCleanCache,
                            cleanCookies = autoCleanCleanCookies
                        )
                    },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = DeepObsidian,
                        checkedTrackColor = NeonTeal,
                        uncheckedThumbColor = TextSecondary,
                        uncheckedTrackColor = CardStroke
                    ),
                    modifier = Modifier.testTag("auto_clean_switch")
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider(color = CardStroke.copy(alpha = 0.5f))
            Spacer(modifier = Modifier.height(12.dp))

            // Expandable settings block
            AnimatedVisibility(visible = autoCleanEnabled) {
                Column {
                    // 1. Frequency Selector
                    Text(
                        text = "Периодичность",
                        color = TextSecondary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(DeepObsidian, shape = RoundedCornerShape(8.dp))
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        listOf("daily" to "Каждый день", "weekly" to "Каждую неделю").forEach { (freqKey, label) ->
                            val isSelected = autoCleanFrequency == freqKey
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .background(
                                        if (isSelected) NeonTeal else Color.Transparent,
                                        shape = RoundedCornerShape(6.dp)
                                    )
                                    .clickable {
                                        viewModel.saveAutoCleanSettings(
                                            enabled = autoCleanEnabled,
                                            frequency = freqKey,
                                            hour = autoCleanHour,
                                            minute = autoCleanMinute,
                                            dayOfWeek = autoCleanDayOfWeek,
                                            cleanCache = autoCleanCleanCache,
                                            cleanCookies = autoCleanCleanCookies
                                        )
                                    }
                                    .padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = label,
                                    color = if (isSelected) DeepObsidian else TextPrimary,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // 2. Day of Week Selector (only if weekly)
                    if (autoCleanFrequency == "weekly") {
                        Text(
                            text = "День недели",
                            color = TextSecondary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )

                        val days = listOf(
                            Calendar.MONDAY to "Пн",
                            Calendar.TUESDAY to "Вт",
                            Calendar.WEDNESDAY to "Ср",
                            Calendar.THURSDAY to "Чт",
                            Calendar.FRIDAY to "Пт",
                            Calendar.SATURDAY to "Сб",
                            Calendar.SUNDAY to "Вс"
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            days.forEach { (calDay, label) ->
                                val isSelected = autoCleanDayOfWeek == calDay
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .background(
                                            if (isSelected) NeonTeal else DeepObsidian,
                                            shape = RoundedCornerShape(18.dp)
                                        )
                                        .clickable {
                                            viewModel.saveAutoCleanSettings(
                                                enabled = autoCleanEnabled,
                                                frequency = autoCleanFrequency,
                                                hour = autoCleanHour,
                                                minute = autoCleanMinute,
                                                dayOfWeek = calDay,
                                                cleanCache = autoCleanCleanCache,
                                                cleanCookies = autoCleanCleanCookies
                                            )
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = label,
                                        color = if (isSelected) DeepObsidian else TextPrimary,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))
                    }

                    // 3. Time Picker (Simple design-led dropdown / incrementers)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Время запуска",
                                color = TextSecondary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = String.format("%02d:%02d", autoCleanHour, autoCleanMinute),
                                color = NeonTeal,
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Black,
                                modifier = Modifier
                                    .clickable { isEditingTime = !isEditingTime }
                                    .padding(vertical = 4.dp)
                            )
                        }

                        Button(
                            onClick = { isEditingTime = !isEditingTime },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isEditingTime) NeonTeal else DarkGraphite,
                                contentColor = if (isEditingTime) DeepObsidian else TextPrimary
                            ),
                            border = BorderStroke(1.dp, CardStroke),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            modifier = Modifier.height(36.dp)
                        ) {
                            Text(if (isEditingTime) "ГОТОВО" else "ИЗМЕНИТЬ", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    if (isEditingTime) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(DeepObsidian, shape = RoundedCornerShape(12.dp))
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Hour Picker
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("Час", color = TextSecondary, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(
                                        onClick = {
                                            val nextH = (autoCleanHour - 1 + 24) % 24
                                            viewModel.saveAutoCleanSettings(
                                                enabled = autoCleanEnabled,
                                                frequency = autoCleanFrequency,
                                                hour = nextH,
                                                minute = autoCleanMinute,
                                                dayOfWeek = autoCleanDayOfWeek,
                                                cleanCache = autoCleanCleanCache,
                                                cleanCookies = autoCleanCleanCookies
                                            )
                                        }
                                    ) {
                                        Icon(imageVector = Icons.Default.Remove, contentDescription = "Minus Hour", tint = NeonTeal)
                                    }
                                    Text(
                                        text = String.format("%02d", autoCleanHour),
                                        color = TextPrimary,
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 8.dp)
                                    )
                                    IconButton(
                                        onClick = {
                                            val nextH = (autoCleanHour + 1) % 24
                                            viewModel.saveAutoCleanSettings(
                                                enabled = autoCleanEnabled,
                                                frequency = autoCleanFrequency,
                                                hour = nextH,
                                                minute = autoCleanMinute,
                                                dayOfWeek = autoCleanDayOfWeek,
                                                cleanCache = autoCleanCleanCache,
                                                cleanCookies = autoCleanCleanCookies
                                            )
                                        }
                                    ) {
                                        Icon(imageVector = Icons.Default.Add, contentDescription = "Plus Hour", tint = NeonTeal)
                                    }
                                }
                            }

                            // Colon separator
                            Text(":", color = TextSecondary, fontSize = 24.sp, fontWeight = FontWeight.Black)

                            // Minute Picker
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("Минута", color = TextSecondary, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(
                                        onClick = {
                                            val nextM = (autoCleanMinute - 5 + 60) % 60
                                            viewModel.saveAutoCleanSettings(
                                                enabled = autoCleanEnabled,
                                                frequency = autoCleanFrequency,
                                                hour = autoCleanHour,
                                                minute = nextM,
                                                dayOfWeek = autoCleanDayOfWeek,
                                                cleanCache = autoCleanCleanCache,
                                                cleanCookies = autoCleanCleanCookies
                                            )
                                        }
                                    ) {
                                        Icon(imageVector = Icons.Default.Remove, contentDescription = "Minus Minute", tint = NeonTeal)
                                    }
                                    Text(
                                        text = String.format("%02d", autoCleanMinute),
                                        color = TextPrimary,
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 8.dp)
                                    )
                                    IconButton(
                                        onClick = {
                                            val nextM = (autoCleanMinute + 5) % 60
                                            viewModel.saveAutoCleanSettings(
                                                enabled = autoCleanEnabled,
                                                frequency = autoCleanFrequency,
                                                hour = autoCleanHour,
                                                minute = nextM,
                                                dayOfWeek = autoCleanDayOfWeek,
                                                cleanCache = autoCleanCleanCache,
                                                cleanCookies = autoCleanCleanCookies
                                            )
                                        }
                                    ) {
                                        Icon(imageVector = Icons.Default.Add, contentDescription = "Plus Minute", tint = NeonTeal)
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // 4. Target Cleanups Selector
                    Text(
                        text = "Что очищать",
                        color = TextSecondary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // Cache Checkbox Card
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .weight(1f)
                                .background(DeepObsidian, shape = RoundedCornerShape(8.dp))
                                .clickable {
                                    viewModel.saveAutoCleanSettings(
                                        enabled = autoCleanEnabled,
                                        frequency = autoCleanFrequency,
                                        hour = autoCleanHour,
                                        minute = autoCleanMinute,
                                        dayOfWeek = autoCleanDayOfWeek,
                                        cleanCache = !autoCleanCleanCache,
                                        cleanCookies = autoCleanCleanCookies
                                    )
                                }
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Checkbox(
                                checked = autoCleanCleanCache,
                                onCheckedChange = { checked ->
                                    viewModel.saveAutoCleanSettings(
                                        enabled = autoCleanEnabled,
                                        frequency = autoCleanFrequency,
                                        hour = autoCleanHour,
                                        minute = autoCleanMinute,
                                        dayOfWeek = autoCleanDayOfWeek,
                                        cleanCache = checked,
                                        cleanCookies = autoCleanCleanCookies
                                    )
                                },
                                colors = CheckboxDefaults.colors(
                                    checkedColor = NeonTeal,
                                    uncheckedColor = TextSecondary
                                )
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Сист. Кэш", color = TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }

                        // Cookies Checkbox Card
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .weight(1f)
                                .background(DeepObsidian, shape = RoundedCornerShape(8.dp))
                                .clickable {
                                    viewModel.saveAutoCleanSettings(
                                        enabled = autoCleanEnabled,
                                        frequency = autoCleanFrequency,
                                        hour = autoCleanHour,
                                        minute = autoCleanMinute,
                                        dayOfWeek = autoCleanDayOfWeek,
                                        cleanCache = autoCleanCleanCache,
                                        cleanCookies = !autoCleanCleanCookies
                                    )
                                }
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Checkbox(
                                checked = autoCleanCleanCookies,
                                onCheckedChange = { checked ->
                                    viewModel.saveAutoCleanSettings(
                                        enabled = autoCleanEnabled,
                                        frequency = autoCleanFrequency,
                                        hour = autoCleanHour,
                                        minute = autoCleanMinute,
                                        dayOfWeek = autoCleanDayOfWeek,
                                        cleanCache = autoCleanCleanCache,
                                        cleanCookies = checked
                                    )
                                },
                                colors = CheckboxDefaults.colors(
                                    checkedColor = NeonTeal,
                                    uncheckedColor = TextSecondary
                                )
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Cookies", color = TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // Summary Footer Text
            Spacer(modifier = Modifier.height(12.dp))
            val summaryText = getNextCleanupTimeFormatted(
                enabled = autoCleanEnabled,
                frequency = autoCleanFrequency,
                hour = autoCleanHour,
                minute = autoCleanMinute,
                dayOfWeek = autoCleanDayOfWeek
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Info,
                    contentDescription = "Schedule Info",
                    tint = if (autoCleanEnabled) NeonTeal else TextSecondary,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = summaryText,
                    color = if (autoCleanEnabled) NeonTeal else TextSecondary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

fun getNextCleanupTimeFormatted(
    enabled: Boolean,
    frequency: String,
    hour: Int,
    minute: Int,
    dayOfWeek: Int
): String {
    if (!enabled) return "Автоочистка отключена"
    val days = arrayOf("", "Вс", "Пн", "Вт", "Ср", "Чт", "Пт", "Сб")
    val timeStr = String.format("%02d:%02d", hour, minute)
    return if (frequency == "weekly") {
        "Следующий запуск: Каждую неделю (${days[dayOfWeek]}) в $timeStr"
    } else {
        "Следующий запуск: Каждый день в $timeStr"
    }
}

@Composable
fun PrivacyCenterTabScreen(viewModel: CleanViewModel) {
    val logs by viewModel.cleanLogs.collectAsState()
    val blockedTrackersHistory by viewModel.blockedTrackers.collectAsState()
    val trackerBlockingEnabled by viewModel.trackerBlockingEnabled.collectAsState()
    val trackerCount by viewModel.trackerCount.collectAsState()
    val context = LocalContext.current

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Real-time Tracker Blocking Toggle Card
        item {
            Text(
                text = "Защита конфиденциальности",
                color = TextPrimary,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 20.dp),
                colors = CardDefaults.cardColors(containerColor = DarkGraphite),
                border = BorderStroke(1.dp, CardStroke),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .background(
                                        if (trackerBlockingEnabled) NeonTeal.copy(alpha = 0.15f) else CoralRed.copy(alpha = 0.15f),
                                        shape = RoundedCornerShape(10.dp)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Shield,
                                    contentDescription = "Shield",
                                    tint = if (trackerBlockingEnabled) NeonTeal else CoralRed,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "Блокировка трекеров",
                                    color = TextPrimary,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = if (trackerBlockingEnabled) "Защита включена (Реальное время)" else "Защита отключена",
                                    color = if (trackerBlockingEnabled) NeonTeal else TextSecondary,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                        
                        Switch(
                            checked = trackerBlockingEnabled,
                            onCheckedChange = { viewModel.setTrackerBlockingEnabled(it) },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = DeepObsidian,
                                checkedTrackColor = NeonTeal,
                                uncheckedThumbColor = TextSecondary,
                                uncheckedTrackColor = CardStroke
                            ),
                            modifier = Modifier.testTag("tracker_block_switch")
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    HorizontalDivider(color = CardStroke.copy(alpha = 0.5f))
                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Заблокировано веб-трекеров",
                                color = TextSecondary,
                                fontSize = 11.sp
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "$trackerCount элементов",
                                color = if (trackerCount > 0) EmeraldGreen else TextPrimary,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Black
                            )
                        }

                        if (trackerCount > 0) {
                            Button(
                                onClick = { viewModel.clearBlockedTrackersHistory() },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = CoralRed.copy(alpha = 0.15f),
                                    contentColor = CoralRed
                                ),
                                border = BorderStroke(1.dp, CoralRed.copy(alpha = 0.3f)),
                                shape = RoundedCornerShape(8.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                modifier = Modifier.height(32.dp).testTag("clear_trackers_btn")
                            ) {
                                Text(
                                    text = "СБРОСИТЬ",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }

        // Automatic Cleanup Scheduler Card
        item {
            AutoCleanScheduleCard(viewModel = viewModel)
        }

        // 7-day Bar Chart of blocked trackers
        item {
            Trackers7DaysBarChart(blockedTrackers = blockedTrackersHistory)
        }

        // App Whitelist Section
        item {
            AppWhitelistSection(viewModel = viewModel)
        }

        // Website Cookie Whitelist Section
        item {
            WebsiteCookieWhitelistSection(viewModel = viewModel)
        }

        // App Guidelines Section
        item {
            Text(
                text = "Руководство по Очистке Смартфона",
                color = TextPrimary,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 20.dp),
                colors = CardDefaults.cardColors(containerColor = DarkGraphite),
                border = BorderStroke(1.dp, CardStroke)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Default.Info, contentDescription = "Tip", tint = NeonTeal)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Системное ограничение Android", color = NeonTeal, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "В соответствии со стандартами безопасности Android Sandbox, сторонние приложения не имеют прямого доступа к закрытой памяти браузеров (например Google Chrome, Firefox).\n\nДля очистки куки и временных файлов внешних браузеров воспользуйтесь быстрыми ссылками ниже:",
                        color = TextSecondary,
                        fontSize = 12.sp,
                        lineHeight = 18.sp
                    )
                }
            }
        }

        // Direct Browser settings access cards
        item {
            Text(
                text = "Настройки браузеров телефона",
                color = TextPrimary,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 10.dp)
            )

            BrowserLinkCard(
                name = "Google Chrome",
                packageName = "com.android.chrome",
                context = context
            )
            Spacer(modifier = Modifier.height(8.dp))

            BrowserLinkCard(
                name = "Yandex Browser",
                packageName = "ru.yandex.searchplugin",
                context = context
            )
            Spacer(modifier = Modifier.height(8.dp))

            BrowserLinkCard(
                name = "Samsung Internet",
                packageName = "com.sec.android.app.sbrowser",
                context = context
            )
            Spacer(modifier = Modifier.height(20.dp))
        }

        // Blocked Trackers History List
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Недавно заблокированные трекеры",
                    color = TextPrimary,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
                if (blockedTrackersHistory.isNotEmpty()) {
                    Text(
                        text = "Очистить реестр",
                        color = CoralRed,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier
                            .clickable { viewModel.clearBlockedTrackersHistory() }
                            .testTag("clear_trackers_registry_text")
                    )
                }
            }
        }

        if (blockedTrackersHistory.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(80.dp)
                        .background(DarkGraphite, shape = RoundedCornerShape(10.dp))
                        .border(1.dp, CardStroke, shape = RoundedCornerShape(10.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Реестр чист. Нет заблокированных трекеров.",
                        color = TextSecondary,
                        fontSize = 12.sp
                    )
                }
                Spacer(modifier = Modifier.height(20.dp))
            }
        } else {
            items(blockedTrackersHistory.take(15)) { tracker ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 6.dp)
                        .testTag("blocked_tracker_item_${tracker.domain}"),
                    colors = CardDefaults.cardColors(containerColor = DarkGraphite),
                    border = BorderStroke(1.dp, CardStroke)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(text = tracker.domain, color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            Text(text = "Заблокирован при посещении веб-страниц", color = TextSecondary, fontSize = 11.sp)
                        }
                        Box(
                            modifier = Modifier
                                .background(CoralRed.copy(alpha = 0.2f), shape = RoundedCornerShape(4.dp))
                                .border(1.dp, CoralRed, shape = RoundedCornerShape(4.dp))
                                .padding(horizontal = 8.dp, vertical = 3.dp)
                        ) {
                            Text(text = tracker.trackerType, color = CoralRed, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
            item { Spacer(modifier = Modifier.height(20.dp)) }
        }

        // Clean Logs list
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "История оптимизаций",
                    color = TextPrimary,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
                if (logs.isNotEmpty()) {
                    Text(
                        text = "Очистить историю",
                        color = CoralRed,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.clickable { viewModel.clearHistoryLogs() }
                    )
                }
            }
        }

        if (logs.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(100.dp)
                        .background(DarkGraphite, shape = RoundedCornerShape(10.dp))
                        .border(1.dp, CardStroke, shape = RoundedCornerShape(10.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "История очистки пуста.",
                        color = TextSecondary,
                        fontSize = 12.sp
                    )
                }
            }
        } else {
            items(logs) { log ->
                LogItemRow(log)
            }
        }

        item { Spacer(modifier = Modifier.height(30.dp)) }
    }
}

@Composable
fun Trackers7DaysBarChart(blockedTrackers: List<com.example.data.BlockedTracker>) {
    val sdf = remember { SimpleDateFormat("dd.MM", Locale.getDefault()) }

    // 1. Calculate boundaries for last 7 days
    val last7Days = remember(blockedTrackers) {
        val list = mutableListOf<Pair<String, LongRange>>()
        for (i in 6 downTo 0) {
            val calStart = Calendar.getInstance().apply {
                add(Calendar.DAY_OF_YEAR, -i)
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
            val calEnd = Calendar.getInstance().apply {
                add(Calendar.DAY_OF_YEAR, -i)
                set(Calendar.HOUR_OF_DAY, 23)
                set(Calendar.MINUTE, 59)
                set(Calendar.SECOND, 59)
                set(Calendar.MILLISECOND, 999)
            }
            val label = sdf.format(calStart.time)
            list.add(label to (calStart.timeInMillis..calEnd.timeInMillis))
        }
        list
    }

    // 2. Count trackers for each day
    val chartData = remember(blockedTrackers, last7Days) {
        last7Days.map { (label, range) ->
            val count = blockedTrackers.count { it.timestamp in range }
            label to count
        }
    }

    val maxCount = remember(chartData) {
        val max = chartData.maxOfOrNull { it.second } ?: 0
        if (max == 0) 10 else max // Default max scale if empty
    }

    var selectedIndex by remember { mutableStateOf(-1) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 20.dp)
            .testTag("trackers_7days_chart_card"),
        colors = CardDefaults.cardColors(containerColor = DarkGraphite),
        border = BorderStroke(1.dp, CardStroke),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Активность блокировок",
                        color = TextPrimary,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Количество трекеров за 7 дней",
                        color = TextSecondary,
                        fontSize = 11.sp
                    )
                }
                
                // Show info about selected bar
                if (selectedIndex != -1) {
                    val (label, count) = chartData[selectedIndex]
                    Card(
                        colors = CardDefaults.cardColors(containerColor = LaserBlue.copy(alpha = 0.4f)),
                        shape = RoundedCornerShape(6.dp),
                        border = BorderStroke(1.dp, NeonTeal.copy(alpha = 0.2f))
                    ) {
                        Text(
                            text = "$label: $count",
                            color = NeonTeal,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Black,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                } else {
                    Text(
                        text = "Нажмите на столбец",
                        color = TextSecondary.copy(alpha = 0.8f),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Chart area
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
            ) {
                // Background Y-Axis lines (0, 50%, 100%)
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    val yLines = listOf(maxCount, maxCount / 2, 0)
                    yLines.forEachIndexed { idx, value ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = value.toString(),
                                color = TextSecondary.copy(alpha = 0.6f),
                                fontSize = 9.sp,
                                modifier = Modifier.width(24.dp),
                                textAlign = TextAlign.End
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            HorizontalDivider(
                                modifier = Modifier.weight(1f),
                                color = CardStroke.copy(alpha = 0.4f)
                            )
                        }
                    }
                }

                // Bars Row
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(start = 32.dp, end = 8.dp, bottom = 12.dp, top = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    chartData.forEachIndexed { index, (label, count) ->
                        val barHeightFactor = count.toFloat() / maxCount.toFloat()
                        val isSelected = selectedIndex == index

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("chart_bar_$index")
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null
                                ) {
                                    selectedIndex = if (selectedIndex == index) -1 else index
                                }
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(20.dp)
                                    .fillMaxHeight(),
                                contentAlignment = Alignment.BottomCenter
                            ) {
                                // Background Track for the bar
                                Box(
                                    modifier = Modifier
                                        .width(10.dp)
                                        .fillMaxHeight()
                                        .background(
                                            color = CardStroke.copy(alpha = 0.2f),
                                            shape = RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp)
                                        )
                                )

                                // Foreground Filled Bar
                                Box(
                                    modifier = Modifier
                                        .width(10.dp)
                                        .fillMaxHeight(fraction = barHeightFactor.coerceIn(0.01f, 1.0f))
                                        .background(
                                            color = if (isSelected) EmeraldGreen else NeonTeal,
                                            shape = RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp)
                                        )
                                )
                            }
                        }
                    }
                }
            }

            // X-Axis Labels
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 32.dp, end = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                chartData.forEach { (label, _) ->
                    Text(
                        text = label,
                        color = TextSecondary,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.width(20.dp),
                        textAlign = TextAlign.Center
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Legend
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .background(NeonTeal, shape = RoundedCornerShape(2.dp))
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Заблокировано трекеров",
                    color = TextSecondary,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

@Composable
fun AppWhitelistSection(viewModel: CleanViewModel) {
    val whitelist by viewModel.appWhitelist.collectAsState()
    val allApps by viewModel.rootAppsList.collectAsState()
    
    var isExpanded by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var customPackageInput by remember { mutableStateOf("") }
    
    // Auto load apps if not loaded
    LaunchedEffect(Unit) {
        if (allApps.isEmpty()) {
            viewModel.loadRootApps()
        }
    }
    
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 20.dp)
            .testTag("app_whitelist_card"),
        colors = CardDefaults.cardColors(containerColor = DarkGraphite),
        border = BorderStroke(1.dp, CardStroke),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .background(NeonTeal.copy(alpha = 0.15f), shape = RoundedCornerShape(8.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Shield,
                            contentDescription = "Shield",
                            tint = NeonTeal,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "Белый список приложений",
                            color = TextPrimary,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Игнорировать при быстрой очистке",
                            color = TextSecondary,
                            fontSize = 11.sp
                        )
                    }
                }
                
                Box(
                    modifier = Modifier
                        .background(
                            if (whitelist.isNotEmpty()) EmeraldGreen.copy(alpha = 0.15f) else CardStroke,
                            shape = RoundedCornerShape(10.dp)
                        )
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "${whitelist.size} прил.",
                        color = if (whitelist.isNotEmpty()) EmeraldGreen else TextSecondary,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider(color = CardStroke.copy(alpha = 0.5f))
            Spacer(modifier = Modifier.height(12.dp))
            
            Text(
                text = "Выбранные приложения не будут подвергаться автоматической очистке, что предотвратит сброс авторизаций, настроек и кэша важных мессенджеров.",
                color = TextSecondary,
                fontSize = 11.sp,
                lineHeight = 16.sp,
                modifier = Modifier.padding(bottom = 12.dp)
            )
            
            // Show current whitelist in a flowing chip-like UI
            if (whitelist.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(DeepObsidian.copy(alpha = 0.4f), shape = RoundedCornerShape(8.dp))
                        .padding(12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Белый список пуст. Все кэши будут очищены.",
                        color = TextSecondary.copy(alpha = 0.7f),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            } else {
                // Display whitelist items with remove option
                Column(
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.padding(bottom = 12.dp)
                ) {
                    whitelist.forEach { packageName ->
                        val appItem = allApps.find { it.packageName == packageName }
                        val displayName = appItem?.name ?: packageName
                        
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(DeepObsidian.copy(alpha = 0.6f), shape = RoundedCornerShape(8.dp))
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                Icon(
                                    imageVector = Icons.Default.Android,
                                    contentDescription = "App Icon",
                                    tint = NeonTeal,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(
                                        text = displayName,
                                        color = TextPrimary,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = packageName,
                                        color = TextSecondary,
                                        fontSize = 9.sp,
                                        fontFamily = FontFamily.Monospace,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            
                            IconButton(
                                onClick = { viewModel.removeFromWhitelist(packageName) },
                                modifier = Modifier
                                    .size(24.dp)
                                    .testTag("remove_whitelist_$packageName")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Delete,
                                    contentDescription = "Remove",
                                    tint = CoralRed,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            // Expand / Collapse App Selection List
            Button(
                onClick = { isExpanded = !isExpanded },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isExpanded) CardStroke else NeonTeal.copy(alpha = 0.15f),
                    contentColor = if (isExpanded) TextPrimary else NeonTeal
                ),
                border = BorderStroke(1.dp, if (isExpanded) CardStroke else NeonTeal.copy(alpha = 0.3f)),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(36.dp)
                    .testTag("toggle_whitelist_management_btn")
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = if (isExpanded) Icons.Default.ArrowDropUp else Icons.Default.ArrowDropDown,
                        contentDescription = "Arrow",
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isExpanded) "ЗАКРЫТЬ УПРАВЛЕНИЕ" else "ДОБАВИТЬ ПРИЛОЖЕНИЯ",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            
            if (isExpanded) {
                Spacer(modifier = Modifier.height(16.dp))
                HorizontalDivider(color = CardStroke.copy(alpha = 0.3f))
                Spacer(modifier = Modifier.height(12.dp))
                
                Text(
                    text = "Добавить по имени пакета вручную:",
                    color = TextPrimary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(bottom = 6.dp)
                )
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = customPackageInput,
                        onValueChange = { customPackageInput = it },
                        placeholder = { Text("ru.yandex.searchplugin", fontSize = 11.sp, color = TextSecondary.copy(alpha = 0.5f)) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary,
                            focusedContainerColor = DeepObsidian,
                            unfocusedContainerColor = DeepObsidian,
                            focusedBorderColor = NeonTeal,
                            unfocusedBorderColor = CardStroke
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp)
                            .testTag("custom_package_input"),
                        singleLine = true,
                        textStyle = androidx.compose.ui.text.TextStyle(fontSize = 11.sp)
                    )
                    
                    Spacer(modifier = Modifier.width(8.dp))
                    
                    Button(
                        onClick = {
                            if (customPackageInput.isNotBlank()) {
                                viewModel.addToWhitelist(customPackageInput.trim())
                                customPackageInput = ""
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = NeonTeal,
                            contentColor = DeepObsidian
                        ),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .height(44.dp)
                            .testTag("add_custom_package_btn"),
                        contentPadding = PaddingValues(horizontal = 12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Add",
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                Text(
                    text = "Выберите приложения из списка установленных:",
                    color = TextPrimary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
                
                // Search box
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Поиск приложений...", fontSize = 11.sp, color = TextSecondary.copy(alpha = 0.5f)) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Search",
                            tint = TextSecondary,
                            modifier = Modifier.size(14.dp)
                        )
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        focusedContainerColor = DeepObsidian,
                        unfocusedContainerColor = DeepObsidian,
                        focusedBorderColor = NeonTeal,
                        unfocusedBorderColor = CardStroke
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp)
                        .testTag("whitelist_search_input"),
                    singleLine = true,
                    textStyle = androidx.compose.ui.text.TextStyle(fontSize = 11.sp)
                )
                
                Spacer(modifier = Modifier.height(10.dp))
                
                // Installed apps list for toggle
                val filteredList = remember(allApps, searchQuery) {
                    allApps.filter {
                        it.name.contains(searchQuery, ignoreCase = true) ||
                        it.packageName.contains(searchQuery, ignoreCase = true)
                    }
                }
                
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(240.dp)
                        .background(DeepObsidian.copy(alpha = 0.3f), shape = RoundedCornerShape(8.dp))
                        .padding(4.dp)
                ) {
                    androidx.compose.foundation.lazy.LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        items(filteredList.size) { index ->
                            val app = filteredList[index]
                            val isAppWhitelisted = whitelist.contains(app.packageName)
                            
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        if (isAppWhitelisted) {
                                            viewModel.removeFromWhitelist(app.packageName)
                                        } else {
                                            viewModel.addToWhitelist(app.packageName)
                                        }
                                    }
                                    .padding(horizontal = 8.dp, vertical = 6.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                    Icon(
                                        imageVector = Icons.Default.Android,
                                        contentDescription = "App",
                                        tint = if (isAppWhitelisted) EmeraldGreen else TextSecondary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Column {
                                        Text(
                                            text = app.name,
                                            color = if (isAppWhitelisted) EmeraldGreen else TextPrimary,
                                            fontSize = 12.sp,
                                            fontWeight = if (isAppWhitelisted) FontWeight.Bold else FontWeight.Medium
                                        )
                                        Text(
                                            text = app.packageName,
                                            color = TextSecondary,
                                            fontSize = 9.sp,
                                            fontFamily = FontFamily.Monospace,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                                
                                Checkbox(
                                    checked = isAppWhitelisted,
                                    onCheckedChange = { checked ->
                                        if (checked) {
                                            viewModel.addToWhitelist(app.packageName)
                                        } else {
                                            viewModel.removeFromWhitelist(app.packageName)
                                        }
                                    },
                                    colors = CheckboxDefaults.colors(
                                        checkedColor = EmeraldGreen,
                                        uncheckedColor = CardStroke,
                                        checkmarkColor = DeepObsidian
                                    ),
                                    modifier = Modifier
                                        .size(24.dp)
                                        .testTag("whitelist_checkbox_${app.packageName}")
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun WebsiteCookieWhitelistSection(viewModel: CleanViewModel) {
    val websiteWhitelist by viewModel.websiteWhitelist.collectAsState()
    var isExpanded by remember { mutableStateOf(false) }
    var customWebsiteInput by remember { mutableStateOf("") }
    
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 20.dp)
            .testTag("website_whitelist_card"),
        colors = CardDefaults.cardColors(containerColor = DarkGraphite),
        border = BorderStroke(1.dp, CardStroke),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .background(LaserBlue.copy(alpha = 0.15f), shape = RoundedCornerShape(8.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Cookie,
                            contentDescription = "Cookie Whitelist",
                            tint = LaserBlue,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "Белый список сайтов",
                            color = TextPrimary,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Сохранять cookies-файлы при очистке",
                            color = TextSecondary,
                            fontSize = 11.sp
                        )
                    }
                }
                
                Box(
                    modifier = Modifier
                        .background(
                            if (websiteWhitelist.isNotEmpty()) LaserBlue.copy(alpha = 0.15f) else CardStroke,
                            shape = RoundedCornerShape(10.dp)
                        )
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "${websiteWhitelist.size} сайтов",
                        color = if (websiteWhitelist.isNotEmpty()) LaserBlue else TextSecondary,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider(color = CardStroke.copy(alpha = 0.5f))
            Spacer(modifier = Modifier.height(12.dp))
            
            Text(
                text = "Куки-файлы добавленных сайтов не будут удаляться при ручной или авто-очистке. Это позволит оставаться авторизованным в важных аккаунтах (Google, GitHub и др.).",
                color = TextSecondary,
                fontSize = 11.sp,
                lineHeight = 16.sp,
                modifier = Modifier.padding(bottom = 12.dp)
            )
            
            // Current whitelist items
            if (websiteWhitelist.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(DeepObsidian.copy(alpha = 0.4f), shape = RoundedCornerShape(8.dp))
                        .padding(12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Белый список пуст. Все сессии cookies будут стираться.",
                        color = TextSecondary.copy(alpha = 0.7f),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            } else {
                Column(
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.padding(bottom = 12.dp)
                ) {
                    websiteWhitelist.sorted().forEach { domain ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(DeepObsidian.copy(alpha = 0.6f), shape = RoundedCornerShape(8.dp))
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                Icon(
                                    imageVector = Icons.Default.Language,
                                    contentDescription = "Web Domain",
                                    tint = LaserBlue,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = domain,
                                    color = TextPrimary,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            
                            IconButton(
                                onClick = { viewModel.removeFromWebsiteWhitelist(domain) },
                                modifier = Modifier
                                    .size(24.dp)
                                    .testTag("remove_website_whitelist_$domain")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Delete,
                                    contentDescription = "Remove website from whitelist",
                                    tint = CoralRed,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            // Expand / Collapse Website Addition
            Button(
                onClick = { isExpanded = !isExpanded },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isExpanded) CardStroke else LaserBlue.copy(alpha = 0.15f),
                    contentColor = if (isExpanded) TextPrimary else LaserBlue
                ),
                border = BorderStroke(1.dp, if (isExpanded) CardStroke else LaserBlue.copy(alpha = 0.3f)),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(36.dp)
                    .testTag("toggle_website_whitelist_btn")
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = if (isExpanded) Icons.Default.ArrowDropUp else Icons.Default.ArrowDropDown,
                        contentDescription = "Arrow",
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isExpanded) "ЗАКРЫТЬ ДОБАВЛЕНИЕ" else "ДОБАВИТЬ САЙТ В БЕЛЫЙ СПИСОК",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            
            if (isExpanded) {
                Spacer(modifier = Modifier.height(16.dp))
                HorizontalDivider(color = CardStroke.copy(alpha = 0.3f))
                Spacer(modifier = Modifier.height(12.dp))
                
                Text(
                    text = "Добавить веб-сайт вручную",
                    color = TextPrimary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = customWebsiteInput,
                        onValueChange = { customWebsiteInput = it },
                        placeholder = { Text("например: github.com", color = TextSecondary.copy(alpha = 0.6f)) },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = LaserBlue,
                            unfocusedBorderColor = CardStroke,
                            focusedContainerColor = DeepObsidian,
                            unfocusedContainerColor = DeepObsidian,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        ),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .testTag("website_whitelist_input")
                    )
                    
                    Spacer(modifier = Modifier.width(8.dp))
                    
                    Button(
                        onClick = {
                            if (customWebsiteInput.trim().isNotEmpty()) {
                                viewModel.addToWebsiteWhitelist(customWebsiteInput)
                                customWebsiteInput = ""
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = LaserBlue,
                            contentColor = DeepObsidian
                        ),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .height(50.dp)
                            .testTag("add_website_whitelist_btn")
                    ) {
                        Text("ДОБАВИТЬ", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun CleanupHistoryTabScreen(viewModel: CleanViewModel, onNavigateToScan: () -> Unit) {
    val logs by viewModel.cleanLogs.collectAsState()

    // Filter and compute total cleared memory in bytes
    val totalClearedBytes = remember(logs) {
        logs.filter {
            it.cleanType.contains("Кэш") || 
            it.cleanType.contains("Временные") || 
            it.cleanType.contains("Быстрая") ||
            it.cleanType.contains("Cache") ||
            it.cleanType.contains("Temp")
        }.sumOf { it.amountCleared }
    }

    val totalClearedFilesCount = remember(logs) {
        logs.filter {
            it.cleanType.contains("Cookie") || 
            it.cleanType.contains("Куки") || 
            it.cleanType.contains("История") ||
            it.cleanType.contains("History")
        }.sumOf { it.amountCleared }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item { Spacer(modifier = Modifier.height(20.dp)) }

        // Header Title
        item {
            Text(
                text = "История Очистки",
                color = TextPrimary,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp)
            )
        }

        // Stats Summary Card
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 20.dp),
                colors = CardDefaults.cardColors(containerColor = DarkGraphite),
                border = BorderStroke(1.dp, CardStroke),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Сводная статистика",
                        color = TextPrimary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Total Reclaimed Memory
                        Card(
                            modifier = Modifier.weight(1f),
                            colors = CardDefaults.cardColors(containerColor = DeepObsidian),
                            border = BorderStroke(1.dp, CardStroke.copy(alpha = 0.5f))
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = "Освобождено",
                                    color = TextSecondary,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Medium
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = viewModel.formatSize(totalClearedBytes),
                                    color = NeonTeal,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Black
                                )
                            }
                        }

                        // Total Items Cleared
                        Card(
                            modifier = Modifier.weight(1f),
                            colors = CardDefaults.cardColors(containerColor = DeepObsidian),
                            border = BorderStroke(1.dp, CardStroke.copy(alpha = 0.5f))
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = "Файлов и куки",
                                    color = TextSecondary,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Medium
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "$totalClearedFilesCount шт.",
                                    color = LaserBlue,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Black
                                )
                            }
                        }

                        // Total Sessions
                        Card(
                            modifier = Modifier.weight(1f),
                            colors = CardDefaults.cardColors(containerColor = DeepObsidian),
                            border = BorderStroke(1.dp, CardStroke.copy(alpha = 0.5f))
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = "Всего сессий",
                                    color = TextSecondary,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Medium
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "${logs.size}",
                                    color = EmeraldGreen,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Black
                                )
                            }
                        }
                    }
                }
            }
        }

        // Action Row
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Записи оптимизаций",
                    color = TextPrimary,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
                if (logs.isNotEmpty()) {
                    Text(
                        text = "Очистить историю",
                        color = CoralRed,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier
                            .clickable { viewModel.clearHistoryLogs() }
                            .testTag("clear_history_text")
                    )
                }
            }
        }

        if (logs.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(DarkGraphite, shape = RoundedCornerShape(16.dp))
                        .border(1.dp, CardStroke, shape = RoundedCornerShape(16.dp))
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.History,
                            contentDescription = "No History",
                            tint = TextSecondary.copy(alpha = 0.4f),
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "История очистки пуста.",
                            color = TextPrimary,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Запустите сканирование, чтобы найти временные файлы и ускорить работу смартфона.",
                            color = TextSecondary,
                            fontSize = 11.sp,
                            textAlign = TextAlign.Center,
                            lineHeight = 16.sp
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(
                            onClick = onNavigateToScan,
                            colors = ButtonDefaults.buttonColors(containerColor = NeonTeal, contentColor = DeepObsidian),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.testTag("history_start_scan_button")
                        ) {
                            Text(text = "ПЕРЕЙТИ К ОЧИСТКЕ", fontSize = 11.sp, fontWeight = FontWeight.Black)
                        }
                    }
                }
            }
        } else {
            items(logs) { log ->
                val formatter = remember { SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault()) }
                val dateString = formatter.format(Date(log.timestamp))

                val logIcon = when {
                    log.cleanType.contains("Кэш") || log.cleanType.contains("Cache") -> Icons.Default.CleaningServices
                    log.cleanType.contains("Cookie") || log.cleanType.contains("Куки") -> Icons.Default.Cookie
                    log.cleanType.contains("Временные") || log.cleanType.contains("Temp") -> Icons.Default.FolderOpen
                    log.cleanType.contains("История") || log.cleanType.contains("History") -> Icons.Default.History
                    log.cleanType.contains("Быстрая") || log.cleanType.contains("Quick") -> Icons.Default.FlashOn
                    else -> Icons.Default.CleanHands
                }

                val logColor = when {
                    log.cleanType.contains("Кэш") || log.cleanType.contains("Cache") -> NeonTeal
                    log.cleanType.contains("Cookie") || log.cleanType.contains("Куки") -> LaserBlue
                    log.cleanType.contains("Временные") || log.cleanType.contains("Temp") -> CoralRed
                    log.cleanType.contains("Быстрая") || log.cleanType.contains("Quick") -> EmeraldGreen
                    else -> RoyalPurple
                }

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp)
                        .testTag("history_log_item_${log.id}"),
                    colors = CardDefaults.cardColors(containerColor = DarkGraphite),
                    border = BorderStroke(1.dp, CardStroke)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .background(logColor.copy(alpha = 0.15f), shape = RoundedCornerShape(10.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = logIcon,
                                    contentDescription = log.cleanType,
                                    tint = logColor,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = log.cleanType,
                                    color = TextPrimary,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = dateString,
                                    color = TextSecondary,
                                    fontSize = 10.sp
                                )
                            }
                        }
                        
                        Text(
                            text = if (log.cleanType.contains("Cookie") || log.cleanType.contains("Куки") || log.cleanType.contains("История") || log.cleanType.contains("History")) {
                                log.formattedAmount
                            } else {
                                "-${log.formattedAmount}"
                            },
                            color = if (log.cleanType.contains("Cookie") || log.cleanType.contains("Куки") || log.cleanType.contains("История") || log.cleanType.contains("History")) {
                                LaserBlue
                            } else {
                                EmeraldGreen
                            },
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Black
                        )
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(40.dp)) }
    }
}

@Composable
fun BrowserLinkCard(name: String, packageName: String, context: Context) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable {
                try {
                    val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                        data = Uri.parse("package:$packageName")
                    }
                    context.startActivity(intent)
                } catch (e: Exception) {
                    Toast
                        .makeText(
                            context,
                            "Браузер $name не установлен на вашем устройстве",
                            Toast.LENGTH_SHORT
                        )
                        .show()
                }
            },
        colors = CardDefaults.cardColors(containerColor = DarkGraphite),
        border = BorderStroke(1.dp, CardStroke)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Smartphone,
                    contentDescription = name,
                    tint = LaserBlue,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(text = name, color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    Text(text = "Открыть сведения о приложении", color = TextSecondary, fontSize = 11.sp)
                }
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                contentDescription = "Open",
                tint = NeonTeal,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
fun LogItemRow(log: CleanLog) {
    val formatter = remember { SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault()) }
    val dateString = formatter.format(Date(log.timestamp))

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 6.dp),
        colors = CardDefaults.cardColors(containerColor = DarkGraphite),
        border = BorderStroke(1.dp, CardStroke)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = log.cleanType,
                    color = TextPrimary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = dateString,
                    color = TextSecondary,
                    fontSize = 10.sp
                )
            }
            Text(
                text = "+${log.formattedAmount}",
                color = EmeraldGreen,
                fontSize = 13.sp,
                fontWeight = FontWeight.Black
            )
        }
    }
}

@Composable
fun RootStatusPanel(viewModel: CleanViewModel) {
    val isRootGranted by viewModel.isRootGranted.collectAsState()
    val isRequestingRoot by viewModel.isRequestingRoot.collectAsState()
    
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        colors = CardDefaults.cardColors(containerColor = if (isRootGranted) DeepObsidian else DarkGraphite),
        border = BorderStroke(1.dp, if (isRootGranted) EmeraldGreen.copy(alpha = 0.5f) else CoralRed.copy(alpha = 0.3f)),
        shape = RoundedCornerShape(20.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .background(
                                color = if (isRootGranted) EmeraldGreen.copy(alpha = 0.15f) else CoralRed.copy(alpha = 0.15f),
                                shape = RoundedCornerShape(12.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.AdminPanelSettings,
                            contentDescription = "Root",
                            tint = if (isRootGranted) EmeraldGreen else CoralRed,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "Root-режим Суперпользователя",
                            color = TextPrimary,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (isRootGranted) "Права суперадминистратора активны" else "Требуется для глубокого сканирования",
                            color = TextSecondary,
                            fontSize = 11.sp
                        )
                    }
                }
                
                if (isRootGranted) {
                    Box(
                        modifier = Modifier
                            .background(EmeraldGreen.copy(alpha = 0.2f), shape = RoundedCornerShape(6.dp))
                            .border(1.dp, EmeraldGreen, shape = RoundedCornerShape(6.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "АКТИВИРОВАН",
                            color = EmeraldGreen,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Black
                        )
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(14.dp))
            HorizontalDivider(color = CardStroke.copy(alpha = 0.4f))
            Spacer(modifier = Modifier.height(14.dp))
            
            if (isRootGranted) {
                Text(
                    text = "Предоставлен полный доступ к директориям /data/data/ и /cache. Теперь вы можете безопасно очищать файлы сторонних приложений, управлять их заморозкой и сканировать системные логи.",
                    color = TextSecondary,
                    fontSize = 12.sp,
                    lineHeight = 18.sp
                )
                Spacer(modifier = Modifier.height(16.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = { viewModel.deepRootClean() },
                        colors = ButtonDefaults.buttonColors(containerColor = CoralRed, contentColor = TextPrimary),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(imageVector = Icons.Default.FlashOn, contentDescription = "Deep Clean", modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("DEEP ROOT ЧИСТКА", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                    Button(
                        onClick = { viewModel.revokeRootPermission() },
                        colors = ButtonDefaults.buttonColors(containerColor = CardStroke, contentColor = TextPrimary),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(0.8f)
                    ) {
                        Text("ОТКЛЮЧИТЬ", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            } else {
                Text(
                    text = "Позволяет сканировать и удалять кэш, cookies и логи в защищенных папках установленных приложений (WhatsApp, Telegram, Chrome и др.), а также системные временные папки.",
                    color = TextSecondary,
                    fontSize = 12.sp,
                    lineHeight = 18.sp
                )
                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = { viewModel.requestRootPermission() },
                    colors = ButtonDefaults.buttonColors(containerColor = CoralRed, contentColor = TextPrimary),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !isRequestingRoot
                ) {
                    if (isRequestingRoot) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), color = TextPrimary, strokeWidth = 2.dp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("ЗАПРОС ПРАВ SUPERUSER...", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    } else {
                        Icon(imageVector = Icons.Default.Lock, contentDescription = "Request Root", modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("АКТИВИРОВАТЬ ROOT (SU)", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun RootAppsManagementSection(viewModel: CleanViewModel) {
    val isRootGranted by viewModel.isRootGranted.collectAsState()
    val appsList by viewModel.rootAppsList.collectAsState()
    val whitelist by viewModel.appWhitelist.collectAsState()
    
    if (isRootGranted) {
        var showSystemApps by remember { mutableStateOf(false) }
        var isExpanded by remember { mutableStateOf(true) }
        
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            colors = CardDefaults.cardColors(containerColor = DarkGraphite),
            border = BorderStroke(1.dp, CardStroke),
            shape = RoundedCornerShape(20.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { isExpanded = !isExpanded },
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Android,
                            contentDescription = "Apps",
                            tint = NeonTeal,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Папки установленных приложений",
                            color = TextPrimary,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Icon(
                        imageVector = if (isExpanded) Icons.Default.ArrowDropUp else Icons.Default.ArrowDropDown,
                        contentDescription = "Expand",
                        tint = TextSecondary
                    )
                }
                
                if (isExpanded) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Вы можете управлять изолированными кэшами и системными состояниями установленных программ. В режиме суперадминистратора доступен сброс без полного удаления.",
                        color = TextSecondary,
                        fontSize = 12.sp,
                        lineHeight = 17.sp,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )
                    
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Показывать системные пакеты",
                            color = TextPrimary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Checkbox(
                            checked = showSystemApps,
                            onCheckedChange = { showSystemApps = it },
                            colors = CheckboxDefaults.colors(
                                checkedColor = NeonTeal,
                                uncheckedColor = TextSecondary,
                                checkmarkColor = DeepObsidian
                            )
                        )
                    }
                    
                    val filteredApps = appsList.filter { showSystemApps || !it.isSystem }
                    
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        filteredApps.take(10).forEach { app ->
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = DeepObsidian.copy(alpha = 0.5f)),
                                border = BorderStroke(1.dp, CardStroke.copy(alpha = 0.4f))
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Text(
                                                    text = app.name,
                                                    color = TextPrimary,
                                                    fontSize = 13.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                                if (app.isSystem) {
                                                    Spacer(modifier = Modifier.width(6.dp))
                                                    Box(
                                                        modifier = Modifier
                                                            .background(CardStroke, shape = RoundedCornerShape(3.dp))
                                                            .padding(horizontal = 4.dp, vertical = 1.dp)
                                                    ) {
                                                        Text("SYS", color = TextSecondary, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                                                    }
                                                }
                                                if (app.isFrozen) {
                                                    Spacer(modifier = Modifier.width(6.dp))
                                                    Box(
                                                        modifier = Modifier
                                                            .background(CoralRed.copy(alpha = 0.2f), shape = RoundedCornerShape(3.dp))
                                                            .padding(horizontal = 4.dp, vertical = 1.dp)
                                                    ) {
                                                        Text("ЗАМОРОЖЕН", color = CoralRed, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                                                    }
                                                }
                                                if (whitelist.contains(app.packageName)) {
                                                    Spacer(modifier = Modifier.width(6.dp))
                                                    Box(
                                                        modifier = Modifier
                                                            .background(EmeraldGreen.copy(alpha = 0.2f), shape = RoundedCornerShape(3.dp))
                                                            .padding(horizontal = 4.dp, vertical = 1.dp)
                                                    ) {
                                                        Text("БЕЛЫЙ СПИСОК", color = EmeraldGreen, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                                                    }
                                                }
                                            }
                                            Text(
                                                text = app.packageName,
                                                color = TextSecondary,
                                                fontSize = 10.sp,
                                                fontFamily = FontFamily.Monospace,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        Column(horizontalAlignment = Alignment.End) {
                                            Text(
                                                text = "Кэш: ${viewModel.formatSize(app.cacheSize)}",
                                                color = if (app.cacheSize > 0) CoralRed else TextSecondary,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Text(
                                                text = "Данные: ${viewModel.formatSize(app.dataSize)}",
                                                color = TextSecondary,
                                                fontSize = 9.sp
                                            )
                                        }
                                    }
                                    
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.End,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        TextButton(
                                            onClick = { viewModel.toggleAppFrozen(app.packageName) },
                                            colors = ButtonDefaults.textButtonColors(contentColor = if (app.isFrozen) EmeraldGreen else CoralRed),
                                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                                        ) {
                                            Icon(
                                                imageVector = if (app.isFrozen) Icons.Default.Check else Icons.Default.Block,
                                                contentDescription = "Freeze",
                                                modifier = Modifier.size(12.dp)
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(if (app.isFrozen) "РАЗМОРОЗИТЬ" else "ЗАМОРОЗИТЬ", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                        }
                                        
                                        Spacer(modifier = Modifier.width(6.dp))
                                        
                                        TextButton(
                                            onClick = { viewModel.forceStopApp(app.packageName) },
                                            colors = ButtonDefaults.textButtonColors(contentColor = LaserBlue),
                                            enabled = !app.isStopped,
                                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                                        ) {
                                            Text(if (app.isStopped) "ОСТАНОВЛЕН" else "ОСТАНОВИТЬ", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                        }
                                        
                                        Spacer(modifier = Modifier.width(6.dp))
                                        
                                        Button(
                                            onClick = { viewModel.cleanAppFolder(app.packageName) },
                                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldGreen.copy(alpha = 0.2f), contentColor = EmeraldGreen),
                                            shape = RoundedCornerShape(6.dp),
                                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                                            modifier = Modifier.height(28.dp),
                                            enabled = app.cacheSize > 0
                                        ) {
                                            Text("ОЧИСТИТЬ КЭШ", fontSize = 9.sp, fontWeight = FontWeight.Black)
                                        }
                                    }
                                }
                            }
                        }
                        if (filteredApps.size > 10) {
                            Text(
                                text = "+еще ${filteredApps.size - 10} приложений доступно в реестре суперпользователя",
                                color = TextSecondary,
                                fontSize = 11.sp,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun RootTempFoldersSection(viewModel: CleanViewModel) {
    val isRootGranted by viewModel.isRootGranted.collectAsState()
    val tempFolders by viewModel.tempFoldersList.collectAsState()
    
    if (isRootGranted) {
        var isExpanded by remember { mutableStateOf(true) }
        
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            colors = CardDefaults.cardColors(containerColor = DarkGraphite),
            border = BorderStroke(1.dp, CardStroke),
            shape = RoundedCornerShape(20.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { isExpanded = !isExpanded },
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Folder,
                            contentDescription = "Folders",
                            tint = NeonTeal,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Системные временные папки",
                            color = TextPrimary,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Icon(
                        imageVector = if (isExpanded) Icons.Default.ArrowDropUp else Icons.Default.ArrowDropDown,
                        contentDescription = "Expand",
                        tint = TextSecondary
                    )
                }
                
                if (isExpanded) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Очистка системных директорий, логов отладки, Dalvik кэша и временных файлов Android. Удаление безопасно и высвобождает значительный объем памяти.",
                        color = TextSecondary,
                        fontSize = 12.sp,
                        lineHeight = 17.sp,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )
                    
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        tempFolders.forEach { folder ->
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = DeepObsidian.copy(alpha = 0.5f)),
                                border = BorderStroke(1.dp, CardStroke.copy(alpha = 0.4f))
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(
                                                text = folder.name,
                                                color = TextPrimary,
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                            if (folder.isSystem) {
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Box(
                                                    modifier = Modifier
                                                        .background(CoralRed.copy(alpha = 0.15f), shape = RoundedCornerShape(3.dp))
                                                        .padding(horizontal = 4.dp, vertical = 1.dp)
                                                ) {
                                                    Text("СИСТЕМА", color = CoralRed, fontSize = 7.sp, fontWeight = FontWeight.Bold)
                                                }
                                            }
                                        }
                                        Text(
                                            text = "${folder.path} (${folder.fileCount} файлов)",
                                            color = TextSecondary,
                                            fontSize = 10.sp,
                                            fontFamily = FontFamily.Monospace,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    
                                    Spacer(modifier = Modifier.width(8.dp))
                                    
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(
                                            text = viewModel.formatSize(folder.size),
                                            color = if (folder.size > 0) CoralRed else TextSecondary,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Black
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Button(
                                            onClick = { viewModel.cleanTempFolder(folder.path) },
                                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldGreen.copy(alpha = 0.2f), contentColor = EmeraldGreen),
                                            shape = RoundedCornerShape(6.dp),
                                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                                            modifier = Modifier.height(26.dp),
                                            enabled = folder.size > 0
                                        ) {
                                            Text("ОЧИСТИТЬ", fontSize = 8.sp, fontWeight = FontWeight.Black)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AnalysisDetailsDialog(viewModel: CleanViewModel) {
    val showDetails by viewModel.showDetailsDialog.collectAsState()
    val detailedItems by viewModel.detailedScanItems.collectAsState()
    val selectedItems by viewModel.selectedDetailedItems.collectAsState()
    var showConfirmClearSelected by remember { mutableStateOf(false) }

    if (showDetails) {
        Dialog(
            onDismissRequest = { viewModel.setShowDetailsDialog(false) },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Card(
                modifier = Modifier
                    .fillMaxWidth(0.92f)
                    .fillMaxHeight(0.85f)
                    .border(1.dp, CardStroke, shape = RoundedCornerShape(16.dp)),
                colors = CardDefaults.cardColors(containerColor = DarkGraphite),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(20.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.List,
                                contentDescription = "Details",
                                tint = NeonTeal,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Детали анализа системы",
                                color = TextPrimary,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold
                              )
                        }
                        IconButton(onClick = { viewModel.setShowDetailsDialog(false) }) {
                            Icon(imageVector = Icons.Default.Close, contentDescription = "Close", tint = TextSecondary)
                        }
                    }

                    HorizontalDivider(color = CardStroke, modifier = Modifier.padding(vertical = 12.dp))

                    if (detailedItems.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                "Нет просканированных данных. Выполните сканирование.",
                                color = TextSecondary,
                                fontSize = 13.sp,
                                textAlign = TextAlign.Center
                            )
                        }
                    } else {
                        // Select all option
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val allSelected = selectedItems.size == detailedItems.size && detailedItems.isNotEmpty()
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.clickable {
                                    viewModel.setAllDetailedItemsSelected(!allSelected)
                                }
                            ) {
                                Checkbox(
                                    checked = allSelected,
                                    onCheckedChange = { viewModel.setAllDetailedItemsSelected(it) },
                                    colors = CheckboxDefaults.colors(
                                        checkedColor = NeonTeal,
                                        uncheckedColor = CardStroke,
                                        checkmarkColor = DeepObsidian
                                    ),
                                    modifier = Modifier.testTag("select_all_detailed_checkbox")
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "Выбрать все",
                                    color = TextPrimary,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                            Text(
                                text = "Выбрано: ${selectedItems.size} из ${detailedItems.size}",
                                color = TextSecondary,
                                fontSize = 12.sp
                            )
                        }

                        LazyColumn(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            val categories = detailedItems.groupBy { it.category }
                            categories.forEach { (catName, itemsInCat) ->
                                item {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .background(DeepObsidian, shape = RoundedCornerShape(4.dp))
                                            .padding(horizontal = 8.dp, vertical = 4.dp)
                                    ) {
                                        Text(
                                            text = catName.uppercase(),
                                            color = if (catName == "Рут") CoralRed else NeonTeal,
                                            fontWeight = FontWeight.Black,
                                            fontSize = 11.sp
                                        )
                                    }
                                }

                                items(itemsInCat) { item ->
                                    val isItemSelected = selectedItems.contains(item.name)
                                    Card(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable {
                                                viewModel.toggleDetailedItemSelection(item.name)
                                            },
                                        colors = CardDefaults.cardColors(
                                            containerColor = if (isItemSelected) DeepObsidian.copy(alpha = 0.8f) else DeepObsidian.copy(alpha = 0.5f)
                                        ),
                                        border = BorderStroke(1.dp, if (isItemSelected) NeonTeal.copy(alpha = 0.6f) else CardStroke.copy(alpha = 0.4f))
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(12.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Checkbox(
                                                checked = isItemSelected,
                                                onCheckedChange = {
                                                    viewModel.toggleDetailedItemSelection(item.name)
                                                },
                                                colors = CheckboxDefaults.colors(
                                                    checkedColor = NeonTeal,
                                                    uncheckedColor = CardStroke,
                                                    checkmarkColor = DeepObsidian
                                                ),
                                                modifier = Modifier.testTag("detailed_item_checkbox_${item.name}")
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Column(modifier = Modifier.weight(1f)) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Text(
                                                        text = item.name,
                                                        color = TextPrimary,
                                                        fontSize = 13.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis,
                                                        modifier = Modifier.weight(1f)
                                                    )
                                                    Text(
                                                        text = item.sizeOrInfo,
                                                        color = EmeraldGreen,
                                                        fontSize = 13.sp,
                                                        fontWeight = FontWeight.Black
                                                    )
                                                }
                                                Spacer(modifier = Modifier.height(4.dp))
                                                Text(
                                                    text = item.path,
                                                    color = TextSecondary,
                                                    fontSize = 10.sp,
                                                    fontFamily = FontFamily.Monospace,
                                                    maxLines = 2,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = { viewModel.setShowDetailsDialog(false) },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(containerColor = CardStroke, contentColor = TextPrimary),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("ЗАКРЫТЬ", fontWeight = FontWeight.Bold)
                        }
                        
                        Button(
                            onClick = { showConfirmClearSelected = true },
                            enabled = selectedItems.isNotEmpty(),
                            modifier = Modifier
                                .weight(1.3f)
                                .testTag("clear_selected_btn"),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = CoralRed,
                                contentColor = TextPrimary,
                                disabledContainerColor = CardStroke.copy(alpha = 0.5f),
                                disabledContentColor = TextSecondary.copy(alpha = 0.5f)
                            ),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("ОЧИСТИТЬ (${selectedItems.size})", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }

    if (showConfirmClearSelected) {
        Dialog(
            onDismissRequest = { showConfirmClearSelected = false }
        ) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .testTag("confirm_clear_selected_dialog"),
                colors = CardDefaults.cardColors(containerColor = DarkGraphite),
                border = BorderStroke(2.dp, CoralRed),
                shape = RoundedCornerShape(24.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Default.Warning,
                        contentDescription = "Warning",
                        tint = CoralRed,
                        modifier = Modifier.size(48.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "Подтверждение очистки",
                        color = TextPrimary,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Вы уверены, что хотите полностью удалить выбранные элементы (${selectedItems.size} шт.)? Это действие невозможно отменить.",
                        color = TextSecondary,
                        fontSize = 13.sp,
                        textAlign = TextAlign.Center,
                        lineHeight = 18.sp
                    )
                    Spacer(modifier = Modifier.height(24.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Button(
                            onClick = { showConfirmClearSelected = false },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(containerColor = CardStroke, contentColor = TextPrimary),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("ОТМЕНА", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                        
                        Button(
                            onClick = {
                                viewModel.clearSelectedDetailedItems()
                                showConfirmClearSelected = false
                            },
                            modifier = Modifier
                                .weight(1.3f)
                                .testTag("confirm_clear_selected_btn"),
                            colors = ButtonDefaults.buttonColors(containerColor = CoralRed, contentColor = TextPrimary),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("УДАЛИТЬ", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun StorageBreakdownDashboard(
    viewModel: CleanViewModel,
    scannedCacheSize: Long,
    scannedCookieCount: Int,
    scannedTempSize: Long,
    cleanCompleted: Boolean
) {
    // Determine current values based on state
    val isScanned = scannedCacheSize > 0 || scannedCookieCount > 0 || scannedTempSize > 0
    
    val cacheSize = if (cleanCompleted) {
        if (viewModel.selectCache.collectAsState().value) 0L else scannedCacheSize
    } else if (isScanned) {
        scannedCacheSize
    } else {
        41_200_000L // 41.2 MB baseline
    }

    val cookiesSize = if (cleanCompleted) {
        if (viewModel.selectCookies.collectAsState().value) 0L else (scannedCookieCount * 100_000L)
    } else if (isScanned) {
        scannedCookieCount * 100_000L // 100KB per cookie
    } else {
        14_200_000L // 14.2 MB baseline
    }

    val tempDataSize = if (cleanCompleted) {
        if (viewModel.selectTemp.collectAsState().value) 0L else scannedTempSize
    } else if (isScanned) {
        scannedTempSize
    } else {
        18_400_000L // 18.4 MB baseline
    }

    val totalBytes = cacheSize + cookiesSize + tempDataSize
    
    // If all is 0, let's avoid dividing by zero
    val safeTotalBytes = if (totalBytes == 0L) 1L else totalBytes

    val cachePercent = (cacheSize.toFloat() / safeTotalBytes.toFloat() * 100f)
    val cookiesPercent = (cookiesSize.toFloat() / safeTotalBytes.toFloat() * 100f)
    val tempPercent = (tempDataSize.toFloat() / safeTotalBytes.toFloat() * 100f)

    var selectedSegment by remember { mutableStateOf(0) } // 0: Cache, 1: Cookies, 2: Temp

    // Animations for the three segments
    val cacheSweepTarget = (cachePercent / 100f) * 360f
    val cookiesSweepTarget = (cookiesPercent / 100f) * 360f
    val tempSweepTarget = (tempPercent / 100f) * 360f

    val cacheSweep by animateFloatAsState(
        targetValue = cacheSweepTarget,
        animationSpec = spring(dampingRatio = 0.85f, stiffness = Spring.StiffnessLow)
    )
    val cookiesSweep by animateFloatAsState(
        targetValue = cookiesSweepTarget,
        animationSpec = spring(dampingRatio = 0.85f, stiffness = Spring.StiffnessLow)
    )
    val tempSweep by animateFloatAsState(
        targetValue = tempSweepTarget,
        animationSpec = spring(dampingRatio = 0.85f, stiffness = Spring.StiffnessLow)
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp)
            .testTag("storage_breakdown_dashboard"),
        colors = CardDefaults.cardColors(containerColor = DarkGraphite),
        border = BorderStroke(1.dp, CardStroke.copy(alpha = 0.6f)),
        shape = RoundedCornerShape(24.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Дашборд Распределения Памяти",
                        color = TextPrimary,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (isScanned) "Фактический анализ хранилища" else "Оценка перед очисткой",
                        color = if (isScanned) NeonTeal else TextSecondary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
                
                Box(
                    modifier = Modifier
                        .background(
                            if (isScanned) NeonTeal.copy(alpha = 0.15f) else CardStroke,
                            shape = RoundedCornerShape(6.dp)
                        )
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = if (isScanned) "АНАЛИЗ ACTIVE" else "ESTIMATE",
                        color = if (isScanned) NeonTeal else TextSecondary,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Black
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Main Row containing Chart and Selected Details
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Circular Donut Chart
                Box(
                    modifier = Modifier
                        .size(130.dp)
                        .padding(8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val strokeWidth = 12.dp.toPx()
                        val diameter = size.width - strokeWidth
                        val arcSize = Size(diameter, diameter)
                        val offset = strokeWidth / 2f

                        var startAngle = -90f

                        // Segment 1: Cache (NeonTeal)
                        if (cacheSweep > 0.1f) {
                            drawArc(
                                color = NeonTeal,
                                startAngle = startAngle,
                                sweepAngle = cacheSweep,
                                useCenter = false,
                                style = Stroke(
                                    width = if (selectedSegment == 0) strokeWidth + 4.dp.toPx() else strokeWidth,
                                    cap = StrokeCap.Round
                                ),
                                size = arcSize,
                                topLeft = Offset(offset, offset)
                            )
                            startAngle += cacheSweep
                        }

                        // Segment 2: Cookies (LaserBlue)
                        if (cookiesSweep > 0.1f) {
                            drawArc(
                                color = LaserBlue,
                                startAngle = startAngle,
                                sweepAngle = cookiesSweep,
                                useCenter = false,
                                style = Stroke(
                                    width = if (selectedSegment == 1) strokeWidth + 4.dp.toPx() else strokeWidth,
                                    cap = StrokeCap.Round
                                ),
                                size = arcSize,
                                topLeft = Offset(offset, offset)
                            )
                            startAngle += cookiesSweep
                        }

                        // Segment 3: App Temp Logs (CoralRed)
                        if (tempSweep > 0.1f) {
                            drawArc(
                                color = CoralRed,
                                startAngle = startAngle,
                                sweepAngle = tempSweep,
                                useCenter = false,
                                style = Stroke(
                                    width = if (selectedSegment == 2) strokeWidth + 4.dp.toPx() else strokeWidth,
                                    cap = StrokeCap.Round
                                ),
                                size = arcSize,
                                topLeft = Offset(offset, offset)
                            )
                        }
                    }

                    // Display info inside ring
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = when (selectedSegment) {
                                0 -> "${cachePercent.toInt()}%"
                                1 -> "${cookiesPercent.toInt()}%"
                                else -> "${tempPercent.toInt()}%"
                            },
                            color = when (selectedSegment) {
                                0 -> NeonTeal
                                1 -> LaserBlue
                                else -> CoralRed
                            },
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Black
                        )
                        Text(
                            text = "доля",
                            color = TextSecondary,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.width(16.dp))

                // Detail display for selected segment
                Column(modifier = Modifier.weight(1f)) {
                    val categoryName = when (selectedSegment) {
                        0 -> "Файлы кэша"
                        1 -> "Cookies & трекеры"
                        else -> "Логи и дампы"
                    }
                    val categoryColor = when (selectedSegment) {
                        0 -> NeonTeal
                        1 -> LaserBlue
                        else -> CoralRed
                    }
                    val categorySizeFormatted = when (selectedSegment) {
                        0 -> viewModel.formatSize(cacheSize)
                        1 -> if (isScanned) "$scannedCookieCount файлов (~${viewModel.formatSize(cookiesSize)})" else "142 файла (~${viewModel.formatSize(cookiesSize)})"
                        else -> viewModel.formatSize(tempDataSize)
                    }
                    val categoryDesc = when (selectedSegment) {
                        0 -> "Временный кэш картинок, макетов и системного WebView браузера."
                        1 -> "Файлы отслеживания рекламных сетей, идентификаторы сессий и трекеры."
                        else -> "Остаточные файлы обновлений, дампы сбоев и временный буфер обмена."
                    }

                    Text(
                        text = categoryName.uppercase(),
                        color = categoryColor,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.sp
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = categorySizeFormatted,
                        color = TextPrimary,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = categoryDesc,
                        color = TextSecondary.copy(alpha = 0.85f),
                        fontSize = 11.sp,
                        lineHeight = 15.sp,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            HorizontalDivider(color = CardStroke.copy(alpha = 0.3f))
            Spacer(modifier = Modifier.height(12.dp))

            // Interactive Legend / Tabs
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Item 0: Cache
                LegendItem(
                    label = "Кэш",
                    color = NeonTeal,
                    sizeStr = viewModel.formatSize(cacheSize),
                    isSelected = selectedSegment == 0,
                    onClick = { selectedSegment = 0 }
                )

                // Item 1: Cookies
                LegendItem(
                    label = "Куки",
                    color = LaserBlue,
                    sizeStr = if (isScanned) "$scannedCookieCount шт" else "142 шт",
                    isSelected = selectedSegment == 1,
                    onClick = { selectedSegment = 1 }
                )

                // Item 2: Logs
                LegendItem(
                    label = "Логи/Врем.",
                    color = CoralRed,
                    sizeStr = viewModel.formatSize(tempDataSize),
                    isSelected = selectedSegment == 2,
                    onClick = { selectedSegment = 2 }
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
            HorizontalDivider(color = CardStroke.copy(alpha = 0.3f))
            Spacer(modifier = Modifier.height(12.dp))

            // Quick Clean Button Section
            Button(
                onClick = { viewModel.showQuickCleanConfirmation() },
                colors = ButtonDefaults.buttonColors(
                    containerColor = NeonTeal.copy(alpha = 0.15f),
                    contentColor = NeonTeal
                ),
                border = BorderStroke(1.dp, NeonTeal.copy(alpha = 0.4f)),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("quick_clean_button")
            ) {
                Icon(
                    imageVector = Icons.Default.FlashOn,
                    contentDescription = "Quick Clean",
                    tint = NeonTeal,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "БЫСТРАЯ ОЧИСТКА ПРИЛОЖЕНИЙ",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 1.sp
                )
            }
        }
    }
}

@Composable
fun LegendItem(
    label: String,
    color: Color,
    sizeStr: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .clickable(onClick = onClick)
            .background(
                color = if (isSelected) color.copy(alpha = 0.08f) else Color.Transparent,
                shape = RoundedCornerShape(12.dp)
            )
            .border(
                width = 1.dp,
                color = if (isSelected) color.copy(alpha = 0.4f) else Color.Transparent,
                shape = RoundedCornerShape(12.dp)
            )
            .padding(horizontal = 8.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .background(color, shape = CircleShape)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                color = if (isSelected) TextPrimary else TextSecondary,
                fontSize = 11.sp,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
            )
        }
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = sizeStr,
            color = if (isSelected) color else TextSecondary.copy(alpha = 0.7f),
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun CleanupConfirmDialog(viewModel: CleanViewModel) {
    val showConfirm by viewModel.showCleanupConfirmDialog.collectAsState()
    
    if (showConfirm) {
        val selectCache by viewModel.selectCache.collectAsState()
        val selectCookies by viewModel.selectCookies.collectAsState()
        val selectTemp by viewModel.selectTemp.collectAsState()
        val selectHistory by viewModel.selectHistory.collectAsState()

        val scannedCacheSize by viewModel.scannedCacheSize.collectAsState()
        val scannedCookieCount by viewModel.scannedCookieCount.collectAsState()
        val scannedTempSize by viewModel.scannedTempSize.collectAsState()
        val scannedHistoryCount by viewModel.scannedHistoryCount.collectAsState()

        val isCleaning by viewModel.isCleaning.collectAsState()
        val isQuickCleanMode by viewModel.isQuickCleanMode.collectAsState()
        val progress by viewModel.scanProgress.collectAsState()
        val statusText by viewModel.scanStatusText.collectAsState()
        val logsList by viewModel.scanLogsList.collectAsState()
        
        val rootApps by viewModel.rootAppsList.collectAsState()
        val nonSystemApps = rootApps.filter { !it.isSystem }
        val nonSystemCacheSize = nonSystemApps.sumOf { it.cacheSize }

        Dialog(
            onDismissRequest = { 
                if (!isCleaning) {
                    viewModel.setShowCleanupConfirmDialog(false) 
                }
            }
        ) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .testTag("cleanup_confirm_dialog"),
                colors = CardDefaults.cardColors(containerColor = DarkGraphite),
                border = BorderStroke(2.dp, if (isCleaning) NeonTeal else CoralRed),
                shape = RoundedCornerShape(24.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    if (!isCleaning) {
                        if (isQuickCleanMode) {
                            // Quick Clean confirmation
                            Icon(
                                imageVector = Icons.Default.Warning,
                                contentDescription = "Warning",
                                tint = NeonTeal,
                                modifier = Modifier.size(48.dp)
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = "Быстрая очистка сторонних приложений",
                                color = TextPrimary,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Вы собираетесь выполнить автоматическое удаление кэшированных файлов для всех установленных несистемных приложений без изменения ваших настроек, сессий или сообщений.",
                                color = TextSecondary,
                                fontSize = 12.sp,
                                textAlign = TextAlign.Center,
                                lineHeight = 16.sp
                            )
                            
                            Spacer(modifier = Modifier.height(20.dp))
                            
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(DeepObsidian, shape = RoundedCornerShape(12.dp))
                                    .border(1.dp, CardStroke, shape = RoundedCornerShape(12.dp))
                                    .padding(16.dp)
                            ) {
                                ConfirmCategoryRow(
                                    name = "Найдено приложений",
                                    detail = "${nonSystemApps.size} приложений",
                                    color = NeonTeal
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                ConfirmCategoryRow(
                                    name = "Освобождаемый кэш",
                                    detail = viewModel.formatSize(nonSystemCacheSize),
                                    color = EmeraldGreen
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "⚠️ Безопасная очистка: пароли и логины не будут стерты",
                                    color = TextSecondary,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Medium,
                                    modifier = Modifier.padding(start = 16.dp)
                                )
                            }
                            
                            Spacer(modifier = Modifier.height(24.dp))
                            
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                OutlinedButton(
                                    onClick = { viewModel.setShowCleanupConfirmDialog(false) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp),
                                    border = BorderStroke(1.dp, CardStroke),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = TextPrimary)
                                ) {
                                    Text("ОТМЕНА", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                }
                                
                                Button(
                                    onClick = { 
                                        viewModel.startQuickCleanExecution()
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = EmeraldGreen,
                                        contentColor = DeepObsidian
                                    ),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Text("НАЧАТЬ", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                }
                            }
                        } else {
                            // Title/Header
                            Icon(
                                imageVector = Icons.Default.Warning,
                                contentDescription = "Warning",
                                tint = CoralRed,
                                modifier = Modifier.size(48.dp)
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = "Подтверждение очистки",
                                color = TextPrimary,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Вы собираетесь запустить процесс полной очистки выбранных категорий данных. Пожалуйста, проверьте список:",
                                color = TextSecondary,
                                fontSize = 12.sp,
                                textAlign = TextAlign.Center,
                                lineHeight = 16.sp
                            )
                            
                            Spacer(modifier = Modifier.height(20.dp))
                            
                            // Categories List to be cleaned
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(DeepObsidian, shape = RoundedCornerShape(12.dp))
                                    .border(1.dp, CardStroke, shape = RoundedCornerShape(12.dp))
                                    .padding(16.dp)
                            ) {
                                var itemsCount = 0
                                
                                if (selectCache) {
                                    itemsCount++
                                    ConfirmCategoryRow(
                                        name = "Кэш системы и приложений",
                                        detail = viewModel.formatSize(scannedCacheSize),
                                        color = NeonTeal
                                    )
                                }
                                if (selectCookies) {
                                    if (itemsCount > 0) Spacer(modifier = Modifier.height(12.dp))
                                    itemsCount++
                                    ConfirmCategoryRow(
                                        name = "Cookies и трекеры",
                                        detail = "$scannedCookieCount файлов",
                                        color = LaserBlue,
                                        warning = "Выйдет из учетных записей"
                                    )
                                }
                                if (selectTemp) {
                                    if (itemsCount > 0) Spacer(modifier = Modifier.height(12.dp))
                                    itemsCount++
                                    ConfirmCategoryRow(
                                        name = "Временные логи/дампы",
                                        detail = viewModel.formatSize(scannedTempSize),
                                        color = CoralRed
                                    )
                                }
                                if (selectHistory) {
                                    if (itemsCount > 0) Spacer(modifier = Modifier.height(12.dp))
                                    itemsCount++
                                    ConfirmCategoryRow(
                                        name = "История блокировок",
                                        detail = "$scannedHistoryCount элементов",
                                        color = EmeraldGreen
                                    )
                                }
                                
                                if (itemsCount == 0) {
                                    Text(
                                        text = "Ни одна категория не выбрана!",
                                        color = CoralRed,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.fillMaxWidth(),
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                            
                            Spacer(modifier = Modifier.height(24.dp))
                            
                            // Action Buttons
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                OutlinedButton(
                                    onClick = { viewModel.setShowCleanupConfirmDialog(false) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp),
                                    border = BorderStroke(1.dp, CardStroke),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = TextPrimary)
                                ) {
                                    Text("ОТМЕНА", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                }
                                
                                Button(
                                    onClick = { 
                                        viewModel.startCleanup()
                                    },
                                    enabled = (selectCache || selectCookies || selectTemp || selectHistory),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = EmeraldGreen,
                                        contentColor = DeepObsidian,
                                        disabledContainerColor = CardStroke,
                                        disabledContentColor = TextSecondary
                                    ),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Text("ОЧИСТИТЬ", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                }
                            }
                        }
                    } else {
                        // Dynamic progress of active cleanup process inside the same modal
                        Icon(
                            imageVector = Icons.Default.CleaningServices,
                            contentDescription = "Cleaning",
                            tint = NeonTeal,
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "Выполняется очистка",
                            color = TextPrimary,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = statusText,
                            color = NeonTeal,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            textAlign = TextAlign.Center
                        )
                        
                        Spacer(modifier = Modifier.height(20.dp))
                        
                        // Progress Bar & Percentage
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Прогресс очистки",
                                color = TextSecondary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium
                            )
                            Text(
                                text = "${(progress * 100).toInt()}%",
                                color = NeonTeal,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        LinearProgressIndicator(
                            progress = { progress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp)),
                            color = NeonTeal,
                            trackColor = CardStroke
                        )
                        
                        Spacer(modifier = Modifier.height(20.dp))
                        
                        // Active mini-console inside dialog for live task status feedback
                        Text(
                            text = "КОНСОЛЬ ОЧИСТКИ:",
                            color = TextSecondary,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.align(Alignment.Start)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(120.dp)
                                .background(DeepObsidian, shape = RoundedCornerShape(8.dp))
                                .border(1.dp, CardStroke, shape = RoundedCornerShape(8.dp))
                                .padding(8.dp)
                        ) {
                            val listState = rememberLazyListState()
                            LaunchedEffect(logsList.size) {
                                if (logsList.isNotEmpty()) {
                                    listState.animateScrollToItem(logsList.size - 1)
                                }
                            }
                            LazyColumn(
                                state = listState,
                                modifier = Modifier.fillMaxSize()
                            ) {
                                items(logsList) { log ->
                                    Text(
                                        text = "> $log",
                                        color = EmeraldGreen,
                                        fontFamily = FontFamily.Monospace,
                                        fontSize = 11.sp,
                                        modifier = Modifier.padding(bottom = 2.dp)
                                    )
                                }
                            }
                        }
                        
                        Spacer(modifier = Modifier.height(20.dp))
                        
                        // Disable buttons/interactions during active cleanup, 
                        // but show completed/dismiss button when finished!
                        val finished = progress >= 0.99f
                        if (finished) {
                            Button(
                                onClick = { 
                                    viewModel.setShowCleanupConfirmDialog(false)
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = EmeraldGreen, contentColor = DeepObsidian),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("ЗАВЕРШИТЬ", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            }
                        } else {
                            Text(
                                text = "Пожалуйста, не закрывайте приложение...",
                                color = TextSecondary.copy(alpha = 0.7f),
                                fontSize = 11.sp,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ConfirmCategoryRow(
    name: String,
    detail: String,
    color: Color,
    warning: String? = null
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .background(color, shape = CircleShape)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = name,
                    color = TextPrimary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                )
            }
            Text(
                text = detail,
                color = color,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold
            )
        }
        if (warning != null) {
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "⚠️ $warning",
                color = CoralRed,
                fontSize = 10.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.padding(start = 16.dp)
            )
        }
    }
}



