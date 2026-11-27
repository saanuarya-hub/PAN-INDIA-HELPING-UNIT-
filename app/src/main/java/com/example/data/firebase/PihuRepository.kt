package com.example.data.firebase

import android.content.Context
import com.example.R
import com.example.data.model.ActivityLog
import com.example.data.model.EnquiryRecord
import com.example.data.model.MarketplaceProduct
import com.example.data.model.MemberRegistration
import com.example.data.model.OrderRequest
import com.example.data.model.SellerProfile
import com.example.data.model.SiteAnnouncement
import com.example.data.model.UserProfile
import com.example.data.model.UserRole
import com.example.data.model.VillageMotherGroup
import com.example.data.model.VmgMeeting
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot.ServerTimestampBehavior
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class PihuRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    companion object {
        const val BOOTSTRAP_ADMIN_EMAIL = "sandeepkmrds@gmail.com"
    }

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")

    private fun currentActorEmail(): String = auth.currentUser?.email.orEmpty()

    private fun isBootstrappedAdmin(): Boolean {
        val u = auth.currentUser ?: return false
        return u.isEmailVerified && u.email.equals(BOOTSTRAP_ADMIN_EMAIL, ignoreCase = true)
    }

    private fun <T> Flow<T>.logFirestoreErrors(uid: String, op: OperationType, path: String): Flow<T> =
        catch { error ->
            val fsErr = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (fsErr == null && error is CancellationException) throw error
            val exToLog = fsErr ?: (error as? Exception)
            if (exToLog != null && auth.currentUser?.uid == uid) {
                handleFirestoreError(exToLog, op, path)
            }
            throw error
        }

    // --- USER PROFILE & ROLE BOOTSTRAP ---

    suspend fun ensureUserProfile(uid: String, displayName: String, email: String): Result<UserProfile> {
        val path = "users/$uid"
        return try {
            val activeUid = requireUserId()
            check(activeUid == uid) { "User mismatch" }
            val userRef = db.collection("users").document(uid)
            val snap = userRef.get().await()
            if (snap.exists()) {
                val existing = snap.toObject(UserProfile::class.java, ServerTimestampBehavior.ESTIMATE)
                    ?: UserProfile(userId = uid, displayName = displayName, email = email)
                // Ensure bootstrapped super admin has /admins record
                if (isBootstrappedAdmin()) {
                    ensureAdminRecord(uid, email, UserRole.SUPER_ADMIN.name)
                }
                Result.success(existing)
            } else {
                val initialRole = if (isBootstrappedAdmin()) UserRole.SUPER_ADMIN.name else UserRole.REGISTERED_MEMBER.name
                val payload = mapOf(
                    "userId" to uid,
                    "displayName" to displayName.ifBlank { "PIHU Member" }.take(100),
                    "email" to email.take(150),
                    "role" to initialRole,
                    "preferredLanguage" to "EN",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                userRef.set(payload).await()
                if (isBootstrappedAdmin()) {
                    ensureAdminRecord(uid, email, UserRole.SUPER_ADMIN.name)
                }
                val created = userRef.get().await().toObject(UserProfile::class.java, ServerTimestampBehavior.ESTIMATE)
                    ?: UserProfile(userId = uid, displayName = displayName, email = email, role = initialRole)
                Result.success(created)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    private suspend fun ensureAdminRecord(uid: String, email: String, role: String) {
        val adminRef = db.collection("admins").document(uid)
        val snap = adminRef.get().await()
        if (!snap.exists()) {
            adminRef.set(
                mapOf(
                    "userId" to uid,
                    "email" to email.take(150),
                    "role" to role,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        }
    }

    fun observeUserProfile(uid: String): Flow<UserProfile?> = flow {
        val path = "users/$uid"
        emitAll(
            db.collection("users").document(uid)
                .snapshots()
                .map { it.toObject(UserProfile::class.java, ServerTimestampBehavior.ESTIMATE) }
                .logFirestoreErrors(uid, OperationType.GET, path)
        )
    }

    suspend fun updatePreferredLanguage(uid: String, langCode: String): Result<Unit> {
        val path = "users/$uid"
        return try {
            requireUserId()
            db.collection("users").document(uid).update(
                mapOf(
                    "preferredLanguage" to langCode,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    fun observeAllUsersForAdmin(uid: String): Flow<List<UserProfile>> = flow {
        val path = "users"
        emitAll(
            db.collection(path).snapshots()
                .map { it.toObjects(UserProfile::class.java, ServerTimestampBehavior.ESTIMATE) }
                .logFirestoreErrors(uid, OperationType.LIST, path)
        )
    }

    suspend fun updateUserRoleBySuperAdmin(
        targetUid: String,
        targetEmail: String,
        newRole: UserRole,
        assignedDistrict: String?,
        assignedBlock: String?
    ): Result<Unit> {
        val path = "users/$targetUid"
        return try {
            val actorUid = requireUserId()
            val updateMap = mutableMapOf<String, Any>(
                "role" to newRole.name,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (!assignedDistrict.isNullOrBlank()) updateMap["assignedDistrict"] = assignedDistrict.take(80)
            if (!assignedBlock.isNullOrBlank()) updateMap["assignedBlock"] = assignedBlock.take(80)
            db.collection("users").document(targetUid).update(updateMap).await()

            val adminDocRef = db.collection("admins").document(targetUid)
            if (newRole.isStaff) {
                val adminSnap = adminDocRef.get().await()
                if (adminSnap.exists()) {
                    adminDocRef.update(
                        mapOf(
                            "email" to targetEmail.ifBlank { "staff@pihu.org" }.take(150),
                            "role" to newRole.name,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                } else {
                    adminDocRef.set(
                        mapOf(
                            "userId" to targetUid,
                            "email" to targetEmail.ifBlank { "staff@pihu.org" }.take(150),
                            "role" to newRole.name,
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                }
            } else if (targetUid != actorUid) {
                val adminSnap = adminDocRef.get().await()
                if (adminSnap.exists()) {
                    adminDocRef.delete().await()
                }
            }

            logActivity(
                actorRole = UserRole.SUPER_ADMIN.name,
                action = "UPDATE_ROLE",
                targetType = "users",
                targetId = targetUid,
                summary = "Updated role for $targetEmail to ${newRole.name}"
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // --- MEMBER REGISTRATIONS ---

    fun observeMyRegistrations(uid: String): Flow<List<MemberRegistration>> = flow {
        val path = "member_registrations"
        emitAll(
            db.collection(path)
                .whereEqualTo("userId", uid)
                .snapshots()
                .map { it.toObjects(MemberRegistration::class.java, ServerTimestampBehavior.ESTIMATE) }
                .logFirestoreErrors(uid, OperationType.LIST, path)
        )
    }

    fun observeAllRegistrationsForAdmin(uid: String): Flow<List<MemberRegistration>> = flow {
        val path = "member_registrations"
        emitAll(
            db.collection(path)
                .snapshots()
                .map { it.toObjects(MemberRegistration::class.java, ServerTimestampBehavior.ESTIMATE) }
                .logFirestoreErrors(uid, OperationType.LIST, path)
        )
    }

    suspend fun submitMemberRegistration(reg: MemberRegistration): Result<String> {
        val path = "member_registrations"
        return try {
            val uid = requireUserId()
            require(reg.consentAccepted) { "Applicant consent is required" }
            require(reg.fullName.trim().length >= 2) { "Full name must be at least 2 characters" }
            require(reg.mobile.trim().length in 10..15) { "Valid mobile number required" }
            val docRef = db.collection(path).document()
            val today = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
            val sanitized = reg.copy(
                userId = uid,
                memberId = "",
                status = "PENDING",
                approvalHistory = listOf("$today: Application submitted by applicant")
            )
            docRef.set(sanitized.toCreateMap()).await()
            logActivity(
                actorRole = UserRole.REGISTERED_MEMBER.name,
                action = "SUBMIT_MEMBER_APPLICATION",
                targetType = "member_registrations",
                targetId = docRef.id,
                summary = "New member application submitted for ${reg.fullName} (${reg.village}, ${reg.block})"
            )
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun reviewMemberRegistration(
        registration: MemberRegistration,
        newStatus: String,
        note: String,
        actorRole: UserRole
    ): Result<Unit> {
        val path = "member_registrations/${registration.id}"
        return try {
            requireUserId()
            val today = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
            val assignedMemberId = if (newStatus == "APPROVED") {
                registration.memberId.ifBlank {
                    val suffix = registration.id.takeLast(4).uppercase(Locale.US).padStart(4, '0')
                    val distCode = registration.district.take(3).uppercase(Locale.US).ifBlank { "HZB" }
                    "PIHU-$distCode-2026-$suffix"
                }
            } else {
                registration.memberId
            }
            val newHistoryEntry = "$today: $newStatus by ${currentActorEmail().ifBlank { "Admin" }}" +
                if (note.isNotBlank()) " ($note)" else ""
            val updatedHistory = (registration.approvalHistory + newHistoryEntry).takeLast(20)
            val updates = mutableMapOf<String, Any>(
                "status" to newStatus,
                "memberId" to assignedMemberId,
                "approvedBy" to currentActorEmail().ifBlank { "Authorised Admin" }.take(120),
                "approvalHistory" to updatedHistory,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (note.isNotBlank()) {
                updates["approvalNote"] = note.take(300)
            }
            db.collection("member_registrations").document(registration.id).update(updates).await()
            logActivity(
                actorRole = actorRole.name,
                action = "REVIEW_MEMBER_$newStatus",
                targetType = "member_registrations",
                targetId = registration.id,
                summary = "${registration.fullName} -> $newStatus ($assignedMemberId)"
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun fetchMemberByQrCode(rawQrValue: String): Result<MemberRegistration> {
        val trimmed = rawQrValue.trim()
        val extractedId = if (trimmed.startsWith("PIHU|")) {
            trimmed.split("|")
                .firstOrNull { it.startsWith("DOC:") || it.startsWith("ID:") }
                ?.substringAfter(":")
                ?.trim()
                .orEmpty()
        } else {
            trimmed
        }

        if (extractedId.isBlank()) {
            return Result.failure(IllegalArgumentException("Scanned QR code is empty or invalid."))
        }

        val validDocIdRegex = Regex("^[a-zA-Z0-9_\\-]{1,128}$")
        val docPath = "member_registrations/$extractedId"
        return try {
            requireUserId()
            if (validDocIdRegex.matches(extractedId)) {
                val docSnap = db.collection("member_registrations").document(extractedId).get().await()
                if (docSnap.exists()) {
                    val member = docSnap.toObject(MemberRegistration::class.java, ServerTimestampBehavior.ESTIMATE)
                    if (member != null) {
                        return Result.success(member)
                    }
                }
            }

            // Fallback: lookup by assigned PIHU Member ID (e.g. PIHU-HZB-2026-XXXX)
            val querySnap = db.collection("member_registrations")
                .whereEqualTo("memberId", extractedId)
                .limit(1)
                .get()
                .await()
            val matched = querySnap.documents.firstOrNull()
                ?.toObject(MemberRegistration::class.java, ServerTimestampBehavior.ESTIMATE)
            if (matched != null) {
                Result.success(matched)
            } else {
                Result.failure(NoSuchElementException("No member record found for ID: $extractedId"))
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, docPath)
            Result.failure(e)
        }
    }

    // --- VILLAGE MOTHER GROUPS (VMG) ---

    fun observeVisibleVmgs(uid: String, isStaff: Boolean): Flow<List<VillageMotherGroup>> =
        if (isStaff) {
            flow {
                emitAll(
                    db.collection("vmgs").snapshots()
                        .map { it.toObjects(VillageMotherGroup::class.java, ServerTimestampBehavior.ESTIMATE) }
                        .logFirestoreErrors(uid, OperationType.LIST, "vmgs")
                )
            }
        } else {
            val approvedFlow = db.collection("vmgs")
                .whereEqualTo("status", "APPROVED")
                .snapshots()
                .map { it.toObjects(VillageMotherGroup::class.java, ServerTimestampBehavior.ESTIMATE) }
                .logFirestoreErrors(uid, OperationType.LIST, "vmgs")
            val ownFlow = db.collection("vmgs")
                .whereEqualTo("createdByUid", uid)
                .snapshots()
                .map { it.toObjects(VillageMotherGroup::class.java, ServerTimestampBehavior.ESTIMATE) }
                .logFirestoreErrors(uid, OperationType.LIST, "vmgs")
            combine(approvedFlow, ownFlow) { a, b ->
                (a + b).distinctBy { it.id }
            }
        }

    suspend fun createVmg(vmg: VillageMotherGroup, actorRole: UserRole): Result<String> {
        val path = "vmgs"
        return try {
            val uid = requireUserId()
            val docRef = db.collection(path).document()
            val clean = vmg.copy(
                createdByUid = uid,
                vmgCode = "",
                status = "PENDING"
            )
            docRef.set(clean.toCreateMap()).await()
            logActivity(
                actorRole = actorRole.name,
                action = "CREATE_VMG",
                targetType = "vmgs",
                targetId = docRef.id,
                summary = "Submitted VMG ${vmg.groupName} (${vmg.village}, ${vmg.block})"
            )
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun reviewVmg(vmg: VillageMotherGroup, newStatus: String, note: String, actorRole: UserRole): Result<Unit> {
        val path = "vmgs/${vmg.id}"
        return try {
            requireUserId()
            val assignedCode = if (newStatus == "APPROVED") {
                vmg.vmgCode.ifBlank {
                    "VMG-${vmg.district.take(3).uppercase(Locale.US).ifBlank { "HZB" }}-${vmg.id.takeLast(4).uppercase(Locale.US)}"
                }
            } else vmg.vmgCode
            val updates = mutableMapOf<String, Any>(
                "status" to newStatus,
                "vmgCode" to assignedCode,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (note.isNotBlank()) updates["approvalNote"] = note.take(300)
            db.collection("vmgs").document(vmg.id).update(updates).await()
            logActivity(
                actorRole = actorRole.name,
                action = "REVIEW_VMG_$newStatus",
                targetType = "vmgs",
                targetId = vmg.id,
                summary = "VMG ${vmg.groupName} -> $newStatus ($assignedCode)"
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun addMemberToVmg(vmg: VillageMotherGroup, memberLabel: String, actorRole: UserRole): Result<Unit> {
        val path = "vmgs/${vmg.id}"
        return try {
            requireUserId()
            val updatedList = (vmg.memberSummary + memberLabel.trim()).distinct().take(50)
            db.collection("vmgs").document(vmg.id).update(
                mapOf(
                    "memberSummary" to updatedList,
                    "memberCount" to updatedList.size.toLong(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            logActivity(
                actorRole = actorRole.name,
                action = "LINK_VMG_MEMBER",
                targetType = "vmgs",
                targetId = vmg.id,
                summary = "Added $memberLabel to ${vmg.groupName}"
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    fun observeVmgMeetings(vmgId: String, uid: String): Flow<List<VmgMeeting>> = flow {
        val path = "vmgs/$vmgId/meetings"
        emitAll(
            db.collection("vmgs").document(vmgId).collection("meetings")
                .snapshots()
                .map { it.toObjects(VmgMeeting::class.java, ServerTimestampBehavior.ESTIMATE) }
                .logFirestoreErrors(uid, OperationType.LIST, path)
        )
    }

    suspend fun addVmgMeeting(vmgId: String, meeting: VmgMeeting, actorRole: UserRole): Result<Unit> {
        val path = "vmgs/$vmgId/meetings"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("vmgs").document(vmgId).collection("meetings").document()
            val clean = meeting.copy(vmgId = vmgId, createdByUid = uid)
            docRef.set(clean.toCreateMap()).await()
            logActivity(
                actorRole = actorRole.name,
                action = "LOG_VMG_MEETING",
                targetType = "meetings",
                targetId = docRef.id,
                summary = "Meeting on ${meeting.meetingDate} (${meeting.attendeeCount} attendees)"
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    // --- SELLERS & PRODUCTS ---

    fun observeMySellerProfiles(uid: String): Flow<List<SellerProfile>> = flow {
        emitAll(
            db.collection("sellers").whereEqualTo("userId", uid).snapshots()
                .map { it.toObjects(SellerProfile::class.java, ServerTimestampBehavior.ESTIMATE) }
                .logFirestoreErrors(uid, OperationType.LIST, "sellers")
        )
    }

    fun observeAllSellersForAdmin(uid: String): Flow<List<SellerProfile>> = flow {
        emitAll(
            db.collection("sellers").snapshots()
                .map { it.toObjects(SellerProfile::class.java, ServerTimestampBehavior.ESTIMATE) }
                .logFirestoreErrors(uid, OperationType.LIST, "sellers")
        )
    }

    suspend fun submitSellerApplication(seller: SellerProfile, actorRole: UserRole): Result<Unit> {
        val path = "sellers"
        return try {
            val uid = requireUserId()
            val docRef = db.collection(path).document()
            docRef.set(seller.copy(userId = uid, status = "PENDING").toCreateMap()).await()
            logActivity(
                actorRole = actorRole.name,
                action = "SUBMIT_SELLER",
                targetType = "sellers",
                targetId = docRef.id,
                summary = "Seller registration for ${seller.shgOrEnterpriseName}"
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun reviewSeller(seller: SellerProfile, status: String, actorRole: UserRole): Result<Unit> {
        val path = "sellers/${seller.id}"
        return try {
            requireUserId()
            db.collection("sellers").document(seller.id).update(
                mapOf("status" to status, "updatedAt" to FieldValue.serverTimestamp())
            ).await()
            logActivity(
                actorRole = actorRole.name,
                action = "REVIEW_SELLER_$status",
                targetType = "sellers",
                targetId = seller.id,
                summary = "Seller ${seller.shgOrEnterpriseName} -> $status"
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    fun observeVisibleProducts(uid: String, isStaff: Boolean): Flow<List<MarketplaceProduct>> =
        if (isStaff) {
            flow {
                emitAll(
                    db.collection("products").snapshots()
                        .map { it.toObjects(MarketplaceProduct::class.java, ServerTimestampBehavior.ESTIMATE) }
                        .logFirestoreErrors(uid, OperationType.LIST, "products")
                )
            }
        } else {
            val approved = db.collection("products")
                .whereEqualTo("approvalStatus", "APPROVED")
                .snapshots()
                .map { it.toObjects(MarketplaceProduct::class.java, ServerTimestampBehavior.ESTIMATE) }
                .logFirestoreErrors(uid, OperationType.LIST, "products")
            val mine = db.collection("products")
                .whereEqualTo("sellerUid", uid)
                .snapshots()
                .map { it.toObjects(MarketplaceProduct::class.java, ServerTimestampBehavior.ESTIMATE) }
                .logFirestoreErrors(uid, OperationType.LIST, "products")
            combine(approved, mine) { a, b -> (a + b).distinctBy { it.id } }
        }

    suspend fun submitProduct(product: MarketplaceProduct, actorRole: UserRole): Result<Unit> {
        val path = "products"
        return try {
            val uid = requireUserId()
            val docRef = db.collection(path).document()
            val clean = product.copy(sellerUid = uid, approvalStatus = "PENDING")
            docRef.set(clean.toCreateMap()).await()
            logActivity(
                actorRole = actorRole.name,
                action = "SUBMIT_PRODUCT",
                targetType = "products",
                targetId = docRef.id,
                summary = "Submitted product ${product.name} (${product.village})"
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun reviewProduct(
        product: MarketplaceProduct,
        approvalStatus: String,
        fssaiCompliant: Boolean,
        licenceInfo: String,
        actorRole: UserRole
    ): Result<Unit> {
        val path = "products/${product.id}"
        return try {
            requireUserId()
            if (product.requiresFssai && approvalStatus == "APPROVED" && !fssaiCompliant) {
                return Result.failure(IllegalArgumentException("Food products require verified FSSAI compliance before approval."))
            }
            db.collection("products").document(product.id).update(
                mapOf(
                    "approvalStatus" to approvalStatus,
                    "fssaiCompliant" to fssaiCompliant,
                    "licenceInfo" to licenceInfo.take(200),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            logActivity(
                actorRole = actorRole.name,
                action = "REVIEW_PRODUCT_$approvalStatus",
                targetType = "products",
                targetId = product.id,
                summary = "Product ${product.name} -> $approvalStatus"
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun seedPilotCatalogForAdmin(actorRole: UserRole): Result<Unit> {
        val path = "products"
        return try {
            val uid = requireUserId()
            val existing = db.collection(path).limit(1).get().await()
            if (!existing.isEmpty) return Result.success(Unit)

            val starter = listOf(
                MarketplaceProduct(
                    sellerUid = uid,
                    sellerName = "Maa Sarna SHG (Pilot Sample)",
                    shgName = "Maa Sarna SHG, Barhi",
                    name = "Barhi Kacchi Ghani Mustard Oil",
                    nameHi = "बरही कच्ची घानी सरसों तेल",
                    description = "Cold-pressed yellow mustard oil produced by rural women SHG unit in Barhi, Hazaribagh. Packed in food-grade glass bottle.",
                    category = "Mustard Oil and Edible Oils",
                    village = "Konra, Barhi",
                    district = "Hazaribagh",
                    priceInr = 240.0,
                    unit = "1 Litre",
                    stock = 30L,
                    specifications = "Cold-pressed single extraction, sealed cap",
                    mfgDate = "2026-11",
                    expiryDate = "2027-05",
                    licenceInfo = "FSSAI Compliance Verified (Pilot Label)",
                    fssaiCompliant = true,
                    requiresFssai = true,
                    imageKey = "mustard_oil",
                    approvalStatus = "APPROVED"
                ),
                MarketplaceProduct(
                    sellerUid = uid,
                    sellerName = "Parvati Devi Artisan Collective",
                    shgName = "Katkamsandi Sohrai Cluster",
                    name = "Sohrai Hand-Painted Khadi Stole",
                    nameHi = "सोहराय हस्तनिर्मित खादी दुपट्टा",
                    description = "Traditional Jharkhand Sohrai mural motifs painted with natural earth pigments on unbleached handspun khadi cotton.",
                    category = "Handicrafts",
                    village = "Pelawal, Katkamsandi",
                    district = "Hazaribagh",
                    priceInr = 650.0,
                    unit = "1 Piece (2.1m)",
                    stock = 18L,
                    specifications = "Handspun cotton khadi, natural ochre & charcoal pigments",
                    licenceInfo = "Artisan Origin Declaration Verified",
                    fssaiCompliant = false,
                    requiresFssai = false,
                    imageKey = "sohrai_stole",
                    approvalStatus = "APPROVED"
                ),
                MarketplaceProduct(
                    sellerUid = uid,
                    sellerName = "Chauparan Vanopaj Samuh",
                    shgName = "Chauparan Mahila Vanopaj SHG",
                    name = "Chauparan Wild Sal Blossom Honey",
                    nameHi = "चौपारण वन साल पुष्प शहद",
                    description = "Forest-gathered multi-floral honey harvested sustainably by tribal SHG collectors in Chauparan plateau.",
                    category = "Food Processing Products",
                    village = "Chordi, Chauparan",
                    district = "Hazaribagh",
                    priceInr = 380.0,
                    unit = "500 g",
                    stock = 22L,
                    specifications = "Hygienic mesh-filtered, moisture tested",
                    mfgDate = "2026-10",
                    expiryDate = "2028-04",
                    licenceInfo = "FSSAI Compliance Verified (Pilot Label)",
                    fssaiCompliant = true,
                    requiresFssai = true,
                    imageKey = "forest_honey",
                    approvalStatus = "APPROVED"
                ),
                MarketplaceProduct(
                    sellerUid = uid,
                    sellerName = "Ichak Annapurna SHG",
                    shgName = "Ichak Millet Women Group",
                    name = "Stone-Ground Jharkhand Madua (Ragi) Flour",
                    nameHi = "इचाक चक्की पिसा मड़ुआ (रागी) आटा",
                    description = "Nutritious finger millet flour sourced from Hazaribagh rain-fed farms and milled by village women enterprises.",
                    category = "Flour and Grain Products",
                    village = "Ichak",
                    district = "Hazaribagh",
                    priceInr = 110.0,
                    unit = "1 kg",
                    stock = 45L,
                    specifications = "Whole grain stone-milled, hygienic pouch",
                    mfgDate = "2026-11",
                    expiryDate = "2027-03",
                    licenceInfo = "FSSAI Compliance Verified (Pilot Label)",
                    fssaiCompliant = true,
                    requiresFssai = true,
                    imageKey = "madua_flour",
                    approvalStatus = "APPROVED"
                )
            )
            starter.forEach { prod ->
                db.collection(path).document().set(prod.toCreateMap()).await()
            }
            logActivity(
                actorRole = actorRole.name,
                action = "SEED_PILOT_CATALOG",
                targetType = "products",
                targetId = "starter_batch",
                summary = "Seeded 4 Hazaribagh pilot marketplace listings"
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    // --- ORDERS & ENQUIRIES ---

    fun observeOrders(uid: String, isStaff: Boolean): Flow<List<OrderRequest>> = flow {
        val query = if (isStaff) {
            db.collection("orders")
        } else {
            db.collection("orders").whereEqualTo("buyerUid", uid)
        }
        emitAll(
            query.snapshots()
                .map { it.toObjects(OrderRequest::class.java, ServerTimestampBehavior.ESTIMATE) }
                .logFirestoreErrors(uid, OperationType.LIST, "orders")
        )
    }

    suspend fun placeOrderRequest(order: OrderRequest): Result<String> {
        val path = "orders"
        return try {
            val uid = requireUserId()
            val docRef = db.collection(path).document()
            val clean = order.copy(
                buyerUid = uid,
                status = "REQUESTED",
                paymentMode = "ENQUIRY_ONLY"
            )
            docRef.set(clean.toCreateMap()).await()
            logActivity(
                actorRole = UserRole.REGISTERED_MEMBER.name,
                action = "PLACE_ORDER_REQUEST",
                targetType = "orders",
                targetId = docRef.id,
                summary = "Order enquiry (${order.itemCount} items, ₹${order.totalAmountInr.toInt()})"
            )
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateOrderStatus(orderId: String, newStatus: String, actorRole: UserRole): Result<Unit> {
        val path = "orders/$orderId"
        return try {
            requireUserId()
            db.collection("orders").document(orderId).update(
                mapOf(
                    "status" to newStatus,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            logActivity(
                actorRole = actorRole.name,
                action = "UPDATE_ORDER_STATUS",
                targetType = "orders",
                targetId = orderId,
                summary = "Order $orderId -> $newStatus"
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    fun observeEnquiries(uid: String, isStaff: Boolean): Flow<List<EnquiryRecord>> = flow {
        val query = if (isStaff) {
            db.collection("enquiries")
        } else {
            db.collection("enquiries").whereEqualTo("userId", uid)
        }
        emitAll(
            query.snapshots()
                .map { it.toObjects(EnquiryRecord::class.java, ServerTimestampBehavior.ESTIMATE) }
                .logFirestoreErrors(uid, OperationType.LIST, "enquiries")
        )
    }

    suspend fun submitEnquiry(enquiry: EnquiryRecord): Result<Unit> {
        val path = "enquiries"
        return try {
            val uid = requireUserId()
            val docRef = db.collection(path).document()
            docRef.set(enquiry.copy(userId = uid, status = "OPEN").toCreateMap()).await()
            logActivity(
                actorRole = UserRole.REGISTERED_MEMBER.name,
                action = "SUBMIT_ENQUIRY",
                targetType = "enquiries",
                targetId = docRef.id,
                summary = "${enquiry.enquiryType}: ${enquiry.subject}"
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun replyEnquiry(enquiryId: String, status: String, reply: String, actorRole: UserRole): Result<Unit> {
        val path = "enquiries/$enquiryId"
        return try {
            requireUserId()
            db.collection("enquiries").document(enquiryId).update(
                mapOf(
                    "status" to status,
                    "adminReply" to reply.take(500),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            logActivity(
                actorRole = actorRole.name,
                action = "REPLY_ENQUIRY",
                targetType = "enquiries",
                targetId = enquiryId,
                summary = "Enquiry $enquiryId -> $status"
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // --- SITE ANNOUNCEMENTS (CMS) & ACTIVITY LOGS ---

    fun observeAnnouncements(uid: String, isStaff: Boolean): Flow<List<SiteAnnouncement>> = flow {
        val query = if (isStaff) {
            db.collection("site_announcements")
        } else {
            db.collection("site_announcements").whereEqualTo("published", true)
        }
        emitAll(
            query.snapshots()
                .map { it.toObjects(SiteAnnouncement::class.java, ServerTimestampBehavior.ESTIMATE) }
                .logFirestoreErrors(uid, OperationType.LIST, "site_announcements")
        )
    }

    suspend fun publishAnnouncement(announcement: SiteAnnouncement, actorRole: UserRole): Result<Unit> {
        val path = "site_announcements"
        return try {
            val uid = requireUserId()
            val docRef = db.collection(path).document()
            docRef.set(announcement.copy(authorUid = uid).toCreateMap()).await()
            logActivity(
                actorRole = actorRole.name,
                action = "PUBLISH_ANNOUNCEMENT",
                targetType = "site_announcements",
                targetId = docRef.id,
                summary = "Published: ${announcement.titleEn}"
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    fun observeActivityLogs(uid: String): Flow<List<ActivityLog>> = flow {
        val path = "activity_logs"
        emitAll(
            db.collection(path).snapshots()
                .map { it.toObjects(ActivityLog::class.java, ServerTimestampBehavior.ESTIMATE) }
                .logFirestoreErrors(uid, OperationType.LIST, path)
        )
    }

    private suspend fun logActivity(
        actorRole: String,
        action: String,
        targetType: String,
        targetId: String,
        summary: String
    ) {
        val uid = auth.currentUser?.uid ?: return
        val log = ActivityLog(
            actorUid = uid,
            actorEmail = currentActorEmail().take(150),
            actorRole = actorRole.take(40),
            action = action.take(80),
            targetType = targetType.take(60),
            targetId = targetId.take(128),
            summary = summary.take(300)
        )
        runCatching {
            db.collection("activity_logs").document().set(log.toCreateMap()).await()
        }
    }
}
