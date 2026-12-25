package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CloudDone
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.DirectoryData
import com.example.data.ModerationReason
import com.example.ui.components.HotlineQuickRow
import com.example.ui.components.ModerationReportDialog
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusBadge
import com.example.ui.components.openEmergencyDialer
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.stringsFor

@Composable
fun SafetyScreen(
  isOnline: Boolean,
  language: AppLanguage = AppLanguage.EN,
  onSubmitGeneralReport: (String, String, ModerationReason, String) -> Unit,
) {
  val context = LocalContext.current
  val strings = stringsFor(language)
  var selectedSection by remember { mutableIntStateOf(0) }
  var showModerationDialog by remember { mutableStateOf(false) }

  Column(modifier = Modifier.fillMaxSize()) {
    val sections = listOf("Edu Hub", "Hotlines", "About")
    SingleChoiceSegmentedButtonRow(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 16.dp, vertical = 10.dp),
    ) {
      sections.forEachIndexed { index, label ->
        SegmentedButton(
          selected = selectedSection == index,
          onClick = { selectedSection = index },
          shape = SegmentedButtonDefaults.itemShape(index = index, count = sections.size),
          modifier = Modifier.testTag("safety_segment_$index"),
        ) {
          Text(label)
        }
      }
    }

    if (selectedSection == 2) {
      AboutAppContent(modifier = Modifier.weight(1f))
    } else if (selectedSection == 0) {
      LazyColumn(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier
          .fillMaxWidth()
          .weight(1f),
      ) {
        item {
          SectionHeader(
            title = strings.eduHub,
            subtitle = if (language == AppLanguage.FIL) {
              "Gabay sa RA 8485 / RA 10631, first aid, at responsableng pag-aalaga"
            } else {
              "RA 8485 / RA 10631 legal guide, stray first aid & responsible pet care"
            },
          )
        }
        items(DirectoryData.eduGuides, key = { it.id }) { guide ->
          ElevatedCard(
            shape = MaterialTheme.shapes.large,
            colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
            modifier = Modifier.fillMaxWidth().testTag("edu_guide_${guide.id}"),
          ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
              Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Outlined.MenuBook, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                StatusBadge(guide.tag, MaterialTheme.colorScheme.primaryContainer, MaterialTheme.colorScheme.onPrimaryContainer)
              }
              Text(
                text = if (language == AppLanguage.FIL) guide.titleFil else guide.titleEn,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
              )
              Text(
                text = if (language == AppLanguage.FIL) guide.bodyFil else guide.bodyEn,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        }
        item { Spacer(Modifier.height(12.dp)) }
      }
    } else {
      LazyColumn(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier
          .fillMaxWidth()
          .weight(1f),
      ) {
        // Live Offline Sync & Cache Readiness Card
    item {
      Surface(
        color = if (isOnline) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.tertiaryContainer,
        shape = MaterialTheme.shapes.large,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          modifier = Modifier.padding(16.dp),
        ) {
          Icon(
            imageVector = if (isOnline) Icons.Outlined.CloudDone else Icons.Outlined.CloudOff,
            contentDescription = null,
            tint = if (isOnline) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onTertiaryContainer,
            modifier = Modifier.size(28.dp),
          )
          Spacer(Modifier.width(12.dp))
          Column {
            Text(
              text = if (isOnline) "Connected • Live Cloud Sync" else "Offline Mode • Queue Active",
              style = MaterialTheme.typography.titleSmall,
              fontWeight = FontWeight.Bold,
              color = if (isOnline) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onTertiaryContainer,
            )
            Text(
              text = if (isOnline) {
                "50 MB offline cache enabled. Stray drafts & ${DirectoryData.emergencyHotlines.size} emergency numbers stay available without signal."
              } else {
                "Drafts are stored safely on-device and will auto-sync to Firestore once internet returns."
              },
              style = MaterialTheme.typography.bodySmall,
              color = if (isOnline) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onTertiaryContainer,
            )
          }
        }
      }
    }

    item {
      SectionHeader(
        title = "One-Tap Emergency Hotlines",
        subtitle = "Verified Philippine animal welfare, LGU city vets & rescue desks (offline cached)",
      )
    }

    items(DirectoryData.emergencyHotlines, key = { it.id }) { hotline ->
      HotlineQuickRow(
        hotline = hotline,
        onDial = { openEmergencyDialer(context, hotline.phone) },
      )
    }

    // RA 10173 Privacy & Security
    item {
      Spacer(Modifier.height(4.dp))
      Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = MaterialTheme.shapes.large,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
              Icons.Outlined.Lock,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(20.dp),
            )
            Spacer(Modifier.width(8.dp))
            Text(
              "Data Privacy Act Compliance (RA 10173)",
              style = MaterialTheme.typography.titleSmall,
              fontWeight = FontWeight.Bold,
            )
          }
          Text(
            "• Public stray pins automatically blur reporter GPS coordinates to a ~1.1 km barangay grid.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Text(
            "• Phone numbers and home details stay strictly isolated in owner-private records.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Text(
            "• Adoption applications are visible only to the applicant and target shelter caretaker.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
    }

    // Community Guidelines & Verification Badge Standards
    item {
      Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = MaterialTheme.shapes.large,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
              Icons.Outlined.VerifiedUser,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(20.dp),
            )
            Spacer(Modifier.width(8.dp))
            Text(
              "Shelter Verification & Moderation",
              style = MaterialTheme.typography.titleSmall,
              fontWeight = FontWeight.Bold,
            )
          }
          DirectoryData.verificationStandards.forEach { rule ->
            Text(
              text = "• $rule",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
          Spacer(Modifier.height(4.dp))
          OutlinedButton(
            onClick = { showModerationDialog = true },
            colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.secondary),
            modifier = Modifier
              .fillMaxWidth()
              .testTag("safety_report_content_button"),
          ) {
            Icon(Icons.Outlined.Flag, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text("Report Scam, Abuse Media, or Spam")
          }
        }
      }
    }

    item { Spacer(Modifier.height(16.dp)) }
      }
    }
  }

  if (showModerationDialog) {
    ModerationReportDialog(
      targetTitle = "Community Safety Report",
      onDismiss = { showModerationDialog = false },
      onSubmit = { reason, details ->
        onSubmitGeneralReport("OTHER", "general_safety", reason, details)
        showModerationDialog = false
      },
    )
  }
}
