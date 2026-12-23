package app.nova.messenger

import android.content.Context
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.json.JSONArray
import org.json.JSONObject

private data class ChatMessage(val text: String, val mine: Boolean, val attachment: String? = null)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { NovaApp() }
    }
}

private fun loadMessages(context: Context): List<ChatMessage> {
    return try {
        val raw = context.getSharedPreferences("nova", Context.MODE_PRIVATE).getString("messages", "[]") ?: "[]"
        val array = JSONArray(raw)
        (0 until array.length()).map { i ->
            val item = array.getJSONObject(i)
            ChatMessage(item.optString("text"), item.optBoolean("mine"), item.optString("attachment").takeIf { it.isNotBlank() })
        }
    } catch (_: Exception) { emptyList() }
}

private fun saveMessages(context: Context, messages: List<ChatMessage>) {
    val array = JSONArray()
    messages.forEach { msg ->
        array.put(JSONObject().put("text", msg.text).put("mine", msg.mine).put("attachment", msg.attachment ?: ""))
    }
    context.getSharedPreferences("nova", Context.MODE_PRIVATE).edit().putString("messages", array.toString()).apply()
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
private fun NovaApp() {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("nova", Context.MODE_PRIVATE) }
    var showSettings by remember { mutableStateOf(false) }
    var draft by remember { mutableStateOf("") }
    var dark by remember { mutableStateOf(prefs.getBoolean("dark", false)) }
    var notifications by remember { mutableStateOf(prefs.getBoolean("notifications", true)) }
    var displayName by remember { mutableStateOf(prefs.getString("displayName", "Ben") ?: "Ben") }
    var selected by remember { mutableIntStateOf(-1) }
    var editing by remember { mutableIntStateOf(-1) }
    val messages = remember { mutableStateListOf<ChatMessage>().also { it.addAll(loadMessages(context)) } }
    val accent = Color(0xFF1677D2)
    val bg = if (dark) Color(0xFF101820) else Color(0xFFF3F5F7)
    val surface = if (dark) Color(0xFF1B2731) else Color.White
    val ink = if (dark) Color(0xFFEAF1F6) else Color(0xFF17212B)

    val attachmentPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        if (uri != null) {
            try { context.contentResolver.takePersistableUriPermission(uri, android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION) } catch (_: Exception) {}
            messages.add(ChatMessage("", true, uri.toString()))
            saveMessages(context, messages)
        }
    }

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
                    Text("Yerel sohbet önizlemesi", color = Color.Gray, fontSize = 12.sp)
                }
                IconButton(onClick = { showSettings = !showSettings; selected = -1 }) {
                    Icon(Icons.Default.Settings, contentDescription = "Ayarlar", tint = ink)
                }
            }

            if (showSettings) {
                Column(Modifier.weight(1f).fillMaxWidth().padding(20.dp)) {
                    Text("Ayarlar", color = ink, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(18.dp))
                    Text("Görünen ad", color = ink)
                    OutlinedTextField(
                        value = displayName, onValueChange = { displayName = it; prefs.edit().putString("displayName", it).apply() },
                        modifier = Modifier.fillMaxWidth(), singleLine = true
                    )
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                        Text("Koyu tema", color = ink, modifier = Modifier.weight(1f))
                        Switch(checked = dark, onCheckedChange = { dark = it; prefs.edit().putBoolean("dark", it).apply() })
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                        Text("Bildirim tercihi", color = ink, modifier = Modifier.weight(1f))
                        Switch(checked = notifications, onCheckedChange = { notifications = it; prefs.edit().putBoolean("notifications", it).apply() })
                    }
                    Spacer(Modifier.height(12.dp))
                    Text("Bildirim anahtarı yalnızca tercihi kaydeder; sunucu bildirimi henüz bağlı değil.", color = Color.Gray, fontSize = 12.sp)
                    Spacer(Modifier.height(20.dp))
                    OutlinedButton(onClick = {
                        messages.clear()
                        saveMessages(context, messages)
                    }) { Text("Bu cihazdaki sohbet geçmişini temizle") }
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
                    itemsIndexed(messages) { index, msg ->
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = if (msg.mine) Arrangement.End else Arrangement.Start) {
                            Column(
                                Modifier.widthIn(max = 290.dp)
                                    .background(if (msg.mine) Color(0xFFD7F4D0) else surface, RoundedCornerShape(16.dp))
                                    .combinedClickable(onClick = { selected = if (selected == index) -1 else index }, onLongClick = { selected = index })
                                    .padding(horizontal = 14.dp, vertical = 10.dp)
                            ) {
                                if (msg.text.isNotBlank()) Text(msg.text, color = Color(0xFF17212B))
                                if (msg.attachment != null) Text("Ek dosya: " + (Uri.parse(msg.attachment).lastPathSegment ?: "seçilen dosya"), color = Color(0xFF245A88), fontSize = 12.sp)
                                if (selected == index) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        TextButton(onClick = { draft = msg.text; editing = index; selected = -1 }) {
                                            Icon(Icons.Default.Edit, contentDescription = null); Text("Düzenle")
                                        }
                                        TextButton(onClick = {
                                            messages.removeAt(index); saveMessages(context, messages); selected = -1
                                        }) {
                                            Icon(Icons.Default.Delete, contentDescription = null); Text("Sil")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                Row(
                    Modifier.fillMaxWidth().background(surface).padding(horizontal = 8.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { attachmentPicker.launch(arrayOf("*/*")) }) {
                        Icon(Icons.Default.AttachFile, contentDescription = "Dosya ekle", tint = Color.Gray)
                    }
                    OutlinedTextField(
                        value = draft, onValueChange = { draft = it },
                        modifier = Modifier.weight(1f),
                        placeholder = { Text(if (editing >= 0) "Mesajı düzenle" else "Mesaj yaz") },
                        shape = RoundedCornerShape(24.dp), singleLine = true
                    )
                    IconButton(onClick = {
                        if (draft.isNotBlank()) {
                            if (editing >= 0 && editing < messages.size) messages[editing] = messages[editing].copy(text = draft.trim())
                            else messages.add(ChatMessage(draft.trim(), true))
                            draft = ""; editing = -1; saveMessages(context, messages)
                        }
                    }) { Icon(Icons.Default.Send, contentDescription = "Kaydet", tint = accent) }
                }
            }
        }
    }
}
