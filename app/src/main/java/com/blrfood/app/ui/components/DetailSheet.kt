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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Directions
import androidx.compose.material.icons.rounded.Place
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.blrfood.app.model.LiveStatus
import com.blrfood.app.model.Restaurant
import com.blrfood.app.ui.theme.LocalBlrPalette

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun DetailSheet(
    restaurant: Restaurant,
    liveStatus: LiveStatus,
    isFavorite: Boolean,
    onDismiss: () -> Unit,
    onToggleFavorite: () -> Unit,
    onLocateOnMap: () -> Unit,
    onOpenDirections: () -> Unit,
    onCopyDetails: () -> Unit,
    onCallPhone: () -> Unit
) {
    val palette = LocalBlrPalette.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
        contentColor = palette.textMain
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
        ) {
            // Header row with Logo, Category & Close button
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = palette.terracottaSoft,
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, palette.terracotta.copy(alpha = 0.25f))
                ) {
                    Text(
                        text = "${restaurant.categoryEnum.emoji} ${restaurant.categoryLabel}",
                        style = MaterialTheme.typography.labelMedium,
                        color = palette.terracotta,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }

                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close details", tint = palette.textMain)
                }
            }

            Column(
                modifier = Modifier
                    .weight(1f, fill = false)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 8.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    RestaurantLogoAvatar(
                        restaurant = restaurant,
                        size = 64.dp,
                        cornerRadius = 18.dp
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = restaurant.name,
                            style = MaterialTheme.typography.headlineMedium,
                            color = palette.textMain
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = restaurant.area,
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.textMuted
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        color = palette.ratingBg,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = "★ ${"%.1f".format(restaurant.rating)} (${restaurant.reviewsCount})",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = palette.ratingText,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = "${restaurant.rupeeSymbolTier} • ${restaurant.priceForTwo}",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = palette.textBody,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                    LiveStatusBadge(liveStatus = liveStatus)
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Authentic Press Quote
                Surface(
                    color = palette.pressBg,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, palette.pressBorder)
                ) {
                    Column(modifier = Modifier.fillMaxWidth().padding(14.dp)) {
                        Text(
                            text = restaurant.pressSource,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = palette.pressText
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = restaurant.pressQuote,
                            style = MaterialTheme.typography.bodyMedium.copy(fontStyle = FontStyle.Italic),
                            color = palette.textBody
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = restaurant.description,
                    style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 22.sp),
                    color = palette.textBody
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Practical Info Matrix
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, palette.borderLight)
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        InfoBlock("🕒 Operating Hours", restaurant.timings)
                        HorizontalDivider(color = palette.borderLight)
                        InfoBlock("🚗 Parking Facility", restaurant.parking)
                        HorizontalDivider(color = palette.borderLight)
                        InfoBlock("📍 Neighborhood & Address", "${restaurant.area}\n${restaurant.address}")
                        if (restaurant.phone.isNotBlank()) {
                            HorizontalDivider(color = palette.borderLight)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                InfoBlock("📞 Phone", restaurant.phone, modifier = Modifier.weight(1f))
                                OutlinedButton(
                                    onClick = onCallPhone,
                                    modifier = Modifier.height(48.dp),
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, palette.borderCard),
                                    contentPadding = PaddingValues(horizontal = 14.dp)
                                ) {
                                    Icon(Icons.Rounded.Call, contentDescription = null, modifier = Modifier.size(16.dp), tint = palette.terracotta)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Call", color = palette.terracotta, fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Insider Tip Box
                Surface(
                    color = palette.amberSoft,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, palette.amber.copy(alpha = 0.35f))
                ) {
                    Column(modifier = Modifier.fillMaxWidth().padding(14.dp)) {
                        Text(
                            text = "💡 Local Insider Tip",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = palette.ratingText
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = restaurant.insiderTip,
                            style = MaterialTheme.typography.bodyMedium,
                            color = palette.textBody
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Must-Order Signature Dishes
                Text(
                    text = "✨ MUST-ORDER SIGNATURE DISHES",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = palette.textMuted
                )
                Spacer(modifier = Modifier.height(8.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    restaurant.mustTry.forEach { dish ->
                        Surface(
                            color = palette.terracottaSoft,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, palette.terracotta.copy(alpha = 0.2f))
                        ) {
                            Text(
                                text = dish,
                                style = MaterialTheme.typography.labelMedium,
                                color = palette.terracotta,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
            }

            HorizontalDivider(color = palette.borderLight)

            // Bottom Action Bar (48dp touch targets)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onToggleFavorite,
                        modifier = Modifier.weight(1f).height(48.dp),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(
                            1.dp,
                            if (isFavorite) Color(0xFFE11D48) else palette.borderCard
                        )
                    ) {
                        Icon(
                            imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                            contentDescription = null,
                            tint = if (isFavorite) Color(0xFFE11D48) else palette.textMain,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isFavorite) "In Wishlist" else "Save",
                            color = if (isFavorite) Color(0xFFE11D48) else palette.textMain,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    OutlinedButton(
                        onClick = onLocateOnMap,
                        modifier = Modifier.weight(1f).height(48.dp),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, palette.borderCard)
                    ) {
                        Icon(Icons.Rounded.Place, contentDescription = null, tint = palette.textMain, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Pin on Map", color = palette.textMain, fontWeight = FontWeight.SemiBold)
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onOpenDirections,
                        modifier = Modifier.weight(1.2f).height(48.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = palette.terracotta,
                            contentColor = Color.White
                        )
                    ) {
                        Icon(Icons.Rounded.Directions, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Google Maps", fontWeight = FontWeight.Bold)
                    }

                    OutlinedButton(
                        onClick = onCopyDetails,
                        modifier = Modifier.weight(1f).height(48.dp),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, palette.borderCard)
                    ) {
                        Icon(Icons.Rounded.ContentCopy, contentDescription = null, tint = palette.textMain, modifier = Modifier.size(17.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Copy Info", color = palette.textMain, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}

@Composable
private fun InfoBlock(label: String, value: String, modifier: Modifier = Modifier) {
    val palette = LocalBlrPalette.current
    Column(modifier = modifier) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = palette.textMuted
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            color = palette.textMain
        )
    }
}
