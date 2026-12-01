
package com.fh.downloader

import android.app.DownloadManager
import android.content.Context
import android.net.Uri
import android.os.Bundle
import android.os.Environment
import android.webkit.URLUtil
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Neon = Color(0xFF00E5FF)
private val Dark = Color(0xFF070B14)
private val Panel = Color(0xFF111B2B)
private val Purple = Color(0xFF713CFF)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                FHDownloaderApp()
            }
        }
    }
}

@Composable
fun FHDownloaderApp() {
    val context = LocalContext.current
    var link by remember { mutableStateOf("") }
    var status by remember { mutableStateOf("SYSTEM READY") }
    var downloading by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Dark, Color(0xFF10152A), Dark)
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(22.dp),
            verticalArrangement = Arrangement.spacedBy(22.dp)
        ) {
            Spacer(Modifier.height(12.dp))

            Text(
                "FH DOWNLOADER",
                color = Neon,
                fontSize = 27.sp,
                fontWeight = FontWeight.ExtraBold,
                fontFamily = FontFamily.Monospace
            )

            Text(
                "PREMIUM DOWNLOAD TERMINAL",
                color = Color.LightGray,
                fontSize = 11.sp,
                letterSpacing = 2.sp
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Panel.copy(alpha = 0.92f)
                )
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        "DOWNLOAD SOURCE",
                        color = Neon,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )

                    OutlinedTextField(
                        value = link,
                        onValueChange = { link = it },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = {
                            Text("Paste direct media URL...")
                        },
                        minLines = 3,
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = Neon,
                            unfocusedBorderColor = Color.Gray,
                            focusedPlaceholderColor = Color.Gray,
                            unfocusedPlaceholderColor = Color.Gray,
                            cursorColor = Neon
                        )
                    )

                    Button(
                        onClick = {
                            val url = link.trim()
                            try {
                                val uri = Uri.parse(url)
                                if (
                                    uri.scheme != "https" &&
                                    uri.scheme != "http"
                                ) {
                                    throw IllegalArgumentException(
                                        "Enter a valid HTTP or HTTPS URL"
                                    )
                                }

                                val fileName = URLUtil.guessFileName(
                                    url, null, null
                                )

                                val request =
                                    DownloadManager.Request(uri)
                                        .setTitle(fileName)
                                        .setDescription(
                                            "Downloading with FH Downloader"
                                        )
                                        .setNotificationVisibility(
                                            DownloadManager.Request
                                                .VISIBILITY_VISIBLE_NOTIFY_COMPLETED
                                        )
                                        .setAllowedOverMetered(true)
                                        .setAllowedOverRoaming(false)
                                        .setDestinationInExternalPublicDir(
                                            Environment.DIRECTORY_DOWNLOADS,
                                            fileName
                                        )

                                val manager =
                                    context.getSystemService(
                                        Context.DOWNLOAD_SERVICE
                                    ) as DownloadManager

                                manager.enqueue(request)
                                status = "DOWNLOAD STARTED"
                                downloading = true
                            } catch (e: Exception) {
                                status = e.message ?: "DOWNLOAD ERROR"
                                downloading = false
                            }
                        },
                        enabled = link.isNotBlank(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Neon,
                            contentColor = Dark,
                            disabledContainerColor = Color.DarkGray
                        )
                    ) {
                        Text(
                            "⬇  START DOWNLOAD",
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 1.sp
                        )
                    }
                }
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Panel
                )
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        "DOWNLOAD STATUS",
                        color = Neon,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )

                    Text(
                        "> $status",
                        color = Color.White,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 13.sp
                    )

                    HorizontalDivider(
                        color = Color.Gray.copy(alpha = 0.3f)
                    )

                    Text(
                        "Files are saved in your Downloads folder.",
                        color = Color.LightGray,
                        fontSize = 12.sp
                    )
                }
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFF17152D)
                )
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        "FH  /  FEATURES",
                        color = Purple,
                        fontWeight = FontWeight.Bold
                    )
                    Text("• Direct media URL download", color = Color.White)
                    Text("• System download notification", color = Color.White)
                    Text("• Save to phone storage", color = Color.White)
                }
            }

            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    "FH DOWNLOADER  •  VERSION 1.0",
                    color = Color.Gray,
                    fontSize = 10.sp,
                    letterSpacing = 1.sp
                )
            }
        }
    }
}
