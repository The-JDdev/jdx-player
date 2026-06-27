package app.marlboroadvance.mpvex.jdx

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * JDx Player — Hub screen (5th tab in bottom navigation).
 *
 * Contains 4 feature cards:
 *   - Privacy Vault → internal vault screen
 *   - Wi-Fi Transfer → internal transfer screen
 *   - Media Toolkit → toolkit home (trim, extract, voice change, cleaner)
 *   - About & Donate → donation screen (ported from SHS Player)
 *
 * Clean-room reimplementation. Inspired by MX Player's "More" tab layout
 * but uses JDx Player's glassmorphic dark design language.
 */
@Composable
fun JdxHubScreen(
    onOpenVault: () -> Unit,
    onOpenTransfer: () -> Unit,
    onOpenToolkit: () -> Unit,
    onOpenAbout: () -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Text(
                text = "JDx Player",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = "Premium Media Experience",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(16.dp))
        }
        item {
            JdxFeatureCard(
                title = "Privacy Vault",
                subtitle = "AES-256 encrypted file storage with PIN/biometric",
                icon = Icons.Default.Lock,
                gradient = listOf(Color(0xFF6A1B9A), Color(0xFFAB47BC)),
                onClick = onOpenVault,
            )
        }
        item {
            JdxFeatureCard(
                title = "Wi-Fi Transfer",
                subtitle = "Send & receive files over local network (LocalSend protocol)",
                icon = Icons.Default.Wifi,
                gradient = listOf(Color(0xFF0277BD), Color(0xFF29B6F6)),
                onClick = onOpenTransfer,
            )
        }
        item {
            JdxFeatureCard(
                title = "Media Toolkit",
                subtitle = "Video trimmer, audio extractor, voice changer, storage cleaner",
                icon = Icons.Default.Build,
                gradient = listOf(Color(0xFFEF6C00), Color(0xFFFFB74D)),
                onClick = onOpenToolkit,
            )
        }
        item {
            JdxFeatureCard(
                title = "About & Donate",
                subtitle = "Developer info, community, donation links",
                icon = Icons.Default.Favorite,
                gradient = listOf(Color(0xFFE91E63), Color(0xFFFF80AB)),
                onClick = onOpenAbout,
            )
        }
    }
}

@Composable
private fun JdxFeatureCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    gradient: List<Color>,
    onClick: () -> Unit,
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.horizontalGradient(gradient), RoundedCornerShape(16.dp))
                .padding(20.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(icon, contentDescription = title, tint = Color.White, modifier = Modifier.size(24.dp))
                }
                Spacer(Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(title, color = Color.White, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Text(subtitle, color = Color.White.copy(alpha = 0.8f), style = MaterialTheme.typography.bodySmall)
                }
                Icon(Icons.Default.ChevronRight, contentDescription = null, tint = Color.White.copy(alpha = 0.7f))
            }
        }
    }
}
