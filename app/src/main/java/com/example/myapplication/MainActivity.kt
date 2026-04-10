package com.example.myapplication

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.core.view.WindowCompat
import com.example.myapplication.security.*
import kotlinx.coroutines.*

// Кирпично-оранжевый цвет
private val BrickOrange = Color(0xFFE07A5F)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        WindowCompat.setDecorFitsSystemWindows(window, false)
        setContent {
            var isDark by remember { mutableStateOf(true) }
            MaterialTheme(colorScheme = if (isDark) darkColorScheme() else lightColorScheme()) {
                SecurityApp(isDark) { isDark = it }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SecurityApp(isDark: Boolean, onThemeChange: (Boolean) -> Unit) {
    var showDialog by remember { mutableStateOf(false) }
    var namedResults by remember { mutableStateOf<List<Pair<String, SecurityResult>>>(emptyList()) }
    var summary by remember { mutableStateOf("") }
    var hasIssues by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    // Разделяем названия для кнопок (винительный падеж) и для результатов (именительный падеж)
    val checks: List<Triple<String, String, SecurityCheck>> = remember {
        listOf(
            Triple("Root-доступ", "Root-доступ", RootCheck()),
            Triple("отладку по USB", "Отладка по USB", UsbDebugCheck()),
            Triple("блокировку экрана", "Блокировка экрана", ScreenLockCheck()),
            Triple("биометрию", "Биометрия", BiometricsCheck()),
            Triple("шифрование хранилища", "Шифрование хранилища", EncryptionCheck()),
            Triple("целостность загрузчика", "Целостность загрузчика", BootloaderSimpleCheck()),
            Triple("доступы повышенного доверия", "Доступы повышенного доверия", PrivilegedAccessesCheck()),
            Triple("неизвестные источники", "Неизвестные источники", UnknownSourcesCheck()),
            Triple("защиту Wi-Fi", "Защита Wi-Fi", WifiSecurityCheck()),
            Triple("ненужные сервисы", "Ненужные сервисы", UnnecessaryServicesCheck()),
            Triple("установленные СЗИ", "Установленные СЗИ", InstalledSecurityAppsCheck()),
            Triple("версию Android", "Версия Android", AndroidVersionCheck()),
            Triple("свободное место", "Свободное место", StorageSpaceCheck())
        )
    }

    val settingsMap = mapOf(
        "Root-доступ" to null,
        "Отладка по USB" to Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS,
        "Блокировка экрана" to Settings.ACTION_SECURITY_SETTINGS,
        "Биометрия" to Settings.ACTION_SECURITY_SETTINGS,
        "Шифрование хранилища" to Settings.ACTION_SECURITY_SETTINGS,
        "Целостность загрузчика" to null,
        "Доступы повышенного доверия" to Settings.ACTION_ACCESSIBILITY_SETTINGS,
        "Неизвестные источники" to Settings.ACTION_SECURITY_SETTINGS,
        "Защита Wi-Fi" to Settings.ACTION_WIFI_SETTINGS,
        "Ненужные сервисы" to Settings.ACTION_SETTINGS,
        "Установленные СЗИ" to "market://search?q=antivirus",
        "Версия Android" to Settings.ACTION_SETTINGS,
        "Свободное место" to Settings.ACTION_SETTINGS
    )

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Сканер безопасности",
                        style = MaterialTheme.typography.titleLarge.copy(
                            color = if (isDark) Color.White else Color.Black
                        )
                    )
                },
                actions = {
                    ThemeToggleIcon(
                        isDark = isDark,
                        onToggle = { onThemeChange(!isDark) }
                    )
                }
            )
        },
        content = { padding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(if (isDark) Color.Black else Color.White)
                    .padding(padding)
                    .padding(horizontal = 16.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.Top,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(Modifier.height(16.dp))

                // Кнопка «Проверить всё»
                Button(
                    onClick = {
                        scope.launch {
                            val results = checks.map { (_, displayName, check) ->
                                displayName to check.run(context)
                            }
                            namedResults = results
                            val riskCount = results.count { it.second.status == Status.RISK }
                            val warnCount = results.count { it.second.status == Status.WARN }
                            val okCount = results.count { it.second.status == Status.OK }
                            val unknownCount = results.count { it.second.status == Status.UNKNOWN }

                            hasIssues = riskCount > 0 || warnCount > 0

                            val assessment = when {
                                riskCount > 0 -> "Критическая уязвимость! Система небезопасна. Исправьте риски срочно."
                                warnCount > 0 -> "Средний уровень. Улучшите предупреждения."
                                else -> "Система в порядке."
                            }
                            val generalRec = "Общие рекомендации: Обновите Android, отключите ненужные сервисы, установите антивирус, проверьте приложения."
                            summary = "Подсчёт: OK: $okCount, RISK: $riskCount, WARN: $warnCount, UNKNOWN: $unknownCount\nОценка: $assessment\n$generalRec"
                            showDialog = true
                        }
                    },
                    modifier = Modifier.size(300.dp, 80.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF8A2BE2))
                ) {
                    Text("Проверить всё", fontSize = 20.sp, color = Color.White)
                }

                Spacer(Modifier.height(32.dp))

                checks.forEach { (buttonName, displayName, check) ->
                    Button(
                        onClick = {
                            scope.launch {
                                val res = check.run(context)
                                namedResults = listOf(displayName to res)
                                hasIssues = res.status == Status.RISK || res.status == Status.WARN
                                summary = ""
                                showDialog = true
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4B0082))
                    ) {
                        Text("Проверить $buttonName", color = Color.White)
                    }
                    Spacer(Modifier.height(16.dp))
                }
            }
        }
    )

    // === ДИАЛОГ С РЕЗУЛЬТАТАМИ ===
    if (showDialog) {
        Dialog(onDismissRequest = { showDialog = false }) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .wrapContentHeight()
                    .padding(16.dp),
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.surface
            ) {
                AnimatedVisibility(
                    visible = true,
                    enter = fadeIn() + scaleIn(),
                    exit = fadeOut() + scaleOut()
                ) {
                    Column(
                        modifier = Modifier
                            .padding(16.dp)
                            .verticalScroll(rememberScrollState())
                    ) {
                        Text(
                            "Результаты проверки",
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.align(Alignment.CenterHorizontally),
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(16.dp))

                        namedResults.forEach { (name, res) ->
                            Column {
                                Text(
                                    name,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(formatStatus(res))
                                Text("Рекомендации: ${res.recommendations}")
                                if (summary.isEmpty() && (res.status == Status.RISK || res.status == Status.WARN)) {
                                    val action = settingsMap[name]
                                    if (action != null) {
                                        Spacer(Modifier.height(8.dp))
                                        Button(
                                            onClick = {
                                                val intent = if (action.startsWith("market://")) {
                                                    Intent(Intent.ACTION_VIEW, Uri.parse(action))
                                                } else {
                                                    Intent(action)
                                                }
                                                context.startActivity(intent)
                                            },
                                            colors = ButtonDefaults.buttonColors(containerColor = BrickOrange)
                                        ) {
                                            Text("Перейти в настройки для исправления уязвимости", color = Color.White)
                                        }
                                    }
                                }
                                Spacer(Modifier.height(12.dp))
                            }
                        }

                        if (summary.isNotEmpty()) {
                            Text(
                                text = summary,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp,
                                    color = BrickOrange
                                ),
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth()
                            )

                            // Кнопка «Перейти в настройки» — только при уязвимостях
                            if (hasIssues) {
                                Spacer(Modifier.height(16.dp))
                                Button(
                                    onClick = {
                                        val intent = Intent(Settings.ACTION_SETTINGS)
                                        context.startActivity(intent)
                                    },
                                    modifier = Modifier.align(Alignment.CenterHorizontally),
                                    colors = ButtonDefaults.buttonColors(containerColor = BrickOrange)
                                ) {
                                    Text(
                                        "Перейти в настройки для исправления уязвимостей",
                                        color = Color.White
                                    )
                                }
                            }
                        }

                        Spacer(Modifier.height(16.dp))
                        Button(
                            onClick = { showDialog = false },
                            modifier = Modifier.align(Alignment.End)
                        ) {
                            Text("Закрыть")
                        }
                    }
                }
            }
        }
    }
}

/* ---------- Иконка переключения темы (солнце/луна) ---------- */
@Composable
fun ThemeToggleIcon(isDark: Boolean, onToggle: () -> Unit, modifier: Modifier = Modifier) {
    val icon = if (isDark) Icons.Filled.LightMode else Icons.Filled.DarkMode
    val rotation by animateFloatAsState(
        targetValue = if (isDark) 0f else 180f,
        animationSpec = tween(600, easing = FastOutSlowInEasing)
    )

    IconButton(
        onClick = onToggle,
        modifier = modifier
    ) {
        Icon(
            imageVector = icon,
            contentDescription = "Переключить тему",
            tint = if (isDark) Color.Yellow else Color(0xFF2C3E50),
            modifier = Modifier
                .size(32.dp)
                .rotate(rotation)
        )
    }
}

/* ---------- Форматирование статуса ---------- */
private fun formatStatus(res: SecurityResult): String = when (res.status) {
    Status.OK -> "✅ ${res.details}"
    Status.RISK -> "❌ ${res.details}"
    Status.WARN -> "⚠️ ${res.details}"
    Status.UNKNOWN -> "❓ ${res.details}"
}