package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.firebase.PihuRepository
import com.example.data.model.ActivityLog
import com.example.data.model.CartItem
import com.example.data.model.EnquiryRecord
import com.example.data.model.MarketplaceProduct
import com.example.data.model.MemberRegistration
import com.example.data.model.OrderRequest
import com.example.data.model.SellerProfile
import com.example.data.model.SiteAnnouncement
import com.example.data.model.UiState
import com.example.data.model.UserProfile
import com.example.data.model.UserRole
import com.example.data.model.VillageMotherGroup
import com.example.data.model.VmgMeeting
import com.example.localization.AppLanguage
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class PihuViewModel(
    private val repository: PihuRepository,
    val currentUserId: String,
    val currentUserEmail: String,
    val currentUserName: String
) : ViewModel() {

    companion object {
        private const val TAG = "PihuViewModel"
        private const val STOP_TIMEOUT_MS = 5000L
    }

    private val _language = MutableStateFlow(AppLanguage.EN)
    val language: StateFlow<AppLanguage> = _language.asStateFlow()

    private val _cart = MutableStateFlow<List<CartItem>>(emptyList())
    val cart: StateFlow<List<CartItem>> = _cart.asStateFlow()

    private val _feedbackMessage = MutableStateFlow<String?>(null)
    val feedbackMessage: StateFlow<String?> = _feedbackMessage.asStateFlow()

    private val _selectedVmgId = MutableStateFlow<String?>(null)
    val selectedVmgId: StateFlow<String?> = _selectedVmgId.asStateFlow()

    private val _scannedMemberState = MutableStateFlow<UiState<MemberRegistration?>?>(null)
    val scannedMemberState: StateFlow<UiState<MemberRegistration?>?> = _scannedMemberState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.ensureUserProfile(currentUserId, currentUserName, currentUserEmail)
                .onSuccess { profile ->
                    _language.value = if (profile.preferredLanguage == "HI") AppLanguage.HI else AppLanguage.EN
                }
                .onFailure { err ->
                    Log.w(TAG, "Profile bootstrap failed: ${err.message}")
                }
        }
    }

    private fun <T> Flow<T>.toUiState(label: String): StateFlow<UiState<T>> =
        map<T, UiState<T>> { UiState.Success(it) }
            .catch { error ->
                val fsErr = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (fsErr == null && error is CancellationException) throw error
                val root = fsErr ?: error
                Log.w(TAG, "Error observing $label", root)
                emit(UiState.Error(root.localizedMessage ?: "Failed to load $label"))
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), UiState.Loading)

    val userProfile: StateFlow<UiState<UserProfile?>> =
        repository.observeUserProfile(currentUserId).toUiState("user profile")

    private val isStaffFlow: Flow<Boolean> = userProfile.map { state ->
        when (state) {
            is UiState.Success -> {
                val role = state.data?.resolvedRole() ?: UserRole.REGISTERED_MEMBER
                role.isStaff || currentUserEmail.equals(PihuRepository.BOOTSTRAP_ADMIN_EMAIL, ignoreCase = true)
            }
            else -> currentUserEmail.equals(PihuRepository.BOOTSTRAP_ADMIN_EMAIL, ignoreCase = true)
        }
    }.distinctUntilChanged()

    val currentRole: StateFlow<UserRole> = userProfile.map { state ->
        when (state) {
            is UiState.Success -> {
                state.data?.resolvedRole()
                    ?: if (currentUserEmail.equals(PihuRepository.BOOTSTRAP_ADMIN_EMAIL, ignoreCase = true)) {
                        UserRole.SUPER_ADMIN
                    } else UserRole.REGISTERED_MEMBER
            }
            else -> if (currentUserEmail.equals(PihuRepository.BOOTSTRAP_ADMIN_EMAIL, ignoreCase = true)) {
                UserRole.SUPER_ADMIN
            } else UserRole.REGISTERED_MEMBER
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), UserRole.REGISTERED_MEMBER)

    val myRegistrations: StateFlow<UiState<List<MemberRegistration>>> =
        repository.observeMyRegistrations(currentUserId).toUiState("my registrations")

    val adminRegistrations: StateFlow<UiState<List<MemberRegistration>>> =
        isStaffFlow.flatMapLatest { staff ->
            if (staff) repository.observeAllRegistrationsForAdmin(currentUserId)
            else repository.observeMyRegistrations(currentUserId)
        }.toUiState("member records")

    val vmgs: StateFlow<UiState<List<VillageMotherGroup>>> =
        isStaffFlow.flatMapLatest { staff ->
            repository.observeVisibleVmgs(currentUserId, staff)
        }.toUiState("village mother groups")

    val selectedVmgMeetings: StateFlow<UiState<List<VmgMeeting>>> =
        _selectedVmgId.flatMapLatest { vmgId ->
            if (vmgId.isNullOrBlank()) flowOf(emptyList())
            else repository.observeVmgMeetings(vmgId, currentUserId)
        }.toUiState("VMG meetings")

    val products: StateFlow<UiState<List<MarketplaceProduct>>> =
        isStaffFlow.flatMapLatest { staff ->
            repository.observeVisibleProducts(currentUserId, staff)
        }.toUiState("marketplace products")

    val sellers: StateFlow<UiState<List<SellerProfile>>> =
        isStaffFlow.flatMapLatest { staff ->
            if (staff) repository.observeAllSellersForAdmin(currentUserId)
            else repository.observeMySellerProfiles(currentUserId)
        }.toUiState("seller profiles")

    val orders: StateFlow<UiState<List<OrderRequest>>> =
        isStaffFlow.flatMapLatest { staff ->
            repository.observeOrders(currentUserId, staff)
        }.toUiState("orders")

    val enquiries: StateFlow<UiState<List<EnquiryRecord>>> =
        isStaffFlow.flatMapLatest { staff ->
            repository.observeEnquiries(currentUserId, staff)
        }.toUiState("enquiries")

    val announcements: StateFlow<UiState<List<SiteAnnouncement>>> =
        isStaffFlow.flatMapLatest { staff ->
            repository.observeAnnouncements(currentUserId, staff)
        }.toUiState("announcements")

    val adminUsers: StateFlow<UiState<List<UserProfile>>> =
        isStaffFlow.flatMapLatest { staff ->
            if (staff) repository.observeAllUsersForAdmin(currentUserId)
            else flowOf(emptyList())
        }.toUiState("users")

    val activityLogs: StateFlow<UiState<List<ActivityLog>>> =
        isStaffFlow.flatMapLatest { staff ->
            if (staff) repository.observeActivityLogs(currentUserId)
            else flowOf(emptyList())
        }.toUiState("activity logs")

    fun toggleLanguage() {
        val next = if (_language.value == AppLanguage.EN) AppLanguage.HI else AppLanguage.EN
        _language.value = next
        viewModelScope.launch {
            repository.updatePreferredLanguage(currentUserId, next.code)
        }
    }

    fun selectVmg(vmgId: String?) {
        _selectedVmgId.value = vmgId
    }

    fun clearFeedback() {
        _feedbackMessage.value = null
    }

    fun showFeedback(msg: String) {
        _feedbackMessage.value = msg
    }

    fun submitMemberRegistration(reg: MemberRegistration, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            repository.submitMemberRegistration(reg)
                .onSuccess {
                    _feedbackMessage.value = if (_language.value == AppLanguage.HI)
                        "सदस्य आवेदन सफलतापूर्वक जमा हुआ (प्रशासक समीक्षा लंबित)।"
                    else "Member application submitted for administrator verification."
                    onSuccess()
                }
                .onFailure {
                    _feedbackMessage.value = it.localizedMessage ?: "Submission failed"
                }
        }
    }

    fun reviewMember(reg: MemberRegistration, status: String, note: String) {
        viewModelScope.launch {
            repository.reviewMemberRegistration(reg, status, note, currentRole.value)
                .onSuccess {
                    _feedbackMessage.value = "${reg.fullName} updated to $status"
                    val currentScanned = (_scannedMemberState.value as? UiState.Success)?.data
                    if (currentScanned?.id == reg.id) {
                        lookupMemberByQr(reg.id)
                    }
                }
                .onFailure {
                    _feedbackMessage.value = it.localizedMessage ?: "Failed to update member"
                }
        }
    }

    fun lookupMemberByQr(rawQrValue: String) {
        _scannedMemberState.value = UiState.Loading
        viewModelScope.launch {
            repository.fetchMemberByQrCode(rawQrValue)
                .onSuccess { member ->
                    _scannedMemberState.value = UiState.Success(member)
                }
                .onFailure { err ->
                    _scannedMemberState.value = UiState.Error(
                        err.localizedMessage ?: "Unable to retrieve member profile"
                    )
                }
        }
    }

    fun clearScannedMember() {
        _scannedMemberState.value = null
    }

    fun createVmg(vmg: VillageMotherGroup, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            repository.createVmg(vmg, currentRole.value)
                .onSuccess {
                    _feedbackMessage.value = if (_language.value == AppLanguage.HI)
                        "ग्राम मातृ समूह (VMG) आवेदन जमा किया गया।"
                    else "Village Mother Group application submitted."
                    onSuccess()
                }
                .onFailure {
                    _feedbackMessage.value = it.localizedMessage ?: "Failed to create VMG"
                }
        }
    }

    fun reviewVmg(vmg: VillageMotherGroup, status: String, note: String) {
        viewModelScope.launch {
            repository.reviewVmg(vmg, status, note, currentRole.value)
                .onSuccess { _feedbackMessage.value = "${vmg.groupName} -> $status" }
                .onFailure { _feedbackMessage.value = it.localizedMessage ?: "Update failed" }
        }
    }

    fun addMemberToVmg(vmg: VillageMotherGroup, memberLabel: String) {
        if (memberLabel.isBlank()) return
        viewModelScope.launch {
            repository.addMemberToVmg(vmg, memberLabel, currentRole.value)
                .onSuccess { _feedbackMessage.value = "Member linked to ${vmg.groupName}" }
                .onFailure { _feedbackMessage.value = it.localizedMessage ?: "Failed to link member" }
        }
    }

    fun addVmgMeeting(vmgId: String, meeting: VmgMeeting, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            repository.addVmgMeeting(vmgId, meeting, currentRole.value)
                .onSuccess {
                    _feedbackMessage.value = "Meeting & resolution logged."
                    onSuccess()
                }
                .onFailure { _feedbackMessage.value = it.localizedMessage ?: "Failed to save meeting" }
        }
    }

    fun submitSeller(seller: SellerProfile, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            repository.submitSellerApplication(seller, currentRole.value)
                .onSuccess {
                    _feedbackMessage.value = "Seller application submitted for review."
                    onSuccess()
                }
                .onFailure { _feedbackMessage.value = it.localizedMessage ?: "Failed to submit seller" }
        }
    }

    fun reviewSeller(seller: SellerProfile, status: String) {
        viewModelScope.launch {
            repository.reviewSeller(seller, status, currentRole.value)
                .onSuccess { _feedbackMessage.value = "Seller ${seller.shgOrEnterpriseName} -> $status" }
                .onFailure { _feedbackMessage.value = it.localizedMessage ?: "Update failed" }
        }
    }

    fun submitProduct(product: MarketplaceProduct, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            repository.submitProduct(product, currentRole.value)
                .onSuccess {
                    _feedbackMessage.value = "Product submitted for admin & FSSAI review."
                    onSuccess()
                }
                .onFailure { _feedbackMessage.value = it.localizedMessage ?: "Failed to submit product" }
        }
    }

    fun reviewProduct(product: MarketplaceProduct, status: String, fssaiOk: Boolean, licenceInfo: String) {
        viewModelScope.launch {
            repository.reviewProduct(product, status, fssaiOk, licenceInfo, currentRole.value)
                .onSuccess { _feedbackMessage.value = "${product.name} -> $status" }
                .onFailure { _feedbackMessage.value = it.localizedMessage ?: "Review failed" }
        }
    }

    fun seedPilotCatalog() {
        viewModelScope.launch {
            repository.seedPilotCatalogForAdmin(currentRole.value)
                .onSuccess { _feedbackMessage.value = "Hazaribagh pilot catalog initialized." }
                .onFailure { _feedbackMessage.value = it.localizedMessage ?: "Seed failed" }
        }
    }

    fun addToCart(product: MarketplaceProduct) {
        val current = _cart.value.toMutableList()
        val idx = current.indexOfFirst { it.product.id == product.id }
        if (idx >= 0) {
            val item = current[idx]
            if (item.quantity < product.stock.toInt().coerceAtLeast(1)) {
                current[idx] = item.copy(quantity = item.quantity + 1)
            }
        } else {
            current.add(CartItem(product, 1))
        }
        _cart.value = current
        _feedbackMessage.value = "${product.name} added to order request bag"
    }

    fun updateCartQuantity(productId: String, delta: Int) {
        val current = _cart.value.toMutableList()
        val idx = current.indexOfFirst { it.product.id == productId }
        if (idx >= 0) {
            val nextQty = current[idx].quantity + delta
            if (nextQty <= 0) current.removeAt(idx)
            else current[idx] = current[idx].copy(quantity = nextQty)
            _cart.value = current
        }
    }

    fun placeOrderRequest(buyerName: String, phone: String, address: String, notes: String, onSuccess: () -> Unit = {}) {
        val items = _cart.value
        if (items.isEmpty()) return
        val total = items.sumOf { it.product.priceInr * it.quantity }
        val count = items.sumOf { it.quantity }.toLong()
        val summary = items.map { "${it.product.name} x ${it.quantity} (${it.product.unit})" }.take(30)
        viewModelScope.launch {
            repository.placeOrderRequest(
                OrderRequest(
                    buyerUid = currentUserId,
                    buyerName = buyerName,
                    buyerPhone = phone,
                    deliveryVillageAddress = address,
                    itemsSummary = summary,
                    totalAmountInr = total,
                    itemCount = count,
                    notes = notes.ifBlank { null }
                )
            ).onSuccess {
                _cart.value = emptyList()
                _feedbackMessage.value = "Order request placed (Enquiry mode; no online payment charged)."
                onSuccess()
            }.onFailure {
                _feedbackMessage.value = it.localizedMessage ?: "Failed to place order request"
            }
        }
    }

    fun updateOrderStatus(orderId: String, status: String) {
        viewModelScope.launch {
            repository.updateOrderStatus(orderId, status, currentRole.value)
                .onSuccess { _feedbackMessage.value = "Order updated to $status" }
                .onFailure { _feedbackMessage.value = it.localizedMessage ?: "Failed to update order" }
        }
    }

    fun submitEnquiry(enquiry: EnquiryRecord, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            repository.submitEnquiry(enquiry)
                .onSuccess {
                    _feedbackMessage.value = "Enquiry submitted to PIHU desk."
                    onSuccess()
                }
                .onFailure { _feedbackMessage.value = it.localizedMessage ?: "Failed to send enquiry" }
        }
    }

    fun replyEnquiry(enquiryId: String, status: String, reply: String) {
        viewModelScope.launch {
            repository.replyEnquiry(enquiryId, status, reply, currentRole.value)
                .onSuccess { _feedbackMessage.value = "Enquiry updated." }
                .onFailure { _feedbackMessage.value = it.localizedMessage ?: "Failed to update enquiry" }
        }
    }

    fun publishAnnouncement(titleEn: String, titleHi: String, bodyEn: String, bodyHi: String, tag: String) {
        viewModelScope.launch {
            repository.publishAnnouncement(
                SiteAnnouncement(
                    titleEn = titleEn,
                    titleHi = titleHi.ifBlank { titleEn },
                    bodyEn = bodyEn,
                    bodyHi = bodyHi.ifBlank { bodyEn },
                    tag = tag.ifBlank { "NOTICE" },
                    published = true,
                    authorUid = currentUserId
                ),
                currentRole.value
            ).onSuccess { _feedbackMessage.value = "Announcement published." }
                .onFailure { _feedbackMessage.value = it.localizedMessage ?: "Publish failed" }
        }
    }

    fun assignUserRole(targetUid: String, email: String, role: UserRole, district: String?, block: String?) {
        viewModelScope.launch {
            repository.updateUserRoleBySuperAdmin(targetUid, email, role, district, block)
                .onSuccess { _feedbackMessage.value = "Role assigned: ${role.titleEn}" }
                .onFailure { _feedbackMessage.value = it.localizedMessage ?: "Role assignment failed" }
        }
    }
}
