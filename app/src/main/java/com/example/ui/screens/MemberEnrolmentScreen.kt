package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.MemberRegistration
import com.example.data.model.UiState
import com.example.localization.AppLanguage
import com.example.localization.PihuConstants
import com.example.localization.t
import com.example.ui.components.PihuStatusChip
import com.example.ui.components.PrivacyAndTermsDialog
import com.example.ui.components.SectionHeader
import com.example.ui.components.TricolorAccentBar
import com.example.ui.viewmodel.PihuViewModel
import com.example.util.CardAndExportManager
import com.example.util.QrCodeGenerator

@Composable
fun MemberEnrolmentScreen(
    viewModel: PihuViewModel,
    lang: AppLanguage,
    myRegistrationsState: UiState<List<MemberRegistration>>
) {
    val context = LocalContext.current
    var showForm by remember { mutableStateOf(false) }

    if (showForm) {
        BackHandler { showForm = false }
        MemberRegistrationForm(
            lang = lang,
            defaultName = viewModel.currentUserName,
            defaultEmail = viewModel.currentUserEmail,
            onCancel = { showForm = false },
            onSubmit = { reg ->
                viewModel.submitMemberRegistration(reg) {
                    showForm = false
                }
            }
        )
    } else {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        SectionHeader(
                            title = lang.t("PIHU Member Enrolment & Digital ID", "PIHU सदस्य पंजीकरण एवं डिजिटल आईडी"),
                            subtitle = lang.t(
                                "Community initiative enrolment (pre-registration stage; not legal NGO membership).",
                                "सामुदायिक पहल पंजीकरण (अवधारणा चरण; कानूनी NGO सदस्यता नहीं)।"
                            )
                        )
                        Button(
                            onClick = { showForm = true },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("open_member_registration_button")
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text(lang.t("New Member Registration Form", "नया सदस्य पंजीकरण फॉर्म भरें"))
                        }
                    }
                }
            }

            when (myRegistrationsState) {
                is UiState.Loading -> item {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                        CircularProgressIndicator()
                    }
                }
                is UiState.Error -> item {
                    Text(myRegistrationsState.message, color = MaterialTheme.colorScheme.error)
                }
                is UiState.Success -> {
                    val regs = myRegistrationsState.data
                    if (regs.isEmpty()) {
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
                                    Icon(Icons.Default.Badge, contentDescription = null, modifier = Modifier.size(40.dp), tint = MaterialTheme.colorScheme.primary)
                                    Text(
                                        lang.t(
                                            "No member application submitted yet. Tap above to enrol and receive your PIHU Digital Member ID after administrator verification.",
                                            "अभी कोई सदस्य आवेदन जमा नहीं है। ऊपर दिए बटन से पंजीकरण करें और प्रशासक सत्यापन के बाद अपना डिजिटल आईडी कार्ड प्राप्त करें।"
                                        ),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    } else {
                        items(regs, key = { it.id }) { reg ->
                            MemberCardAndStatus(
                                reg = reg,
                                lang = lang,
                                onDownloadCard = {
                                    CardAndExportManager.exportAndShareMemberIdCard(context, reg)
                                        .onSuccess {
                                            viewModel.showFeedback(lang.t("Digital ID Card ready to save/share.", "डिजिटल आईडी कार्ड डाउनलोड/साझा करने हेतु तैयार।"))
                                        }
                                        .onFailure {
                                            viewModel.showFeedback(it.localizedMessage ?: "Export failed")
                                        }
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MemberCardAndStatus(
    reg: MemberRegistration,
    lang: AppLanguage,
    onDownloadCard: () -> Unit
) {
    val idLabel = reg.memberId.ifBlank { lang.t("Pending Admin ID", "प्रशासक स्वीकृति लंबित") }
    val qrBitmap = remember(reg.id, reg.memberId, reg.status, reg.fullName) {
        val qrPayload = "PIHU|ID:${reg.memberId.ifBlank { reg.id }}|NAME:${reg.fullName}|VILLAGE:${reg.village}|DISTRICT:${reg.district}|STATUS:${reg.status}"
        QrCodeGenerator.generateQrBitmap(qrPayload, 220)
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.4f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            TricolorAccentBar(Modifier.clip(RoundedCornerShape(4.dp)))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Image(
                        painter = painterResource(id = R.drawable.pihu_logo),
                        contentDescription = "PIHU Logo",
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(8.dp))
                    )
                    Column {
                        Text("PIHU DIGITAL MEMBER CARD", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        Text(idLabel, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.secondary)
                    }
                }
                PihuStatusChip(status = reg.status)
            }

            HorizontalDivider()

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(reg.fullName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text("${lang.t("Guardian", "पिता/पति")}: ${reg.guardianName}", style = MaterialTheme.typography.bodySmall)
                    Text("${lang.t("Category", "श्रेणी")}: ${reg.membershipCategory}", style = MaterialTheme.typography.bodySmall)
                    if (!reg.shgName.isNullOrBlank()) {
                        Text("SHG: ${reg.shgName}", style = MaterialTheme.typography.bodySmall)
                    }
                    Text("${reg.village}, ${reg.panchayat}, ${reg.block}", style = MaterialTheme.typography.bodySmall)
                    Text("${reg.district}, ${reg.state} - ${reg.pinCode}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Spacer(Modifier.width(10.dp))
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    if (!reg.photoUri.isNullOrBlank()) {
                        AsyncImage(
                            model = Uri.parse(reg.photoUri),
                            contentDescription = "Member Photo",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(56.dp)
                                .clip(RoundedCornerShape(8.dp))
                        )
                        Spacer(Modifier.height(6.dp))
                    }
                    Image(
                        bitmap = qrBitmap.asImageBitmap(),
                        contentDescription = "Member QR Code",
                        modifier = Modifier.size(84.dp)
                    )
                }
            }

            if (reg.status == "APPROVED") {
                Button(
                    onClick = onDownloadCard,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("download_member_id_card_button")
                ) {
                    Icon(Icons.Default.Download, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(lang.t("Download / Share Printable ID Card", "प्रिंट करने योग्य आईडी कार्ड डाउनलोड करें"))
                }
            } else {
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f),
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = lang.t(
                            "Verification Status: ${reg.status}. Once an authorised administrator approves your record, your unique PIHU Member ID and downloadable card will unlock.",
                            "सत्यापन स्थिति: ${reg.status}। अधिकृत प्रशासक द्वारा स्वीकृति के बाद आपका विशिष्ट PIHU सदस्य आईडी कार्ड डाउनलोड के लिए सक्रिय होगा।"
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }

            if (!reg.approvalNote.isNullOrBlank()) {
                Text("${lang.t("Admin Note", "प्रशासक टिप्पणी")}: ${reg.approvalNote}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
            }

            if (reg.approvalHistory.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(lang.t("Approval History:", "अनुमोदन इतिहास:"), style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                    reg.approvalHistory.forEach { h ->
                        Text("• $h", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MemberRegistrationForm(
    lang: AppLanguage,
    defaultName: String,
    defaultEmail: String,
    onCancel: () -> Unit,
    onSubmit: (MemberRegistration) -> Unit
) {
    var fullName by remember { mutableStateOf(defaultName) }
    var guardianName by remember { mutableStateOf("") }
    var gender by remember { mutableStateOf("Female") }
    var dob by remember { mutableStateOf("") }
    var mobile by remember { mutableStateOf("") }
    var email by remember { mutableStateOf(defaultEmail) }
    var aadhaarConsent by remember { mutableStateOf(false) }
    var aadhaarLast4 by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var state by remember { mutableStateOf("Jharkhand") }
    var district by remember { mutableStateOf("Hazaribagh") }
    var block by remember { mutableStateOf("Barhi") }
    var panchayat by remember { mutableStateOf("") }
    var village by remember { mutableStateOf("") }
    var pinCode by remember { mutableStateOf("825405") }
    var occupation by remember { mutableStateOf("") }
    var shgName by remember { mutableStateOf("") }
    var category by remember { mutableStateOf(PihuConstants.MEMBERSHIP_CATEGORIES.first().first) }
    var skills by remember { mutableStateOf("") }
    var bankConsent by remember { mutableStateOf(false) }
    var bankAccountMasked by remember { mutableStateOf("") }
    var ifscCode by remember { mutableStateOf("") }
    var photoUri by remember { mutableStateOf<String?>(null) }
    var consentAccepted by remember { mutableStateOf(false) }
    var showPrivacy by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            photoUri = uri.toString()
        }
    }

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
            Text(
                lang.t("Digital Member Enrolment", "डिजिटल सदस्य पंजीकरण"),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }

        OutlinedTextField(value = fullName, onValueChange = { fullName = it }, label = { Text(lang.t("Full Name *", "पूरा नाम *")) }, singleLine = true, modifier = Modifier.fillMaxWidth().testTag("member_full_name_input"))
        OutlinedTextField(value = guardianName, onValueChange = { guardianName = it }, label = { Text(lang.t("Father's / Husband's Name *", "पिता / पति का नाम *")) }, singleLine = true, modifier = Modifier.fillMaxWidth())

        Text(lang.t("Gender *", "लिंग *"), style = MaterialTheme.typography.labelMedium)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("Female" to "महिला", "Male" to "पुरुष", "Other" to "अन्य").forEach { (en, hi) ->
                FilterChip(selected = gender == en, onClick = { gender = en }, label = { Text(lang.t(en, hi)) })
            }
        }

        OutlinedTextField(value = dob, onValueChange = { dob = it }, label = { Text(lang.t("Date of Birth (YYYY-MM-DD) *", "जन्म तिथि (YYYY-MM-DD) *")) }, placeholder = { Text("1992-05-15") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = mobile, onValueChange = { mobile = it.filter { c -> c.isDigit() }.take(10) }, label = { Text(lang.t("Mobile Number (10 digits) *", "मोबाइल नंबर (10 अंक) *")) }, singleLine = true, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text(lang.t("Email (Optional)", "ईमेल (वैकल्पिक)")) }, singleLine = true, modifier = Modifier.fillMaxWidth())

        // Optional Aadhaar safeguard
        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)) {
            Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(lang.t("Optional Aadhaar Consent (Not Compulsory)", "वैकल्पिक आधार सहमति (अनिवार्य नहीं)"), style = MaterialTheme.typography.labelMedium, modifier = Modifier.weight(1f))
                    Switch(checked = aadhaarConsent, onCheckedChange = { aadhaarConsent = it })
                }
                if (aadhaarConsent) {
                    OutlinedTextField(
                        value = aadhaarLast4,
                        onValueChange = { aadhaarLast4 = it.filter { c -> c.isDigit() }.take(4) },
                        label = { Text(lang.t("Last 4 Digits Only (Safeguard)", "केवल अंतिम 4 अंक (सुरक्षा हेतु)")) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        OutlinedTextField(value = address, onValueChange = { address = it }, label = { Text(lang.t("Full Address *", "पूरा पता *")) }, modifier = Modifier.fillMaxWidth())
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(value = state, onValueChange = { state = it }, label = { Text(lang.t("State *", "राज्य *")) }, singleLine = true, modifier = Modifier.weight(1f))
            OutlinedTextField(value = district, onValueChange = { district = it }, label = { Text(lang.t("District *", "जिला *")) }, singleLine = true, modifier = Modifier.weight(1f))
        }
        OutlinedTextField(value = block, onValueChange = { block = it }, label = { Text(lang.t("Block *", "प्रखंड *")) }, singleLine = true, modifier = Modifier.fillMaxWidth())
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(value = panchayat, onValueChange = { panchayat = it }, label = { Text(lang.t("Gram Panchayat *", "ग्राम पंचायत *")) }, singleLine = true, modifier = Modifier.weight(1f))
            OutlinedTextField(value = village, onValueChange = { village = it }, label = { Text(lang.t("Village *", "गाँव *")) }, singleLine = true, modifier = Modifier.weight(1f))
        }
        OutlinedTextField(value = pinCode, onValueChange = { pinCode = it.filter { c -> c.isDigit() }.take(6) }, label = { Text(lang.t("PIN Code *", "पिन कोड *")) }, singleLine = true, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = occupation, onValueChange = { occupation = it }, label = { Text(lang.t("Occupation *", "व्यवसाय / आजीविका *")) }, singleLine = true, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = shgName, onValueChange = { shgName = it }, label = { Text(lang.t("SHG Name (If applicable)", "SHG समूह का नाम (यदि लागू हो)")) }, singleLine = true, modifier = Modifier.fillMaxWidth())

        Text(lang.t("Membership Category *", "सदस्यता श्रेणी *"), style = MaterialTheme.typography.labelMedium)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            PihuConstants.MEMBERSHIP_CATEGORIES.forEach { (en, hi) ->
                FilterChip(selected = category == en, onClick = { category = en }, label = { Text(lang.t(en, hi)) })
            }
        }

        OutlinedTextField(value = skills, onValueChange = { skills = it }, label = { Text(lang.t("Skills & Business Interests", "कौशल और व्यवसाय रुचि")) }, modifier = Modifier.fillMaxWidth())

        // Restricted Bank Details toggle
        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)) {
            Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(lang.t("Bank Details (Only for approved SHG/seller purpose)", "बैंक विवरण (केवल स्वीकृत उद्देश्य हेतु)"), style = MaterialTheme.typography.labelMedium, modifier = Modifier.weight(1f))
                    Switch(checked = bankConsent, onCheckedChange = { bankConsent = it })
                }
                if (bankConsent) {
                    OutlinedTextField(value = bankAccountMasked, onValueChange = { bankAccountMasked = it }, label = { Text(lang.t("Account Last 4 / Reference", "खाता अंतिम 4 अंक / संदर्भ")) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = ifscCode, onValueChange = { ifscCode = it.uppercase().take(15) }, label = { Text("IFSC Code") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                }
            }
        }

        OutlinedButton(
            onClick = {
                photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(Icons.Default.PhotoCamera, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text(if (photoUri == null) lang.t("Select Member Photo (Optional)", "फोटो चुनें (वैकल्पिक)") else lang.t("Photo Selected ✓ (Change)", "फोटो चयनित ✓ (बदलें)"))
        }

        Row(verticalAlignment = Alignment.Top) {
            Checkbox(checked = consentAccepted, onCheckedChange = { consentAccepted = it }, modifier = Modifier.testTag("member_consent_checkbox"))
            Column {
                Text(
                    lang.t(
                        "Declaration & Consent: I confirm the details above are accurate and consent to PIHU storing this record for concept-stage community enrolment (not legal NGO membership).",
                        "घोषणा एवं सहमति: मैं पुष्टि करता/करती हूँ कि उपरोक्त जानकारी सत्य है और PIHU को सामुदायिक पंजीकरण हेतु इसके उपयोग की सहमति देता/देती हूँ।"
                    ),
                    style = MaterialTheme.typography.bodySmall
                )
                TextButton(onClick = { showPrivacy = true }) {
                    Text(lang.t("Read Privacy Policy", "गोपनीयता नीति पढ़ें"))
                }
            }
        }

        if (errorMsg != null) {
            Text(errorMsg!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
        }

        Button(
            onClick = {
                when {
                    fullName.trim().length < 2 -> errorMsg = "Enter full name"
                    guardianName.trim().length < 2 -> errorMsg = "Enter father's / husband's name"
                    dob.trim().length < 4 -> errorMsg = "Enter date of birth"
                    mobile.trim().length < 10 -> errorMsg = "Enter valid 10-digit mobile number"
                    address.trim().length < 3 -> errorMsg = "Enter address"
                    panchayat.trim().length < 2 || village.trim().length < 2 -> errorMsg = "Enter Gram Panchayat and Village"
                    pinCode.trim().length < 6 -> errorMsg = "Enter 6-digit PIN code"
                    occupation.trim().length < 2 -> errorMsg = "Enter occupation"
                    !consentAccepted -> errorMsg = "Please accept the consent & declaration checkbox"
                    else -> {
                        onSubmit(
                            MemberRegistration(
                                fullName = fullName.trim(),
                                guardianName = guardianName.trim(),
                                gender = gender,
                                dob = dob.trim(),
                                mobile = mobile.trim(),
                                email = email.trim().ifBlank { null },
                                aadhaarConsent = aadhaarConsent,
                                aadhaarLast4 = if (aadhaarConsent) aadhaarLast4.trim().ifBlank { null } else null,
                                address = address.trim(),
                                state = state.trim(),
                                district = district.trim(),
                                block = block.trim(),
                                panchayat = panchayat.trim(),
                                village = village.trim(),
                                pinCode = pinCode.trim(),
                                occupation = occupation.trim(),
                                shgName = shgName.trim().ifBlank { null },
                                membershipCategory = category,
                                skillsInterests = skills.trim(),
                                bankDetailsConsent = bankConsent,
                                bankAccountMasked = if (bankConsent) bankAccountMasked.trim().ifBlank { null } else null,
                                ifscCode = if (bankConsent) ifscCode.trim().ifBlank { null } else null,
                                photoUri = photoUri,
                                consentAccepted = true
                            )
                        )
                    }
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .testTag("submit_member_registration_button")
        ) {
            Text(lang.t("Submit Member Application", "सदस्य आवेदन जमा करें"))
        }
        Spacer(Modifier.height(24.dp))
    }

    if (showPrivacy) {
        PrivacyAndTermsDialog(lang = lang, onDismiss = { showPrivacy = false })
    }
}
