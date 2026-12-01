
package com.fh.downloader

import android.app.DownloadManager
import android.content.ClipboardManager
import android.content.Context
import android.net.Uri
import android.os.Bundle
import android.os.Environment
import android.webkit.URLUtil
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Neon = Color(0xFF53E8FF)
private val Purple = Color(0xFF9B7BFF)
private val Dark = Color(0xFF070A13)
private val Panel = Color(0xFF141E30)
private val Muted = Color(0xFF91A0B8)
private val White = Color(0xFFF5F8FF)

private enum class Tab(val label: String, val icon: String) {
    HOME("Home", "⌂"),
    DOWNLOADS("Downloads", "⇩"),
    HISTORY("History", "◷"),
    SETTINGS("Settings", "⚙")
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { FHDownloaderApp() }
    }
}

@Composable
fun FHDownloaderApp() {
    var selected by remember { mutableStateOf(Tab.HOME) }
    var link by remember { mutableStateOf("") }
    var status by remember { mutableStateOf("SYSTEM READY") }
    var lastFile by remember { mutableStateOf("") }
    var error by remember { mutableStateOf(false) }
    val context = LocalContext.current

    MaterialTheme(colorScheme = darkColorScheme(primary = Neon)) {
        Box(
            Modifier.fillMaxSize().background(
                Brush.verticalGradient(
                    listOf(Color(0xFF151D32), Dark, Color(0xFF090D19))
                )
            )
        ) {
            Column(
                Modifier.fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .padding(horizontal = 18.dp)
            ) {
                Header()

                Box(Modifier.weight(1f)) {
                    when (selected) {
                        Tab.HOME -> HomeScreen(
                            link = link,
                            onLinkChange = { link = it },
                            status = status,
                            error = error,
                            onPaste = {
                                val clipboard = context.getSystemService(
                                    Context.CLIPBOARD_SERVICE
                                ) as ClipboardManager
                                link = clipboard.primaryClip?.getItemAt(0)
                                    ?.coerceToText(context)?.toString() ?: link
                            },
                            onDownload = {
                                try {
                                    val uri = Uri.parse(link.trim())
                                    require(uri.scheme == "https" || uri.scheme == "http") {
                                        "Enter a valid HTTP/HTTPS link"
                                    }
                                    require(!uri.host.isNullOrBlank()) {
                                        "Invalid link"
                                    }

                                    val name = URLUtil.guessFileName(
                                        link.trim(), null, null
                                    ).ifBlank { "fh_download" }

                                    val request = DownloadManager.Request(uri)
                                        .setTitle(name)
                                        .setDescription("FH Downloader")
                                        .setNotificationVisibility(
                                            DownloadManager.Request
                                                .VISIBILITY_VISIBLE_NOTIFY_COMPLETED
                                        )
                                        .setAllowedOverMetered(true)
                                        .setAllowedOverRoaming(false)
                                        .setDestinationInExternalPublicDir(
                                            Environment.DIRECTORY_DOWNLOADS,
                                            name
                                        )

                                    val manager = context.getSystemService(
                                        Context.DOWNLOAD_SERVICE
                                    ) as DownloadManager

                                    manager.enqueue(request)
                                    lastFile = name
                                    status = "DOWNLOAD ADDED TO QUEUE"
                                    error = false
                                } catch (e: Exception) {
                                    status = e.message ?: "DOWNLOAD FAILED"
                                    error = true
                                }
                            }
                        )

                        Tab.DOWNLOADS -> InfoScreen(
                            "Active Downloads",
                            "Your downloads are managed by Android.",
                            "⇩",
                            "Check your phone's notification shade for download progress."
                        )

                        Tab.HISTORY -> InfoScreen(
                            "Download History",
                            "Your recent download information.",
                            "◷",
                            if (lastFile.isBlank())
                                "No downloads yet. Start your first download from Home."
                            else
                                "Latest file: $lastFile\n\nFind it in your Downloads folder."
                        )

                        Tab.SETTINGS -> SettingsScreen()
                    }
                }

                BottomBar(selected) { selected = it }
                Spacer(Modifier.height(7.dp))
            }
        }
    }
}

@Composable
private fun Header() {
    Row(
        Modifier.fillMaxWidth().padding(top = 15.dp, bottom = 20.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier.size(46.dp).background(
                Brush.linearGradient(listOf(Neon, Purple)),
                RoundedCornerShape(15.dp)
            ),
            contentAlignment = Alignment.Center
        ) {
            Text("FH", color = Dark, fontSize = 19.sp,
                fontWeight = FontWeight.Black)
        }

        Spacer(Modifier.width(11.dp))

        Column(Modifier.weight(1f)) {
            Text("FH DOWNLOADER", color = White,
                fontWeight = FontWeight.ExtraBold, fontSize = 17.sp)
            Text("PREMIUM DOWNLOAD MANAGER",
                color = Muted, fontSize = 9.sp, letterSpacing = 1.sp)
        }

        Surface(
            color = Color(0xFF102B32),
            shape = CircleShape,
            border = androidx.compose.foundation.BorderStroke(
                1.dp, Neon.copy(alpha = .4f)
            )
        ) {
            Text("● ONLINE", color = Neon, fontSize = 9.sp,
                modifier = Modifier.padding(10.dp))
        }
    }
}

@Composable
private fun HomeScreen(
    link: String,
    onLinkChange: (String) -> Unit,
    status: String,
    error: Boolean,
    onPaste: () -> Unit,
    onDownload: () -> Unit
) {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            "Your media,\nready to save.",
            color = White, fontSize = 30.sp,
            lineHeight = 36.sp, fontWeight = FontWeight.ExtraBold
        )

        Text("A clean and simple download workspace.",
            color = Muted, fontSize = 13.sp)

        Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
            Pill("DIRECT URL", Neon)
            Pill("HTTP / HTTPS", Purple)
            Pill("ON DEVICE", Color(0xFF69D9A5))
        }

        GlassCard {
            Text("01  •  DOWNLOAD SOURCE",
                color = Neon, fontSize = 11.sp,
                fontWeight = FontWeight.Bold)

            Spacer(Modifier.height(13.dp))

            OutlinedTextField(
                value = link,
                onValueChange = onLinkChange,
                modifier = Modifier.fillMaxWidth(),
                placeholder = {
                    Text("Paste media URL here...", color = Muted)
                },
                minLines = 3,
                shape = RoundedCornerShape(15.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = White,
                    unfocusedTextColor = White,
                    focusedBorderColor = Neon,
                    unfocusedBorderColor = Color(0xFF344156),
                    cursorColor = Neon,
                    focusedContainerColor = Dark,
                    unfocusedContainerColor = Dark
                )
            )

            Text(
                "Supported: publicly accessible direct media links.",
                color = Muted, fontSize = 10.sp
            )

            Text(
                "▣  PASTE FROM CLIPBOARD",
                color = Neon, fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.clickable { onPaste() }
                    .padding(vertical = 8.dp)
            )

            Button(
                onClick = onDownload,
                enabled = link.isNotBlank(),
                modifier = Modifier.fillMaxWidth().height(54.dp),
                shape = RoundedCornerShape(15.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Neon,
                    contentColor = Dark
                )
            ) {
                Text("⇩   START DOWNLOAD",
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 1.sp)
            }
        }

        GlassCard {
            Text("SYSTEM STATUS", color = White,
                fontSize = 11.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(10.dp))
            Text(status,
                color = if (error) Color(0xFFFF7185) else Neon,
                fontWeight = FontWeight.Bold, fontSize = 12.sp)
        }

        Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
            Feature("01", "Simple", "Paste a direct link", Modifier.weight(1f))
            Feature("02", "On-device", "System download", Modifier.weight(1f))
            Feature("03", "Private", "Save to Downloads", Modifier.weight(1f))
        }

        Text(
            "FH DOWNLOADER  •  VERSION 1.1",
            color = Muted, fontSize = 9.sp,
            modifier = Modifier.align(Alignment.CenterHorizontally)
                .padding(vertical = 8.dp)
        )
    }
}

@Composable
private fun Pill(label: String, color: Color) {
    Surface(
        color = color.copy(alpha = .10f),
        shape = CircleShape,
        border = androidx.compose.foundation.BorderStroke(
            1.dp, color.copy(alpha = .35f)
        )
    ) {
        Text(label, color = color, fontSize = 8.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 7.dp))
    }
}

@Composable
private fun GlassCard(content: @Composable ColumnScope.() -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth()
            .border(1.dp, Color(0xFF29364A), RoundedCornerShape(21.dp)),
        color = Panel.copy(alpha = .92f),
        shape = RoundedCornerShape(21.dp),
        shadowElevation = 7.dp
    ) {
        Column(
            Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(9.dp),
            content = content
        )
    }
}

@Composable
private fun Feature(
    number: String,
    title: String,
    detail: String,
    modifier: Modifier
) {
    Surface(
        modifier = modifier.height(105.dp),
        color = Panel,
        shape = RoundedCornerShape(15.dp),
        border = androidx.compose.foundation.BorderStroke(
            1.dp, Color(0xFF29364A)
        )
    ) {
        Column(Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text(number, color = Purple, fontSize = 9.sp)
            Text(title, color = White, fontSize = 11.sp,
                fontWeight = FontWeight.Bold)
            Text(detail, color = Muted, fontSize = 9.sp,
                lineHeight = 12.sp)
        }
    }
}

@Composable
private fun InfoScreen(
    title: String,
    subtitle: String,
    symbol: String,
    message: String
) {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState())
            .padding(top = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(title, color = White, fontSize = 27.sp,
            fontWeight = FontWeight.ExtraBold)
        Text(subtitle, color = Muted, fontSize = 13.sp)

        GlassCard {
            Box(
                Modifier.fillMaxWidth().padding(10.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(symbol, color = Neon, fontSize = 48.sp)
            }
            Text(message, color = White,
                fontSize = 13.sp, lineHeight = 21.sp)
        }
    }
}

@Composable
private fun SettingsScreen() {
    var notifications by remember { mutableStateOf(true) }
    var wifiOnly by remember { mutableStateOf(false) }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState())
            .padding(top = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Settings", color = White, fontSize = 28.sp,
            fontWeight = FontWeight.ExtraBold)
        Text("Make FH Downloader work your way.", color = Muted)

        GlassCard {
            Text("DOWNLOAD PREFERENCES", color = Neon,
                fontSize = 11.sp, fontWeight = FontWeight.Bold)

            SettingRow("Completion notifications",
                notifications) { notifications = it }

            HorizontalDivider(color = Color(0xFF29364A))

            SettingRow("Wi-Fi only preference",
                wifiOnly) { wifiOnly = it }
        }

        GlassCard {
            Text("ABOUT", color = Neon, fontWeight = FontWeight.Bold)
            Text("FH Downloader", color = White, fontSize = 17.sp)
            Text("Version 1.1 • Premium UI", color = Muted,
                fontSize = 11.sp)
            Text("More features will be added in upcoming updates.",
                color = Muted, fontSize = 11.sp)
        }
    }
}

@Composable
private fun SettingRow(
    title: String,
    checked: Boolean,
    onChange: (Boolean) -> Unit
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(title, color = White, fontSize = 12.sp,
            modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onChange)
    }
}

@Composable
private fun BottomBar(selected: Tab, onSelect: (Tab) -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth()
            .border(1.dp, Color(0xFF29364A), RoundedCornerShape(19.dp)),
        color = Color(0xF0111725),
        shape = RoundedCornerShape(19.dp)
    ) {
        Row(
            Modifier.fillMaxWidth().padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            Tab.values().forEach { tab ->
                val active = selected == tab
                Column(
                    Modifier.weight(1f).clickable { onSelect(tab) }
                        .padding(vertical = 3.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(tab.icon,
                        color = if (active) Neon else Muted,
                        fontSize = 21.sp)
                    Text(tab.label,
                        color = if (active) Neon else Muted,
                        fontSize = 9.sp,
                        fontWeight = if (active) FontWeight.Bold
                            else FontWeight.Normal)
                }
            }
        }
    }
}
