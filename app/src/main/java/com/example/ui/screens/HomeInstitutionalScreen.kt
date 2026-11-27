package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import android.speech.tts.TextToSpeech
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Handshake
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.EnquiryRecord
import com.example.data.model.SiteAnnouncement
import com.example.data.model.UiState
import com.example.localization.AppLanguage
import com.example.localization.InstitutionalContent
import com.example.localization.InstitutionalPage
import com.example.localization.PihuConstants
import com.example.localization.t
import com.example.ui.components.ConceptStageBanner
import com.example.ui.components.SectionHeader
import com.example.ui.components.TricolorAccentBar
import com.example.ui.viewmodel.PihuViewModel
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HomeInstitutionalScreen(
    viewModel: PihuViewModel,
    lang: AppLanguage,
    announcementsState: UiState<List<SiteAnnouncement>>,
    onNavigateTab: (String) -> Unit
) {
    val context = LocalContext.current
    var selectedPage by remember { mutableStateOf<InstitutionalPage?>(null) }
    var selectedGroup by remember { mutableStateOf("ALL") }
    var selectedBlock by remember { mutableStateOf("Barhi") }
    var showEnquiryDialog by remember { mutableStateOf(false) }

    // On-device TextToSpeech for rural accessibility read-aloud
    var isSpeaking by remember { mutableStateOf(false) }
    val tts = remember {
        var engine: TextToSpeech? = null
        engine = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                engine?.language = Locale.US
            }
        }
        engine
    }
    DisposableEffect(Unit) {
        onDispose {
            tts.stop()
            tts.shutdown()
        }
    }

    if (selectedPage != null) {
        BackHandler {
            tts.stop()
            isSpeaking = false
            selectedPage = null
        }
        InstitutionalPageDetailView(
            page = selectedPage!!,
            lang = lang,
            isSpeaking = isSpeaking,
            onToggleSpeak = { textToRead ->
                if (isSpeaking) {
                    tts.stop()
                    isSpeaking = false
                } else {
                    tts.language = if (lang == AppLanguage.HI) Locale("hi", "IN") else Locale.US
                    tts.speak(textToRead, TextToSpeech.QUEUE_FLUSH, null, "pihu_page")
                    isSpeaking = true
                }
            },
            onBack = {
                tts.stop()
                isSpeaking = false
                selectedPage = null
            },
            onOpenEnquiry = { showEnquiryDialog = true }
        )
    } else {
        val groups = remember(lang) {
            listOf("ALL" to lang.t("All Pages (19)", "सभी पृष्ठ (19)")) +
                InstitutionalContent.pages.map {
                    it.groupEn to lang.t(it.groupEn, it.groupHi)
                }.distinctBy { it.first }
        }
        val filteredPages = remember(selectedGroup) {
            if (selectedGroup == "ALL") InstitutionalContent.pages
            else InstitutionalContent.pages.filter { it.groupEn == selectedGroup }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // 1. Official PIHU Hero Banner
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        TricolorAccentBar(Modifier.clip(RoundedCornerShape(4.dp)))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.pihu_logo),
                                contentDescription = "PIHU Official Logo",
                                contentScale = ContentScale.Fit,
                                modifier = Modifier
                                    .size(72.dp)
                                    .clip(RoundedCornerShape(14.dp))
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "PIHU – PAN INDIA HELPING UNIT",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = lang.t(PihuConstants.TAGLINE_EN, PihuConstants.TAGLINE_HI),
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                            }
                        }

                        Text(
                            text = lang.t(
                                "Proposed integrated rural development ecosystem initiating in Hazaribagh district, Jharkhand — connecting rural households, women SHGs, Village Mother Groups, farmers, artisans, and partners.",
                                "हजारीबाग जिला, झारखंड से प्रारंभ होने वाला प्रस्तावित एकीकृत ग्रामीण विकास मंच — जो ग्रामीण परिवारों, महिला SHG, ग्राम मातृ समूहों, किसानों, कारीगरों और सहयोगियों को जोड़ता है।"
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = { onNavigateTab("member") },
                                modifier = Modifier.testTag("home_enrol_cta")
                            ) {
                                Icon(Icons.Default.Badge, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(lang.t("Enrol Member", "सदस्य बनें"))
                            }
                            OutlinedButton(
                                onClick = { onNavigateTab("market") },
                                modifier = Modifier.testTag("home_market_cta")
                            ) {
                                Icon(Icons.Default.Storefront, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(lang.t("Village Market", "ग्राम बाज़ार"))
                            }
                            OutlinedButton(
                                onClick = { showEnquiryDialog = true },
                                modifier = Modifier.testTag("home_partner_cta")
                            ) {
                                Icon(Icons.Default.Handshake, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(lang.t("Partner / Contact", "साझेदारी / संपर्क"))
                            }
                        }
                    }
                }
            }

            // 2. Legal & Institutional Concept-Stage Transparency Banner
            item {
                ConceptStageBanner(lang = lang)
            }

            // 3. Live Admin Announcements (CMS)
            if (announcementsState is UiState.Success && announcementsState.data.isNotEmpty()) {
                item {
                    SectionHeader(
                        title = lang.t("Institutional Updates", "संस्थागत सूचनाएँ"),
                        subtitle = lang.t("Managed via PIHU Admin CMS", "प्रशासक CMS द्वारा प्रकाशित")
                    )
                }
                items(announcementsState.data.take(3), key = { it.id }) { ann ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Icon(Icons.Default.Campaign, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                            Column {
                                Text(
                                    text = lang.t(ann.titleEn, ann.titleHi),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = lang.t(ann.bodyEn, ann.bodyHi),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            // 4. Hazaribagh District Focus & Cluster Map Launcher
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Icon(Icons.Default.LocationOn, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                Text(
                                    text = lang.t("Hazaribagh Pilot Blocks (16)", "हजारीबाग पायलट प्रखंड (16)"),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            TextButton(onClick = {
                                val geo = Uri.parse("geo:23.9925,85.3637?q=$selectedBlock,+Hazaribagh,+Jharkhand")
                                context.startActivity(Intent(Intent.ACTION_VIEW, geo))
                            }) {
                                Text(lang.t("Open Map", "मानचित्र खोलें"))
                            }
                        }
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(PihuConstants.HAZARIBAGH_BLOCKS) { blk ->
                                FilterChip(
                                    selected = selectedBlock == blk,
                                    onClick = { selectedBlock = blk },
                                    label = { Text(blk) }
                                )
                            }
                        }
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            AssistChip(
                                onClick = { onNavigateTab("vmg") },
                                label = { Text(lang.t("Explore VMGs in $selectedBlock", "$selectedBlock में VMG देखें")) },
                                leadingIcon = { Icon(Icons.Default.Groups, contentDescription = null, Modifier.size(16.dp)) }
                            )
                        }
                    }
                }
            }

            // 5. Public Website — All 19 Institutional Pages
            item {
                SectionHeader(
                    title = lang.t("Public Institutional Portal (19 Pages)", "सार्वजनिक संस्थागत पोर्टल (19 पृष्ठ)"),
                    subtitle = lang.t("Tap any page to read full bilingual profile or listen aloud", "पूरा विवरण पढ़ने या सुनने के लिए किसी भी पृष्ठ को चुनें")
                )
            }

            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(groups) { (key, label) ->
                        FilterChip(
                            selected = selectedGroup == key,
                            onClick = { selectedGroup = key },
                            label = { Text(label) }
                        )
                    }
                }
            }

            items(filteredPages, key = { it.id }) { page ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { selectedPage = page }
                        .testTag("institutional_page_${page.id}")
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = lang.t(page.groupEn, page.groupHi).uppercase(),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.secondary,
                                fontWeight = FontWeight.Bold
                            )
                            Surface(
                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
                                shape = RoundedCornerShape(999.dp)
                            ) {
                                Text(
                                    text = lang.t(page.statusBadgeEn, page.statusBadgeHi),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Text(
                            text = lang.t(page.titleEn, page.titleHi),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = lang.t(page.summaryEn, page.summaryHi),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }

    if (showEnquiryDialog) {
        QuickEnquiryDialog(
            lang = lang,
            defaultName = viewModel.currentUserName,
            defaultEmail = viewModel.currentUserEmail,
            onDismiss = { showEnquiryDialog = false },
            onSubmit = { enquiry ->
                viewModel.submitEnquiry(enquiry) {
                    showEnquiryDialog = false
                }
            }
        )
    }
}

@Composable
private fun InstitutionalPageDetailView(
    page: InstitutionalPage,
    lang: AppLanguage,
    isSpeaking: Boolean,
    onToggleSpeak: (String) -> Unit,
    onBack: () -> Unit,
    onOpenEnquiry: () -> Unit
) {
    val fullSpeechText = buildString {
        append(lang.t(page.titleEn, page.titleHi)).append(". ")
        append(lang.t(page.summaryEn, page.summaryHi)).append(". ")
        lang.t(page.pointsEn.joinToString(". "), page.pointsHi.joinToString(". "))
            .let { append(it) }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(onClick = onBack, modifier = Modifier.testTag("institutional_detail_back")) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                Spacer(Modifier.width(6.dp))
                Text(lang.t("All Pages", "सभी पृष्ठ"))
            }
            OutlinedButton(
                onClick = { onToggleSpeak(fullSpeechText) },
                modifier = Modifier.testTag("institutional_tts_button")
            ) {
                Icon(
                    if (isSpeaking) Icons.Default.Stop else Icons.AutoMirrored.Filled.VolumeUp,
                    contentDescription = "Listen"
                )
                Spacer(Modifier.width(6.dp))
                Text(if (isSpeaking) lang.t("Stop", "रोकें") else lang.t("Listen", "सुनें"))
            }
        }

        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = lang.t(page.groupEn, page.groupHi).uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.secondary,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = lang.t(page.titleEn, page.titleHi),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = lang.t(page.summaryEn, page.summaryHi),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(Modifier.height(4.dp))
                val points = if (lang == AppLanguage.HI) page.pointsHi else page.pointsEn
                points.forEach { pt ->
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.Top) {
                        Text("•", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                        Text(pt, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }

        ConceptStageBanner(lang = lang)

        Button(
            onClick = onOpenEnquiry,
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(Icons.Default.Send, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text(lang.t("Send Enquiry / Collaboration Interest", "पूछताछ / सहयोग प्रस्ताव भेजें"))
        }
    }
}

@Composable
fun QuickEnquiryDialog(
    lang: AppLanguage,
    defaultName: String,
    defaultEmail: String,
    defaultType: String = "CSR_PARTNERSHIP",
    defaultSubject: String = "",
    productId: String? = null,
    onDismiss: () -> Unit,
    onSubmit: (EnquiryRecord) -> Unit
) {
    var senderName by remember { mutableStateOf(defaultName) }
    var senderPhone by remember { mutableStateOf("") }
    var senderEmail by remember { mutableStateOf(defaultEmail) }
    var enquiryType by remember { mutableStateOf(defaultType) }
    var subject by remember { mutableStateOf(defaultSubject) }
    var message by remember { mutableStateOf("") }
    var validationError by remember { mutableStateOf<String?>(null) }

    androidx.compose.material3.AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(lang.t("Send PIHU Enquiry", "PIHU पूछताछ भेजें")) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("GENERAL", "CSR_PARTNERSHIP", "PRODUCT", "SCHEME_HELP").forEach { type ->
                        FilterChip(
                            selected = enquiryType == type,
                            onClick = { enquiryType = type },
                            label = { Text(type.replace("_", " "), style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                }
                OutlinedTextField(
                    value = senderName,
                    onValueChange = { senderName = it },
                    label = { Text(lang.t("Full Name *", "पूरा नाम *")) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = senderPhone,
                    onValueChange = { senderPhone = it.filter { ch -> ch.isDigit() || ch == '+' }.take(15) },
                    label = { Text(lang.t("Mobile Number *", "मोबाइल नंबर *")) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = senderEmail,
                    onValueChange = { senderEmail = it },
                    label = { Text(lang.t("Email (Optional)", "ईमेल (वैकल्पिक)")) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = subject,
                    onValueChange = { subject = it },
                    label = { Text(lang.t("Subject *", "विषय *")) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = message,
                    onValueChange = { message = it },
                    label = { Text(lang.t("Message *", "संदेश *")) },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
                if (validationError != null) {
                    Text(validationError!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                when {
                    senderName.trim().length < 2 -> validationError = "Enter your name"
                    senderPhone.trim().length < 10 -> validationError = "Enter a 10+ digit mobile number"
                    subject.trim().length < 2 -> validationError = "Enter a subject"
                    message.trim().length < 2 -> validationError = "Enter your message"
                    else -> {
                        onSubmit(
                            EnquiryRecord(
                                senderName = senderName.trim(),
                                senderPhone = senderPhone.trim(),
                                senderEmail = senderEmail.trim().ifBlank { null },
                                enquiryType = enquiryType,
                                subject = subject.trim(),
                                message = message.trim(),
                                productId = productId
                            )
                        )
                    }
                }
            }) {
                Text(lang.t("Submit", "जमा करें"))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(lang.t("Cancel", "रद्द करें"))
            }
        }
    )
}
