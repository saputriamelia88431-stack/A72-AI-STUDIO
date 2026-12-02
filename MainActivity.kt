package com.a72.aistudio

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.room.Room
import com.a72.aistudio.data.AppDatabase
import com.a72.aistudio.data.PromptEntity
import com.a72.aistudio.engine.PromptEngine
import com.a72.aistudio.engine.PromptOptions
import kotlinx.coroutines.launch

private val Black = Color(0xFF101010)
private val Panel = Color(0xFF1C1C1C)
private val Red = Color(0xFFE32636)
private val White = Color(0xFFF5F5F5)
private val Muted = Color(0xFFAAAAAA)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val dao = AppDatabase.get(this).promptDao()
        setContent { A72App(dao) }
    }
}

@Composable
fun A72App(dao: com.a72.aistudio.data.PromptDao) {
    var page by remember { mutableStateOf("HOME") }
    var selectedType by remember { mutableStateOf("PHOTO") }
    var idea by remember { mutableStateOf("") }
    var style by remember { mutableStateOf("Cinematic") }
    var language by remember { mutableStateOf("Indonesia + English") }
    var ratio by remember { mutableStateOf("9:16") }
    var camera by remember { mutableStateOf("35mm lens, medium shot") }
    var lighting by remember { mutableStateOf("soft cinematic lighting") }
    var duration by remember { mutableStateOf("60 detik") }
    var result by remember { mutableStateOf<com.a72.aistudio.engine.PromptResult?>(null) }
    var resultIdea by remember { mutableStateOf("") }
    var resultType by remember { mutableStateOf("PHOTO") }
    val history by dao.observeAll().collectAsState(initial = emptyList())
    val favorites by dao.observeFavorites().collectAsState(initial = emptyList())
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = Red, background = Black, surface = Panel,
            onPrimary = White, onBackground = White, onSurface = White
        )
    ) {
        Scaffold(
            containerColor = Black,
            bottomBar = {
                NavigationBar(containerColor = Panel, contentColor = White) {
                    NavigationBarItem(
                        selected = page == "HOME", onClick = { page = "HOME" },
                        icon = { Icon(Icons.Default.Home, null) }, label = { Text("Home") }
                    )
                    NavigationBarItem(
                        selected = page == "HISTORY", onClick = { page = "HISTORY" },
                        icon = { Icon(Icons.Default.History, null) }, label = { Text("Riwayat") }
                    )
                    NavigationBarItem(
                        selected = page == "FAVORITES", onClick = { page = "FAVORITES" },
                        icon = { Icon(Icons.Default.Favorite, null) }, label = { Text("Favorit") }
                    )
                }
            }
        ) { padding ->
            when (page) {
                "HOME" -> HomeScreen(
                    padding, onPhoto = { selectedType = "PHOTO"; result = null; page = "GENERATOR" },
                    onVideo = { selectedType = "VIDEO"; result = null; page = "GENERATOR" }
                )
                "GENERATOR" -> GeneratorScreen(
                    padding, selectedType, idea, { idea = it }, style, { style = it },
                    language, { language = it }, ratio, { ratio = it }, camera, { camera = it },
                    lighting, { lighting = it }, duration, { duration = it }, result,
                    onGenerate = {
                        val opts = PromptOptions(selectedType, style, language, ratio, camera, lighting, duration)
                        result = PromptEngine.generate(idea, opts)
                        resultIdea = idea
                        resultType = selectedType
                    },
                    onSave = {
                        result?.let { r ->
                            scope.launch {
                                dao.insert(PromptEntity(
                                    promptType = resultType, originalIdea = resultIdea,
                                    generatedPrompt = r.prompt, negativePrompt = r.negative,
                                    style = style, language = language, aspectRatio = ratio
                                ))
                            }
                        }
                    },
                    onCopy = { text ->
                        val clipboard = context.getSystemService(android.content.Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
                        clipboard.setPrimaryClip(android.content.ClipData.newPlainText("A72 Prompt", text))
                    },
                    onBack = { page = "HOME" }
                )
                "HISTORY" -> PromptListScreen(padding, "Riwayat Prompt", history, dao, onShare = { shareText(context, it) })
                "FAVORITES" -> PromptListScreen(padding, "Prompt Favorit", favorites, dao, onShare = { shareText(context, it) })
            }
        }
    }
}

private fun shareText(context: android.content.Context, text: String) {
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, text)
    }
    context.startActivity(Intent.createChooser(intent, "Bagikan prompt"))
}

@Composable
fun HomeScreen(padding: PaddingValues, onPhoto: () -> Unit, onVideo: () -> Unit) {
    Column(
        Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Text("A72 AI STUDIO", color = White, fontSize = 27.sp, fontWeight = FontWeight.Black)
        Text("CREATE YOUR IMAGINATION.", color = Muted, fontSize = 11.sp, letterSpacing = 2.sp)
        Box(Modifier.fillMaxWidth().height(5.dp).background(Red, RoundedCornerShape(10.dp)))
        Text("Apa yang ingin kamu buat?", fontSize = 20.sp, fontWeight = FontWeight.Bold)
        FeatureCard("PHOTO PROMPT", "Buat prompt foto realistis, cinematic, anime, dan lainnya.", Icons.Default.Image, onPhoto)
        FeatureCard("VIDEO PROMPT", "Susun prompt video dengan gerakan kamera dan storyboard 30–60 detik.", Icons.Default.Movie, onVideo)
        Card(colors = CardDefaults.cardColors(containerColor = Panel)) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("HYBRID PROMPT ENGINE", color = Red, fontWeight = FontWeight.Bold)
                Text("Bekerja offline menggunakan template dan aturan penyusunan prompt. Tidak membutuhkan API berbayar.", color = Muted, fontSize = 13.sp)
            }
        }
        Text("DEVELOPED WITH A72 AI STUDIO", color = Muted, fontSize = 10.sp, letterSpacing = 1.sp)
    }
}

@Composable
fun FeatureCard(title: String, subtitle: String, icon: androidx.compose.ui.graphics.vector.ImageVector, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = Panel),
        shape = RoundedCornerShape(18.dp)
    ) {
        Row(Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            Icon(icon, null, tint = Red, modifier = Modifier.size(38.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text(title, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text(subtitle, color = Muted, fontSize = 12.sp)
            }
            Icon(Icons.Default.ArrowForward, null, tint = White)
        }
    }
}

@Composable
fun GeneratorScreen(
    padding: PaddingValues, type: String,
    idea: String, onIdea: (String) -> Unit,
    style: String, onStyle: (String) -> Unit,
    language: String, onLanguage: (String) -> Unit,
    ratio: String, onRatio: (String) -> Unit,
    camera: String, onCamera: (String) -> Unit,
    lighting: String, onLighting: (String) -> Unit,
    duration: String, onDuration: (String) -> Unit,
    result: com.a72.aistudio.engine.PromptResult?,
    onGenerate: () -> Unit, onSave: () -> Unit, onCopy: (String) -> Unit, onBack: () -> Unit
) {
    Column(Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, null) }
            Text(if (type == "PHOTO") "PHOTO PROMPT" else "VIDEO PROMPT", fontWeight = FontWeight.Bold, fontSize = 20.sp)
        }
        Text("Ceritakan ide kamu", color = Muted)
        OutlinedTextField(
            value = idea, onValueChange = onIdea, modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("Contoh: seorang pria berjalan di kota futuristik pada malam hari...") },
            minLines = 3, colors = fieldColors()
        )
        OptionDropdown("Gaya visual", style, listOf("Cinematic", "Photorealistic", "Anime", "3D Render", "Fantasy", "Documentary", "Product Photography"), onStyle)
        OptionDropdown("Bahasa prompt", language, listOf("Indonesia + English", "Indonesia", "English"), onLanguage)
        OptionDropdown("Rasio", ratio, listOf("9:16", "16:9", "1:1", "4:5"), onRatio)
        OptionDropdown("Kamera", camera, listOf("35mm lens, medium shot", "24mm wide angle", "50mm portrait lens", "85mm close-up", "Drone aerial shot", "Tracking shot"), onCamera)
        OptionDropdown("Pencahayaan", lighting, listOf("soft cinematic lighting", "golden hour", "neon night lighting", "dramatic low-key lighting", "natural daylight"), onLighting)
        if (type == "VIDEO") {
            OptionDropdown("Durasi target", duration, listOf("30 detik", "45 detik", "60 detik"), onDuration)
        }
        Button(onClick = onGenerate, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = Red)) {
            Icon(Icons.Default.AutoAwesome, null); Spacer(Modifier.width(8.dp)); Text("GENERATE PROMPT")
        }
        if (result != null) {
            HorizontalDivider(color = Muted.copy(alpha = .3f))
            Text("HASIL PROMPT", color = Red, fontWeight = FontWeight.Bold)
            PromptOutput("Main Prompt", result.prompt, onCopy)
            PromptOutput("Negative Prompt", result.negative, onCopy)
            if (type == "VIDEO") {
                Text("STORYBOARD 60 DETIK", color = Red, fontWeight = FontWeight.Bold)
                PromptEngine.storyboard(idea, duration).forEach { Text(it, color = White, fontSize = 13.sp) }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = onSave, modifier = Modifier.weight(1f), colors = ButtonDefaults.buttonColors(containerColor = Red)) {
                    Icon(Icons.Default.BookmarkAdd, null); Text(" Simpan")
                }
                OutlinedButton(onClick = { onCopy(result.prompt) }, modifier = Modifier.weight(1f)) {
                    Icon(Icons.Default.ContentCopy, null); Text(" Salin")
                }
            }
        }
    }
}

@Composable
fun fieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = Red, unfocusedBorderColor = Muted,
    focusedTextColor = White, unfocusedTextColor = White,
    focusedLabelColor = Red, cursorColor = Red
)

@Composable
fun OptionDropdown(label: String, selected: String, options: List<String>, onSelect: (String) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(label, color = Muted, fontSize = 12.sp)
        Box {
            OutlinedButton(onClick = { expanded = true }, modifier = Modifier.fillMaxWidth()) {
                Text(selected, modifier = Modifier.weight(1f))
                Icon(Icons.Default.ArrowDropDown, null)
            }
            DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                options.forEach { option ->
                    DropdownMenuItem(text = { Text(option) }, onClick = { onSelect(option); expanded = false })
                }
            }
        }
    }
}

@Composable
fun PromptOutput(title: String, content: String, onCopy: (String) -> Unit) {
    Card(colors = CardDefaults.cardColors(containerColor = Panel)) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(title, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                IconButton(onClick = { onCopy(content) }) { Icon(Icons.Default.ContentCopy, null, tint = Red) }
            }
            Text(content, color = White, fontSize = 12.sp)
        }
    }
}

@Composable
fun PromptListScreen(padding: PaddingValues, title: String, items: List<PromptEntity>, dao: com.a72.aistudio.data.PromptDao, onShare: (String) -> Unit) {
    val scope = rememberCoroutineScope()
    Column(Modifier.fillMaxSize().padding(padding).padding(18.dp)) {
        Text(title, fontSize = 23.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(12.dp))
        if (items.isEmpty()) {
            Text("Belum ada prompt tersimpan.", color = Muted)
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(items, key = { it.id }) { item ->
                    Card(colors = CardDefaults.cardColors(containerColor = Panel)) {
                        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("${item.promptType} • ${item.style}", fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                IconButton(onClick = {
                                    scope.launch { dao.setFavorite(item.id, !item.isFavorite) }
                                }) {
                                    Icon(
                                        if (item.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                        contentDescription = "Ubah favorit",
                                        tint = if (item.isFavorite) Red else Muted
                                    )
                                }
                                IconButton(onClick = { scope.launch { dao.delete(item) } }) {
                                    Icon(Icons.Default.Delete, contentDescription = "Hapus prompt", tint = Muted)
                                }
                            }
                            Text(item.originalIdea, color = Muted, fontSize = 12.sp)
                            Text(item.generatedPrompt, fontSize = 12.sp, maxLines = 5)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                TextButton(onClick = { onShare(item.generatedPrompt) }) { Text("Bagikan") }
                                TextButton(onClick = { onShare(item.generatedPrompt) }) { Text("Salin / Bagikan") }
                            }
                        }
                    }
                }
            }
        }
    }
}
