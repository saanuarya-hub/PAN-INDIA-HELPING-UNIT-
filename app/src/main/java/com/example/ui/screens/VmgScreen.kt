package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.EventNote
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.UiState
import com.example.data.model.VillageMotherGroup
import com.example.data.model.VmgMeeting
import com.example.localization.AppLanguage
import com.example.localization.PihuConstants
import com.example.localization.t
import com.example.ui.components.PihuStatusChip
import com.example.ui.components.SectionHeader
import com.example.ui.viewmodel.PihuViewModel
import com.example.util.CardAndExportManager

@Composable
fun VmgScreen(
    viewModel: PihuViewModel,
    lang: AppLanguage,
    vmgsState: UiState<List<VillageMotherGroup>>,
    selectedVmgId: String?,
    meetingsState: UiState<List<VmgMeeting>>
) {
    val context = LocalContext.current
    var showCreateForm by remember { mutableStateOf(false) }
    var blockFilter by remember { mutableStateOf("ALL") }

    val selectedVmg = remember(vmgsState, selectedVmgId) {
        if (vmgsState is UiState.Success && selectedVmgId != null) {
            vmgsState.data.firstOrNull { it.id == selectedVmgId }
        } else null
    }

    when {
        selectedVmg != null -> {
            BackHandler { viewModel.selectVmg(null) }
            VmgDetailScreen(
                vmg = selectedVmg,
                lang = lang,
                meetingsState = meetingsState,
                onBack = { viewModel.selectVmg(null) },
                onLinkMember = { label -> viewModel.addMemberToVmg(selectedVmg, label) },
                onAddMeeting = { meeting -> viewModel.addVmgMeeting(selectedVmg.id, meeting) },
                onExportReport = { meetings ->
                    val rows = CardAndExportManager.buildVmgRows(listOf(selectedVmg)) +
                        listOf(emptyList()) +
                        CardAndExportManager.buildMeetingRows(listOf(selectedVmg), meetings)
                    CardAndExportManager.exportSingleCsv(context, "VMG_${selectedVmg.groupName.take(15)}", rows)
                        .onSuccess { viewModel.showFeedback(lang.t("VMG report ready to share.", "VMG रिपोर्ट निर्यात हेतु तैयार।")) }
                        .onFailure { viewModel.showFeedback(it.localizedMessage ?: "Export failed") }
                }
            )
        }
        showCreateForm -> {
            BackHandler { showCreateForm = false }
            VmgFormationForm(
                lang = lang,
                onCancel = { showCreateForm = false },
                onSubmit = { vmg ->
                    viewModel.createVmg(vmg) { showCreateForm = false }
                }
            )
        }
        else -> {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            SectionHeader(
                                title = lang.t("Village Mother Groups (VMG)", "ग्राम मातृ समूह (VMG) प्रबंधन"),
                                subtitle = lang.t(
                                    "Proposed PIHU community collectives & leadership roles (not government-approved positions).",
                                    "प्रस्तावित PIHU सामुदायिक समूह एवं नेतृत्व भूमिकाएँ (सरकारी पद नहीं)।"
                                )
                            )
                            Button(
                                onClick = { showCreateForm = true },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("open_create_vmg_button")
                            ) {
                                Icon(Icons.Default.Add, contentDescription = null)
                                Spacer(Modifier.width(8.dp))
                                Text(lang.t("Form New Village Mother Group", "नया ग्राम मातृ समूह (VMG) बनाएँ"))
                            }
                        }
                    }
                }

                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        item {
                            FilterChip(
                                selected = blockFilter == "ALL",
                                onClick = { blockFilter = "ALL" },
                                label = { Text(lang.t("All Blocks", "सभी प्रखंड")) }
                            )
                        }
                        items(PihuConstants.HAZARIBAGH_BLOCKS) { blk ->
                            FilterChip(
                                selected = blockFilter == blk,
                                onClick = { blockFilter = blk },
                                label = { Text(blk) }
                            )
                        }
                    }
                }

                when (vmgsState) {
                    is UiState.Loading -> item {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                            CircularProgressIndicator()
                        }
                    }
                    is UiState.Error -> item {
                        Text(vmgsState.message, color = MaterialTheme.colorScheme.error)
                    }
                    is UiState.Success -> {
                        val list = vmgsState.data.filter {
                            blockFilter == "ALL" || it.block.equals(blockFilter, ignoreCase = true)
                        }
                        if (list.isEmpty()) {
                            item {
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(20.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(Icons.Default.Groups, contentDescription = null, modifier = Modifier.size(40.dp), tint = MaterialTheme.colorScheme.secondary)
                                        Text(
                                            lang.t(
                                                "No Village Mother Groups found in this filter. Create a new VMG to record leadership, members, and meeting minutes.",
                                                "इस फ़िल्टर में कोई ग्राम मातृ समूह नहीं मिला। नेतृत्व, सदस्य और बैठक कार्यवृत्त दर्ज करने हेतु नया VMG बनाएँ।"
                                            ),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        } else {
                            items(list, key = { it.id }) { vmg ->
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { viewModel.selectVmg(vmg.id) }
                                        .testTag("vmg_card_${vmg.id}")
                                ) {
                                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = vmg.vmgCode.ifBlank { lang.t("Code Pending", "आईडी लंबित") },
                                                style = MaterialTheme.typography.labelMedium,
                                                color = MaterialTheme.colorScheme.primary,
                                                fontWeight = FontWeight.Bold
                                            )
                                            PihuStatusChip(status = vmg.status)
                                        }
                                        Text(vmg.groupName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                        Text("${vmg.village}, ${vmg.panchayat} • ${vmg.block}, ${vmg.district}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Text(
                                            "${lang.t("President (Proposed)", "अध्यक्ष (प्रस्तावित)")}: ${vmg.presidentName} • ${lang.t("Members", "सदस्य")}: ${vmg.memberCount}",
                                            style = MaterialTheme.typography.bodySmall
                                        )
                                    }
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
private fun VmgDetailScreen(
    vmg: VillageMotherGroup,
    lang: AppLanguage,
    meetingsState: UiState<List<VmgMeeting>>,
    onBack: () -> Unit,
    onLinkMember: (String) -> Unit,
    onAddMeeting: (VmgMeeting) -> Unit,
    onExportReport: (List<VmgMeeting>) -> Unit
) {
    var showAddMember by remember { mutableStateOf(false) }
    var showAddMeeting by remember { mutableStateOf(false) }
    var memberInput by remember { mutableStateOf("") }

    val meetingsList = (meetingsState as? UiState.Success)?.data ?: emptyList()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    Spacer(Modifier.width(4.dp))
                    Text(lang.t("All VMGs", "सभी समूह"))
                }
                OutlinedButton(onClick = { onExportReport(meetingsList) }) {
                    Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(lang.t("Report", "रिपोर्ट"))
                }
            }
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(vmg.vmgCode.ifBlank { "PENDING-ID" }, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                        PihuStatusChip(status = vmg.status)
                    }
                    Text(vmg.groupName, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text("${vmg.village}, ${vmg.panchayat}, ${vmg.block}, ${vmg.district} (${vmg.state})", style = MaterialTheme.typography.bodySmall)
                    Text("${lang.t("Formed", "गठन तिथि")}: ${vmg.formationDate}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    HorizontalDivider(Modifier.padding(vertical = 4.dp))
                    Text(lang.t("Proposed PIHU Leadership Roles (Not Govt Positions):", "प्रस्तावित PIHU नेतृत्व (सरकारी पद नहीं):"), style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                    Text("• ${lang.t("President", "अध्यक्ष")}: ${vmg.presidentName}", style = MaterialTheme.typography.bodySmall)
                    Text("• ${lang.t("Secretary", "सचिव")}: ${vmg.secretaryName}", style = MaterialTheme.typography.bodySmall)
                    Text("• ${lang.t("Treasurer", "कोषाध्यक्ष")}: ${vmg.treasurerName}", style = MaterialTheme.typography.bodySmall)
                    if (!vmg.productionCoordinator.isNullOrBlank()) Text("• ${lang.t("Production Coord.", "उत्पादन समन्वयक")}: ${vmg.productionCoordinator}", style = MaterialTheme.typography.bodySmall)
                    if (!vmg.marketingCoordinator.isNullOrBlank()) Text("• ${lang.t("Marketing Coord.", "विपणन समन्वयक")}: ${vmg.marketingCoordinator}", style = MaterialTheme.typography.bodySmall)
                    if (!vmg.logisticsCoordinator.isNullOrBlank()) Text("• ${lang.t("Logistics Coord.", "लॉजिस्टिक्स समन्वयक")}: ${vmg.logisticsCoordinator}", style = MaterialTheme.typography.bodySmall)
                    HorizontalDivider(Modifier.padding(vertical = 4.dp))
                    Text("${lang.t("Objectives", "उद्देश्य")}: ${vmg.objectives}", style = MaterialTheme.typography.bodySmall)
                    if (vmg.activities.isNotBlank()) Text("${lang.t("Activities", "गतिविधियाँ")}: ${vmg.activities}", style = MaterialTheme.typography.bodySmall)
                }
            }
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("${lang.t("Linked Group Members", "जुड़े सदस्य")} (${vmg.memberCount})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        OutlinedButton(onClick = { showAddMember = true }) {
                            Icon(Icons.Default.PersonAdd, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(lang.t("Link Member", "सदस्य जोड़ें"))
                        }
                    }
                    if (vmg.memberSummary.isEmpty()) {
                        Text(lang.t("No members linked yet.", "अभी कोई सदस्य जुड़ा नहीं है।"), style = MaterialTheme.typography.bodySmall)
                    } else {
                        vmg.memberSummary.forEach { m ->
                            Text("• $m", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }

        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                SectionHeader(title = lang.t("Meetings & Resolutions", "बैठकें एवं प्रस्ताव"))
                Button(onClick = { showAddMeeting = true }) {
                    Icon(Icons.Default.EventNote, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(lang.t("Log Meeting", "बैठक दर्ज करें"))
                }
            }
        }

        if (meetingsList.isEmpty()) {
            item {
                Text(lang.t("No meetings recorded yet.", "अभी कोई बैठक दर्ज नहीं है।"), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        } else {
            items(meetingsList, key = { it.id }) { m ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(m.meetingDate, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                            Text("${lang.t("Attendees", "उपस्थिति")}: ${m.attendeeCount}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                        }
                        Text(m.agenda, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text("${lang.t("Minutes", "कार्यवृत्त")}: ${m.minutes}", style = MaterialTheme.typography.bodySmall)
                        if (m.resolutions.isNotBlank()) {
                            Text("${lang.t("Resolutions", "प्रस्ताव")}: ${m.resolutions}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }
    }

    if (showAddMember) {
        AlertDialog(
            onDismissRequest = { showAddMember = false },
            title = { Text(lang.t("Link PIHU Member to VMG", "सदस्य को समूह से जोड़ें")) },
            text = {
                OutlinedTextField(
                    value = memberInput,
                    onValueChange = { memberInput = it },
                    label = { Text(lang.t("Member Name / PIHU Member ID", "सदस्य का नाम / PIHU आईडी")) },
                    placeholder = { Text("Sunita Devi (PIHU-HZB-2026-0001)") },
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(onClick = {
                    if (memberInput.isNotBlank()) {
                        onLinkMember(memberInput)
                        memberInput = ""
                        showAddMember = false
                    }
                }) { Text(lang.t("Add", "जोड़ें")) }
            },
            dismissButton = {
                TextButton(onClick = { showAddMember = false }) { Text(lang.t("Cancel", "रद्द करें")) }
            }
        )
    }

    if (showAddMeeting) {
        AddMeetingDialog(
            lang = lang,
            onDismiss = { showAddMeeting = false },
            onSave = { m ->
                onAddMeeting(m)
                showAddMeeting = false
            }
        )
    }
}

@Composable
private fun AddMeetingDialog(
    lang: AppLanguage,
    onDismiss: () -> Unit,
    onSave: (VmgMeeting) -> Unit
) {
    var meetingDate by remember { mutableStateOf("2026-11-26") }
    var agenda by remember { mutableStateOf("") }
    var attendeeCount by remember { mutableStateOf("10") }
    var attendeesNote by remember { mutableStateOf("") }
    var minutes by remember { mutableStateOf("") }
    var resolutions by remember { mutableStateOf("") }
    var err by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(lang.t("Record VMG Meeting", "VMG बैठक दर्ज करें")) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = meetingDate, onValueChange = { meetingDate = it }, label = { Text(lang.t("Meeting Date *", "बैठक तिथि *")) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = agenda, onValueChange = { agenda = it }, label = { Text(lang.t("Agenda *", "एजेंडा *")) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = attendeeCount, onValueChange = { attendeeCount = it.filter { c -> c.isDigit() } }, label = { Text(lang.t("Attendance Count *", "उपस्थिति संख्या *")) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = attendeesNote, onValueChange = { attendeesNote = it }, label = { Text(lang.t("Attendees Names / Note", "उपस्थित सदस्य विवरण")) }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = minutes, onValueChange = { minutes = it }, label = { Text(lang.t("Meeting Minutes *", "बैठक कार्यवृत्त *")) }, minLines = 2, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = resolutions, onValueChange = { resolutions = it }, label = { Text(lang.t("Resolutions", "पारित प्रस्ताव")) }, minLines = 2, modifier = Modifier.fillMaxWidth())
                if (err != null) Text(err!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }
        },
        confirmButton = {
            Button(onClick = {
                val count = attendeeCount.toLongOrNull() ?: -1L
                when {
                    meetingDate.trim().length < 4 -> err = "Enter meeting date"
                    agenda.trim().length < 2 -> err = "Enter agenda"
                    count < 0L -> err = "Enter valid attendee count"
                    minutes.trim().length < 2 -> err = "Enter meeting minutes"
                    else -> onSave(
                        VmgMeeting(
                            meetingDate = meetingDate.trim(),
                            agenda = agenda.trim(),
                            attendeeCount = count,
                            attendeesNote = attendeesNote.trim(),
                            minutes = minutes.trim(),
                            resolutions = resolutions.trim()
                        )
                    )
                }
            }) { Text(lang.t("Save", "सहेजें")) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(lang.t("Cancel", "रद्द करें")) } }
    )
}

@Composable
private fun VmgFormationForm(
    lang: AppLanguage,
    onCancel: () -> Unit,
    onSubmit: (VillageMotherGroup) -> Unit
) {
    var groupName by remember { mutableStateOf("") }
    var formationDate by remember { mutableStateOf("2026-11-26") }
    var state by remember { mutableStateOf("Jharkhand") }
    var district by remember { mutableStateOf("Hazaribagh") }
    var block by remember { mutableStateOf("Barhi") }
    var panchayat by remember { mutableStateOf("") }
    var village by remember { mutableStateOf("") }
    var objectives by remember { mutableStateOf("") }
    var activities by remember { mutableStateOf("") }
    var president by remember { mutableStateOf("") }
    var secretary by remember { mutableStateOf("") }
    var treasurer by remember { mutableStateOf("") }
    var productionCoord by remember { mutableStateOf("") }
    var marketingCoord by remember { mutableStateOf("") }
    var logisticsCoord by remember { mutableStateOf("") }
    var initialMembers by remember { mutableStateOf("") }
    var err by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = onCancel) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                Spacer(Modifier.width(4.dp))
                Text(lang.t("Back", "वापस"))
            }
            Text(lang.t("Form Village Mother Group", "नया ग्राम मातृ समूह बनाएँ"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }

        Surface(color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f), shape = MaterialTheme.shapes.small) {
            Text(
                lang.t(
                    "Note: Leadership roles below are proposed PIHU community coordination roles and are not government-approved positions.",
                    "सूचना: नीचे दिए गए नेतृत्व पद केवल PIHU की प्रस्तावित सामुदायिक भूमिकाएँ हैं, सरकारी पद नहीं।"
                ),
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(10.dp)
            )
        }

        OutlinedTextField(value = groupName, onValueChange = { groupName = it }, label = { Text(lang.t("Group Name *", "समूह का नाम *")) }, singleLine = true, modifier = Modifier.fillMaxWidth().testTag("vmg_group_name_input"))
        OutlinedTextField(value = formationDate, onValueChange = { formationDate = it }, label = { Text(lang.t("Formation Date (YYYY-MM-DD) *", "गठन तिथि *")) }, singleLine = true, modifier = Modifier.fillMaxWidth())
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(value = state, onValueChange = { state = it }, label = { Text(lang.t("State *", "राज्य *")) }, singleLine = true, modifier = Modifier.weight(1f))
            OutlinedTextField(value = district, onValueChange = { district = it }, label = { Text(lang.t("District *", "जिला *")) }, singleLine = true, modifier = Modifier.weight(1f))
        }
        OutlinedTextField(value = block, onValueChange = { block = it }, label = { Text(lang.t("Block *", "प्रखंड *")) }, singleLine = true, modifier = Modifier.fillMaxWidth())
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(value = panchayat, onValueChange = { panchayat = it }, label = { Text(lang.t("Gram Panchayat *", "पंचायत *")) }, singleLine = true, modifier = Modifier.weight(1f))
            OutlinedTextField(value = village, onValueChange = { village = it }, label = { Text(lang.t("Village *", "गाँव *")) }, singleLine = true, modifier = Modifier.weight(1f))
        }
        OutlinedTextField(value = objectives, onValueChange = { objectives = it }, label = { Text(lang.t("Group Objectives *", "समूह के उद्देश्य *")) }, minLines = 2, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = activities, onValueChange = { activities = it }, label = { Text(lang.t("Proposed Activities", "प्रस्तावित गतिविधियाँ")) }, minLines = 2, modifier = Modifier.fillMaxWidth())

        Text(lang.t("Proposed PIHU Leadership Roles", "प्रस्तावित PIHU नेतृत्व भूमिकाएँ"), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
        OutlinedTextField(value = president, onValueChange = { president = it }, label = { Text(lang.t("President (Proposed) *", "अध्यक्ष (प्रस्तावित) *")) }, singleLine = true, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = secretary, onValueChange = { secretary = it }, label = { Text(lang.t("Secretary (Proposed) *", "सचिव (प्रस्तावित) *")) }, singleLine = true, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = treasurer, onValueChange = { treasurer = it }, label = { Text(lang.t("Treasurer (Proposed) *", "कोषाध्यक्ष (प्रस्तावित) *")) }, singleLine = true, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = productionCoord, onValueChange = { productionCoord = it }, label = { Text(lang.t("Production Coordinator", "उत्पादन समन्वयक")) }, singleLine = true, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = marketingCoord, onValueChange = { marketingCoord = it }, label = { Text(lang.t("Marketing Coordinator", "विपणन समन्वयक")) }, singleLine = true, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = logisticsCoord, onValueChange = { logisticsCoord = it }, label = { Text(lang.t("Logistics Coordinator", "लॉजिस्टिक्स समन्वयक")) }, singleLine = true, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = initialMembers, onValueChange = { initialMembers = it }, label = { Text(lang.t("Initial Members (comma-separated)", "प्रारंभिक सदस्य (कॉमा से अलग)")) }, modifier = Modifier.fillMaxWidth())

        if (err != null) Text(err!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)

        Button(
            onClick = {
                val membersList = initialMembers.split(",").map { it.trim() }.filter { it.isNotBlank() }.take(50)
                when {
                    groupName.trim().length < 2 -> err = "Enter group name"
                    panchayat.trim().length < 2 || village.trim().length < 2 -> err = "Enter Panchayat and Village"
                    objectives.trim().length < 2 -> err = "Enter group objectives"
                    president.trim().length < 2 || secretary.trim().length < 2 || treasurer.trim().length < 2 ->
                        err = "Enter President, Secretary, and Treasurer names"
                    else -> onSubmit(
                        VillageMotherGroup(
                            groupName = groupName.trim(),
                            formationDate = formationDate.trim(),
                            state = state.trim(),
                            district = district.trim(),
                            block = block.trim(),
                            panchayat = panchayat.trim(),
                            village = village.trim(),
                            objectives = objectives.trim(),
                            activities = activities.trim(),
                            presidentName = president.trim(),
                            secretaryName = secretary.trim(),
                            treasurerName = treasurer.trim(),
                            productionCoordinator = productionCoord.trim().ifBlank { null },
                            marketingCoordinator = marketingCoord.trim().ifBlank { null },
                            logisticsCoordinator = logisticsCoord.trim().ifBlank { null },
                            memberCount = membersList.size.toLong().coerceAtLeast(3L),
                            memberSummary = membersList
                        )
                    )
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .testTag("submit_vmg_button")
        ) {
            Text(lang.t("Submit VMG Application", "VMG आवेदन जमा करें"))
        }
        Spacer(Modifier.height(24.dp))
    }
}
