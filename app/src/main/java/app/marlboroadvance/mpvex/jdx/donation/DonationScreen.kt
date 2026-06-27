package app.marlboroadvance.mpvex.jdx.donation

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * JDx Player — About & Donation screen.
 *
 * Ported from SHS Player's donation flow (clean-room reimplementation).
 * Shows developer info + bKash/PayPal/crypto donation links.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DonationScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("About & Donate", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, contentDescription = "Back") }
                },
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Logo
            Box(
                modifier = Modifier
                    .size(100.dp)
                    .clip(CircleShape)
                    .background(Brush.linearGradient(listOf(Color(0xFFFF6D00), Color(0xFF7C4DFF)))),
                contentAlignment = Alignment.Center,
            ) {
                Text("JDx", color = Color.White, fontSize = 32.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(16.dp))
            Text("JDx Player", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Text("v1.0.0", style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text("Built with passion", style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(24.dp))

            // Donation card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1A1A2E)),
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text("Support Development", color = Color(0xFFFF6D00),
                        style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(8.dp))
                    Text("If JDx Player enhances your media experience, consider supporting the developer.",
                        color = Color(0xFFE0E0E0), style = MaterialTheme.typography.bodyMedium)
                    Spacer(Modifier.height(16.dp))

                    // bKash
                    DonationRow(
                        title = "bKash (Bangladesh)",
                        value = "01310211442",
                        icon = Icons.Default.AccountBalanceWallet,
                        color = Color(0xFFE2136E),
                        onTap = { copyToClipboard(context, "01310211442") },
                    )
                    Spacer(Modifier.height(8.dp))
                    // PayPal
                    DonationRow(
                        title = "PayPal",
                        value = "paypal.me/TheJDdev",
                        icon = Icons.Default.Payment,
                        color = Color(0xFF00457C),
                        onTap = {
                            context.startActivity(Intent(Intent.ACTION_VIEW,
                                Uri.parse("https://paypal.me/TheJDdev")))
                        },
                    )
                    Spacer(Modifier.height(8.dp))
                    // Telegram
                    DonationRow(
                        title = "Telegram",
                        value = "t.me/aamoviesofficial",
                        icon = Icons.Default.Send,
                        color = Color(0xFF2CA5E0),
                        onTap = {
                            context.startActivity(Intent(Intent.ACTION_VIEW,
                                Uri.parse("https://t.me/aamoviesofficial")))
                        },
                    )
                    Spacer(Modifier.height(8.dp))
                    // GitHub
                    DonationRow(
                        title = "GitHub",
                        value = "github.com/The-JDdev",
                        icon = Icons.Default.Code,
                        color = Color(0xFF333333),
                        onTap = {
                            context.startActivity(Intent(Intent.ACTION_VIEW,
                                Uri.parse("https://github.com/The-JDdev")))
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun DonationRow(
    title: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    color: Color,
    onTap: () -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp)),
        color = Color.White.copy(alpha = 0.05f),
    ) {
        Row(
            modifier = Modifier.padding(12.dp).fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier.size(36.dp).clip(CircleShape).background(color),
                contentAlignment = Alignment.Center,
            ) {
                Icon(icon, contentDescription = title, tint = Color.White, modifier = Modifier.size(20.dp))
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, color = Color.White, style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium)
                Text(value, color = Color.White.copy(alpha = 0.7f),
                    style = MaterialTheme.typography.bodySmall)
            }
            TextButton(onClick = onTap) {
                Text("Copy", color = Color(0xFFFF6D00))
            }
        }
    }
}

private fun copyToClipboard(context: Context, text: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    clipboard.setPrimaryClip(ClipData.newPlainText("donation", text))
    Toast.makeText(context, "Copied: $text", Toast.LENGTH_SHORT).show()
}
