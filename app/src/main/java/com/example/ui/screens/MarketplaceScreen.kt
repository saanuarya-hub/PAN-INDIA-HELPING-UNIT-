package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddShoppingCart
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.model.CartItem
import com.example.data.model.EnquiryRecord
import com.example.data.model.MarketplaceProduct
import com.example.data.model.OrderRequest
import com.example.data.model.SellerProfile
import com.example.data.model.UiState
import com.example.localization.AppLanguage
import com.example.localization.PihuConstants
import com.example.localization.t
import com.example.ui.components.PihuStatusChip
import com.example.ui.components.SectionHeader
import com.example.ui.viewmodel.PihuViewModel

@Composable
fun MarketplaceScreen(
    viewModel: PihuViewModel,
    lang: AppLanguage,
    productsState: UiState<List<MarketplaceProduct>>,
    sellersState: UiState<List<SellerProfile>>,
    ordersState: UiState<List<OrderRequest>>,
    cart: List<CartItem>,
    showCartSheet: Boolean,
    onDismissCartSheet: () -> Unit,
    onOpenCartSheet: () -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("ALL") }
    var districtFilter by remember { mutableStateOf("ALL") }
    var selectedProduct by remember { mutableStateOf<MarketplaceProduct?>(null) }
    var enquiryProduct by remember { mutableStateOf<MarketplaceProduct?>(null) }
    var showSellerDialog by remember { mutableStateOf(false) }
    var showSubmitProductDialog by remember { mutableStateOf(false) }
    var showOrdersDialog by remember { mutableStateOf(false) }

    val sellerList = (sellersState as? UiState.Success)?.data ?: emptyList()
    val orderList = (ordersState as? UiState.Success)?.data ?: emptyList()
    val allProducts = (productsState as? UiState.Success)?.data ?: emptyList()
    val districts = remember(allProducts) {
        listOf("ALL") + allProducts.map { it.district }.filter { it.isNotBlank() }.distinct()
    }
    val filteredProducts = remember(allProducts, searchQuery, selectedCategory, districtFilter) {
        allProducts.filter { p ->
            val catOk = selectedCategory == "ALL" || p.category.equals(selectedCategory, ignoreCase = true)
            val distOk = districtFilter == "ALL" || p.district.equals(districtFilter, ignoreCase = true)
            val q = searchQuery.trim().lowercase()
            val searchOk = q.isBlank() ||
                p.name.lowercase().contains(q) ||
                (p.nameHi?.lowercase()?.contains(q) == true) ||
                p.village.lowercase().contains(q) ||
                p.shgName.lowercase().contains(q) ||
                p.category.lowercase().contains(q)
            catOk && distOk && searchOk
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Legal / Payment Safety Notice
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(Icons.Default.Info, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                    Text(
                        lang.t(
                            "Village Marketplace (Pilot / Enquiry Mode): Online payment and courier delivery commitments are disabled until payment gateway, seller agreements, refund policy, and FSSAI compliance are established.",
                            "ग्रामीण बाज़ार (पायलट / पूछताछ मोड): भुगतान गेटवे, विक्रेता अनुबंध और रिफंड नीति पूर्ण होने तक ऑनलाइन भुगतान बंद है। आप उत्पाद पूछताछ और ऑर्डर अनुरोध भेज सकते हैं।"
                        ),
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }

        // Action strip: Seller Registration, Submit Product, Order History, Bag
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    OutlinedButton(onClick = { showSellerDialog = true }, modifier = Modifier.testTag("market_seller_reg_btn")) {
                        Icon(Icons.Default.Storefront, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(lang.t("Register Seller", "विक्रेता पंजीकरण"))
                    }
                }
                item {
                    OutlinedButton(onClick = { showSubmitProductDialog = true }, modifier = Modifier.testTag("market_add_product_btn")) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(lang.t("List Product", "उत्पाद जोड़ें"))
                    }
                }
                item {
                    OutlinedButton(onClick = { showOrdersDialog = true }, modifier = Modifier.testTag("market_orders_btn")) {
                        Icon(Icons.Default.ReceiptLong, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("${lang.t("Orders", "ऑर्डर")} (${orderList.size})")
                    }
                }
                item {
                    Button(onClick = onOpenCartSheet, modifier = Modifier.testTag("market_cart_btn")) {
                        Icon(Icons.Default.ShoppingBag, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("${lang.t("Bag", "झोला")} (${cart.sumOf { it.quantity }})")
                    }
                }
            }
        }

        // Search bar
        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                placeholder = { Text(lang.t("Search mustard oil, honey, Sohrai, village...", "सरसों तेल, शहद, सोहराय, गाँव खोजें...")) },
                singleLine = true,
                shape = RoundedCornerShape(999.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("market_search_input")
            )
        }

        // Category chips (9 categories + All)
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(PihuConstants.PRODUCT_CATEGORIES) { cat ->
                    FilterChip(
                        selected = selectedCategory == cat.id,
                        onClick = { selectedCategory = cat.id },
                        label = { Text(lang.t(cat.nameEn, cat.nameHi)) }
                    )
                }
            }
        }

        when (productsState) {
            is UiState.Loading -> item {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                    CircularProgressIndicator()
                }
            }
            is UiState.Error -> item {
                Text(productsState.message, color = MaterialTheme.colorScheme.error)
            }
            is UiState.Success -> {
                val filtered = filteredProducts

                if (districts.size > 1) {
                    item {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(districts) { dist ->
                                FilterChip(
                                    selected = districtFilter == dist,
                                    onClick = { districtFilter = dist },
                                    label = { Text(if (dist == "ALL") lang.t("All Districts", "सभी जिले") else dist) }
                                )
                            }
                        }
                    }
                }

                item {
                    SectionHeader(
                        title = "${filtered.size} ${lang.t("Village Products", "ग्राम उत्पाद")}",
                        subtitle = lang.t("Approved SHG & artisan listings", "सत्यापित SHG एवं कारीगर उत्पाद")
                    )
                }

                if (filtered.isEmpty()) {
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
                                Icon(Icons.Default.Storefront, contentDescription = null, modifier = Modifier.size(40.dp), tint = MaterialTheme.colorScheme.primary)
                                Text(
                                    lang.t(
                                        "No approved products match your filter yet. Sellers can submit products above, or an Admin can initialize the Hazaribagh pilot catalog from the Admin tab.",
                                        "इस फ़िल्टर में अभी कोई स्वीकृत उत्पाद नहीं है। विक्रेता उत्पाद जमा कर सकते हैं या एडमिन टैब से पायलट कैटलॉग प्रारंभ कर सकते हैं।"
                                    ),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                } else {
                    val rows = filtered.chunked(2)
                    items(rows) { pair ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            pair.forEach { prod ->
                                ProductGridCard(
                                    product = prod,
                                    lang = lang,
                                    onClick = { selectedProduct = prod },
                                    onAddToCart = { viewModel.addToCart(prod) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            if (pair.size == 1) {
                                Spacer(Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }
    }

    if (selectedProduct != null) {
        ProductDetailDialog(
            product = selectedProduct!!,
            lang = lang,
            onDismiss = { selectedProduct = null },
            onEnquire = {
                enquiryProduct = selectedProduct
                selectedProduct = null
            },
            onAddToCart = {
                viewModel.addToCart(selectedProduct!!)
                selectedProduct = null
            }
        )
    }

    if (enquiryProduct != null) {
        val prod = enquiryProduct!!
        QuickEnquiryDialog(
            lang = lang,
            defaultName = viewModel.currentUserName,
            defaultEmail = viewModel.currentUserEmail,
            defaultType = "PRODUCT",
            defaultSubject = "Enquiry: ${prod.name} (${prod.shgName})",
            productId = prod.id,
            onDismiss = { enquiryProduct = null },
            onSubmit = { enquiry ->
                viewModel.submitEnquiry(enquiry) { enquiryProduct = null }
            }
        )
    }

    if (showCartSheet) {
        CartCheckoutDialog(
            lang = lang,
            cart = cart,
            defaultName = viewModel.currentUserName,
            onUpdateQty = { id, delta -> viewModel.updateCartQuantity(id, delta) },
            onDismiss = onDismissCartSheet,
            onPlaceOrder = { name, phone, addr, notes ->
                viewModel.placeOrderRequest(name, phone, addr, notes) {
                    onDismissCartSheet()
                }
            }
        )
    }

    if (showOrdersDialog) {
        OrderTrackingDialog(
            lang = lang,
            orders = orderList,
            onDismiss = { showOrdersDialog = false }
        )
    }

    if (showSellerDialog) {
        SellerRegistrationDialog(
            lang = lang,
            existingSellers = sellerList,
            defaultName = viewModel.currentUserName,
            onDismiss = { showSellerDialog = false },
            onSubmit = { seller ->
                viewModel.submitSeller(seller) { showSellerDialog = false }
            }
        )
    }

    if (showSubmitProductDialog) {
        SubmitProductDialog(
            lang = lang,
            defaultSellerName = viewModel.currentUserName,
            onDismiss = { showSubmitProductDialog = false },
            onSubmit = { prod ->
                viewModel.submitProduct(prod) { showSubmitProductDialog = false }
            }
        )
    }
}

@Composable
private fun ProductGridCard(
    product: MarketplaceProduct,
    lang: AppLanguage,
    onClick: () -> Unit,
    onAddToCart: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
        shape = RoundedCornerShape(16.dp),
        modifier = modifier
            .clickable(onClick = onClick)
            .testTag("product_card_${product.id}")
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(110.dp)
                    .background(MaterialTheme.colorScheme.surfaceContainerLow),
                contentAlignment = Alignment.Center
            ) {
                if (product.imageKey?.startsWith("content://") == true || product.imageKey?.startsWith("http") == true) {
                    AsyncImage(
                        model = Uri.parse(product.imageKey),
                        contentDescription = product.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    val icon = when {
                        product.category.contains("Oil", true) -> Icons.Default.WaterDrop
                        product.category.contains("Handicraft", true) -> Icons.Default.Palette
                        else -> Icons.Default.Eco
                    }
                    Icon(
                        imageVector = icon,
                        contentDescription = product.name,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(44.dp)
                    )
                }

                if (product.fssaiCompliant) {
                    Surface(
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        shape = RoundedCornerShape(999.dp),
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(Icons.Default.Verified, contentDescription = null, modifier = Modifier.size(11.dp), tint = MaterialTheme.colorScheme.onSecondaryContainer)
                            Text("FSSAI", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSecondaryContainer)
                        }
                    }
                }
            }

            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = product.shgName,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.secondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = if (lang == AppLanguage.HI && !product.nameHi.isNullOrBlank()) product.nameHi else product.name,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${product.village}, ${product.district}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (product.approvalStatus != "APPROVED") {
                    PihuStatusChip(status = product.approvalStatus)
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "₹${product.priceInr.toInt()}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(product.unit, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    if (product.approvalStatus == "APPROVED" && product.stock > 0) {
                        IconButton(
                            onClick = onAddToCart,
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(Icons.Default.AddShoppingCart, contentDescription = "Add to bag", tint = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ProductDetailDialog(
    product: MarketplaceProduct,
    lang: AppLanguage,
    onDismiss: () -> Unit,
    onEnquire: () -> Unit,
    onAddToCart: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (lang == AppLanguage.HI && !product.nameHi.isNullOrBlank()) product.nameHi else product.name) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                PihuStatusChip(status = product.approvalStatus)
                Text("${lang.t("SHG / Seller", "SHG / विक्रेता")}: ${product.shgName} (${product.sellerName})", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                Text("${lang.t("Origin", "स्थान")}: ${product.village}, ${product.district}", style = MaterialTheme.typography.bodySmall)
                Text("${lang.t("Price", "मूल्य")}: ₹${product.priceInr.toInt()} / ${product.unit} • ${lang.t("Stock", "स्टॉक")}: ${product.stock}", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                Text(product.description, style = MaterialTheme.typography.bodySmall)
                if (product.specifications.isNotBlank()) {
                    Text("${lang.t("Specifications", "विवरण")}: ${product.specifications}", style = MaterialTheme.typography.bodySmall)
                }
                if (!product.mfgDate.isNullOrBlank() || !product.expiryDate.isNullOrBlank()) {
                    Text("Mfg: ${product.mfgDate ?: "-"} | Exp: ${product.expiryDate ?: "-"}", style = MaterialTheme.typography.bodySmall)
                }
                Text("${lang.t("Licence / Compliance", "लाइसेंस / अनुपालन")}: ${product.licenceInfo}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.secondary)
            }
        },
        confirmButton = {
            if (product.approvalStatus == "APPROVED" && product.stock > 0) {
                Button(onClick = onAddToCart) {
                    Text(lang.t("Add to Bag", "झोले में डालें"))
                }
            }
        },
        dismissButton = {
            Row {
                TextButton(onClick = onEnquire) { Text(lang.t("Enquire", "पूछताछ")) }
                TextButton(onClick = onDismiss) { Text(lang.t("Close", "बंद करें")) }
            }
        }
    )
}

@Composable
private fun CartCheckoutDialog(
    lang: AppLanguage,
    cart: List<CartItem>,
    defaultName: String,
    onUpdateQty: (String, Int) -> Unit,
    onDismiss: () -> Unit,
    onPlaceOrder: (String, String, String, String) -> Unit
) {
    var buyerName by remember { mutableStateOf(defaultName) }
    var phone by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var err by remember { mutableStateOf<String?>(null) }
    val total = cart.sumOf { it.product.priceInr * it.quantity }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(lang.t("Order Request Bag (No Payment)", "ऑर्डर अनुरोध झोला")) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (cart.isEmpty()) {
                    Text(lang.t("Your order request bag is empty.", "आपका झोला खाली है।"))
                } else {
                    cart.forEach { item ->
                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(Modifier.weight(1f)) {
                                Text(item.product.name, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                                Text("₹${item.product.priceInr.toInt()} x ${item.quantity}", style = MaterialTheme.typography.labelSmall)
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(onClick = { onUpdateQty(item.product.id, -1) }) {
                                    Icon(Icons.Default.Remove, contentDescription = "Decrease")
                                }
                                Text("${item.quantity}")
                                IconButton(onClick = { onUpdateQty(item.product.id, 1) }) {
                                    Icon(Icons.Default.Add, contentDescription = "Increase")
                                }
                            }
                        }
                    }
                    HorizontalDivider()
                    Text("${lang.t("Estimated Value", "अनुमानित राशि")}: ₹${total.toInt()} (${lang.t("Enquiry Only", "केवल अनुरोध")})", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    OutlinedTextField(value = buyerName, onValueChange = { buyerName = it }, label = { Text(lang.t("Your Name *", "नाम *")) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = phone, onValueChange = { phone = it.filter { c -> c.isDigit() }.take(10) }, label = { Text(lang.t("Phone *", "फ़ोन *")) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = address, onValueChange = { address = it }, label = { Text(lang.t("Village / Delivery Address *", "पता *")) }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = notes, onValueChange = { notes = it }, label = { Text(lang.t("Notes (Optional)", "टिप्पणी")) }, modifier = Modifier.fillMaxWidth())
                    if (err != null) Text(err!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            if (cart.isNotEmpty()) {
                Button(onClick = {
                    when {
                        buyerName.trim().length < 2 -> err = "Enter your name"
                        phone.trim().length < 10 -> err = "Enter 10-digit phone"
                        address.trim().length < 3 -> err = "Enter address"
                        else -> onPlaceOrder(buyerName.trim(), phone.trim(), address.trim(), notes.trim())
                    }
                }) { Text(lang.t("Submit Request", "अनुरोध भेजें")) }
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(lang.t("Close", "बंद करें")) } }
    )
}

@Composable
private fun OrderTrackingDialog(
    lang: AppLanguage,
    orders: List<OrderRequest>,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(lang.t("Order Request History", "ऑर्डर अनुरोध इतिहास")) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (orders.isEmpty()) {
                    Text(lang.t("No order requests placed yet.", "अभी कोई ऑर्डर अनुरोध नहीं है।"))
                } else {
                    orders.forEach { o ->
                        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)) {
                            Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("₹${o.totalAmountInr.toInt()} (${o.itemCount} items)", fontWeight = FontWeight.Bold)
                                    PihuStatusChip(status = o.status)
                                }
                                Text(o.itemsSummary.joinToString(", "), style = MaterialTheme.typography.bodySmall)
                                Text(o.deliveryVillageAddress, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text(lang.t("Close", "बंद करें")) } }
    )
}

@Composable
private fun SellerRegistrationDialog(
    lang: AppLanguage,
    existingSellers: List<SellerProfile>,
    defaultName: String,
    onDismiss: () -> Unit,
    onSubmit: (SellerProfile) -> Unit
) {
    var sellerName by remember { mutableStateOf(defaultName) }
    var shgName by remember { mutableStateOf("") }
    var village by remember { mutableStateOf("") }
    var block by remember { mutableStateOf("Barhi") }
    var district by remember { mutableStateOf("Hazaribagh") }
    var mobile by remember { mutableStateOf("") }
    var categoryFocus by remember { mutableStateOf("Mustard Oil and Edible Oils") }
    var fssaiNumber by remember { mutableStateOf("") }
    var hasFssai by remember { mutableStateOf(false) }
    var err by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(lang.t("Seller / SHG Registration", "विक्रेता / SHG पंजीकरण")) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (existingSellers.isNotEmpty()) {
                    Text(lang.t("Your Applications:", "आपके आवेदन:"), style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                    existingSellers.forEach { s ->
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(s.shgOrEnterpriseName, style = MaterialTheme.typography.bodySmall)
                            PihuStatusChip(status = s.status)
                        }
                    }
                    HorizontalDivider()
                }
                OutlinedTextField(value = sellerName, onValueChange = { sellerName = it }, label = { Text(lang.t("Contact Person *", "संपर्क व्यक्ति *")) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = shgName, onValueChange = { shgName = it }, label = { Text(lang.t("SHG / Enterprise Name *", "SHG / उद्यम का नाम *")) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = mobile, onValueChange = { mobile = it.filter { c -> c.isDigit() }.take(10) }, label = { Text(lang.t("Mobile *", "मोबाइल *")) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = village, onValueChange = { village = it }, label = { Text(lang.t("Village *", "गाँव *")) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = block, onValueChange = { block = it }, label = { Text(lang.t("Block *", "प्रखंड *")) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = district, onValueChange = { district = it }, label = { Text(lang.t("District *", "जिला *")) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = categoryFocus, onValueChange = { categoryFocus = it }, label = { Text(lang.t("Primary Category *", "मुख्य श्रेणी *")) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = hasFssai, onCheckedChange = { hasFssai = it })
                    Text(lang.t("FSSAI Licence Held (For Food Items)", "FSSAI लाइसेंस उपलब्ध (खाद्य उत्पादों हेतु)"), style = MaterialTheme.typography.bodySmall)
                }
                if (hasFssai) {
                    OutlinedTextField(value = fssaiNumber, onValueChange = { fssaiNumber = it }, label = { Text("FSSAI Licence No.") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                }
                if (err != null) Text(err!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }
        },
        confirmButton = {
            Button(onClick = {
                when {
                    sellerName.trim().length < 2 || shgName.trim().length < 2 -> err = "Enter seller & SHG name"
                    mobile.trim().length < 10 -> err = "Enter 10-digit mobile"
                    village.trim().length < 2 -> err = "Enter village"
                    else -> onSubmit(
                        SellerProfile(
                            sellerName = sellerName.trim(),
                            shgOrEnterpriseName = shgName.trim(),
                            village = village.trim(),
                            block = block.trim(),
                            district = district.trim(),
                            mobile = mobile.trim(),
                            categoryFocus = categoryFocus.trim(),
                            fssaiNumber = fssaiNumber.trim().ifBlank { null },
                            hasFssaiCompliance = hasFssai
                        )
                    )
                }
            }) { Text(lang.t("Submit", "जमा करें")) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(lang.t("Close", "बंद करें")) } }
    )
}

@Composable
private fun SubmitProductDialog(
    lang: AppLanguage,
    defaultSellerName: String,
    onDismiss: () -> Unit,
    onSubmit: (MarketplaceProduct) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var nameHi by remember { mutableStateOf("") }
    var shgName by remember { mutableStateOf("") }
    var category by remember { mutableStateOf(PihuConstants.PRODUCT_CATEGORIES[1].id) }
    var village by remember { mutableStateOf("") }
    var district by remember { mutableStateOf("Hazaribagh") }
    var price by remember { mutableStateOf("") }
    var unit by remember { mutableStateOf("1 Litre") }
    var stock by remember { mutableStateOf("20") }
    var description by remember { mutableStateOf("") }
    var specs by remember { mutableStateOf("") }
    var mfgDate by remember { mutableStateOf("") }
    var expiryDate by remember { mutableStateOf("") }
    var licenceInfo by remember { mutableStateOf("") }
    var fssaiCompliant by remember { mutableStateOf(false) }
    var imageUri by remember { mutableStateOf<String?>(null) }
    var err by remember { mutableStateOf<String?>(null) }

    val selectedCatSpec = PihuConstants.PRODUCT_CATEGORIES.firstOrNull { it.id == category }
    val requiresFssai = selectedCatSpec?.requiresFssai == true

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri -> if (uri != null) imageUri = uri.toString() }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(lang.t("Submit Product Listing", "उत्पाद सूची जमा करें")) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(PihuConstants.PRODUCT_CATEGORIES.drop(1)) { c ->
                        FilterChip(selected = category == c.id, onClick = { category = c.id }, label = { Text(lang.t(c.nameEn, c.nameHi)) })
                    }
                }
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text(lang.t("Product Name (EN) *", "उत्पाद का नाम *")) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = nameHi, onValueChange = { nameHi = it }, label = { Text(lang.t("Product Name (Hindi)", "हिन्दी नाम")) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = shgName, onValueChange = { shgName = it }, label = { Text(lang.t("SHG / Manufacturer Name *", "SHG / निर्माता नाम *")) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = village, onValueChange = { village = it }, label = { Text(lang.t("Village *", "गाँव *")) }, singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = district, onValueChange = { district = it }, label = { Text(lang.t("District *", "जिला *")) }, singleLine = true, modifier = Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = price, onValueChange = { price = it.filter { c -> c.isDigit() || c == '.' } }, label = { Text("Price (₹) *") }, singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = unit, onValueChange = { unit = it }, label = { Text("Unit *") }, singleLine = true, modifier = Modifier.weight(1f))
                }
                OutlinedTextField(value = stock, onValueChange = { stock = it.filter { c -> c.isDigit() } }, label = { Text(lang.t("Available Stock *", "उपलब्ध स्टॉक *")) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text(lang.t("Description *", "विवरण *")) }, minLines = 2, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = specs, onValueChange = { specs = it }, label = { Text(lang.t("Specifications", "विशेषताएँ")) }, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = mfgDate, onValueChange = { mfgDate = it }, label = { Text("Mfg Date") }, singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = expiryDate, onValueChange = { expiryDate = it }, label = { Text("Expiry Date") }, singleLine = true, modifier = Modifier.weight(1f))
                }
                OutlinedTextField(value = licenceInfo, onValueChange = { licenceInfo = it }, label = { Text(lang.t("FSSAI / Licence Info", "FSSAI / लाइसेंस विवरण")) }, modifier = Modifier.fillMaxWidth())
                if (requiresFssai) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = fssaiCompliant, onCheckedChange = { fssaiCompliant = it })
                        Text(
                            lang.t("Food item has valid FSSAI & labelling compliance (Required before admin sale approval)", "खाद्य उत्पाद में वैध FSSAI अनुपालन है"),
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
                OutlinedButton(
                    onClick = { photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(if (imageUri == null) lang.t("Pick Product Photo", "उत्पाद फोटो चुनें") else lang.t("Photo Selected ✓", "फोटो चयनित ✓"))
                }
                if (err != null) Text(err!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }
        },
        confirmButton = {
            Button(onClick = {
                val pVal = price.toDoubleOrNull() ?: -1.0
                val sVal = stock.toLongOrNull() ?: -1L
                when {
                    name.trim().length < 2 || shgName.trim().length < 2 -> err = "Enter product & SHG name"
                    village.trim().length < 2 -> err = "Enter village"
                    pVal < 0.0 || sVal < 0L -> err = "Enter valid price and stock"
                    description.trim().length < 2 -> err = "Enter description"
                    else -> onSubmit(
                        MarketplaceProduct(
                            sellerName = defaultSellerName.ifBlank { shgName.trim() },
                            shgName = shgName.trim(),
                            name = name.trim(),
                            nameHi = nameHi.trim().ifBlank { null },
                            description = description.trim(),
                            category = category,
                            village = village.trim(),
                            district = district.trim(),
                            priceInr = pVal,
                            unit = unit.trim(),
                            stock = sVal,
                            specifications = specs.trim(),
                            mfgDate = mfgDate.trim().ifBlank { null },
                            expiryDate = expiryDate.trim().ifBlank { null },
                            licenceInfo = licenceInfo.trim().ifBlank { if (requiresFssai) "FSSAI Pending Review" else "Rural Artisan Declaration" },
                            fssaiCompliant = fssaiCompliant,
                            requiresFssai = requiresFssai,
                            imageKey = imageUri
                        )
                    )
                }
            }) { Text(lang.t("Submit for Approval", "अनुमोदन हेतु भेजें")) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(lang.t("Cancel", "रद्द करें")) } }
    )
}
