package com.fh.downloader

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val NeonCyan = Color(0xFF00E5FF)
private val DarkBg = Color(0xFF05070D)
private val PanelBg = Color(0xFF0D1220)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { CyberApp() }
    }
}

@Composable
fun CyberApp() {
    var link by remember { mutableStateOf("") }
    var quality by remember { mutableStateOf("1080p") }
    var status by remember { mutableStateOf("READY") }
    val qualities = listOf("720p", "1080p", "4K", "MP3")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBg)
            .statusBarsPadding()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Text(
            "FH DOWNLOADER",
            color = NeonCyan,
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Monospace
        )
        Text(
            "// cyber download terminal",
            color = NeonCyan.copy(alpha = 0.6f),
            fontFamily = FontFamily.Monospace,
            fontSize = 13.sp
        )

        OutlinedTextField(
            value = link,
            onValueChange = { link = it },
            label = { Text("Paste link here", color = NeonCyan.copy(alpha = 0.7f)) },
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White,
                focusedBorderColor = NeonCyan,
                unfocusedBorderColor = NeonCyan.copy(alpha = 0.4f),
                cursorColor = NeonCyan
            )
        )

        Text("QUALITY", color = NeonCyan, fontFamily = FontFamily.Monospace)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            qualities.forEach { q ->
                val selected = q == quality
                OutlinedButton(
                    onClick = { quality = q },
                    shape = RoundedCornerShape(6.dp),
                    border = BorderStroke(1.dp, NeonCyan),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = if (selected) NeonCyan else PanelBg,
                        contentColor = if (selected) DarkBg else NeonCyan
                    ),
                    contentPadding = PaddingValues(horizontal = 12.dp)
                ) { Text(q, fontFamily = FontFamily.Monospace) }
            }
        }

        Button(
            onClick = {
                status = if (link.isBlank()) "ERROR: LINK EMPTY"
                else "READY: $quality (download engine next step)"
            },
            modifier = Modifier.fillMaxWidth().height(54.dp),
            shape = RoundedCornerShape(6.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = NeonCyan,
                contentColor = DarkBg
            )
        ) {
            Text("DOWNLOAD", fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
        }

        LinearProgressIndicator(
            progress = { 0f },
            modifier = Modifier.fillMaxWidth(),
            color = NeonCyan,
            trackColor = PanelBg
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(PanelBg, RoundedCornerShape(6.dp))
                .padding(14.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            Text("> $status", color = NeonCyan, fontFamily = FontFamily.Monospace, fontSize = 13.sp)
        }
    }
}
