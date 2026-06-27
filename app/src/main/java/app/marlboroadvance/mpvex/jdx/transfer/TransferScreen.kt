package app.marlboroadvance.mpvex.jdx.transfer

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color
import android.net.Uri
import android.net.wifi.WifiManager
import android.util.Log
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import fi.iki.elonen.NanoHTTPD
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID

/**
 * JDx Player — Wi-Fi File Transfer screen (LocalSend-inspired protocol).
 *
 * Clean-room reimplementation. Runs a NanoHTTPD HTTP server on a random port,
 * generates a QR code for pairing, accepts multipart file uploads.
 */

data class ReceivedFile(val name: String, val size: Long, val path: String)

class TransferServer(
    context: Context,
    port: Int = (10000..65000).random(),
) : NanoHTTPD(port) {

    val authToken: String = UUID.randomUUID().toString().replace("-", "").take(16)
    val receivedFiles = mutableListOf<ReceivedFile>()
    var onFileReceived: ((ReceivedFile) -> Unit)? = null
    private val receiveDir = File(context.filesDir, "received").apply { mkdirs() }

    private val uploadHtml = """
        <!DOCTYPE html><html><head><meta charset="utf-8">
        <meta name="viewport" content="width=device-width,initial-scale=1">
        <title>JDx Player — Upload</title>
        <style>body{font-family:system-ui;background:#111;color:#eee;display:flex;
        flex-direction:column;align-items:center;justify-content:center;min-height:100vh;margin:0}
        .card{background:#1e1e1e;border-radius:16px;padding:32px;max-width:480px;width:100%}
        h1{color:#FF6D00;margin-bottom:8px}label{display:block;margin-bottom:8px}
        input[type=file]{width:100%;padding:12px;background:#2a2a2a;border:1px dashed #FF6D00;
        border-radius:8px;color:#eee;margin-bottom:20px}button{width:100%;padding:14px;
        background:#FF6D00;color:#fff;border:none;border-radius:8px;font-size:16px;cursor:pointer}
        </style></head><body><div class="card"><h1>JDx Player</h1>
        <p>Send files to this device</p>
        <form method="POST" action="/upload?token=$authToken" enctype="multipart/form-data">
        <input type="file" name="files" multiple required>
        <button type="submit">Send Files</button></form></div></body></html>
    """.trimIndent()

    override fun serve(session: IHTTPSession): Response {
        val token = session.parameters["token"]?.firstOrNull()
            ?: session.headers["x-auth-token"]
        if (token != authToken && session.uri != "/" && session.uri != "/index.html") {
            return newFixedLengthResponse(Response.Status.UNAUTHORIZED, "text/plain", "Invalid token")
        }
        return when {
            session.method == Method.GET && (session.uri == "/" || session.uri == "/index.html") ->
                newFixedLengthResponse(Response.Status.OK, "text/html", uploadHtml)
            session.method == Method.POST && session.uri == "/upload" -> {
                try {
                    val files = HashMap<String, String>()
                    session.parseBody(files)
                    val names = StringBuilder()
                    files.forEach { (key, tempPath) ->
                        if (key.startsWith("files")) {
                            val tempFile = File(tempPath)
                            if (tempFile.exists()) {
                                val originalName = session.parameters[key]?.firstOrNull() ?: tempFile.name
                                val safeName = originalName.substringAfterLast('/').replace(Regex("[^A-Za-z0-9._-]"), "_")
                                val destFile = File(receiveDir, "${System.currentTimeMillis()}_$safeName")
                                tempFile.copyTo(destFile, overwrite = true)
                                tempFile.delete()
                                val received = ReceivedFile(destFile.name, destFile.length(), destFile.absolutePath)
                                receivedFiles.add(received)
                                onFileReceived?.invoke(received)
                                names.append("<div>${destFile.name} (${destFile.length()} bytes)</div>")
                            }
                        }
                    }
                    newFixedLengthResponse(Response.Status.OK, "text/html", "<div>Received:</div>$names")
                } catch (e: Exception) {
                    newFixedLengthResponse(Response.Status.INTERNAL_ERROR, "text/plain", "Error: ${e.message}")
                }
            }
            else -> newFixedLengthResponse(Response.Status.NOT_FOUND, "text/plain", "Not found")
        }
    }
}

object TransferUtils {
    fun getWifiIpAddress(context: Context): String? {
        val wm = context.applicationContext.getSystemService(Context.WIFI_SERVICE) as? WifiManager ?: return null
        val ip = wm.connectionInfo.ipAddress
        if (ip == 0) return null
        return String.format("%d.%d.%d.%d", ip and 0xff, ip shr 8 and 0xff, ip shr 16 and 0xff, ip shr 24 and 0xff)
    }

    fun generateQrCode(content: String, size: Int = 512): Bitmap? {
        return try {
            val hints = hashMapOf<com.google.zxing.EncodeHintType, Any>().apply {
                put(com.google.zxing.EncodeHintType.CHARACTER_SET, "UTF-8")
                put(com.google.zxing.EncodeHintType.MARGIN, 2)
            }
            val writer = com.google.zxing.qrcode.QRCodeWriter()
            val matrix = writer.encode(content, com.google.zxing.BarcodeFormat.QR_CODE, size, size, hints)
            val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.RGB_565)
            for (x in 0 until size) for (y in 0 until size)
                bitmap.setPixel(x, y, if (matrix[x, y]) Color.BLACK else Color.WHITE)
            bitmap
        } catch (e: Exception) { null }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransferScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var server by remember { mutableStateOf<TransferServer?>(null) }
    var serverUrl by remember { mutableStateOf<String?>(null) }
    var qrBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var receivedFiles by remember { mutableStateOf<List<ReceivedFile>>(emptyList()) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Wi-Fi Transfer", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = {
                        server?.stop(); server = null; serverUrl = null; qrBitmap = null
                        onBack()
                    }) { Icon(Icons.Default.ArrowBack, contentDescription = "Back") }
                },
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            if (server == null) {
                Spacer(Modifier.height(40.dp))
                Icon(Icons.Default.Wifi, contentDescription = null, modifier = Modifier.size(80.dp),
                    tint = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.height(16.dp))
                Text("Ready to Receive", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Text("Tap 'Start Receiving' to generate a QR code.\nThe sender will scan it to connect.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(24.dp))
                Button(
                    onClick = {
                        scope.launch {
                            val port = (10000..65000).random()
                            val s = TransferServer(context, port)
                            s.onFileReceived = { file ->
                                receivedFiles = receivedFiles + file
                            }
                            s.start()
                            val ip = TransferUtils.getWifiIpAddress(context) ?: "0.0.0.0"
                            val url = "http://$ip:$port?token=${s.authToken}"
                            server = s
                            serverUrl = url
                            qrBitmap = withContext(Dispatchers.IO) { TransferUtils.generateQrCode(url) }
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                ) { Text("Start Receiving", fontWeight = FontWeight.SemiBold) }
            } else {
                Text("Scan this QR code on the sender device:", style = MaterialTheme.typography.bodyMedium)
                Spacer(Modifier.height(16.dp))
                qrBitmap?.let {
                    Image(bitmap = it.asImageBitmap(), contentDescription = "QR Code",
                        modifier = Modifier.size(256.dp))
                }
                Spacer(Modifier.height(16.dp))
                Text(serverUrl ?: "", style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(16.dp))
                Button(
                    onClick = {
                        server?.stop(); server = null; serverUrl = null; qrBitmap = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                ) { Text("Stop", fontWeight = FontWeight.SemiBold) }
                Spacer(Modifier.height(24.dp))
                if (receivedFiles.isNotEmpty()) {
                    Text("Received Files (${receivedFiles.size}):", style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(8.dp))
                    LazyColumn(modifier = Modifier.weight(1f)) {
                        items(receivedFiles) { file ->
                            Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.FileDownload, contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary)
                                    Spacer(Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(file.name, style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.Medium)
                                        Text("${file.size / 1024} KB", style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
