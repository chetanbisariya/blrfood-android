package com.blrfood.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Casino
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Directions
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.blrfood.app.model.LiveStatus
import com.blrfood.app.model.Restaurant
import com.blrfood.app.ui.theme.LocalBlrPalette

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RouletteDialog(
    restaurant: Restaurant,
    liveStatus: LiveStatus,
    onDismiss: () -> Unit,
    onSpinAgain: () -> Unit,
    onOpenDetails: () -> Unit,
    onOpenDirections: () -> Unit
) {
    val palette = LocalBlrPalette.current

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp),
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLowest,
            border = BorderStroke(1.dp, palette.borderCard),
            shadowElevation = 12.dp
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = "🎲 BLRfood Roulette", style = MaterialTheme.typography.titleLarge, color = palette.textMain)
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close Roulette", tint = palette.textMain)
                    }
                }

                Text(
                    text = "Can't decide where to eat? Let our curated guide pick a top spot for you!",
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.textMuted,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(14.dp))

                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(1.dp, palette.borderLight),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            RestaurantLogoAvatar(
                                restaurant = restaurant,
                                size = 54.dp,
                                cornerRadius = 14.dp
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${restaurant.categoryEnum.emoji} ${restaurant.categoryLabel} • ${restaurant.area}",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = palette.terracotta
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = restaurant.name,
                                    style = MaterialTheme.typography.headlineMedium.copy(fontSize = 21.sp),
                                    color = palette.textMain
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Surface(color = palette.ratingBg, shape = RoundedCornerShape(8.dp)) {
                                Text(
                                    text = "★ ${"%.1f".format(restaurant.rating)}",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = palette.ratingText,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                            LiveStatusBadge(liveStatus = liveStatus, compact = true)
                            MetaChip(
                                text = "💰 ${restaurant.priceForTwo}",
                                bg = MaterialTheme.colorScheme.surfaceContainerLowest,
                                fg = palette.textBody,
                                border = palette.borderCard
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = restaurant.description,
                            style = MaterialTheme.typography.bodySmall.copy(lineHeight = 19.sp),
                            color = palette.textBody
                        )
                        Spacer(modifier = Modifier.height(10.dp))

                        Surface(
                            color = palette.amberSoft,
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(
                                text = "🚗 Parking: ${restaurant.parking}",
                                style = MaterialTheme.typography.labelMedium,
                                color = palette.ratingText,
                                modifier = Modifier.fillMaxWidth().padding(10.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "✨ SIGNATURE MUST-TRY",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = palette.textMuted
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            restaurant.mustTry.take(4).forEach { dish ->
                                Surface(
                                    color = MaterialTheme.colorScheme.surfaceContainerLowest,
                                    shape = RoundedCornerShape(8.dp),
                                    border = BorderStroke(1.dp, palette.borderLight)
                                ) {
                                    Text(
                                        text = dish,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = palette.textBody,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = onOpenDirections,
                                modifier = Modifier.weight(1f).height(48.dp),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = palette.terracotta,
                                    contentColor = Color.White
                                ),
                                contentPadding = PaddingValues(horizontal = 8.dp)
                            ) {
                                Icon(Icons.Rounded.Directions, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Directions", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                            }
                            OutlinedButton(
                                onClick = onOpenDetails,
                                modifier = Modifier.weight(1f).height(48.dp),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, palette.borderCard),
                                contentPadding = PaddingValues(horizontal = 8.dp)
                            ) {
                                Icon(Icons.Rounded.Info, contentDescription = null, modifier = Modifier.size(16.dp), tint = palette.textMain)
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Full Details", fontSize = 13.sp, color = palette.textMain, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Button(
                    onClick = onSpinAgain,
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = palette.amber,
                        contentColor = Color.Black
                    )
                ) {
                    Icon(Icons.Rounded.Casino, contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Spin Again / Different Spot", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
