package com.blrfood.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.blrfood.app.model.Restaurant
import com.blrfood.app.ui.theme.LocalBlrPalette

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShareTrailSheet(
    trailPlaces: List<Restaurant>,
    hasCustomWishlist: Boolean,
    onDismiss: () -> Unit,
    onShareWhatsApp: () -> Unit,
    onShareNative: () -> Unit,
    onCopyItinerary: () -> Unit,
    onShareEmail: () -> Unit,
    onShareStoryImage: () -> Unit,
    onSaveStoryImage: () -> Unit
) {
    val palette = LocalBlrPalette.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = palette.bgSurface,
        contentColor = palette.textMain
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "✨ Share Your Food Trail",
                    style = MaterialTheme.typography.titleLarge,
                    color = palette.textMain
                )
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close share", tint = palette.textMain)
                }
            }

            HorizontalDivider(color = palette.borderLight)

            Column(
                modifier = Modifier
                    .weight(1f, fill = false)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Send your curated dining itinerary to friends or generate a custom 1080×1920 Instagram/Facebook Story card!",
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.textMuted
                )

                // Share Channels 2x2 Grid
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ShareChannelButton(
                        emoji = "💬",
                        title = "WhatsApp Trail",
                        subtitle = "Send itinerary",
                        onClick = onShareWhatsApp,
                        modifier = Modifier.weight(1f)
                    )
                    ShareChannelButton(
                        icon = Icons.Rounded.Share,
                        title = "Share to Apps",
                        subtitle = "Android share sheet",
                        onClick = onShareNative,
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ShareChannelButton(
                        icon = Icons.Rounded.ContentCopy,
                        title = "Copy Itinerary",
                        subtitle = "With Google Maps",
                        onClick = onCopyItinerary,
                        modifier = Modifier.weight(1f)
                    )
                    ShareChannelButton(
                        icon = Icons.Rounded.Email,
                        title = "Email Trail",
                        subtitle = "Send via email",
                        onClick = onShareEmail,
                        modifier = Modifier.weight(1f)
                    )
                }

                // Visual Story Card Preview
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(2.dp, Color(0xFFC84C1C)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .background(
                                Brush.linearGradient(
                                    listOf(
                                        Color(0xFF15110E),
                                        Color(0xFF26150F),
                                        Color(0xFF4A1B0C)
                                    )
                                )
                            )
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "🍛 BLRfood.com Trail",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color(0xFFFFA27B)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = if (hasCustomWishlist) "My Bengaluru Food Trail" else "Top Verified Food Trail",
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White
                        )
                        Text(
                            text = "${trailPlaces.take(4).size} Curated Spots • Authenticated by Critics",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFFD4C7BA)
                        )
                        Spacer(modifier = Modifier.height(12.dp))

                        trailPlaces.take(4).forEachIndexed { idx, place ->
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color.White.copy(alpha = 0.08f))
                                    .padding(10.dp)
                            ) {
                                Column {
                                    Text(
                                        text = "${idx + 1}. ${place.name}",
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                        color = Color.White
                                    )
                                    Text(
                                        text = "★ ${"%.1f".format(place.rating)} • 📍 ${place.area}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color(0xFFFBBF24)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("📍 Bengaluru, Karnataka", fontSize = 11.sp, color = Color(0xFFD4C7BA))
                            Text("blrfood.com", fontSize = 11.sp, color = Color(0xFFFFA27B), fontWeight = FontWeight.Bold)
                        }
                    }
                }

                // Story PNG Export Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onShareStoryImage,
                        modifier = Modifier.weight(1.2f).height(48.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = palette.terracotta,
                            contentColor = Color.White
                        )
                    ) {
                        Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Share Story PNG", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }

                    OutlinedButton(
                        onClick = onSaveStoryImage,
                        modifier = Modifier.weight(1f).height(48.dp),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, palette.borderCard)
                    ) {
                        Icon(Icons.Rounded.Download, contentDescription = null, tint = palette.textMain, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Save PNG", color = palette.textMain, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun ShareChannelButton(
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    emoji: String? = null,
    icon: androidx.compose.ui.graphics.vector.ImageVector? = null
) {
    val palette = LocalBlrPalette.current
    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = palette.bgSubtle,
        border = BorderStroke(1.dp, palette.borderLight)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (emoji != null) {
                Text(text = emoji, fontSize = 20.sp)
            } else if (icon != null) {
                Icon(icon, contentDescription = null, tint = palette.terracotta, modifier = Modifier.size(22.dp))
            }
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = palette.textMain
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.textMuted
                )
            }
        }
    }
}
