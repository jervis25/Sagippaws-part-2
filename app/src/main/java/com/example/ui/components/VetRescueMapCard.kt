package com.example.ui.components

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.LocalHospital
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.OpenInNew
import androidx.compose.material.icons.rounded.HomeWork
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.DirectoryData
import com.example.data.PartnerMapPin
import com.example.data.RescueStatus
import com.example.data.StrayReport

@Composable
fun VetRescueMapCard(
  strayReports: List<StrayReport>,
  title: String,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  val pins = DirectoryData.partnerMapPins
  var selectedPin by remember { mutableStateOf<PartnerMapPin?>(pins.firstOrNull()) }
  var selectedStray by remember { mutableStateOf<StrayReport?>(null) }

  val activeStrays = remember(strayReports) {
    strayReports.filter { it.status != RescueStatus.AT_SHELTER.name }.take(8)
  }

  val waterColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
  val landColor = MaterialTheme.colorScheme.surfaceContainerLow
  val roadColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
  val primaryColor = MaterialTheme.colorScheme.primary
  val secondaryColor = MaterialTheme.colorScheme.secondary
  val errorColor = MaterialTheme.colorScheme.error

  Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = modifier.fillMaxWidth()) {
    SectionHeader(
      title = title,
      subtitle = "Partner vets, low-cost kapon clinics, shelters & blurred stray alerts (RA 10173)",
    )

    // Legend row
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
      MapLegendDot(primaryColor, "Shelter")
      MapLegendDot(secondaryColor, "Vet / Kapon")
      MapLegendDot(errorColor, "Stray Alert")
    }

    ElevatedCard(
      shape = MaterialTheme.shapes.large,
      colors = CardDefaults.elevatedCardColors(containerColor = landColor),
      modifier = Modifier
        .fillMaxWidth()
        .height(260.dp)
        .testTag("vet_rescue_map_canvas"),
    ) {
      BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val mapWidth = maxWidth
        val mapHeight = maxHeight

        Canvas(modifier = Modifier.fillMaxSize()) {
          val w = size.width
          val h = size.height

          // Stylized Manila Bay on the left
          val bayPath = Path().apply {
            moveTo(0f, 0f)
            lineTo(w * 0.24f, 0f)
            quadraticTo(w * 0.30f, h * 0.35f, w * 0.20f, h * 0.70f)
            lineTo(w * 0.14f, h)
            lineTo(0f, h)
            close()
          }
          drawPath(bayPath, color = waterColor)

          // Stylized Laguna de Bay corner on lower right
          val lagunaPath = Path().apply {
            moveTo(w * 0.76f, h)
            quadraticTo(w * 0.85f, h * 0.76f, w, h * 0.74f)
            lineTo(w, h)
            close()
          }
          drawPath(lagunaPath, color = waterColor)

          // Grid lines
          for (i in 1..4) {
            val y = h * (i / 5f)
            drawLine(roadColor, Offset(w * 0.18f, y), Offset(w, y), strokeWidth = 1.5f)
          }
          for (i in 1..4) {
            val x = w * (i / 5f)
            drawLine(roadColor, Offset(x, 0f), Offset(x, h), strokeWidth = 1.5f)
          }

          // Stylized EDSA & C5 arteries
          drawLine(
            color = primaryColor.copy(alpha = 0.22f),
            start = Offset(w * 0.42f, h * 0.08f),
            end = Offset(w * 0.56f, h * 0.86f),
            strokeWidth = 6f,
            cap = StrokeCap.Round,
          )
          drawLine(
            color = primaryColor.copy(alpha = 0.16f),
            start = Offset(w * 0.24f, h * 0.42f),
            end = Offset(w * 0.90f, h * 0.34f),
            strokeWidth = 5f,
            cap = StrokeCap.Round,
          )
          drawCircle(
            color = primaryColor.copy(alpha = 0.09f),
            radius = minOf(w, h) * 0.32f,
            center = Offset(w * 0.55f, h * 0.46f),
            style = Stroke(width = 3f),
          )
        }

        // Partner shelter, vet & kapon pins
        pins.forEach { pin ->
          val isSelected = selectedPin?.id == pin.id && selectedStray == null
          val pinColor = if (pin.category == "Shelter") primaryColor else secondaryColor
          val xDp = mapWidth * pin.xFraction - 24.dp
          val yDp = mapHeight * pin.yFraction - 24.dp

          Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
              .offset(x = xDp.coerceIn(0.dp, mapWidth - 48.dp), y = yDp.coerceIn(0.dp, mapHeight - 48.dp))
              .size(48.dp)
              .clickable {
                selectedStray = null
                selectedPin = pin
              }
              .testTag("map_pin_${pin.id}"),
          ) {
            Surface(
              color = if (isSelected) pinColor else MaterialTheme.colorScheme.surfaceContainerLowest,
              shape = CircleShape,
              shadowElevation = if (isSelected) 6.dp else 2.dp,
              modifier = Modifier.size(if (isSelected) 36.dp else 30.dp),
            ) {
              Box(contentAlignment = Alignment.Center) {
                Icon(
                  imageVector = if (pin.category == "Shelter") Icons.Rounded.HomeWork else Icons.Outlined.LocalHospital,
                  contentDescription = pin.name,
                  tint = if (isSelected) MaterialTheme.colorScheme.onPrimary else pinColor,
                  modifier = Modifier.size(17.dp),
                )
              }
            }
          }
        }

        // Active stray alert markers (normalized from Metro Manila lat/lng box)
        activeStrays.forEach { stray ->
          val normX = ((stray.approxLng - 120.92) / 0.22).toFloat().coerceIn(0.18f, 0.90f)
          val normY = (1f - ((stray.approxLat - 14.48) / 0.26).toFloat()).coerceIn(0.10f, 0.88f)
          val isSelected = selectedStray?.id == stray.id
          val xDp = mapWidth * normX - 24.dp
          val yDp = mapHeight * normY - 24.dp

          Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
              .offset(x = xDp.coerceIn(0.dp, mapWidth - 48.dp), y = yDp.coerceIn(0.dp, mapHeight - 48.dp))
              .size(48.dp)
              .clickable {
                selectedPin = null
                selectedStray = stray
              }
              .testTag("map_stray_${stray.id}"),
          ) {
            Surface(
              color = errorColor,
              shape = CircleShape,
              shadowElevation = if (isSelected) 6.dp else 2.dp,
              modifier = Modifier.size(if (isSelected) 30.dp else 24.dp),
            ) {
              Box(contentAlignment = Alignment.Center) {
                Icon(
                  imageVector = Icons.Rounded.Warning,
                  contentDescription = "Stray alert at ${stray.barangay}",
                  tint = MaterialTheme.colorScheme.onError,
                  modifier = Modifier.size(14.dp),
                )
              }
            }
          }
        }
      }
    }

    // Selected pin detail card
    val activePin = selectedPin
    val activeStray = selectedStray
    if (activeStray != null) {
      Surface(
        color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.55f),
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
          Text(
            text = "Active Alert: ${activeStray.barangay}, ${activeStray.city}",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onErrorContainer,
          )
          Text(
            text = "${activeStray.landmark} — ${activeStray.conditionNotes}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onErrorContainer,
          )
          OutlinedButton(
            onClick = { openInMaps(context, activeStray.approxLat, activeStray.approxLng, activeStray.barangay) },
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.testTag("open_stray_in_maps_button"),
          ) {
            Icon(Icons.Outlined.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(6.dp))
            Text("Open Area in Maps (~1 km grid)")
          }
        }
      }
    } else if (activePin != null) {
      Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth(),
          ) {
            Text(activePin.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            StatusBadge(activePin.category, MaterialTheme.colorScheme.primaryContainer, MaterialTheme.colorScheme.onPrimaryContainer)
          }
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Outlined.LocationOn, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(15.dp))
            Spacer(Modifier.width(4.dp))
            Text(activePin.address, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
          }
          Text(activePin.details, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
          OutlinedButton(
            onClick = { openInMaps(context, activePin.lat, activePin.lng, activePin.name) },
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.testTag("open_pin_in_maps_button"),
          ) {
            Icon(Icons.Outlined.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(6.dp))
            Text("Open Directions in Google Maps")
          }
        }
      }
    }
  }
}

@Composable
private fun MapLegendDot(color: androidx.compose.ui.graphics.Color, label: String) {
  Row(verticalAlignment = Alignment.CenterVertically) {
    Surface(color = color, shape = CircleShape, modifier = Modifier.size(10.dp)) {}
    Spacer(Modifier.width(4.dp))
    Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
  }
}

private fun openInMaps(context: Context, lat: Double, lng: Double, label: String) {
  val encoded = Uri.encode(label)
  val uri = Uri.parse("geo:$lat,$lng?q=$lat,$lng($encoded)")
  val intent = Intent(Intent.ACTION_VIEW, uri).apply {
    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
  }
  runCatching { context.startActivity(intent) }
}
