package com.blrfood.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.blrfood.app.R
import com.blrfood.app.ui.theme.LocalBlrPalette

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HeroHeaderSection(
    totalCount: Int,
    onExploreClick: () -> Unit,
    onOpenMapClick: () -> Unit,
    onShareTrailClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalBlrPalette.current

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 14.dp)
    ) {
        Surface(
            color = palette.terracottaSoft,
            shape = RoundedCornerShape(50),
            border = BorderStroke(1.dp, palette.terracotta.copy(alpha = 0.25f))
        ) {
            Text(
                text = "✨ Verified by Bengaluru Critics & Press",
                style = MaterialTheme.typography.labelMedium,
                color = palette.terracotta,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = buildAnnotatedString {
                append("The Curated Taste of\n")
                withStyle(SpanStyle(color = palette.terracotta)) {
                    append("Bengaluru")
                }
            },
            style = MaterialTheme.typography.displaySmall,
            color = palette.textMain
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Centennial butter dosas, craft microbreweries, heritage cafés, and late-night biryani messes — cleanly curated.",
            style = MaterialTheme.typography.bodyMedium,
            color = palette.textMuted
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Press trust pills
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            listOf(
                "📰 The Hindu",
                "📜 Deccan Herald",
                "✨ Condé Nast",
                "🏆 Times Food"
            ).forEach { source ->
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainerLowest,
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, palette.borderLight)
                ) {
                    Text(
                        text = source,
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.textBody,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Hero Quick CTAs (48dp touch targets)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = onExploreClick,
                modifier = Modifier.weight(1.25f).height(48.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = palette.terracotta,
                    contentColor = Color.White
                ),
                contentPadding = PaddingValues(horizontal = 12.dp)
            ) {
                Icon(Icons.Rounded.Explore, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Explore $totalCount", fontWeight = FontWeight.Bold, fontSize = 13.sp, maxLines = 1)
            }

            FilledTonalButton(
                onClick = onOpenMapClick,
                modifier = Modifier.weight(1f).height(48.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.filledTonalButtonColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                    contentColor = palette.textMain
                ),
                contentPadding = PaddingValues(horizontal = 10.dp)
            ) {
                Icon(Icons.Rounded.Map, contentDescription = null, modifier = Modifier.size(17.dp))
                Spacer(modifier = Modifier.width(5.dp))
                Text("Map", fontWeight = FontWeight.SemiBold, fontSize = 13.sp, maxLines = 1)
            }

            OutlinedButton(
                onClick = onShareTrailClick,
                modifier = Modifier.weight(1f).height(48.dp),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, palette.borderCard),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                    contentColor = palette.textMain
                ),
                contentPadding = PaddingValues(horizontal = 10.dp)
            ) {
                Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(17.dp))
                Spacer(modifier = Modifier.width(5.dp))
                Text("Share", fontWeight = FontWeight.SemiBold, fontSize = 13.sp, maxLines = 1)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Async-decoded Hero Visual Card (prevents main-thread bitmap decode jank)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(172.dp)
                .clip(RoundedCornerShape(22.dp))
                .background(MaterialTheme.colorScheme.surfaceContainerHigh)
        ) {
            AsyncImage(
                model = R.drawable.hero_feast,
                contentDescription = "Rich Bangalore Food Feast",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Transparent,
                                Color.Black.copy(alpha = 0.78f)
                            )
                        )
                    )
            )
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(16.dp)
            ) {
                Text(
                    text = "Bengaluru’s Culinary Soul",
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White
                )
                Text(
                    text = "Gandhi Bazaar breakfast shrines to 100ft Road craft taps.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.9f)
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Stats Matrix on elevated M3 container
        Surface(
            color = MaterialTheme.colorScheme.surfaceContainerLowest,
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(1.dp, palette.borderLight)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp, horizontal = 8.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                StatBlock("$totalCount", "Curated")
                StatDivider()
                StatBlock("8", "Cuisines")
                StatDivider()
                StatBlock("4.6★", "Avg Rating")
                StatDivider()
                StatBlock("100%", "Verified")
            }
        }
    }
}

@Composable
private fun StatBlock(value: String, label: String) {
    val palette = LocalBlrPalette.current
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.ExtraBold,
                fontSize = 17.sp
            ),
            color = palette.terracotta
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = palette.textMuted
        )
    }
}

@Composable
private fun StatDivider() {
    val palette = LocalBlrPalette.current
    Box(
        modifier = Modifier
            .width(1.dp)
            .height(26.dp)
            .background(palette.borderLight)
    )
}
