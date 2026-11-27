package com.example.ui.components

import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.MemberRegistration
import com.example.localization.AppLanguage
import com.example.localization.PihuConstants
import com.example.localization.t
import com.example.ui.theme.PihuTheme
import com.example.util.CardAndExportManager
import com.example.util.QrCodeGenerator

@Composable
fun MemberCardView(
    member: MemberRegistration,
    lang: AppLanguage = AppLanguage.EN,
    modifier: Modifier = Modifier,
    showActions: Boolean = true,
    onPrintCard: (() -> Unit)? = null,
    onDownloadCard: (() -> Unit)? = null
) {
    val context = LocalContext.current
    val memberIdLabel = member.memberId.ifBlank { lang.t("Pending Admin ID", "प्रशासक स्वीकृति लंबित") }
    val qrDocumentId = member.id.ifBlank { member.memberId.ifBlank { "PIHU-PENDING" } }
    val qrBitmap = remember(qrDocumentId) {
        QrCodeGenerator.generateQrBitmap(content = qrDocumentId, sizePx = 260)
    }

    val initials = remember(member.fullName) {
        member.fullName
            .trim()
            .split(Regex("\\s+"))
            .filter { it.isNotBlank() }
            .take(2)
            .joinToString("") { it.first().uppercaseChar().toString() }
            .ifBlank { "P" }
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.45f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        shape = RoundedCornerShape(18.dp),
        modifier = modifier
            .fillMaxWidth()
            .testTag("member_card_view")
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            TricolorAccentBar()

            // Institutional Header Banner
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.28f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.pihu_logo),
                            contentDescription = "PIHU Official Logo",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color.White)
                                .padding(2.dp)
                        )
                        Column {
                            Text(
                                text = "PIHU – PAN INDIA HELPING UNIT",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = lang.t(
                                    "Digital Community Member Card",
                                    "डिजिटल सामुदायिक सदस्य पहचान पत्र"
                                ),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Spacer(Modifier.width(8.dp))
                    PihuStatusChip(status = member.status)
                }
            }

            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Member ID & Firestore Document ID Strip
                Surface(
                    color = if (member.status == "APPROVED") {
                        MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f)
                    } else {
                        MaterialTheme.colorScheme.surfaceContainerLow
                    },
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 7.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = lang.t("PIHU MEMBER ID", "PIHU सदस्य आईडी"),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = memberIdLabel,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (member.status == "APPROVED") {
                                    MaterialTheme.colorScheme.secondary
                                } else {
                                    MaterialTheme.colorScheme.primary
                                }
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = lang.t("DOC ID", "दस्तावेज़ आईडी"),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = qrDocumentId.take(14),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                // Core Body: Member Details + Photo & Document-ID QR Code
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            if (!member.photoUri.isNullOrBlank()) {
                                AsyncImage(
                                    model = Uri.parse(member.photoUri),
                                    contentDescription = "Member Photo",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(54.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                )
                            } else {
                                Surface(
                                    color = MaterialTheme.colorScheme.secondaryContainer,
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.size(54.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = initials,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSecondaryContainer
                                        )
                                    }
                                }
                            }

                            Column {
                                Text(
                                    text = member.fullName.ifBlank { lang.t("Member Name", "सदस्य का नाम") },
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "${lang.t("S/o / W/o", "पिता/पति")}: ${member.guardianName}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Spacer(Modifier.height(2.dp))

                        CardDetailLine(
                            label = lang.t("Category", "श्रेणी"),
                            value = member.membershipCategory
                        )
                        if (!member.shgName.isNullOrBlank()) {
                            CardDetailLine(
                                label = lang.t("SHG", "स्वयं सहायता समूह"),
                                value = member.shgName
                            )
                        }
                        if (member.occupation.isNotBlank()) {
                            CardDetailLine(
                                label = lang.t("Occupation", "व्यवसाय"),
                                value = member.occupation
                            )
                        }
                        Row(
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.LocationOn,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = "${member.village}, ${member.panchayat}, ${member.block}, ${member.district}, ${member.state} - ${member.pinCode}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Phone,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = member.mobile,
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }

                    Spacer(Modifier.width(10.dp))

                    // QR Code Column (Generated from unique Firestore Document ID)
                    Surface(
                        color = Color.White,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Image(
                                bitmap = qrBitmap.asImageBitmap(),
                                contentDescription = "Member Verification QR Code for Firestore Document $qrDocumentId",
                                modifier = Modifier
                                    .size(92.dp)
                                    .testTag("member_card_qr_image")
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.QrCode2,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.size(12.dp)
                                )
                                Text(
                                    text = lang.t("Scan Doc ID", "दस्तावेज़ QR"),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))

                // Institutional Contact & Concept-Stage Legal Notice
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${PihuConstants.CONTACT_PHONE} • ${PihuConstants.CONTACT_EMAIL}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.secondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                }
                Text(
                    text = lang.t(
                        "Community initiative card (concept-development stage); not a government or legal NGO certificate.",
                        "सामुदायिक पहल कार्ड (अवधारणा चरण); यह सरकारी या कानूनी NGO प्रमाणपत्र नहीं है।"
                    ),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                if (showActions) {
                    if (member.status == "APPROVED") {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = {
                                    if (onPrintCard != null) onPrintCard()
                                    else CardAndExportManager.printMemberIdCard(context, member)
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("print_member_id_card_button")
                            ) {
                                Icon(Icons.Default.Print, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(lang.t("Print / PDF", "प्रिंट / PDF"), maxLines = 1)
                            }
                            OutlinedButton(
                                onClick = {
                                    if (onDownloadCard != null) onDownloadCard()
                                    else CardAndExportManager.exportAndShareMemberIdCard(context, member)
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("download_member_id_card_button")
                            ) {
                                Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(lang.t("Share PNG", "PNG साझा"), maxLines = 1)
                            }
                        }
                    } else {
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f),
                            shape = MaterialTheme.shapes.small,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = lang.t(
                                    "Verification Status: ${member.status}. Once an authorised administrator approves your record, your PIHU Member ID and printable card export will unlock.",
                                    "सत्यापन स्थिति: ${member.status}। अधिकृत प्रशासक द्वारा स्वीकृति के बाद आपका विशिष्ट PIHU सदस्य आईडी कार्ड प्रिंट व डाउनलोड के लिए सक्रिय होगा।"
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CardDetailLine(label: String, value: String) {
    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = "$label:",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontWeight = FontWeight.Medium
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun MemberCardViewPreview() {
    PihuTheme {
        MemberCardView(
            member = MemberRegistration(
                id = "doc_hzb_89421a",
                memberId = "PIHU-HZB-2026-0142",
                fullName = "Sita Devi",
                guardianName = "Rameshwar Mahto",
                membershipCategory = "Women SHG Member",
                shgName = "Maa Sarna Mahila Mandal",
                occupation = "Mustard Oil & Millet Processing",
                village = "Konra",
                panchayat = "Konra",
                block = "Barhi",
                district = "Hazaribagh",
                state = "Jharkhand",
                pinCode = "825405",
                mobile = "9308686273",
                status = "APPROVED"
            ),
            modifier = Modifier.padding(16.dp)
        )
    }
}
