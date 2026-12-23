package app.nova.messenger

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private data class ChatMessage(val text: String, val mine: Boolean)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { NovaApp() }
    }
}

@Composable
private fun NovaApp() {
    var showSettings by remember { mutableStateOf(false) }
    var draft by remember { mutableStateOf("") }
    var dark by remember { mutableStateOf(false) }
    var notifications by remember { mutableStateOf(true) }
    val messages = remember { mutableStateListOf<ChatMessage>() }
    val bg = if (dark) Color(0xFF101820) else Color(0xFFF3F5F7)
    val surface = if (dark) Color(0xFF1B2731) else Color.White
    val ink = if (dark) Color(0xFFEAF1F6) else Color(0xFF17212B)
    val accent = Color(0xFF1677D2)

    MaterialTheme(colorScheme = if (dark) darkColorScheme(primary = Color(0xFF65B5FF)) else lightColorScheme(primary = accent)) {
        Column(Modifier.fillMaxSize().background(bg)) {
            Row(
                Modifier.fillMaxWidth().background(surface).padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(Modifier.size(42.dp).background(Color(0xFFE1EEFA), CircleShape), contentAlignment = Alignment.Center) {
                    Text("N", color = accent, fontWeight = FontWeight.Bold, fontSize = 22.sp)
                }
                Spacer(Modifier.width(11.dp))
                Column(Modifier.weight(1f)) {
                    Text("NOVA", color = ink, fontWeight = FontWeight.SemiBold, fontSize = 18.sp)
                    Text("Özel sohbet", color = Color.Gray, fontSize = 12.sp)
                }
                IconButton(onClick = { showSettings = !showSettings }) {
                    Icon(if (showSettings) Icons.Default.ArrowBack else Icons.Default.Settings, contentDescription = "Ayarlar", tint = ink)
                }
                IconButton(onClick = { }) { Icon(Icons.Default.MoreVert, contentDescription = "Menü", tint = ink) }
            }

            if (showSettings) {
                Column(Modifier.weight(1f).fillMaxWidth().padding(20.dp)) {
                    Text("Ayarlar", color = ink, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(18.dp))
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                        Text("Koyu tema", color = ink, modifier = Modifier.weight(1f))
                        Switch(checked = dark, onCheckedChange = { dark = it })
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                        Text("Bildirimler", color = ink, modifier = Modifier.weight(1f))
                        Switch(checked = notifications, onCheckedChange = { notifications = it })
                    }
                    Spacer(Modifier.height(16.dp))
                    Text("NOVA özel sohbet uygulaması", color = Color.Gray, fontSize = 12.sp)
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f).fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item {
                        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                            Text("Bugün", color = Color.Gray, fontSize = 12.sp,
                                modifier = Modifier.background(surface, RoundedCornerShape(20.dp)).padding(horizontal = 12.dp, vertical = 6.dp))
                        }
                    }
                    if (messages.isEmpty()) {
                        item {
                            Box(Modifier.fillMaxWidth().padding(top = 48.dp), contentAlignment = Alignment.Center) {
                                Text("Sohbet burada görünecek.", color = Color.Gray)
                            }
                        }
                    }
                    items(messages) { msg ->
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = if (msg.mine) Arrangement.End else Arrangement.Start) {
                            Text(
                                msg.text,
                                color = ink,
                                modifier = Modifier.widthIn(max = 290.dp)
                                    .background(if (msg.mine) Color(0xFFD7F4D0) else surface, RoundedCornerShape(16.dp))
                                    .padding(horizontal = 14.dp, vertical = 10.dp)
                            )
                        }
                    }
                }
                Row(
                    Modifier.fillMaxWidth().background(surface).padding(horizontal = 8.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { }) { Icon(Icons.Default.AttachFile, contentDescription = "Dosya", tint = Color.Gray) }
                    OutlinedTextField(
                        value = draft, onValueChange = { draft = it },
                        modifier = Modifier.weight(1f),
                        placeholder = { Text("Mesaj yaz") },
                        shape = RoundedCornerShape(24.dp),
                        singleLine = true
                    )
                    IconButton(onClick = {
                        if (draft.isNotBlank()) {
                            messages.add(ChatMessage(draft.trim(), true))
                            draft = ""
                        }
                    }) { Icon(Icons.Default.Send, contentDescription = "Gönder", tint = accent) }
                }
            }
        }
    }
}
