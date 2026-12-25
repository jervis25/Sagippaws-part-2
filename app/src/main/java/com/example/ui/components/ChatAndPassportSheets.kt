package com.example.ui.components

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.outlined.DoneAll
import androidx.compose.material.icons.outlined.MedicalServices
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.AnimalProfile
import com.example.data.AnimalSpecies
import com.example.data.ChatMessage
import com.example.data.DirectoryData
import com.example.data.MedicalRecord
import com.example.data.MedicalRecordType

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LiveChatSheet(
  messages: List<ChatMessage>,
  currentUserId: String,
  currentUserName: String,
  threadTitle: String,
  threadKey: String,
  otherParticipantId: String? = null,
  onSendMessage: (senderName: String, threadKey: String, text: String, otherId: String?) -> Unit,
  onMarkRead: (String) -> Unit,
  onDismiss: () -> Unit,
) {
  var draft by remember { mutableStateOf("") }
  val threadMessages = remember(messages, threadKey) {
    val filtered = messages.filter { it.threadKey == threadKey || threadKey == "general_dispatch" }
    filtered.ifEmpty { messages }
  }

  LaunchedEffect(threadMessages) {
    threadMessages
      .filter { !it.messageRead && it.senderId != currentUserId && it.id.isNotBlank() }
      .forEach { onMarkRead(it.id) }
  }

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 18.dp)
        .padding(bottom = 26.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(threadTitle, style = MaterialTheme.typography.headlineSmall)
          Text(
            "Real-time Firestore sync • Read receipts active",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        IconButton(onClick = onDismiss) {
          Icon(Icons.Rounded.Close, contentDescription = "Close live chat")
        }
      }

      LazyColumn(
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier
          .fillMaxWidth()
          .heightIn(min = 160.dp, max = 300.dp),
      ) {
        items(threadMessages, key = { it.id.ifBlank { it.text + it.createdAt } }) { msg ->
          val isMine = msg.senderId == currentUserId
          Row(
            horizontalArrangement = if (isMine) Arrangement.End else Arrangement.Start,
            modifier = Modifier.fillMaxWidth(),
          ) {
            Surface(
              color = if (isMine) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerLow,
              shape = RoundedCornerShape(16.dp),
              modifier = Modifier.fillMaxWidth(0.84f),
            ) {
              Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)) {
                Text(
                  text = msg.senderName,
                  style = MaterialTheme.typography.labelSmall,
                  fontWeight = FontWeight.Bold,
                  color = if (isMine) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.primary,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                  text = msg.text,
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.onSurface,
                )
                if (isMine) {
                  Spacer(Modifier.height(2.dp))
                  Row(
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth(),
                  ) {
                    Icon(
                      imageVector = Icons.Outlined.DoneAll,
                      contentDescription = if (msg.messageRead) "Read" else "Sent",
                      tint = if (msg.messageRead) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                      modifier = Modifier.size(14.dp),
                    )
                    Spacer(Modifier.width(3.dp))
                    Text(
                      text = if (msg.messageRead) "Seen" else "Sent",
                      style = MaterialTheme.typography.labelSmall,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                  }
                }
              }
            }
          }
        }
      }

      // Quick replies (Taglish)
      Row(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier
          .fillMaxWidth()
          .horizontalScroll(rememberScrollState()),
      ) {
        DirectoryData.quickChatReplies.forEach { reply ->
          AssistChip(
            onClick = { onSendMessage(currentUserName, threadKey, reply, otherParticipantId) },
            label = { Text(reply, style = MaterialTheme.typography.labelSmall) },
          )
        }
      }

      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxWidth(),
      ) {
        OutlinedTextField(
          value = draft,
          onValueChange = { draft = it.take(600) },
          placeholder = { Text("Type a message…") },
          singleLine = true,
          modifier = Modifier
            .weight(1f)
            .testTag("chat_message_input"),
        )
        IconButton(
          onClick = {
            if (draft.isNotBlank()) {
              onSendMessage(currentUserName, threadKey, draft.trim(), otherParticipantId)
              draft = ""
            }
          },
          modifier = Modifier.testTag("chat_send_button"),
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Rounded.Send,
            contentDescription = "Send chat message",
            tint = MaterialTheme.colorScheme.primary,
          )
        }
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MedicalPassportSheet(
  animal: AnimalProfile,
  records: List<MedicalRecord>,
  canAddRecord: Boolean,
  onAddRecord: (
    animalId: String,
    animalName: String,
    type: MedicalRecordType,
    title: String,
    clinic: String,
    dateLabel: String,
    costPhp: Long,
    notes: String,
  ) -> Unit,
  onDismiss: () -> Unit,
) {
  val animalRecords = remember(records, animal.id) {
    records.filter { it.animalId == animal.id }
  }
  var showAddForm by remember { mutableStateOf(false) }
  var selectedType by remember { mutableStateOf(MedicalRecordType.ANTI_RABIES) }
  var title by remember { mutableStateOf("") }
  var clinic by remember { mutableStateOf("QC Veterinary Department") }
  var dateLabel by remember { mutableStateOf("Today") }
  var costInput by remember { mutableStateOf("0") }
  var notes by remember { mutableStateOf("") }

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
  ) {
    Column(
      verticalArrangement = Arrangement.spacedBy(12.dp),
      modifier = Modifier
        .fillMaxWidth()
        .verticalScroll(rememberScrollState())
        .padding(horizontal = 20.dp)
        .padding(bottom = 32.dp),
    ) {
      Row(
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text("${animal.name}'s Medical Passport", style = MaterialTheme.typography.headlineSmall)
          Text(
            "Digital vaccine, deworming & kapon card transferred upon adoption",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        IconButton(onClick = onDismiss) {
          Icon(Icons.Rounded.Close, contentDescription = "Close medical passport")
        }
      }

      if (animalRecords.isEmpty()) {
        EmptyStateCard(
          icon = Icons.Outlined.MedicalServices,
          title = "No vet logs yet",
          subtitle = "Shelters and vets can add anti-rabies, deworming, and kapon records here.",
        )
      } else {
        animalRecords.forEach { rec ->
          Surface(
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            shape = MaterialTheme.shapes.medium,
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
              Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth(),
              ) {
                StatusBadge(
                  label = MedicalRecordType.safeOf(rec.recordType).label,
                  containerColor = MaterialTheme.colorScheme.primaryContainer,
                  contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                )
                Text(
                  text = if (rec.costPhp > 0L) "₱${rec.costPhp}" else "Free / LGU",
                  style = MaterialTheme.typography.labelMedium,
                  fontWeight = FontWeight.Bold,
                  color = MaterialTheme.colorScheme.primary,
                )
              }
              Text(rec.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
              Text(
                "${rec.vetClinic} • ${rec.dateLabel}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
              if (rec.notes.isNotBlank()) {
                Text(rec.notes, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
              }
            }
          }
        }
      }

      if (canAddRecord) {
        if (!showAddForm) {
          Button(
            onClick = { showAddForm = true },
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
              .fillMaxWidth()
              .testTag("open_add_medical_button"),
          ) {
            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text("Log Vet / Vaccine Record")
          }
        } else {
          Surface(
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            shape = MaterialTheme.shapes.medium,
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
              Text("New Passport Entry", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
              Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.horizontalScroll(rememberScrollState()),
              ) {
                MedicalRecordType.entries.forEach { t ->
                  FilterChip(
                    selected = selectedType == t,
                    onClick = { selectedType = t },
                    label = { Text(t.label, style = MaterialTheme.typography.labelSmall) },
                  )
                }
              }
              OutlinedTextField(
                value = title,
                onValueChange = { title = it.take(100) },
                label = { Text("Procedure / Vaccine") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
              )
              OutlinedTextField(
                value = clinic,
                onValueChange = { clinic = it.take(100) },
                label = { Text("Vet Clinic / LGU Office") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
              )
              Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                  value = dateLabel,
                  onValueChange = { dateLabel = it.take(40) },
                  label = { Text("Date") },
                  singleLine = true,
                  modifier = Modifier.weight(1f),
                )
                OutlinedTextField(
                  value = costInput,
                  onValueChange = { costInput = it.filter(Char::isDigit).take(6) },
                  label = { Text("Cost (₱)") },
                  keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                  singleLine = true,
                  modifier = Modifier.weight(1f),
                )
              }
              OutlinedTextField(
                value = notes,
                onValueChange = { notes = it.take(300) },
                label = { Text("Vet notes / next booster") },
                modifier = Modifier.fillMaxWidth(),
              )
              Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TextButton(onClick = { showAddForm = false }) { Text("Cancel") }
                Button(
                  onClick = {
                    onAddRecord(
                      animal.id,
                      animal.name,
                      selectedType,
                      title.trim().ifBlank { selectedType.label },
                      clinic.trim().ifBlank { "Partner Vet Clinic" },
                      dateLabel.trim().ifBlank { "Today" },
                      costInput.toLongOrNull() ?: 0L,
                      notes.trim(),
                    )
                    showAddForm = false
                  },
                  modifier = Modifier.weight(1f).testTag("submit_medical_record_button"),
                ) {
                  Text("Save Record")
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
fun AddLostFoundDialog(
  onDismiss: () -> Unit,
  onSubmit: (
    postType: String,
    species: AnimalSpecies,
    petName: String,
    region: String,
    province: String,
    city: String,
    barangay: String,
    description: String,
    contactHint: String,
  ) -> Unit,
) {
  var postType by remember { mutableStateOf("LOST") }
  var species by remember { mutableStateOf(AnimalSpecies.ASPIN) }
  var petName by remember { mutableStateOf("") }
  var region by remember { mutableStateOf(DirectoryData.phRegions.first()) }
  var province by remember { mutableStateOf("Metro Manila") }
  var city by remember { mutableStateOf("Quezon City") }
  var barangay by remember { mutableStateOf("") }
  var description by remember { mutableStateOf("") }
  var contactHint by remember { mutableStateOf("Message via SagipPaws Chat") }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text("Post Lost or Found Pet") },
    text = {
      Column(
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.verticalScroll(rememberScrollState()),
      ) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          listOf("LOST", "FOUND").forEach { type ->
            FilterChip(
              selected = postType == type,
              onClick = { postType = type },
              label = { Text(type) },
            )
          }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          AnimalSpecies.entries.forEach { sp ->
            FilterChip(
              selected = species == sp,
              onClick = { species = sp },
              label = { Text(sp.label) },
            )
          }
        }
        OutlinedTextField(
          value = petName,
          onValueChange = { petName = it.take(60) },
          label = { Text("Pet name / description") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("lf_name_input"),
        )
        OutlinedTextField(
          value = barangay,
          onValueChange = { barangay = it.take(100) },
          label = { Text("Barangay last seen") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
          OutlinedTextField(
            value = city,
            onValueChange = { city = it.take(100) },
            label = { Text("City") },
            singleLine = true,
            modifier = Modifier.weight(1f),
          )
          OutlinedTextField(
            value = province,
            onValueChange = { province = it.take(80) },
            label = { Text("Province") },
            singleLine = true,
            modifier = Modifier.weight(1f),
          )
        }
        OutlinedTextField(
          value = description,
          onValueChange = { description = it.take(400) },
          label = { Text("Collar, color, markings") },
          minLines = 2,
          modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
          value = contactHint,
          onValueChange = { contactHint = it.take(120) },
          label = { Text("Safe contact instruction") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )
      }
    },
    confirmButton = {
      Button(
        onClick = {
          onSubmit(
            postType,
            species,
            petName.trim().ifBlank { "Unnamed $postType Pet" },
            region,
            province.trim(),
            city.trim().ifBlank { "Quezon City" },
            barangay.trim().ifBlank { "Brgy. Poblacion" },
            description.trim().ifBlank { "Please reach out if spotted nearby." },
            contactHint.trim().ifBlank { "Message via SagipPaws Chat" },
          )
        },
        modifier = Modifier.testTag("submit_lf_button"),
      ) {
        Text("Publish Post")
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) { Text("Cancel") }
    },
  )
}
