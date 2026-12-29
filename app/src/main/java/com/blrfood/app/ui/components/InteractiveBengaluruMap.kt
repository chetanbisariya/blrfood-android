package com.blrfood.app.ui.components

import android.graphics.BitmapFactory
import android.util.LruCache
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Directions
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.blrfood.app.model.LiveStatus
import com.blrfood.app.model.Restaurant
import com.blrfood.app.model.RestaurantCategory
import com.blrfood.app.model.computeLiveStatus
import com.blrfood.app.ui.theme.LocalBlrPalette
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL
import kotlin.math.PI
import kotlin.math.asinh
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.ln
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.tan

private object OsmTileCache {
    private val cache = LruCache<String, ImageBitmap>(140)
    private val inFlight = mutableSetOf<String>()

    fun get(key: String): ImageBitmap? = cache.get(key)

    suspend fun fetchTile(z: Int, x: Int, y: Int): ImageBitmap? {
        val key = "$z/$x/$y"
        cache.get(key)?.let { return it }
        synchronized(inFlight) {
            if (!inFlight.add(key)) return null
        }
        return try {
            withContext(Dispatchers.IO) {
                val url = URL("https://tile.openstreetmap.org/$z/$x/$y.png")
                val conn = (url.openConnection() as HttpURLConnection).apply {
                    setRequestProperty("User-Agent", "BLRfoodAndroidApp/1.0 (https://blrfood.com)")
                    connectTimeout = 5000
                    readTimeout = 5000
                }
                conn.inputStream.use { stream ->
                    val bmp = BitmapFactory.decodeStream(stream)
                    bmp?.asImageBitmap()?.also { img ->
                        cache.put(key, img)
                    }
                }
            }
        } catch (_: Exception) {
            null
        } finally {
            synchronized(inFlight) {
                inFlight.remove(key)
            }
        }
    }
}

private data class NeighborhoodAnchor(
    val name: String,
    val lat: Double,
    val lng: Double
)

private val BENGALURU_ANCHORS = listOf(
    NeighborhoodAnchor("Indiranagar", 12.9718, 77.6412),
    NeighborhoodAnchor("Koramangala", 12.9345, 77.6205),
    NeighborhoodAnchor("Malleshwaram", 13.0031, 77.5700),
    NeighborhoodAnchor("Basavanagudi", 12.9445, 77.5735),
    NeighborhoodAnchor("MG Road", 12.9735, 77.6065),
    NeighborhoodAnchor("Jayanagar", 12.9270, 77.5825),
    NeighborhoodAnchor("Whitefield", 12.9890, 77.7080),
    NeighborhoodAnchor("Hennur", 13.0580, 77.6460),
    NeighborhoodAnchor("Ulsoor", 12.9825, 77.6200)
)

@Composable
fun InteractiveBengaluruMap(
    restaurants: List<Restaurant>,
    liveStatusById: Map<String, LiveStatus>,
    selectedRestaurant: Restaurant?,
    flyToTrigger: Int,
    onSelectRestaurant: (Restaurant?) -> Unit,
    onOpenDetails: (Restaurant) -> Unit,
    onOpenDirections: (Restaurant) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalBlrPalette.current
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current

    val centerLatAnim = remember { Animatable(12.9716f) }
    val centerLngAnim = remember { Animatable(77.6046f) }
    val zoomAnim = remember { Animatable(12.3f) }
    var tileRevision by remember { mutableIntStateOf(0) }
    var viewportSize by remember { mutableStateOf(IntSize.Zero) }

    LaunchedEffect(flyToTrigger) {
        if (flyToTrigger > 0 && selectedRestaurant != null) {
            launch { centerLatAnim.animateTo(selectedRestaurant.lat.toFloat(), tween(650)) }
            launch { centerLngAnim.animateTo(selectedRestaurant.lng.toFloat(), tween(650)) }
            launch { zoomAnim.animateTo(15.0f, tween(650)) }
        }
    }

    // Tile loader driven by quantized snapshotFlow so panning doesn't recompose UI
    LaunchedEffect(viewportSize) {
        if (viewportSize.width == 0 || viewportSize.height == 0) return@LaunchedEffect
        snapshotFlow {
            val z = zoomAnim.value
            val tz = floor(z).toInt().coerceIn(10, 16)
            val cx = (lngToWorldX(centerLngAnim.value.toDouble(), tz.toFloat()) / 256.0).toInt()
            val cy = (latToWorldY(centerLatAnim.value.toDouble(), tz.toFloat()) / 256.0).toInt()
            Triple(tz, cx, cy)
        }
            .distinctUntilChanged()
            .collect { (tileZoom, cTileX, cTileY) ->
                val halfTilesX = (viewportSize.width / 2.0 / 256.0).toInt() + 1
                val halfTilesY = (viewportSize.height / 2.0 / 256.0).toInt() + 1
                val maxTile = (1 shl tileZoom) - 1

                for (tx in (cTileX - halfTilesX)..(cTileX + halfTilesX)) {
                    for (ty in (cTileY - halfTilesY)..(cTileY + halfTilesY)) {
                        if (tx in 0..maxTile && ty in 0..maxTile) {
                            if (OsmTileCache.get("$tileZoom/$tx/$ty") == null) {
                                launch {
                                    val fetched = OsmTileCache.fetchTile(tileZoom, tx, ty)
                                    if (fetched != null) tileRevision++
                                }
                            }
                        }
                    }
                }
            }
    }

    Column(modifier = modifier.fillMaxSize()) {
        // Header + Legend Card
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLowest,
            border = BorderStroke(1.dp, palette.borderLight)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(9.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF16A34A))
                    )
                    Text(
                        text = "${restaurants.size} verified spots plotted across Bengaluru",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = palette.textMain
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    RestaurantCategory.entries
                        .filter { it != RestaurantCategory.ALL }
                        .forEach { cat ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(9.dp)
                                        .clip(CircleShape)
                                        .background(cat.markerColor)
                                )
                                Text(
                                    text = "${cat.emoji} ${cat.label}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = palette.textMuted
                                )
                            }
                        }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Interactive Map Canvas (no BoxWithConstraints subcomposition; graphicsLayer phase deferral)
        val mapShape = RoundedCornerShape(20.dp)
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .clip(mapShape)
                .border(1.dp, palette.borderCard, mapShape)
                .background(if (palette.isDark) Color(0xFF1E1B18) else Color(0xFFEDE8DF))
                .onSizeChanged { viewportSize = it }
                .pointerInput(Unit) {
                    detectTapGestures(onTap = { onSelectRestaurant(null) })
                }
                .pointerInput(Unit) {
                    detectTransformGestures { _, pan, zoomChange, _ ->
                        scope.launch {
                            val currentZoom = zoomAnim.value
                            val nextZoom = (currentZoom + ln(zoomChange.toDouble()).toFloat() * 1.3f)
                                .coerceIn(10.5f, 16.8f)
                            zoomAnim.snapTo(nextZoom)

                            val scale = 256.0 * 2.0.pow(nextZoom.toDouble())
                            val dWorldX = -pan.x / scale
                            val dWorldY = -pan.y / scale

                            val newLng = (centerLngAnim.value.toDouble() + dWorldX * 360.0)
                                .coerceIn(77.35, 77.90)
                            val latRad = Math.toRadians(centerLatAnim.value.toDouble())
                            val worldY = (1.0 - asinh(tan(latRad)) / PI) / 2.0 + dWorldY
                            val newLatRad = kotlin.math.atan(kotlin.math.sinh(PI * (1.0 - 2.0 * worldY)))
                            val newLat = Math.toDegrees(newLatRad).coerceIn(12.75, 13.30)

                            centerLatAnim.snapTo(newLat.toFloat())
                            centerLngAnim.snapTo(newLng.toFloat())
                        }
                    }
                }
        ) {
            val gridColor = if (palette.isDark) {
                Color.White.copy(alpha = 0.06f)
            } else {
                Color.Black.copy(alpha = 0.05f)
            }
            val tileAlpha = if (palette.isDark) 0.78f else 0.96f

            // Draw phase only: OSM tiles + fallback grid
            Canvas(modifier = Modifier.fillMaxSize()) {
                val rev = tileRevision
                if (rev < 0) return@Canvas

                val step = 72f
                var gx = 0f
                while (gx < size.width) {
                    drawLine(gridColor, Offset(gx, 0f), Offset(gx, size.height), strokeWidth = 1f)
                    gx += step
                }
                var gy = 0f
                while (gy < size.height) {
                    drawLine(gridColor, Offset(0f, gy), Offset(size.width, gy), strokeWidth = 1f)
                    gy += step
                }

                val zoom = zoomAnim.value
                val tileZoom = floor(zoom).toInt().coerceIn(10, 16)
                val centerLat = centerLatAnim.value.toDouble()
                val centerLng = centerLngAnim.value.toDouble()

                val scaleDiff = 2.0.pow((zoom - tileZoom).toDouble())
                val tileScreenSize = (256.0 * scaleDiff).toFloat()
                val cTileX = lngToWorldX(centerLng, tileZoom.toFloat()) / 256.0
                val cTileY = latToWorldY(centerLat, tileZoom.toFloat()) / 256.0

                val halfTilesX = (size.width / 2f / tileScreenSize).toInt() + 1
                val halfTilesY = (size.height / 2f / tileScreenSize).toInt() + 1
                val maxTile = (1 shl tileZoom) - 1

                for (tx in (cTileX.toInt() - halfTilesX)..(cTileX.toInt() + halfTilesX)) {
                    for (ty in (cTileY.toInt() - halfTilesY)..(cTileY.toInt() + halfTilesY)) {
                        if (tx in 0..maxTile && ty in 0..maxTile) {
                            val tileImg = OsmTileCache.get("$tileZoom/$tx/$ty")
                            if (tileImg != null) {
                                val screenX = size.width / 2f + ((tx - cTileX) * tileScreenSize).toFloat()
                                val screenY = size.height / 2f + ((ty - cTileY) * tileScreenSize).toFloat()
                                drawImage(
                                    image = tileImg,
                                    dstOffset = IntOffset(screenX.roundToInt(), screenY.roundToInt()),
                                    dstSize = IntSize(tileScreenSize.roundToInt() + 1, tileScreenSize.roundToInt() + 1),
                                    alpha = tileAlpha
                                )
                            }
                        }
                    }
                }
            }

            // Neighborhood watermark pills positioned in graphicsLayer (no recomposition on pan/zoom)
            BENGALURU_ANCHORS.forEach { anchor ->
                Surface(
                    modifier = Modifier.graphicsLayer {
                        val w = viewportSize.width.toFloat()
                        val h = viewportSize.height.toFloat()
                        val zoom = zoomAnim.value
                        val cX = lngToWorldX(centerLngAnim.value.toDouble(), zoom)
                        val cY = latToWorldY(centerLatAnim.value.toDouble(), zoom)
                        val sx = w / 2f + (lngToWorldX(anchor.lng, zoom) - cX).toFloat()
                        val sy = h / 2f + (latToWorldY(anchor.lat, zoom) - cY).toFloat()
                        translationX = sx - 45f
                        translationY = sy - 12f
                        alpha = if (w > 0f && sx in -80f..(w + 80f) && sy in -40f..(h + 40f)) 1f else 0f
                    },
                    color = palette.bgSurface.copy(alpha = 0.8f),
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text(
                        text = anchor.name,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        color = palette.textMuted,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }

            // Restaurant Emoji Pins positioned in graphicsLayer (zero recomposition/relayout on pan/zoom)
            val basePinDp = 38.dp
            val selectedPinDp = 46.dp
            val basePinPx = with(density) { basePinDp.toPx() }
            val selectedPinPx = with(density) { selectedPinDp.toPx() }

            restaurants.forEach { item ->
                val isSelected = selectedRestaurant?.id == item.id
                val pinDp = if (isSelected) selectedPinDp else basePinDp
                val pinPx = if (isSelected) selectedPinPx else basePinPx
                val cat = item.categoryEnum

                Box(
                    modifier = Modifier
                        .graphicsLayer {
                            val w = viewportSize.width.toFloat()
                            val h = viewportSize.height.toFloat()
                            val zoom = zoomAnim.value
                            val cX = lngToWorldX(centerLngAnim.value.toDouble(), zoom)
                            val cY = latToWorldY(centerLatAnim.value.toDouble(), zoom)
                            val sx = w / 2f + (lngToWorldX(item.lng, zoom) - cX).toFloat()
                            val sy = h / 2f + (latToWorldY(item.lat, zoom) - cY).toFloat()
                            translationX = sx - pinPx / 2f
                            translationY = sy - pinPx / 2f
                            alpha = if (w > 0f && sx in -60f..(w + 60f) && sy in -60f..(h + 60f)) 1f else 0f
                        }
                        .size(pinDp)
                        .shadow(if (isSelected) 8.dp else 3.dp, CircleShape)
                        .clip(CircleShape)
                        .background(if (isSelected) cat.markerColor else palette.bgSurface)
                        .border(
                            width = if (isSelected) 3.dp else 2.5.dp,
                            color = if (isSelected) Color.White else cat.markerColor,
                            shape = CircleShape
                        )
                        .clickable { onSelectRestaurant(item) },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = cat.emoji,
                        fontSize = if (isSelected) 20.sp else 16.sp
                    )
                }
            }

            // Map Zoom & Recenter Controls (horizontal row of 48dp targets so preview card never overlaps)
            Row(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MapControlButton(
                    icon = Icons.Rounded.Remove,
                    contentDescription = "Zoom out",
                    onClick = {
                        scope.launch {
                            zoomAnim.animateTo(
                                (zoomAnim.value - 1f).coerceAtLeast(10.5f),
                                spring(stiffness = Spring.StiffnessMediumLow)
                            )
                        }
                    }
                )
                MapControlButton(
                    icon = Icons.Rounded.Add,
                    contentDescription = "Zoom in",
                    onClick = {
                        scope.launch {
                            zoomAnim.animateTo(
                                (zoomAnim.value + 1f).coerceAtMost(16.5f),
                                spring(stiffness = Spring.StiffnessMediumLow)
                            )
                        }
                    }
                )
                MapControlButton(
                    icon = Icons.Rounded.MyLocation,
                    contentDescription = "Reset Bengaluru view",
                    onClick = {
                        scope.launch {
                            launch { centerLatAnim.animateTo(12.9716f, tween(450)) }
                            launch { centerLngAnim.animateTo(77.6046f, tween(450)) }
                            launch { zoomAnim.animateTo(12.3f, tween(450)) }
                        }
                    }
                )
            }

            // Attribution pill
            Surface(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(10.dp),
                color = palette.bgSurface.copy(alpha = 0.88f),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    text = "© OpenStreetMap",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    color = palette.textMuted,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }

            // Selected Pin Bottom Preview Card with Logo Avatar & Precomputed LiveStatus
            androidx.compose.animation.AnimatedVisibility(
                visible = selectedRestaurant != null,
                enter = slideInVertically(spring(stiffness = Spring.StiffnessMediumLow)) { it } + fadeIn(),
                exit = slideOutVertically { it } + fadeOut(),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(12.dp)
            ) {
                selectedRestaurant?.let { item ->
                    val liveStatus = liveStatusById[item.id] ?: item.computeLiveStatus()
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLowest,
                        border = BorderStroke(1.dp, palette.borderCard),
                        shadowElevation = 8.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RestaurantLogoAvatar(
                                    restaurant = item,
                                    size = 48.dp,
                                    cornerRadius = 12.dp
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = item.name,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = palette.textMain,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${item.area} • ${item.rupeeSymbolTier} (${item.priceForTwo})",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = palette.textMuted,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                IconButton(
                                    onClick = { onSelectRestaurant(null) },
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    Icon(
                                        Icons.Rounded.Close,
                                        contentDescription = "Close map preview",
                                        tint = palette.textMuted,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    color = palette.ratingBg,
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text(
                                        text = "★ ${"%.1f".format(item.rating)}",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = palette.ratingText,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                                LiveStatusBadge(liveStatus = liveStatus, compact = true)
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = { onOpenDirections(item) },
                                    modifier = Modifier.weight(1f).height(48.dp),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = palette.terracotta,
                                        contentColor = Color.White
                                    ),
                                    contentPadding = PaddingValues(horizontal = 8.dp)
                                ) {
                                    Icon(Icons.Rounded.Directions, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Directions", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                                }
                                OutlinedButton(
                                    onClick = { onOpenDetails(item) },
                                    modifier = Modifier.weight(1f).height(48.dp),
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, palette.borderCard),
                                    contentPadding = PaddingValues(horizontal = 8.dp)
                                ) {
                                    Icon(Icons.Rounded.Info, contentDescription = null, modifier = Modifier.size(16.dp), tint = palette.textMain)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Details", fontSize = 13.sp, color = palette.textMain, fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MapControlButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    onClick: () -> Unit
) {
    val palette = LocalBlrPalette.current
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.94f),
        border = BorderStroke(1.dp, palette.borderCard),
        shadowElevation = 3.dp,
        modifier = Modifier.size(48.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription = contentDescription, tint = palette.textMain, modifier = Modifier.size(20.dp))
        }
    }
}

private fun lngToWorldX(lng: Double, zoom: Float): Double {
    val scale = 256.0 * 2.0.pow(zoom.toDouble())
    return (lng + 180.0) / 360.0 * scale
}

private fun latToWorldY(lat: Double, zoom: Float): Double {
    val scale = 256.0 * 2.0.pow(zoom.toDouble())
    val latRad = Math.toRadians(lat)
    return (1.0 - ln(tan(latRad) + 1.0 / cos(latRad)) / PI) / 2.0 * scale
}
