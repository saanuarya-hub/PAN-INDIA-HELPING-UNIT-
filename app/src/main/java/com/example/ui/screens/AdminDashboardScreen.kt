package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.TableView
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
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.ActivityLog
import com.example.data.model.EnquiryRecord
import com.example.data.model.MarketplaceProduct
import com.example.data.model.MemberRegistration
import com.example.data.model.OrderRequest
import com.example.data.model.SellerProfile
import com.example.data.model.UiState
import com.example.data.model.UserProfile
import com.example.data.model.UserRole
import com.example.data.model.VillageMotherGroup
import com.example.localization.AppLanguage
import com.example.localization.t
import com.example.ui.components.MemberCardView
import com.example.ui.components.PihuStatusChip
import com.example.ui.components.QrScannerScreen
import com.example.ui.components.SectionHeader
import com.example.ui.viewmodel.PihuViewModel
import com.example.util.CardAndExportManager

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdminDashboardScreen(
    viewModel: PihuViewModel,
    lang: AppLanguage,
    currentRole: UserRole,
    registrationsState: UiState<List<MemberRegistration>>,
    vmgsState: UiState<List<VillageMotherGroup>>,
    productsState: UiState<List<MarketplaceProduct>>,
    sellersState: UiState<List<SellerProfile>>,
    ordersState: UiState<List<OrderRequest>>,
    enquiriesState: UiState<List<EnquiryRecord>>,
    adminUsersState: UiState<List<UserProfile>>,
    activityLogsState: UiState<List<ActivityLog>>
) {
    val context = LocalContext.current
    var adminTab by remember { mutableStateOf("OVERVIEW") }
    var memberSearch by remember { mutableStateOf("") }
    var memberStatusFilter by remember { mutableStateOf("ALL") }
    var previewCardMember by remember { mutableStateOf<MemberRegistration?>(null) }
    var showQrScanner by remember { mutableStateOf(false) }
    val scannedMemberState by viewModel.scannedMemberState.collectAsStateWithLifecycle()

    // Announcement CMS fields
    var cmsTitleEn by remember { mutableStateOf("") }
    var cmsTitleHi by remember { mutableStateOf("") }
    var cmsBodyEn by remember { mutableStateOf("") }
    var cmsBodyHi by remember { mutableStateOf("") }

    val members = (registrationsState as? UiState.Success)?.data ?: emptyList()
    val vmgs = (vmgsState as? UiState.Success)?.data ?: emptyList()
    val products = (productsState as? UiState.Success)?.data ?: emptyList()
    val sellers = (sellersState as? UiState.Success)?.data ?: emptyList()
    val orders = (ordersState as? UiState.Success)?.data ?: emptyList()
    val enquiries = (enquiriesState as? UiState.Success)?.data ?: emptyList()
    val users = (adminUsersState as? UiState.Success)?.data ?: emptyList()
    val logs = (activityLogsState as? UiState.Success)?.data ?: emptyList()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Role Header Card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Default.AdminPanelSettings, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Text(
                            text = if (currentRole.isStaff) lang.t("PIHU Admin & Data Hub", "PIHU प्रशासक एवं डेटा केंद्र")
                            else lang.t("My Account & Requests", "मेरा खाता एवं अनुरोध"),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Surface(
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        shape = MaterialTheme.shapes.small
                    ) {
                        Text(
                            text = "${lang.t("Access Role", "भूमिका")}: ${lang.t(currentRole.titleEn, currentRole.titleHi)}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                    if (currentRole.isStaff) {
                        Button(
                            onClick = { showQrScanner = true },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 4.dp)
                                .testTag("admin_scan_qr_button")
                        ) {
                            Icon(Icons.Default.QrCodeScanner, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text(lang.t("Scan Member ID QR Code", "सदस्य कार्ड QR कोड स्कैन करें"))
                        }
                    }
                }
            }
        }

        if (!currentRole.isStaff) {
            // Standard Member / Seller View
            item {
                SectionHeader(
                    title = lang.t("Your Enquiries (${enquiries.size})", "आपकी पूछताछ (${enquiries.size})"),
                    subtitle = lang.t("Responses from the PIHU Hazaribagh coordination desk", "PIHU समन्वय केंद्र के उत्तर")
                )
            }
            if (enquiries.isEmpty()) {
                item {
                    Text(lang.t("No enquiries submitted yet.", "अभी कोई पूछताछ दर्ज नहीं है।"), style = MaterialTheme.typography.bodySmall)
                }
            } else {
                items(enquiries, key = { it.id }) { e ->
                    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)) {
                        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(e.subject, fontWeight = FontWeight.Bold)
                                PihuStatusChip(status = e.status)
                            }
                            Text(e.message, style = MaterialTheme.typography.bodySmall)
                            if (!e.adminReply.isNullOrBlank()) {
                                Text("${lang.t("Reply", "उत्तर")}: ${e.adminReply}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.secondary)
                            }
                        }
                    }
                }
            }
        } else {
            // Staff / Admin Dashboard Tabs
            item {
                val tabs = listOf(
                    "OVERVIEW" to lang.t("Overview & Export", "सारांश व Excel"),
                    "MEMBERS" to "${lang.t("Members", "सदस्य")} (${members.size})",
                    "VMGS" to "VMG (${vmgs.size})",
                    "MARKET" to "${lang.t("Market", "बाज़ार")} (${products.size})",
                    "ENQUIRIES" to "${lang.t("Enquiries & CMS", "पूछताछ व CMS")}",
                    "ROLES_LOGS" to lang.t("Roles & Audit", "भूमिकाएँ व लॉग")
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(tabs) { (key, label) ->
                        FilterChip(
                            selected = adminTab == key,
                            onClick = { adminTab = key },
                            label = { Text(label) }
                        )
                    }
                }
            }

            when (adminTab) {
                "OVERVIEW" -> {
                    item {
                        val pendingMembers = members.count { it.status == "PENDING" }
                        val approvedMembers = members.count { it.status == "APPROVED" }
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            maxItemsInEachRow = 2
                        ) {
                            KpiCard(lang.t("Total Members", "कुल सदस्य"), members.size.toString(), Modifier.fillMaxWidth(0.48f))
                            KpiCard(lang.t("Pending Apps", "लंबित आवेदन"), pendingMembers.toString(), Modifier.fillMaxWidth(0.48f))
                            KpiCard(lang.t("Approved IDs", "स्वीकृत आईडी"), approvedMembers.toString(), Modifier.fillMaxWidth(0.48f))
                            KpiCard(lang.t("Total VMGs", "कुल VMG"), vmgs.size.toString(), Modifier.fillMaxWidth(0.48f))
                            KpiCard(lang.t("Products", "उत्पाद"), products.size.toString(), Modifier.fillMaxWidth(0.48f))
                            KpiCard(lang.t("Orders / Enquiries", "ऑर्डर / पूछताछ"), "${orders.size} / ${enquiries.size}", Modifier.fillMaxWidth(0.48f))
                        }
                    }

                    // District & Block Breakdown Report
                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(lang.t("District & Block Enrolment Report", "जिला एवं प्रखंड रिपोर्ट"), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                val byBlock = members.groupBy { it.block.ifBlank { "Unspecified" } }
                                if (byBlock.isEmpty()) {
                                    Text(lang.t("No member records yet.", "अभी कोई सदस्य डेटा नहीं है।"), style = MaterialTheme.typography.bodySmall)
                                } else {
                                    byBlock.forEach { (blk, list) ->
                                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                            Text(blk, style = MaterialTheme.typography.bodySmall)
                                            Text("${list.size} (${list.count { it.status == "APPROVED" }} approved)", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // 6-Sheet Excel (.xlsx) & CSV Exports
                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.35f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Icon(Icons.Default.TableView, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                                    Text(lang.t("Centralised Excel (.xlsx) & CSV Export", "6-शीट Excel (.xlsx) एवं CSV निर्यात"), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                }
                                Text(
                                    lang.t(
                                        "Exports 6 sheets: 1. Member Database, 2. VMG Database, 3. Group Membership, 4. Meeting & Attendance, 5. Product & Entrepreneur DB, 6. Enquiry & Partnership.",
                                        "6 अलग-अलग शीट निर्यात करता है: सदस्य, VMG, समूह सदस्यता, बैठक, उत्पाद और पूछताछ।"
                                    ),
                                    style = MaterialTheme.typography.bodySmall
                                )
                                Button(
                                    onClick = {
                                        CardAndExportManager.exportAndShareSixSheetWorkbook(
                                            context = context,
                                            members = members,
                                            vmgs = vmgs,
                                            meetings = emptyList(),
                                            products = products,
                                            enquiries = enquiries
                                        ).onSuccess {
                                            viewModel.showFeedback(lang.t("6-sheet .xlsx workbook generated!", "6-शीट Excel (.xlsx) फ़ाइल तैयार!"))
                                        }.onFailure {
                                            viewModel.showFeedback(it.localizedMessage ?: "Export failed")
                                        }
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("export_six_sheet_xlsx_button")
                                ) {
                                    Icon(Icons.Default.Download, contentDescription = null)
                                    Spacer(Modifier.width(8.dp))
                                    Text(lang.t("Export 6-Sheet Excel (.xlsx)", "6-शीट Excel (.xlsx) निर्यात करें"))
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedButton(
                                        onClick = {
                                            CardAndExportManager.exportSingleCsv(
                                                context,
                                                "PIHU_Members",
                                                CardAndExportManager.buildMemberRows(members)
                                            )
                                        },
                                        modifier = Modifier.weight(1f)
                                    ) { Text("Members CSV") }
                                    OutlinedButton(
                                        onClick = {
                                            CardAndExportManager.exportSingleCsv(
                                                context,
                                                "PIHU_VMGs",
                                                CardAndExportManager.buildVmgRows(vmgs)
                                            )
                                        },
                                        modifier = Modifier.weight(1f)
                                    ) { Text("VMGs CSV") }
                                }
                            }
                        }
                    }
                }

                "MEMBERS" -> {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedTextField(
                                value = memberSearch,
                                onValueChange = { memberSearch = it },
                                label = { Text(lang.t("Search name, mobile, Member ID, village...", "नाम, मोबाइल, आईडी, गाँव खोजें...")) },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedButton(
                                onClick = { showQrScanner = true },
                                modifier = Modifier.testTag("members_tab_scan_qr_button")
                            ) {
                                Icon(
                                    Icons.Default.QrCodeScanner,
                                    contentDescription = lang.t("Scan QR", "QR स्कैन")
                                )
                            }
                        }
                    }
                    item {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(listOf("ALL", "PENDING", "APPROVED", "RETURNED", "REJECTED")) { st ->
                                FilterChip(selected = memberStatusFilter == st, onClick = { memberStatusFilter = st }, label = { Text(st) })
                            }
                        }
                    }
                    val filtered = members.filter { m ->
                        val stOk = memberStatusFilter == "ALL" || m.status == memberStatusFilter
                        val q = memberSearch.trim().lowercase()
                        val qOk = q.isBlank() || m.fullName.lowercase().contains(q) || m.mobile.contains(q) ||
                            m.memberId.lowercase().contains(q) || m.village.lowercase().contains(q) || m.block.lowercase().contains(q)
                        stOk && qOk
                    }
                    items(filtered, key = { it.id }) { m ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                        ) {
                            Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(m.memberId.ifBlank { "UNASSIGNED" }, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                                    PihuStatusChip(status = m.status)
                                }
                                Text("${m.fullName} (${m.mobile})", fontWeight = FontWeight.Bold)
                                Text("${m.membershipCategory} • ${m.village}, ${m.block}, ${m.district}", style = MaterialTheme.typography.bodySmall)
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Button(onClick = { viewModel.reviewMember(m, "APPROVED", "Verified by admin") }) {
                                        Text(lang.t("Approve & ID", "स्वीकृत करें"))
                                    }
                                    OutlinedButton(onClick = { viewModel.reviewMember(m, "RETURNED", "Needs clarification") }) {
                                        Text(lang.t("Return", "लौटाएँ"))
                                    }
                                    TextButton(onClick = { viewModel.reviewMember(m, "REJECTED", "Not eligible") }) {
                                        Text(lang.t("Reject", "अस्वीकृत"))
                                    }
                                    OutlinedButton(onClick = { previewCardMember = m }) {
                                        Icon(Icons.Default.Badge, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text(lang.t("ID Card", "आईडी कार्ड"))
                                    }
                                }
                            }
                        }
                    }
                }

                "VMGS" -> {
                    items(vmgs, key = { it.id }) { v ->
                        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest)) {
                            Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(v.vmgCode.ifBlank { "NO CODE" }, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                                    PihuStatusChip(status = v.status)
                                }
                                Text(v.groupName, fontWeight = FontWeight.Bold)
                                Text("${v.village}, ${v.block} • Pres: ${v.presidentName}", style = MaterialTheme.typography.bodySmall)
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(onClick = { viewModel.reviewVmg(v, "APPROVED", "Approved") }) {
                                        Text(lang.t("Approve VMG", "स्वीकृत करें"))
                                    }
                                    OutlinedButton(onClick = { viewModel.reviewVmg(v, "RETURNED", "Please update details") }) {
                                        Text(lang.t("Return", "लौटाएँ"))
                                    }
                                }
                            }
                        }
                    }
                }

                "MARKET" -> {
                    item {
                        OutlinedButton(
                            onClick = { viewModel.seedPilotCatalog() },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(lang.t("Initialize Hazaribagh Pilot Sample Catalog (If Empty)", "हजारीबाग पायलट उत्पाद नमूने जोड़ें"))
                        }
                    }
                    item { SectionHeader(title = "${lang.t("Seller Applications", "विक्रेता आवेदन")} (${sellers.size})") }
                    items(sellers, key = { it.id }) { s ->
                        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)) {
                            Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(s.shgOrEnterpriseName, fontWeight = FontWeight.Bold)
                                    PihuStatusChip(status = s.status)
                                }
                                Text("${s.sellerName} • ${s.village}, ${s.block} • FSSAI: ${if (s.hasFssaiCompliance) s.fssaiNumber ?: "Yes" else "No"}", style = MaterialTheme.typography.bodySmall)
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(onClick = { viewModel.reviewSeller(s, "APPROVED") }) { Text("Approve") }
                                    TextButton(onClick = { viewModel.reviewSeller(s, "REJECTED") }) { Text("Reject") }
                                }
                            }
                        }
                    }
                    item { SectionHeader(title = "${lang.t("Product Moderation (FSSAI Gated)", "उत्पाद अनुमोदन")} (${products.size})") }
                    items(products, key = { it.id }) { p ->
                        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest)) {
                            Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(p.name, fontWeight = FontWeight.Bold)
                                    PihuStatusChip(status = p.approvalStatus)
                                }
                                Text("${p.shgName} • ₹${p.priceInr.toInt()} • Food/FSSAI Req: ${p.requiresFssai}", style = MaterialTheme.typography.bodySmall)
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(onClick = {
                                        viewModel.reviewProduct(
                                            product = p,
                                            status = "APPROVED",
                                            fssaiOk = true,
                                            licenceInfo = if (p.requiresFssai) "FSSAI Verified by Admin" else p.licenceInfo
                                        )
                                    }) {
                                        Text(if (p.requiresFssai) "Verify FSSAI & Approve" else "Approve")
                                    }
                                    TextButton(onClick = {
                                        viewModel.reviewProduct(p, "REJECTED", p.fssaiCompliant, p.licenceInfo)
                                    }) { Text("Reject") }
                                }
                            }
                        }
                    }
                    item { SectionHeader(title = "${lang.t("Order Requests", "ऑर्डर अनुरोध")} (${orders.size})") }
                    items(orders, key = { it.id }) { o ->
                        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)) {
                            Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("${o.buyerName} (${o.buyerPhone})", fontWeight = FontWeight.Bold)
                                    PihuStatusChip(status = o.status)
                                }
                                Text("₹${o.totalAmountInr.toInt()} • ${o.itemsSummary.joinToString(", ")}", style = MaterialTheme.typography.bodySmall)
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    OutlinedButton(onClick = { viewModel.updateOrderStatus(o.id, "CONFIRMED") }) { Text("Confirm") }
                                    OutlinedButton(onClick = { viewModel.updateOrderStatus(o.id, "DISPATCHED") }) { Text("Dispatch") }
                                    TextButton(onClick = { viewModel.updateOrderStatus(o.id, "COMPLETED") }) { Text("Complete") }
                                }
                            }
                        }
                    }
                }

                "ENQUIRIES" -> {
                    item {
                        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest)) {
                            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(lang.t("Website Content Management (Publish Notice)", "वेबसाइट सूचना प्रकाशन (CMS)"), fontWeight = FontWeight.Bold)
                                OutlinedTextField(value = cmsTitleEn, onValueChange = { cmsTitleEn = it }, label = { Text("Title (English) *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                                OutlinedTextField(value = cmsTitleHi, onValueChange = { cmsTitleHi = it }, label = { Text("Title (Hindi)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                                OutlinedTextField(value = cmsBodyEn, onValueChange = { cmsBodyEn = it }, label = { Text("Message (English) *") }, modifier = Modifier.fillMaxWidth())
                                OutlinedTextField(value = cmsBodyHi, onValueChange = { cmsBodyHi = it }, label = { Text("Message (Hindi)") }, modifier = Modifier.fillMaxWidth())
                                Button(
                                    onClick = {
                                        if (cmsTitleEn.trim().length >= 2 && cmsBodyEn.trim().length >= 2) {
                                            viewModel.publishAnnouncement(cmsTitleEn.trim(), cmsTitleHi.trim(), cmsBodyEn.trim(), cmsBodyHi.trim(), "NOTICE")
                                            cmsTitleEn = ""; cmsTitleHi = ""; cmsBodyEn = ""; cmsBodyHi = ""
                                        }
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(lang.t("Publish Notice", "सूचना प्रकाशित करें"))
                                }
                            }
                        }
                    }
                    items(enquiries, key = { it.id }) { e ->
                        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)) {
                            Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("${e.enquiryType}: ${e.subject}", fontWeight = FontWeight.Bold)
                                    PihuStatusChip(status = e.status)
                                }
                                Text("${e.senderName} (${e.senderPhone}): ${e.message}", style = MaterialTheme.typography.bodySmall)
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(onClick = { viewModel.replyEnquiry(e.id, "RESOLVED", "Reviewed and contacted by PIHU Hazaribagh desk.") }) {
                                        Text("Mark Resolved")
                                    }
                                    OutlinedButton(onClick = { viewModel.replyEnquiry(e.id, "IN_REVIEW", "Under review by coordinator.") }) {
                                        Text("In Review")
                                    }
                                }
                            }
                        }
                    }
                }

                "ROLES_LOGS" -> {
                    item { SectionHeader(title = "${lang.t("User Roles & Permissions", "उपयोगकर्ता भूमिकाएँ")} (${users.size})") }
                    items(users, key = { it.id }) { u ->
                        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest)) {
                            Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text("${u.displayName} (${u.email})", fontWeight = FontWeight.Bold)
                                Text("${lang.t("Current Role", "वर्तमान भूमिका")}: ${u.resolvedRole().titleEn}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.secondary)
                                if (currentRole == UserRole.SUPER_ADMIN && u.userId != viewModel.currentUserId) {
                                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        items(UserRole.entries) { role ->
                                            FilterChip(
                                                selected = u.resolvedRole() == role,
                                                onClick = { viewModel.assignUserRole(u.userId, u.email, role, "Hazaribagh", null) },
                                                label = { Text(role.name, style = MaterialTheme.typography.labelSmall) }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                    item {
                        HorizontalDivider(Modifier.padding(vertical = 4.dp))
                        SectionHeader(title = "${lang.t("Audit Trail / Activity Logs", "ऑडिट एवं गतिविधि लॉग")} (${logs.size})")
                    }
                    items(logs.sortedByDescending { it.createdAt?.seconds ?: 0L }.take(30), key = { it.id }) { log ->
                        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)) {
                            Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text("${log.action} • ${log.actorRole}", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                Text(log.summary, style = MaterialTheme.typography.bodySmall)
                                Text(log.actorEmail, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
        }
    }

    val cardTarget = previewCardMember
    if (cardTarget != null) {
        AlertDialog(
            onDismissRequest = { previewCardMember = null },
            title = { Text(lang.t("Digital Member ID Card", "डिजिटल सदस्य पहचान पत्र")) },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    MemberCardView(
                        member = cardTarget,
                        lang = lang,
                        onPrintCard = {
                            CardAndExportManager.printMemberIdCard(context, cardTarget)
                                .onFailure { viewModel.showFeedback(it.localizedMessage ?: "Print failed") }
                        },
                        onDownloadCard = {
                            CardAndExportManager.exportAndShareMemberIdCard(context, cardTarget)
                                .onSuccess { viewModel.showFeedback(lang.t("ID card ready to share.", "आईडी कार्ड साझा करने हेतु तैयार।")) }
                                .onFailure { viewModel.showFeedback(it.localizedMessage ?: "Export failed") }
                        }
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { previewCardMember = null }) {
                    Text(lang.t("Close", "बंद करें"))
                }
            }
        )
    }

    if (showQrScanner) {
        Dialog(
            onDismissRequest = { showQrScanner = false },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            QrScannerScreen(
                lang = lang,
                onQrDetected = { rawQr ->
                    showQrScanner = false
                    viewModel.lookupMemberByQr(rawQr)
                },
                onClose = { showQrScanner = false }
            )
        }
    }

    val scanState = scannedMemberState
    if (scanState != null) {
        AlertDialog(
            onDismissRequest = { viewModel.clearScannedMember() },
            title = {
                Text(
                    when (scanState) {
                        is UiState.Loading -> lang.t("Verifying Member...", "सदस्य सत्यापन हो रहा है...")
                        is UiState.Error -> lang.t("Scan Lookup Failed", "स्कैन खोज विफल")
                        is UiState.Success -> lang.t("Verified Member Profile", "सत्यापित सदस्य प्रोफ़ाइल")
                    }
                )
            },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    when (scanState) {
                        is UiState.Loading -> {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                CircularProgressIndicator()
                                Spacer(Modifier.width(12.dp))
                                Text(lang.t("Fetching member record from Firestore...", "Firestore से सदस्य विवरण लाया जा रहा है..."))
                            }
                        }
                        is UiState.Error -> {
                            Text(
                                text = scanState.message,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                        is UiState.Success -> {
                            val scannedMember = scanState.data
                            if (scannedMember != null) {
                                MemberCardView(
                                    member = scannedMember,
                                    lang = lang,
                                    onPrintCard = {
                                        CardAndExportManager.printMemberIdCard(context, scannedMember)
                                            .onFailure { viewModel.showFeedback(it.localizedMessage ?: "Print failed") }
                                    },
                                    onDownloadCard = {
                                        CardAndExportManager.exportAndShareMemberIdCard(context, scannedMember)
                                            .onSuccess { viewModel.showFeedback(lang.t("ID card ready to share.", "आईडी कार्ड साझा करने हेतु तैयार।")) }
                                            .onFailure { viewModel.showFeedback(it.localizedMessage ?: "Export failed") }
                                    }
                                )
                                HorizontalDivider()
                                Text(
                                    text = lang.t("Quick Verification Actions", "त्वरित सत्यापन कार्यवाही"),
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold
                                )
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Button(onClick = { viewModel.reviewMember(scannedMember, "APPROVED", "Verified via QR scan") }) {
                                        Text(lang.t("Approve & ID", "स्वीकृत करें"))
                                    }
                                    OutlinedButton(onClick = { viewModel.reviewMember(scannedMember, "RETURNED", "Needs clarification") }) {
                                        Text(lang.t("Return", "लौटाएँ"))
                                    }
                                    TextButton(onClick = { viewModel.reviewMember(scannedMember, "REJECTED", "Not eligible") }) {
                                        Text(lang.t("Reject", "अस्वीकृत"))
                                    }
                                }
                            }
                        }
                    }
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        viewModel.clearScannedMember()
                        showQrScanner = true
                    }
                ) {
                    Text(lang.t("Scan Another", "पुनः स्कैन करें"))
                }
            },
            confirmButton = {
                TextButton(onClick = { viewModel.clearScannedMember() }) {
                    Text(lang.t("Close", "बंद करें"))
                }
            }
        )
    }
}

@Composable
private fun KpiCard(title: String, value: String, modifier: Modifier = Modifier) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
        modifier = modifier
    ) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(value, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            Text(title, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
