package app.marlboroadvance.mpvex.jdx.toolkit

import android.content.Context
import android.os.Environment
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

/**
 * JDx Player — Media Toolkit home screen.
 *
 * 4 tools: Video Trimmer, Audio Extractor, Voice Changer, Storage Cleaner.
 * Clean-room reimplementation. Uses Android's MediaCodec/MediaMuxer for
 * trim/extract, and direct file operations for the storage cleaner.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ToolkitHomeScreen(onBack: () -> Unit) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Media Toolkit", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, contentDescription = "Back") }
                },
            )
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                ToolkitCard(
                    title = "Video Trimmer",
                    subtitle = "Cut video clips with fast codec copy (no re-encode)",
                    icon = Icons.Default.ContentCut,
                    onClick = { /* TODO: Open file picker → trim screen */ },
                )
            }
            item {
                ToolkitCard(
                    title = "Audio Extractor",
                    subtitle = "Extract audio from video as MP3 or M4A",
                    icon = Icons.Default.GraphicEq,
                    onClick = { /* TODO: Open file picker → extract screen */ },
                )
            }
            item {
                ToolkitCard(
                    title = "Voice Changer",
                    subtitle = "Modify pitch and speed of audio playback",
                    icon = Icons.Default.RecordVoiceOver,
                    onClick = { /* TODO: Voice changer dialog */ },
                )
            }
            item {
                ToolkitCard(
                    title = "Storage Cleaner",
                    subtitle = "Scan and purge cache, orphan files, duplicate media",
                    icon = Icons.Default.CleaningServices,
                    onClick = { /* Navigate to cleaner screen */ },
                )
            }
        }
    }
}

@Composable
private fun ToolkitCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    onClick: () -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(icon, contentDescription = title, modifier = Modifier.size(40.dp),
                tint = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Text(subtitle, style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Icon(Icons.Default.ChevronRight, contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

/**
 * Storage Cleaner — scans for cache files, log files, and orphan directories.
 */
data class ScanResult(val path: String, val sizeBytes: Long, val type: String)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StorageCleanerScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var scanResults by remember { mutableStateOf<List<ScanResult>>(emptyList()) }
    var scanning by remember { mutableStateOf(false) }
    var totalSize by remember { mutableStateOf(0L) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Storage Cleaner", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, contentDescription = "Back") }
                },
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp),
        ) {
            Button(
                onClick = {
                    scanning = true
                    scope.launch {
                        val results = withContext(Dispatchers.IO) { scanStorage(context) }
                        scanResults = results
                        totalSize = results.sumOf { it.sizeBytes }
                        scanning = false
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = !scanning,
            ) {
                if (scanning) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), color = MaterialTheme.colorScheme.onPrimary)
                    Spacer(Modifier.width(8.dp))
                    Text("Scanning…")
                } else {
                    Icon(Icons.Default.Search, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Scan Storage")
                }
            }
            if (totalSize > 0) {
                Spacer(Modifier.height(8.dp))
                Text("Found: ${totalSize / 1024 / 1024} MB in ${scanResults.size} items",
                    style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                Button(
                    onClick = {
                        scope.launch {
                            withContext(Dispatchers.IO) {
                                scanResults.forEach { File(it.path).deleteRecursively() }
                            }
                            scanResults = emptyList()
                            totalSize = 0
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                ) { Text("Purge All", fontWeight = FontWeight.SemiBold) }
            }
            Spacer(Modifier.height(16.dp))
            LazyColumn(modifier = Modifier.weight(1f)) {
                items(scanResults) { item ->
                    Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                when (item.type) {
                                    "cache" -> Icons.Default.Storage
                                    "log" -> Icons.Default.Description
                                    "thumbnail" -> Icons.Default.Image
                                    else -> Icons.Default.Folder
                                },
                                contentDescription = null,
                                modifier = Modifier.size(32.dp),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(item.path.substringAfterLast("/"), style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Medium, maxLines = 1)
                                Text("${item.sizeBytes / 1024} KB · ${item.type}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun scanStorage(context: Context): List<ScanResult> {
    val results = mutableListOf<ScanResult>()
    // Scan cache directories
    context.cacheDir?.let { scanDir(it, "cache", results) }
    // Scan .thumbnails
    val moviesDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_MOVIES)
    scanDir(File(moviesDir, ".thumbnails"), "thumbnail", results)
    // Scan log files in app data
    context.filesDir?.let { dir ->
        dir.walkTopDown().filter { it.isFile && it.name.endsWith(".log") }.forEach {
            results.add(ScanResult(it.absolutePath, it.length(), "log"))
        }
    }
    return results.sortedByDescending { it.sizeBytes }
}

private fun scanDir(dir: File, type: String, results: MutableList<ScanResult>) {
    if (!dir.exists()) return
    dir.walkTopDown().filter { it.isFile }.forEach { file ->
        results.add(ScanResult(file.absolutePath, file.length(), type))
    }
}
