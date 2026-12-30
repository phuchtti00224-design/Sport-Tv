
package vn.sporttv.app

import android.os.Bundle
import android.net.Uri
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView

data class Channel(val name: String, val url: String)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            SportTV()
        }
    }
}

@Composable
fun SportTV() {
    val context = androidx.compose.ui.platform.LocalContext.current
    var channels by remember { mutableStateOf(listOf<Channel>()) }
    var url by remember { mutableStateOf("") }
    var showDialog by remember { mutableStateOf(false) }
    var current by remember { mutableStateOf<Channel?>(null) }
    var message by remember { mutableStateOf("Hãy thêm playlist M3U của bạn") }

    val player = remember {
        ExoPlayer.Builder(context).build()
    }

    DisposableEffect(Unit) {
        onDispose { player.release() }
    }

    MaterialTheme(colorScheme = darkColorScheme(
        primary = Color(0xFFE53945),
        background = Color(0xFF081426),
        surface = Color(0xFF172940)
    )) {
        Column(
            Modifier.fillMaxSize()
                .background(Color(0xFF081426))
                .padding(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Default.SportsSoccer,
                    null,
                    tint = Color(0xFFE53945),
                    modifier = Modifier.size(38.dp)
                )
                Spacer(Modifier.width(10.dp))
                Column {
                    Text(
                        "SPORT TV",
                        fontSize = 25.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        "BÓNG ĐÁ TRỰC TIẾP",
                        fontSize = 11.sp,
                        color = Color.LightGray
                    )
                }
            }

            Spacer(Modifier.height(20.dp))

            if (current != null) {
                Text(
                    "ĐANG PHÁT: ${current!!.name}",
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
                AndroidView(
                    factory = { ctx ->
                        PlayerView(ctx).apply {
                            this.player = player
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                        .height(210.dp)
                )
            } else {
                Box(
                    Modifier.fillMaxWidth()
                        .height(180.dp)
                        .background(
                            Color(0xFF172940),
                            RoundedCornerShape(18.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            Icons.Default.SportsSoccer,
                            null,
                            tint = Color(0xFFE53945),
                            modifier = Modifier.size(48.dp)
                        )
                        Text(
                            "SPORT TV LIVE",
                            color = Color.White,
                            fontSize = 21.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            "Thế giới bóng đá trong tay bạn",
                            color = Color.LightGray
                        )
                    }
                }
            }

            Spacer(Modifier.height(20.dp))

            Button(
                onClick = { showDialog = true },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.Add, null)
                Spacer(Modifier.width(8.dp))
                Text("THÊM PLAYLIST M3U")
            }

            Spacer(Modifier.height(16.dp))

            Text(
                "DANH SÁCH KÊNH",
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.height(8.dp))

            if (channels.isEmpty()) {
                Text(message, color = Color.LightGray)
            }

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(channels) { channel ->
                    Row(
                        Modifier.fillMaxWidth()
                            .background(
                                Color(0xFF172940),
                                RoundedCornerShape(12.dp)
                            )
                            .clickable {
                                current = channel
                                player.setMediaItem(
                                    MediaItem.fromUri(
                                        Uri.parse(channel.url)
                                    )
                                )
                                player.prepare()
                                player.play()
                            }
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.LiveTv,
                            null,
                            tint = Color(0xFFE53945)
                        )
                        Spacer(Modifier.width(12.dp))
                        Text(
                            channel.name,
                            color = Color.White,
                            modifier = Modifier.weight(1f)
                        )
                        Icon(
                            Icons.Default.PlayArrow,
                            null,
                            tint = Color.White
                        )
                    }
                }
            }
        }

        if (showDialog) {
            AlertDialog(
                onDismissRequest = { showDialog = false },
                title = { Text("Thêm playlist M3U") },
                text = {
                    OutlinedTextField(
                        value = url,
                        onValueChange = { url = it },
                        label = { Text("Đường dẫn M3U HTTPS") }
                    )
                },
                confirmButton = {
                    TextButton(onClick = {
                        if (url.startsWith("https://")) {
                            Thread {
                                try {
                                    val content = java.net.URL(url).readText()
                                    val result = mutableListOf<Channel>()
                                    var name = "Kênh truyền hình"

                                    content.lines().forEach { line ->
                                        val s = line.trim()
                                        if (s.startsWith("#EXTINF")) {
                                            name = s.substringAfterLast(",").trim()
                                        } else if (s.startsWith("https://")) {
                                            result.add(Channel(name, s))
                                        }
                                    }

                                    android.os.Handler(context.mainLooper).post {
                                        channels = result
                                        message = "Đã tải ${result.size} kênh"
                                        showDialog = false
                                    }
                                } catch (e: Exception) {
                                    android.os.Handler(context.mainLooper).post {
                                        message = "Không tải được playlist. Kiểm tra đường dẫn."
                                    }
                                }
                            }.start()
                        } else {
                            message = "Vui lòng nhập URL HTTPS hợp lệ"
                        }
                    }) {
                        Text("TẢI KÊNH")
                    }
                },
                dismissButton = {
                    TextButton(onClick = {
                        showDialog = false
                    }) {
                        Text("HỦY")
                    }
                }
            )
        }
    }
}
