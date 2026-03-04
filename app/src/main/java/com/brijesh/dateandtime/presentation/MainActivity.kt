package com.brijesh.dateandtime.presentation

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.wear.compose.foundation.lazy.ScalingLazyColumn
import androidx.wear.compose.foundation.lazy.rememberScalingLazyListState
import androidx.wear.compose.material.Chip
import androidx.wear.compose.material.ChipDefaults
import androidx.wear.compose.material.Text
import androidx.wear.compose.material.dialog.Dialog
import androidx.wear.tooling.preview.devices.WearDevices
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import kotlinx.coroutines.delay

private val timeFormatter = DateTimeFormatter.ofPattern("HH:mm")
private val dayFormatter = DateTimeFormatter.ofPattern("EEE")
private val monthFormatter = DateTimeFormatter.ofPattern("MMM")

// --- Data Classes for Themes and Fonts ---
data class ThemeColors(
        val name: String,
        val bgGradient: Brush,
        val foreground: Color,
        val key: Color,
        val stringVal: Color,
        val number: Color,
        val punctuation: Color
)

data class FontOption(val name: String, val family: FontFamily)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        setTheme(android.R.style.Theme_DeviceDefault)

        setContent { JsonWatchFace() }
    }
}

@Composable
fun JsonWatchFace() {
    var time by remember { mutableStateOf(LocalDateTime.now()) }

    LaunchedEffect(Unit) {
        while (true) {
            time = LocalDateTime.now()
            delay(1000)
        }
    }

    // List of themes
    val themes = remember {
        listOf(
                // Dracula
                ThemeColors(
                        name = "dracula",
                        bgGradient =
                                Brush.radialGradient(
                                        listOf(Color(0xFF44475A), Color(0xFF282A36)),
                                        radius = 300f
                                ),
                        foreground = Color(0xFFF8F8F2),
                        key = Color(0xFFFF79C6),
                        stringVal = Color(0xFFF1FA8C),
                        number = Color(0xFFBD93F9),
                        punctuation = Color(0xFFF8F8F2)
                ),
                // One Dark (VS Code)
                ThemeColors(
                        name = "oneDark",
                        bgGradient =
                                Brush.radialGradient(
                                        listOf(Color(0xFF2C313A), Color(0xFF21252B)),
                                        radius = 300f
                                ),
                        foreground = Color(0xFFABB2BF),
                        key = Color(0xFFE06C75),
                        stringVal = Color(0xFF98C379),
                        number = Color(0xFFD19A66),
                        punctuation = Color(0xFFABB2BF)
                ),
                // White / Light Mode
                ThemeColors(
                        name = "white",
                        bgGradient =
                                Brush.radialGradient(
                                        listOf(Color(0xFFF3F3F3), Color(0xFFFFFFFF)),
                                        radius = 300f
                                ),
                        foreground = Color(0xFF24292E),
                        key = Color(0xFF005CC5),
                        stringVal = Color(0xFF032F62),
                        number = Color(0xFFD73A49),
                        punctuation = Color(0xFF24292E)
                ),
                // Linux Console (Retro Green)
                ThemeColors(
                        name = "linux",
                        bgGradient =
                                Brush.radialGradient(
                                        listOf(Color(0xFF1E1E1E), Color(0xFF000000)),
                                        radius = 300f
                                ),
                        foreground = Color(0xFF00FF00),
                        key = Color(0xFF00FF00),
                        stringVal = Color(0xFF00FF00),
                        number = Color(0xFF00FF00),
                        punctuation = Color(0xFF00FF00)
                ),
                // Mint
                ThemeColors(
                        name = "mint",
                        bgGradient =
                                Brush.radialGradient(
                                        listOf(Color(0xFF2F3630), Color(0xFF1C211F)),
                                        radius = 300f
                                ),
                        foreground = Color(0xFFE0E0E0),
                        key = Color(0xFF66BB6A),
                        stringVal = Color(0xFFA5D6A7),
                        number = Color(0xFFFFCA28),
                        punctuation = Color(0xFF9E9E9E)
                ),
                // Ubuntu (Orange / Purple)
                ThemeColors(
                        name = "ubuntu",
                        bgGradient =
                                Brush.radialGradient(
                                        listOf(Color(0xFF5E2750), Color(0xFF300A24)),
                                        radius = 300f
                                ),
                        foreground = Color(0xFFFFFFFF),
                        key = Color(0xFFE95420),
                        stringVal = Color(0xFFFDB813),
                        number = Color(0xFF772953),
                        punctuation = Color(0xFFFFFFFF)
                )
        )
    }

    // List of fonts
    val fonts = remember {
        listOf(
                FontOption("monospace", FontFamily.Monospace),
                FontOption("sans-serif", FontFamily.SansSerif),
                FontOption("serif", FontFamily.Serif),
                FontOption("cursive", FontFamily.Cursive),
                FontOption("default", FontFamily.Default)
        )
    }

    var themeIndex by remember { mutableIntStateOf(0) }
    var fontIndex by remember { mutableIntStateOf(0) }
    var showThemeDialog by remember { mutableStateOf(false) }
    var showFontDialog by remember { mutableStateOf(false) }

    val currentTheme = themes[themeIndex]
    val currentFont = fonts[fontIndex]

    val timeStr = time.format(timeFormatter)
    val sec = time.second
    val secStr = if (sec < 10) "0$sec" else sec.toString()

    val dayStr = time.format(dayFormatter)

    val dateNum = time.dayOfMonth.toString()

    val monthStr = time.format(monthFormatter)

    val yearNum = time.year.toString()

    val listState = rememberScalingLazyListState()

    Box(
            modifier =
                    Modifier.fillMaxSize()
                            .background(currentTheme.bgGradient)
                            .padding(4.dp)
                            .clip(CircleShape)
                            .border(2.dp, Color(0xFF6272A4).copy(alpha = 0.5f), CircleShape),
            contentAlignment = Alignment.Center
    ) {
        ScalingLazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally
        ) {
            item {
                Text(
                        text =
                                buildAnnotatedString {
                                    withStyle(
                                            SpanStyle(
                                                    color = currentTheme.foreground,
                                                    fontWeight = FontWeight.Bold
                                            )
                                    ) { append("{\n") }
                                },
                        fontFamily = currentFont.family,
                        fontSize = 12.sp,
                        lineHeight = 16.sp,
                        textAlign = TextAlign.Start,
                        modifier = Modifier.padding(top = 24.dp)
                )
            }
            // THEME Button Line
            item {
                Box(
                        modifier =
                                Modifier.padding(bottom = 2.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(Color.White.copy(alpha = 0.1f))
                                        .clickable { showThemeDialog = true }
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                            text =
                                    buildAnnotatedString {
                                        withStyle(SpanStyle(color = currentTheme.foreground)) {
                                            append("\"")
                                        }
                                        withStyle(SpanStyle(color = currentTheme.key)) {
                                            append("theme")
                                        }
                                        withStyle(SpanStyle(color = currentTheme.foreground)) {
                                            append("\": \"")
                                        }
                                        withStyle(SpanStyle(color = currentTheme.stringVal)) {
                                            append(currentTheme.name)
                                        }
                                        withStyle(SpanStyle(color = currentTheme.foreground)) {
                                            append("\",")
                                        }
                                    },
                            fontFamily = currentFont.family,
                            fontSize = 12.sp
                    )
                }
            }
            // FONT Button Line
            item {
                Box(
                        modifier =
                                Modifier.padding(bottom = 8.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(Color.White.copy(alpha = 0.1f))
                                        .clickable { showFontDialog = true }
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                            text =
                                    buildAnnotatedString {
                                        withStyle(SpanStyle(color = currentTheme.foreground)) {
                                            append("\"")
                                        }
                                        withStyle(SpanStyle(color = currentTheme.key)) {
                                            append("font")
                                        }
                                        withStyle(SpanStyle(color = currentTheme.foreground)) {
                                            append("\": \"")
                                        }
                                        withStyle(SpanStyle(color = currentTheme.stringVal)) {
                                            append(currentFont.name)
                                        }
                                        withStyle(SpanStyle(color = currentTheme.foreground)) {
                                            append("\",")
                                        }
                                    },
                            fontFamily = currentFont.family,
                            fontSize = 12.sp
                    )
                }
            }
            // TIME DATA LINES
            item {
                Text(
                        text =
                                buildAnnotatedString {
                                    withStyle(SpanStyle(color = currentTheme.foreground)) {
                                        append("  \"")
                                    }
                                    withStyle(SpanStyle(color = currentTheme.key)) {
                                        append("time")
                                    }
                                    withStyle(SpanStyle(color = currentTheme.foreground)) {
                                        append("\": \"")
                                    }
                                    withStyle(SpanStyle(color = currentTheme.stringVal)) {
                                        append(timeStr)
                                    }
                                    withStyle(SpanStyle(color = currentTheme.foreground)) {
                                        append("\",\n")
                                    }

                                    withStyle(SpanStyle(color = currentTheme.foreground)) {
                                        append("  \"")
                                    }
                                    withStyle(SpanStyle(color = currentTheme.key)) { append("sec") }
                                    withStyle(SpanStyle(color = currentTheme.foreground)) {
                                        append("\": ")
                                    }
                                    withStyle(SpanStyle(color = currentTheme.number)) {
                                        append(secStr)
                                    }
                                    withStyle(SpanStyle(color = currentTheme.foreground)) {
                                        append(",\n")
                                    }

                                    withStyle(SpanStyle(color = currentTheme.foreground)) {
                                        append("  \"")
                                    }
                                    withStyle(SpanStyle(color = currentTheme.key)) { append("day") }
                                    withStyle(SpanStyle(color = currentTheme.foreground)) {
                                        append("\": \"")
                                    }
                                    withStyle(SpanStyle(color = currentTheme.stringVal)) {
                                        append(dayStr)
                                    }
                                    withStyle(SpanStyle(color = currentTheme.foreground)) {
                                        append("\",\n")
                                    }

                                    withStyle(SpanStyle(color = currentTheme.foreground)) {
                                        append("  \"")
                                    }
                                    withStyle(SpanStyle(color = currentTheme.key)) { append("dt") }
                                    withStyle(SpanStyle(color = currentTheme.foreground)) {
                                        append("\": ")
                                    }
                                    withStyle(SpanStyle(color = currentTheme.number)) {
                                        append(dateNum)
                                    }
                                    withStyle(SpanStyle(color = currentTheme.foreground)) {
                                        append(",\n")
                                    }

                                    withStyle(SpanStyle(color = currentTheme.foreground)) {
                                        append("  \"")
                                    }
                                    withStyle(SpanStyle(color = currentTheme.key)) { append("mo") }
                                    withStyle(SpanStyle(color = currentTheme.foreground)) {
                                        append("\": \"")
                                    }
                                    withStyle(SpanStyle(color = currentTheme.stringVal)) {
                                        append(monthStr)
                                    }
                                    withStyle(SpanStyle(color = currentTheme.foreground)) {
                                        append("\",\n")
                                    }

                                    withStyle(SpanStyle(color = currentTheme.foreground)) {
                                        append("  \"")
                                    }
                                    withStyle(SpanStyle(color = currentTheme.key)) { append("yr") }
                                    withStyle(SpanStyle(color = currentTheme.foreground)) {
                                        append("\": ")
                                    }
                                    withStyle(SpanStyle(color = currentTheme.number)) {
                                        append(yearNum)
                                    }
                                    withStyle(SpanStyle(color = currentTheme.foreground)) {
                                        append("\n")
                                    }

                                    withStyle(
                                            SpanStyle(
                                                    color = currentTheme.foreground,
                                                    fontWeight = FontWeight.Bold
                                            )
                                    ) { append("}") }
                                },
                        fontFamily = currentFont.family,
                        fontSize = 12.sp,
                        lineHeight = 16.sp,
                        textAlign = TextAlign.Start,
                        modifier = Modifier.padding(bottom = 24.dp)
                )
            }
        }

        // --- Dialogs ---
        Dialog(showDialog = showThemeDialog, onDismissRequest = { showThemeDialog = false }) {
            val dialogListState = rememberScalingLazyListState()
            ScalingLazyColumn(
                    state = dialogListState,
                    modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.8f)),
                    horizontalAlignment = Alignment.CenterHorizontally
            ) {
                item {
                    Text(
                            "Theme Menu",
                            color = Color.White,
                            modifier = Modifier.padding(bottom = 8.dp, top = 16.dp)
                    )
                }
                items(themes.size) { index ->
                    Chip(
                            onClick = {
                                themeIndex = index
                                showThemeDialog = false
                            },
                            colors =
                                    ChipDefaults.primaryChipColors(
                                            backgroundColor = Color.DarkGray
                                    ),
                            label = { Text(themes[index].name, color = Color.White) },
                            modifier = Modifier.padding(bottom = 4.dp)
                    )
                }
            }
        }

        Dialog(showDialog = showFontDialog, onDismissRequest = { showFontDialog = false }) {
            val dialogListState = rememberScalingLazyListState()
            ScalingLazyColumn(
                    state = dialogListState,
                    modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.8f)),
                    horizontalAlignment = Alignment.CenterHorizontally
            ) {
                item {
                    Text(
                            "Font Menu",
                            color = Color.White,
                            modifier = Modifier.padding(bottom = 8.dp, top = 16.dp)
                    )
                }
                items(fonts.size) { index ->
                    Chip(
                            onClick = {
                                fontIndex = index
                                showFontDialog = false
                            },
                            colors =
                                    ChipDefaults.primaryChipColors(
                                            backgroundColor = Color.DarkGray
                                    ),
                            label = { Text(fonts[index].name, color = Color.White) },
                            modifier = Modifier.padding(bottom = 4.dp)
                    )
                }
            }
        }
    }
}

@Preview(device = WearDevices.SMALL_ROUND, showSystemUi = true)
@Composable
fun JsonWatchFacePreview() {
    JsonWatchFace()
}
