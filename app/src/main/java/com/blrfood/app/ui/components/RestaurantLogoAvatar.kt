package com.blrfood.app.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.blrfood.app.model.Restaurant
import com.blrfood.app.ui.theme.LocalBlrPalette

@Composable
fun RestaurantLogoAvatar(
    restaurant: Restaurant,
    size: Dp = 56.dp,
    cornerRadius: Dp = 16.dp,
    modifier: Modifier = Modifier
) {
    val palette = LocalBlrPalette.current
    val category = restaurant.categoryEnum
    val hasUrl = restaurant.logoUrl.isNotBlank()
    var isLogoLoaded by remember(restaurant.id, restaurant.logoUrl) { mutableStateOf(false) }
    var isLogoFailed by remember(restaurant.id, restaurant.logoUrl) { mutableStateOf(false) }

    val shape = RoundedCornerShape(cornerRadius)
    val accentColor = category.markerColor

    Box(modifier = modifier.size(size)) {
        // Fallback / Loading placeholder: Category-tinted monogram + emoji badge
        Surface(
            modifier = Modifier.fillMaxSize(),
            shape = shape,
            color = accentColor.copy(alpha = if (palette.isDark) 0.22f else 0.12f),
            border = BorderStroke(1.dp, accentColor.copy(alpha = 0.28f))
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    text = restaurant.monogramInitials,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = (size.value * 0.34f).sp
                    ),
                    color = if (palette.isDark) Color.White else accentColor
                )
            }
        }

        // Authentic restaurant logo via Coil (white backdrop keeps dark/transparent PNG logos crisp in dark mode too)
        if (hasUrl && !isLogoFailed) {
            AnimatedVisibility(
                visible = isLogoLoaded,
                enter = fadeIn(),
                exit = fadeOut(),
                modifier = Modifier.fillMaxSize()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(shape)
                        .background(Color(0xFFFFFEFB))
                        .border(1.dp, palette.borderLight, shape)
                )
            }

            AsyncImage(
                model = restaurant.logoUrl,
                contentDescription = "${restaurant.name} logo",
                contentScale = ContentScale.Fit,
                onSuccess = { isLogoLoaded = true },
                onError = { isLogoFailed = true },
                modifier = Modifier
                    .fillMaxSize()
                    .clip(shape)
                    .padding(6.dp)
            )
        }

        // Small category emoji badge when showing monogram fallback or offline
        if (!hasUrl || isLogoFailed || !isLogoLoaded) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .size((size.value * 0.38f).dp)
                    .clip(CircleShape)
                    .background(palette.bgSurface)
                    .border(1.dp, palette.borderLight, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = category.emoji,
                    fontSize = (size.value * 0.21f).sp
                )
            }
        }
    }
}
