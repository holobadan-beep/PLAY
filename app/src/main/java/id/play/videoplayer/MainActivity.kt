package id.play.videoplayer

import android.content.Context
import android.net.Uri
import android.os.Bundle
import android.provider.OpenableColumns
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import java.io.File
import java.util.UUID
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private data class LocalVideo(
    val file: File,
    val name: String
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { PlayApp() }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PlayApp() {
    val context = LocalContext.current
    val preferences = remember {
        context.getSharedPreferences("play_library", Context.MODE_PRIVATE)
    }
    val videos = remember { mutableStateListOf<LocalVideo>() }
    val importScope = rememberCoroutineScope()
    var selectedVideo by remember { mutableStateOf<LocalVideo?>(null) }
    var currentTab by remember { mutableStateOf("Library") }
    var themeMode by remember {
        mutableStateOf(preferences.getString("theme", "System") ?: "System")
    }

    LaunchedEffect(Unit) {
        val saved = preferences.getStringSet("video_files", emptySet()).orEmpty()
        saved.forEach { raw ->
            val file = File(raw)
            if (file.isFile) {
                videos.add(LocalVideo(file, file.name.substringAfter('_', file.name)))
            }
        }

        // Migrate entries saved by the earlier URI-reference MVP when access is still available.
        val legacyUris = preferences.getStringSet("video_uris", emptySet()).orEmpty()
        legacyUris.forEach { raw ->
            val migrated = runCatching {
                withContext(Dispatchers.IO) {
                    copyVideoToPrivateStorage(context, Uri.parse(raw))
                }
            }.getOrNull()
            if (migrated != null && videos.none { it.file.absolutePath == migrated.first.absolutePath }) {
                videos.add(LocalVideo(migrated.first, migrated.second))
            }
        }

        preferences.edit()
            .putStringSet("video_files", videos.map { it.file.absolutePath }.toSet())
            .remove("video_uris")
            .apply()
    }

    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenMultipleDocuments()
    ) { uris ->
        importScope.launch {
            uris.forEach { uri ->
                val imported = withContext(Dispatchers.IO) {
                    copyVideoToPrivateStorage(context, uri)
                }
                if (imported != null && videos.none { it.file.absolutePath == imported.first.absolutePath }) {
                    videos.add(LocalVideo(imported.first, imported.second))
                }
            }
            preferences.edit()
                .putStringSet("video_files", videos.map { it.file.absolutePath }.toSet())
                .apply()
        }
    }

    val systemDark = isSystemInDarkTheme()
    val useDark = when (themeMode) {
        "Dark" -> true
        "Light" -> false
        else -> systemDark
    }
    val colors = if (useDark) darkColorScheme(
        primary = Color(0xFFB8C7FF),
        background = Color(0xFF101116),
        surface = Color(0xFF191B22)
    ) else lightColorScheme(
        primary = Color(0xFF354B83),
        background = Color(0xFFF7F7FA),
        surface = Color.White
    )

    MaterialTheme(colorScheme = colors) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            val activeVideo = selectedVideo
            if (activeVideo != null) {
                VideoScreen(video = activeVideo, onBack = { selectedVideo = null })
            } else {
                Scaffold(
                    topBar = {
                        TopAppBar(
                            title = {
                                Column {
                                    Text("PLAY", fontWeight = FontWeight.Bold)
                                    Text(
                                        "Your offline library",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        )
                    },
                    bottomBar = {
                        NavigationBar {
                            listOf("Home", "Library", "Playlists", "Settings").forEach { tab ->
                                NavigationBarItem(
                                    selected = currentTab == tab,
                                    onClick = { currentTab = tab },
                                    icon = { Text(tab.take(1)) },
                                    label = { Text(tab) }
                                )
                            }
                        }
                    }
                ) { padding ->
                    when (currentTab) {
                        "Settings" -> SettingsScreen(
                            modifier = Modifier.padding(padding),
                            themeMode = themeMode,
                            onThemeChange = {
                                themeMode = it
                                preferences.edit().putString("theme", it).apply()
                            }
                        )
                        "Playlists" -> EmptyState(
                            modifier = Modifier.padding(padding),
                            title = "Playlists are coming next",
                            detail = "Your local video collections will live here."
                        )
                        "Home" -> HomeScreen(
                            modifier = Modifier.padding(padding),
                            videos = videos,
                            onOpen = { selectedVideo = it },
                            onBrowse = { importLauncher.launch(arrayOf("video/*")) }
                        )
                        else -> LibraryScreen(
                            modifier = Modifier.padding(padding),
                            videos = videos,
                            onOpen = { selectedVideo = it },
                            onBrowse = { importLauncher.launch(arrayOf("video/*")) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HomeScreen(
    modifier: Modifier,
    videos: List<LocalVideo>,
    onOpen: (LocalVideo) -> Unit,
    onBrowse: () -> Unit
) {
    Column(modifier = modifier.fillMaxSize().padding(20.dp)) {
        Text(
            "Welcome to PLAY",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(6.dp))
        Text(
            "Your videos, ready to watch offline.",
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(24.dp))
        Text(
            "Recently added",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold
        )
        Spacer(Modifier.height(12.dp))
        if (videos.isEmpty()) {
            EmptyState(
                modifier = Modifier.weight(1f),
                title = "Your library is empty",
                detail = "Import videos stored on this device to get started.",
                action = onBrowse
            )
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(bottom = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(videos.reversed(), key = { it.file.absolutePath }) { video ->
                    VideoCard(video = video, onClick = { onOpen(video) })
                }
            }
            Button(onClick = onBrowse, modifier = Modifier.fillMaxWidth()) {
                Text("Add videos")
            }
        }
    }
}

@Composable
private fun LibraryScreen(
    modifier: Modifier,
    videos: List<LocalVideo>,
    onOpen: (LocalVideo) -> Unit,
    onBrowse: () -> Unit
) {
    Column(modifier = modifier.fillMaxSize().padding(horizontal = 20.dp, vertical = 12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    "Your library",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    "${videos.size} videos",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Button(onClick = onBrowse) { Text("Import") }
        }
        Spacer(Modifier.height(18.dp))
        if (videos.isEmpty()) {
            EmptyState(
                modifier = Modifier.weight(1f),
                title = "No videos yet",
                detail = "Choose one or more local video files. PLAY keeps references to the originals."
            )
        } else {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 148.dp),
                contentPadding = PaddingValues(bottom = 24.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(videos, key = { it.file.absolutePath }) { video ->
                    VideoCard(video = video, onClick = { onOpen(video) })
                }
            }
        }
    }
}

@Composable
private fun VideoCard(video: LocalVideo, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(Modifier.padding(14.dp)) {
            Box(
                modifier = Modifier.fillMaxWidth()
                    .height(92.dp)
                    .background(
                        MaterialTheme.colorScheme.surfaceVariant,
                        RoundedCornerShape(12.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    "▶",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Spacer(Modifier.height(12.dp))
            Text(
                video.name,
                maxLines = 2,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(Modifier.height(3.dp))
            Text(
                "Local video",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@OptIn(UnstableApi::class)
@Composable
private fun VideoScreen(video: LocalVideo, onBack: () -> Unit) {
    val context = LocalContext.current
    val preferences = remember {
        context.getSharedPreferences("play_library", Context.MODE_PRIVATE)
    }
    var muted by remember(video.file.absolutePath) { mutableStateOf(false) }
    var speed by remember(video.file.absolutePath) { mutableStateOf(1f) }
    val player = remember(video.file.absolutePath) {
        ExoPlayer.Builder(context).build().apply {
            setMediaItem(MediaItem.fromUri(Uri.fromFile(video.file)))
            seekTo(preferences.getLong("position_${video.file.absolutePath}", 0L))
            prepare()
            playWhenReady = true
        }
    }

    DisposableEffect(player, video.file.absolutePath) {
        onDispose {
            preferences.edit()
                .putLong("position_${video.file.absolutePath}", player.currentPosition)
                .apply()
            player.release()
        }
    }

    Column(Modifier.fillMaxSize().background(Color.Black)) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "‹",
                color = Color.White,
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier.clickable(onClick = onBack).padding(end = 16.dp)
            )
            Text(video.name, color = Color.White, maxLines = 1, fontWeight = FontWeight.Medium)
        }
        AndroidView(
            factory = { viewContext ->
                PlayerView(viewContext).apply {
                    this.player = player
                    useController = true
                    controllerAutoShow = true
                    setShowBuffering(PlayerView.SHOW_BUFFERING_WHEN_PLAYING)
                }
            },
            update = { it.player = player },
            modifier = Modifier.fillMaxWidth().weight(1f)
        )
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedButton(
                onClick = {
                    muted = !muted
                    player.volume = if (muted) 0f else 1f
                },
                modifier = Modifier.weight(1f)
            ) {
                Text(if (muted) "Unmute" else "Mute")
            }
            OutlinedButton(
                onClick = {
                    val speeds = listOf(0.5f, 0.75f, 1f, 1.25f, 1.5f, 2f)
                    val nextIndex = (speeds.indexOf(speed).coerceAtLeast(0) + 1) % speeds.size
                    speed = speeds[nextIndex]
                    player.setPlaybackSpeed(speed)
                },
                modifier = Modifier.weight(1f)
            ) {
                Text("${speed}x")
            }
        }
    }
}

@Composable
private fun SettingsScreen(
    modifier: Modifier,
    themeMode: String,
    onThemeChange: (String) -> Unit
) {
    Column(modifier.fillMaxSize().padding(20.dp)) {
        Text(
            "Settings",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(20.dp))
        Text("Appearance", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("System", "Dark", "Light").forEach { mode ->
                if (themeMode == mode) {
                    Button(onClick = { onThemeChange(mode) }) { Text(mode) }
                } else {
                    OutlinedButton(onClick = { onThemeChange(mode) }) { Text(mode) }
                }
            }
        }
        Spacer(Modifier.height(24.dp))
        Text(
            "PLAY works without an account or network connection.",
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(8.dp))
        Text(
            "Imported videos are copied into PLAY's private storage, so deleting the original gallery file will not remove your PLAY copy.",
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun EmptyState(
    modifier: Modifier = Modifier,
    title: String,
    detail: String,
    action: (() -> Unit)? = null
) {
    Column(
        modifier = modifier.fillMaxWidth().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("▶", style = MaterialTheme.typography.displaySmall, color = MaterialTheme.colorScheme.primary)
        Spacer(Modifier.height(16.dp))
        Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        Text(detail, color = MaterialTheme.colorScheme.onSurfaceVariant)
        if (action != null) {
            Spacer(Modifier.height(18.dp))
            Button(onClick = action) { Text("Import videos") }
        }
    }
}

private fun copyVideoToPrivateStorage(context: Context, uri: Uri): Pair<File, String>? {
    val originalName = displayName(context, uri)
    val safeName = originalName.replace(Regex("[\\\\/:*?\"<>|]"), "_").ifBlank { "video" }
    val directory = File(context.filesDir, "media/videos")
    if (!directory.exists() && !directory.mkdirs()) return null

    val destination = File(directory, "${UUID.randomUUID()}_$safeName")
    return try {
        val input = context.contentResolver.openInputStream(uri) ?: return null
        input.use { source ->
            destination.outputStream().buffered().use { output ->
                source.copyTo(output, 1024 * 1024)
            }
        }
        if (!destination.isFile || destination.length() == 0L) {
            destination.delete()
            null
        } else {
            destination to originalName
        }
    } catch (_: Exception) {
        destination.delete()
        null
    }
}

private fun displayName(context: Context, uri: Uri): String {
    val projection = arrayOf(OpenableColumns.DISPLAY_NAME)
    context.contentResolver.query(uri, projection, null, null, null)?.use { cursor ->
        val index = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
        if (index >= 0 && cursor.moveToFirst()) {
            return cursor.getString(index) ?: "Untitled video"
        }
    }
    return uri.lastPathSegment?.substringAfterLast('/') ?: "Untitled video"
}
