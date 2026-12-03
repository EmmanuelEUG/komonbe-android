package com.emma.proyects.komonbe.features.routes.presentation.components

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.DashPathEffect
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.drawable.BitmapDrawable
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.emma.proyects.komonbe.features.routes.domain.entities.LatLngPoint
import com.emma.proyects.komonbe.features.routes.domain.entities.RouteMatch
import com.emma.proyects.komonbe.ui.theme.AlertRed
import com.emma.proyects.komonbe.ui.theme.HighlandMist
import com.emma.proyects.komonbe.ui.theme.IndigoMaya
import com.emma.proyects.komonbe.ui.theme.MountainSlate
import com.emma.proyects.komonbe.ui.theme.QuetzalTurquoise
import org.osmdroid.config.Configuration
import org.osmdroid.events.MapEventsReceiver
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.BoundingBox
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.CustomZoomButtonsController
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.MapEventsOverlay
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.Polyline
import kotlin.math.max

data class MapPinOverlay(
    val point: LatLngPoint,
    val badge: String,
    val title: String,
    val isAccent: Boolean = false,
)

@Composable
fun KomonBeMapView(
    origin: LatLngPoint,
    destination: LatLngPoint,
    selectedMatch: RouteMatch? = null,
    cameraFocusTrigger: Int = 0,
    onMapTap: (LatLngPoint) -> Unit = {},
    modifier: Modifier = Modifier,
    routePath: List<LatLngPoint> = emptyList(),
    liveDriverPoint: LatLngPoint? = null,
    extraPins: List<MapPinOverlay> = emptyList(),
    lineColorHex: Int = 0xFF0F766E.toInt(),
) {
    if (LocalInspectionMode.current) {
        MapPreviewPlaceholder(modifier = modifier)
        return
    }

    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val latestOnMapTap by rememberUpdatedState(onMapTap)

    val mapView = remember(context) {
        Configuration.getInstance().apply {
            userAgentValue = context.packageName
            osmdroidBasePath = context.cacheDir.resolve("osmdroid")
            osmdroidTileCache = context.cacheDir.resolve("osmdroid/tiles")
        }
        MapView(context).apply {
            setTileSource(TileSourceFactory.MAPNIK)
            setMultiTouchControls(true)
            zoomController.setVisibility(CustomZoomButtonsController.Visibility.NEVER)
            controller.setZoom(13.8)
            controller.setCenter(GeoPoint(origin.lat, origin.lng))
        }
    }

    val pinDrawables = remember(context) {
        PinDrawableCache(
            origin = createBadgePinDrawable(context, "A", 0xFF0F766E.toInt()),
            destination = createBadgePinDrawable(context, "B", 0xFFDC2626.toInt()),
            pickup = createBadgePinDrawable(context, "S", 0xFF3730A3.toInt()),
            dropoff = createBadgePinDrawable(context, "D", 0xFF7E22CE.toInt()),
            driverCar = createBadgePinDrawable(context, "V", 0xFF3730A3.toInt(), large = true),
            extraPrimary = createBadgePinDrawable(context, "P", 0xFF3730A3.toInt()),
            extraAccent = createBadgePinDrawable(context, "P", 0xFF7E22CE.toInt()),
        )
    }

    DisposableEffect(lifecycleOwner, mapView) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> mapView.onResume()
                Lifecycle.Event.ON_PAUSE -> mapView.onPause()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            mapView.onDetach()
        }
    }

    LaunchedEffect(cameraFocusTrigger, selectedMatch?.routeId, routePath.size) {
        val points = buildList {
            add(GeoPoint(origin.lat, origin.lng))
            add(GeoPoint(destination.lat, destination.lng))
            selectedMatch?.let { match ->
                add(GeoPoint(match.pickupPoint.lat, match.pickupPoint.lng))
                add(GeoPoint(match.dropoffPoint.lat, match.dropoffPoint.lng))
                match.routePath.forEach { add(GeoPoint(it.lat, it.lng)) }
            }
            routePath.forEach { add(GeoPoint(it.lat, it.lng)) }
            liveDriverPoint?.let { add(GeoPoint(it.lat, it.lng)) }
        }
        if (points.size >= 2 && mapView.width > 0 && mapView.height > 0) {
            val minLat = points.minOf { it.latitude }
            val maxLat = points.maxOf { it.latitude }
            val minLng = points.minOf { it.longitude }
            val maxLng = points.maxOf { it.longitude }
            val latPad = max(0.004, (maxLat - minLat) * 0.45)
            val lngPad = max(0.004, (maxLng - minLng) * 0.35)
            val box = BoundingBox(
                maxLat + latPad,
                maxLng + lngPad,
                minLat - latPad,
                minLng - lngPad,
            )
            mapView.zoomToBoundingBox(box, true)
        } else {
            mapView.controller.animateTo(GeoPoint(origin.lat, origin.lng))
        }
    }

    AndroidView(
        factory = { mapView },
        modifier = modifier.fillMaxSize(),
        update = { view ->
            view.overlays.clear()

            view.overlays.add(
                MapEventsOverlay(
                    object : MapEventsReceiver {
                        override fun singleTapConfirmedHelper(p: GeoPoint?): Boolean {
                            p ?: return false
                            latestOnMapTap(LatLngPoint(lat = p.latitude, lng = p.longitude))
                            return true
                        }

                        override fun longPressHelper(p: GeoPoint?): Boolean = false
                    },
                ),
            )

            val explicitPath = routePath
            if (selectedMatch == null && explicitPath.size >= 2) {
                view.overlays.add(
                    Polyline().apply {
                        setPoints(explicitPath.map { GeoPoint(it.lat, it.lng) })
                        outlinePaint.color = lineColorHex
                        outlinePaint.strokeWidth = 12f
                        outlinePaint.strokeCap = Paint.Cap.ROUND
                    },
                )
            }

            selectedMatch?.let { match ->
                val matchPoints = if (match.routePath.size >= 2) {
                    match.routePath.map { GeoPoint(it.lat, it.lng) }
                } else {
                    listOf(
                        GeoPoint(match.pickupPoint.lat, match.pickupPoint.lng),
                        GeoPoint(match.dropoffPoint.lat, match.dropoffPoint.lng),
                    )
                }
                view.overlays.add(
                    Polyline().apply {
                        setPoints(matchPoints)
                        outlinePaint.color = lineColorHex
                        outlinePaint.strokeWidth = 12f
                        outlinePaint.strokeCap = Paint.Cap.ROUND
                    },
                )

                view.overlays.add(
                    buildDashedWalkPolyline(
                        from = origin,
                        to = match.pickupPoint,
                        colorInt = 0xFF3730A3.toInt(),
                    ),
                )
                view.overlays.add(
                    buildDashedWalkPolyline(
                        from = match.dropoffPoint,
                        to = destination,
                        colorInt = 0xFFDC2626.toInt(),
                    ),
                )

                view.overlays.add(
                    createMarker(
                        mapView = view,
                        point = match.pickupPoint,
                        title = "Abordaje (${match.walkToPickupMeters}m)",
                        iconDrawable = pinDrawables.pickup,
                    ),
                )
                view.overlays.add(
                    createMarker(
                        mapView = view,
                        point = match.dropoffPoint,
                        title = "Descenso (${match.walkFromDropoffMeters}m)",
                        iconDrawable = pinDrawables.dropoff,
                    ),
                )
            }

            view.overlays.add(
                createMarker(
                    mapView = view,
                    point = origin,
                    title = "Punto A • Origen",
                    iconDrawable = pinDrawables.origin,
                ),
            )
            view.overlays.add(
                createMarker(
                    mapView = view,
                    point = destination,
                    title = "Punto B • Destino",
                    iconDrawable = pinDrawables.destination,
                ),
            )

            extraPins.forEach { pin ->
                view.overlays.add(
                    createMarker(
                        mapView = view,
                        point = pin.point,
                        title = pin.title,
                        iconDrawable = if (pin.isAccent) pinDrawables.extraAccent else pinDrawables.extraPrimary,
                    ),
                )
            }

            liveDriverPoint?.let { carPoint ->
                view.overlays.add(
                    createMarker(
                        mapView = view,
                        point = carPoint,
                        title = "Vehículo en curso (Firebase GPS)",
                        iconDrawable = pinDrawables.driverCar,
                    ),
                )
            }

            view.invalidate()
        },
    )
}

private data class PinDrawableCache(
    val origin: BitmapDrawable,
    val destination: BitmapDrawable,
    val pickup: BitmapDrawable,
    val dropoff: BitmapDrawable,
    val driverCar: BitmapDrawable,
    val extraPrimary: BitmapDrawable,
    val extraAccent: BitmapDrawable,
)

private fun buildDashedWalkPolyline(
    from: LatLngPoint,
    to: LatLngPoint,
    colorInt: Int,
): Polyline = Polyline().apply {
    setPoints(
        listOf(
            GeoPoint(from.lat, from.lng),
            GeoPoint(to.lat, to.lng),
        ),
    )
    outlinePaint.color = colorInt
    outlinePaint.strokeWidth = 7f
    outlinePaint.pathEffect = DashPathEffect(floatArrayOf(18f, 14f), 0f)
    outlinePaint.strokeCap = Paint.Cap.ROUND
}

private fun createMarker(
    mapView: MapView,
    point: LatLngPoint,
    title: String,
    iconDrawable: BitmapDrawable,
): Marker = Marker(mapView).apply {
    position = GeoPoint(point.lat, point.lng)
    this.title = title
    icon = iconDrawable
    setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER)
}

private fun createBadgePinDrawable(
    context: Context,
    label: String,
    fillColor: Int,
    large: Boolean = false,
): BitmapDrawable {
    val density = context.resources.displayMetrics.density
    val baseDp = if (large) 40f else 34f
    val sizePx = (baseDp * density).toInt().coerceAtLeast(48)
    val bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    val cx = sizePx / 2f
    val cy = sizePx / 2f
    val outerRadius = sizePx * 0.44f

    val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.WHITE
        style = Paint.Style.FILL
    }
    canvas.drawCircle(cx, cy, outerRadius, borderPaint)

    val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = fillColor
        style = Paint.Style.FILL
    }
    canvas.drawCircle(cx, cy, outerRadius - 2.5f * density, fillPaint)

    val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.WHITE
        textSize = (if (large) 14f else 13f) * density
        typeface = Typeface.DEFAULT_BOLD
        textAlign = Paint.Align.CENTER
    }
    val textY = cy - (textPaint.descent() + textPaint.ascent()) / 2f
    canvas.drawText(label, cx, textY, textPaint)

    return BitmapDrawable(context.resources, bitmap)
}

@Composable
private fun MapPreviewPlaceholder(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(HighlandMist),
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawLine(
                color = Color(0xFFE2E8F0),
                start = Offset(0f, size.height * 0.45f),
                end = Offset(size.width, size.height * 0.38f),
                strokeWidth = 28f,
            )
            drawLine(
                color = IndigoMaya,
                start = Offset(size.width * 0.22f, size.height * 0.36f),
                end = Offset(size.width * 0.50f, size.height * 0.40f),
                strokeWidth = 8f,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 12f)),
            )
            drawLine(
                color = QuetzalTurquoise,
                start = Offset(size.width * 0.50f, size.height * 0.40f),
                end = Offset(size.width * 0.56f, size.height * 0.58f),
                strokeWidth = 14f,
                cap = StrokeCap.Round,
            )
            drawLine(
                color = AlertRed,
                start = Offset(size.width * 0.56f, size.height * 0.58f),
                end = Offset(size.width * 0.78f, size.height * 0.52f),
                strokeWidth = 8f,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 12f)),
            )
            drawCircle(
                color = QuetzalTurquoise,
                radius = 16f,
                center = Offset(size.width * 0.22f, size.height * 0.36f),
            )
            drawCircle(
                color = AlertRed,
                radius = 16f,
                center = Offset(size.width * 0.78f, size.height * 0.52f),
            )
        }
        Text(
            text = "Mapa interactivo OpenStreetMap",
            style = MaterialTheme.typography.labelSmall,
            color = MountainSlate,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(12.dp),
        )
    }
}
