package com.example.ui.screens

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.PhoneAndroid
import androidx.compose.material.icons.outlined.Sync
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.HealthAndSafety
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.VolunteerActivism
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.components.LocalDrawableImage
import com.example.ui.components.StatusBadge

@Composable
fun AboutAppContent(modifier: Modifier = Modifier) {
  LazyColumn(
    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp),
    modifier = modifier
      .fillMaxSize()
      .testTag("about_app_content"),
  ) {
    // App Identity Header Card
    item {
      Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        shape = MaterialTheme.shapes.extraLarge,
        tonalElevation = 1.dp,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(
          horizontalAlignment = Alignment.CenterHorizontally,
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 28.dp),
        ) {
          LocalDrawableImage(
            resId = R.drawable.img_launcher_sagippaws_1798126903027,
            contentDescription = "SagipPaws app emblem",
            modifier = Modifier
              .size(84.dp)
              .clip(RoundedCornerShape(22.dp)),
          )
          Spacer(Modifier.height(14.dp))
          Text(
            text = "SagipPaws",
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
          )
          Spacer(Modifier.height(4.dp))
          Text(
            text = "Philippine Animal Welfare & Real-Time Rescue",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
          )
          Spacer(Modifier.height(10.dp))
          StatusBadge(
            label = "Version 1.0 • Android",
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
          )
        }
      }
    }

    // Creator & Developer Credit Card (Highlighted)
    item {
      ElevatedCard(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.elevatedCardColors(
          containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
        ),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 0.dp),
        modifier = Modifier
          .fillMaxWidth()
          .testTag("creator_credit_card"),
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          modifier = Modifier.padding(18.dp),
        ) {
          Surface(
            color = MaterialTheme.colorScheme.secondary,
            shape = CircleShape,
            modifier = Modifier.size(50.dp),
          ) {
            Box(contentAlignment = Alignment.Center) {
              Icon(
                imageVector = Icons.Outlined.Person,
                contentDescription = "Creator profile icon",
                tint = MaterialTheme.colorScheme.onSecondary,
                modifier = Modifier.size(26.dp),
              )
            }
          }
          Spacer(Modifier.width(14.dp))
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = "CREATOR & DEVELOPER",
              style = MaterialTheme.typography.labelSmall,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.secondary,
            )
            Spacer(Modifier.height(2.dp))
            Text(
              text = "Jervis Joseph Aquino",
              style = MaterialTheme.typography.headlineSmall,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(Modifier.height(2.dp))
            Text(
              text = "Built for Filipino communities, shelters, field rescuers, and loving adopters.",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }
    }

    // Mission & Features Overview
    item {
      Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = MaterialTheme.shapes.large,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(
          verticalArrangement = Arrangement.spacedBy(12.dp),
          modifier = Modifier.padding(18.dp),
        ) {
          Text(
            text = "About SagipPaws",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Text(
            text = "SagipPaws brings together bayanihan spirit and real-time technology to support Aspins and Puspins across Philippine barangays—from urgent stray rescue dispatch to verified shelter adoptions and community pet pantries.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
          AboutDetailRow(
            icon = Icons.Rounded.Pets,
            title = "Aspin & Puspin Adoption",
            detail = "Unified shelter listings with live medical and adoption status tracking.",
          )
          AboutDetailRow(
            icon = Icons.Rounded.HealthAndSafety,
            title = "Real-Time Rescue Dispatch",
            detail = "Report strays with barangay landmarks and live rescuer status steps.",
          )
          AboutDetailRow(
            icon = Icons.Rounded.VolunteerActivism,
            title = "Volunteer Shifts & Pet Pantries",
            detail = "Coordinate kapon drives, feeding routes, and supply pledges.",
          )
          AboutDetailRow(
            icon = Icons.Outlined.Lock,
            title = "RA 10173 Privacy & Safety",
            detail = "Public stray pins blur exact reporter coordinates to protect privacy.",
          )
        }
      }
    }

    // Technical Details
    item {
      Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = MaterialTheme.shapes.large,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(
          verticalArrangement = Arrangement.spacedBy(10.dp),
          modifier = Modifier.padding(18.dp),
        ) {
          Text(
            text = "Platform Information",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
          )
          AboutDetailRow(
            icon = Icons.Outlined.PhoneAndroid,
            title = "Platform",
            detail = "Native Android (Kotlin & Jetpack Compose, Material 3)",
          )
          AboutDetailRow(
            icon = Icons.Outlined.Sync,
            title = "Real-Time Sync & Offline Cache",
            detail = "Cloud Firestore with 50 MB local cache & offline emergency hotlines",
          )
          AboutDetailRow(
            icon = Icons.Rounded.Favorite,
            title = "Creator",
            detail = "Jervis Joseph Aquino",
          )
        }
      }
    }

    item {
      Text(
        text = "Created by Jervis Joseph Aquino • © 2026 SagipPaws",
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
        modifier = Modifier
          .fillMaxWidth()
          .padding(vertical = 8.dp),
      )
    }
  }
}

@Composable
private fun AboutDetailRow(
  icon: ImageVector,
  title: String,
  detail: String,
) {
  Row(
    verticalAlignment = Alignment.Top,
    modifier = Modifier.fillMaxWidth(),
  ) {
    Icon(
      imageVector = icon,
      contentDescription = null,
      tint = MaterialTheme.colorScheme.primary,
      modifier = Modifier
        .padding(top = 2.dp)
        .size(18.dp),
    )
    Spacer(Modifier.width(10.dp))
    Column(modifier = Modifier.weight(1f)) {
      Text(
        text = title,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurface,
      )
      Text(
        text = detail,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}
