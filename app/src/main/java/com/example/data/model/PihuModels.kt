package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

enum class UserRole(val titleEn: String, val titleHi: String, val isStaff: Boolean) {
    SUPER_ADMIN("Super Administrator", "सुपर एडमिनिस्ट्रेटर", true),
    DISTRICT_ADMIN("District Administrator", "जिला एडमिनिस्ट्रेटर", true),
    BLOCK_COORDINATOR("Block Coordinator", "प्रखंड समन्वयक", true),
    PANCHAYAT_COORDINATOR("Panchayat / Village Coordinator", "पंचायत / ग्राम समन्वयक", true),
    VMG_ADMIN("VMG Administrator", "वीएमजी प्रशासक", true),
    REGISTERED_MEMBER("Registered Member", "पंजीकृत सदस्य", false),
    SELLER_ENTREPRENEUR("Seller / Entrepreneur", "विक्रेता / उद्यमी", false);

    companion object {
        fun fromRaw(raw: String?): UserRole =
            entries.firstOrNull { it.name == raw } ?: REGISTERED_MEMBER
    }
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val email: String = "",
    val role: String = UserRole.REGISTERED_MEMBER.name,
    val preferredLanguage: String = "EN",
    val assignedDistrict: String? = null,
    val assignedBlock: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun resolvedRole(): UserRole = UserRole.fromRaw(role)
}

@Keep
@IgnoreExtraProperties
data class MemberRegistration(
    @DocumentId val id: String = "",
    val userId: String = "",
    val memberId: String = "",
    val fullName: String = "",
    val guardianName: String = "",
    val gender: String = "",
    val dob: String = "",
    val mobile: String = "",
    val email: String? = null,
    val aadhaarConsent: Boolean = false,
    val aadhaarLast4: String? = null,
    val address: String = "",
    val state: String = "Jharkhand",
    val district: String = "Hazaribagh",
    val block: String = "",
    val panchayat: String = "",
    val village: String = "",
    val pinCode: String = "",
    val occupation: String = "",
    val shgName: String? = null,
    val membershipCategory: String = "",
    val skillsInterests: String = "",
    val bankDetailsConsent: Boolean = false,
    val bankAccountMasked: String? = null,
    val ifscCode: String? = null,
    val photoUri: String? = null,
    val consentAccepted: Boolean = false,
    val status: String = "PENDING",
    val approvalNote: String? = null,
    val approvedBy: String? = null,
    val approvalHistory: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toCreateMap(): Map<String, Any> {
        val raw = mapOf(
            "userId" to userId,
            "memberId" to memberId,
            "fullName" to fullName,
            "guardianName" to guardianName,
            "gender" to gender,
            "dob" to dob,
            "mobile" to mobile,
            "email" to email?.takeIf { it.isNotBlank() },
            "aadhaarConsent" to aadhaarConsent,
            "aadhaarLast4" to aadhaarLast4?.takeIf { it.isNotBlank() },
            "address" to address,
            "state" to state,
            "district" to district,
            "block" to block,
            "panchayat" to panchayat,
            "village" to village,
            "pinCode" to pinCode,
            "occupation" to occupation,
            "shgName" to shgName?.takeIf { it.isNotBlank() },
            "membershipCategory" to membershipCategory,
            "skillsInterests" to skillsInterests,
            "bankDetailsConsent" to bankDetailsConsent,
            "bankAccountMasked" to bankAccountMasked?.takeIf { it.isNotBlank() },
            "ifscCode" to ifscCode?.takeIf { it.isNotBlank() },
            "photoUri" to photoUri?.takeIf { it.isNotBlank() },
            "consentAccepted" to consentAccepted,
            "status" to status,
            "approvalNote" to approvalNote?.takeIf { it.isNotBlank() },
            "approvedBy" to approvedBy?.takeIf { it.isNotBlank() },
            "approvalHistory" to approvalHistory,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        @Suppress("UNCHECKED_CAST")
        return raw.filterValues { it != null } as Map<String, Any>
    }
}

@Keep
@IgnoreExtraProperties
data class VillageMotherGroup(
    @DocumentId val id: String = "",
    val vmgCode: String = "",
    val groupName: String = "",
    val formationDate: String = "",
    val state: String = "Jharkhand",
    val district: String = "Hazaribagh",
    val block: String = "",
    val panchayat: String = "",
    val village: String = "",
    val objectives: String = "",
    val activities: String = "",
    val presidentName: String = "",
    val secretaryName: String = "",
    val treasurerName: String = "",
    val productionCoordinator: String? = null,
    val marketingCoordinator: String? = null,
    val logisticsCoordinator: String? = null,
    val memberCount: Long = 0L,
    val memberSummary: List<String> = emptyList(),
    val createdByUid: String = "",
    val status: String = "PENDING",
    val approvalNote: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toCreateMap(): Map<String, Any> {
        val raw = mapOf(
            "vmgCode" to vmgCode,
            "groupName" to groupName,
            "formationDate" to formationDate,
            "state" to state,
            "district" to district,
            "block" to block,
            "panchayat" to panchayat,
            "village" to village,
            "objectives" to objectives,
            "activities" to activities,
            "presidentName" to presidentName,
            "secretaryName" to secretaryName,
            "treasurerName" to treasurerName,
            "productionCoordinator" to productionCoordinator?.takeIf { it.isNotBlank() },
            "marketingCoordinator" to marketingCoordinator?.takeIf { it.isNotBlank() },
            "logisticsCoordinator" to logisticsCoordinator?.takeIf { it.isNotBlank() },
            "memberCount" to memberCount,
            "memberSummary" to memberSummary,
            "createdByUid" to createdByUid,
            "status" to status,
            "approvalNote" to approvalNote?.takeIf { it.isNotBlank() },
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        @Suppress("UNCHECKED_CAST")
        return raw.filterValues { it != null } as Map<String, Any>
    }
}

@Keep
@IgnoreExtraProperties
data class VmgMeeting(
    @DocumentId val id: String = "",
    val vmgId: String = "",
    val createdByUid: String = "",
    val meetingDate: String = "",
    val agenda: String = "",
    val attendeeCount: Long = 0L,
    val attendeesNote: String = "",
    val minutes: String = "",
    val resolutions: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toCreateMap(): Map<String, Any> = mapOf(
        "vmgId" to vmgId,
        "createdByUid" to createdByUid,
        "meetingDate" to meetingDate,
        "agenda" to agenda,
        "attendeeCount" to attendeeCount,
        "attendeesNote" to attendeesNote,
        "minutes" to minutes,
        "resolutions" to resolutions,
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )
}

@Keep
@IgnoreExtraProperties
data class SellerProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val sellerName: String = "",
    val shgOrEnterpriseName: String = "",
    val village: String = "",
    val block: String = "",
    val district: String = "Hazaribagh",
    val mobile: String = "",
    val categoryFocus: String = "",
    val fssaiNumber: String? = null,
    val hasFssaiCompliance: Boolean = false,
    val status: String = "PENDING",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toCreateMap(): Map<String, Any> {
        val raw = mapOf(
            "userId" to userId,
            "sellerName" to sellerName,
            "shgOrEnterpriseName" to shgOrEnterpriseName,
            "village" to village,
            "block" to block,
            "district" to district,
            "mobile" to mobile,
            "categoryFocus" to categoryFocus,
            "fssaiNumber" to fssaiNumber?.takeIf { it.isNotBlank() },
            "hasFssaiCompliance" to hasFssaiCompliance,
            "status" to status,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        @Suppress("UNCHECKED_CAST")
        return raw.filterValues { it != null } as Map<String, Any>
    }
}

@Keep
@IgnoreExtraProperties
data class MarketplaceProduct(
    @DocumentId val id: String = "",
    val sellerUid: String = "",
    val sellerName: String = "",
    val shgName: String = "",
    val name: String = "",
    val nameHi: String? = null,
    val description: String = "",
    val category: String = "",
    val village: String = "",
    val district: String = "Hazaribagh",
    val priceInr: Double = 0.0,
    val unit: String = "",
    val stock: Long = 0L,
    val specifications: String = "",
    val mfgDate: String? = null,
    val expiryDate: String? = null,
    val licenceInfo: String = "",
    val fssaiCompliant: Boolean = false,
    val requiresFssai: Boolean = false,
    val imageKey: String? = null,
    val approvalStatus: String = "PENDING",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toCreateMap(): Map<String, Any> {
        val raw = mapOf(
            "sellerUid" to sellerUid,
            "sellerName" to sellerName,
            "shgName" to shgName,
            "name" to name,
            "nameHi" to nameHi?.takeIf { it.isNotBlank() },
            "description" to description,
            "category" to category,
            "village" to village,
            "district" to district,
            "priceInr" to priceInr,
            "unit" to unit,
            "stock" to stock,
            "specifications" to specifications,
            "mfgDate" to mfgDate?.takeIf { it.isNotBlank() },
            "expiryDate" to expiryDate?.takeIf { it.isNotBlank() },
            "licenceInfo" to licenceInfo,
            "fssaiCompliant" to fssaiCompliant,
            "requiresFssai" to requiresFssai,
            "imageKey" to imageKey?.takeIf { it.isNotBlank() },
            "approvalStatus" to approvalStatus,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        @Suppress("UNCHECKED_CAST")
        return raw.filterValues { it != null } as Map<String, Any>
    }
}

data class CartItem(
    val product: MarketplaceProduct,
    val quantity: Int = 1
)

@Keep
@IgnoreExtraProperties
data class OrderRequest(
    @DocumentId val id: String = "",
    val buyerUid: String = "",
    val buyerName: String = "",
    val buyerPhone: String = "",
    val deliveryVillageAddress: String = "",
    val itemsSummary: List<String> = emptyList(),
    val totalAmountInr: Double = 0.0,
    val itemCount: Long = 1L,
    val status: String = "REQUESTED",
    val paymentMode: String = "ENQUIRY_ONLY",
    val notes: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toCreateMap(): Map<String, Any> {
        val raw = mapOf(
            "buyerUid" to buyerUid,
            "buyerName" to buyerName,
            "buyerPhone" to buyerPhone,
            "deliveryVillageAddress" to deliveryVillageAddress,
            "itemsSummary" to itemsSummary,
            "totalAmountInr" to totalAmountInr,
            "itemCount" to itemCount,
            "status" to status,
            "paymentMode" to paymentMode,
            "notes" to notes?.takeIf { it.isNotBlank() },
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        @Suppress("UNCHECKED_CAST")
        return raw.filterValues { it != null } as Map<String, Any>
    }
}

@Keep
@IgnoreExtraProperties
data class EnquiryRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val senderName: String = "",
    val senderEmail: String? = null,
    val senderPhone: String = "",
    val enquiryType: String = "GENERAL",
    val subject: String = "",
    val message: String = "",
    val productId: String? = null,
    val status: String = "OPEN",
    val adminReply: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toCreateMap(): Map<String, Any> {
        val raw = mapOf(
            "userId" to userId,
            "senderName" to senderName,
            "senderEmail" to senderEmail?.takeIf { it.isNotBlank() },
            "senderPhone" to senderPhone,
            "enquiryType" to enquiryType,
            "subject" to subject,
            "message" to message,
            "productId" to productId?.takeIf { it.isNotBlank() },
            "status" to status,
            "adminReply" to adminReply?.takeIf { it.isNotBlank() },
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        @Suppress("UNCHECKED_CAST")
        return raw.filterValues { it != null } as Map<String, Any>
    }
}

@Keep
@IgnoreExtraProperties
data class SiteAnnouncement(
    @DocumentId val id: String = "",
    val titleEn: String = "",
    val titleHi: String = "",
    val bodyEn: String = "",
    val bodyHi: String = "",
    val tag: String = "NOTICE",
    val published: Boolean = true,
    val authorUid: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toCreateMap(): Map<String, Any> = mapOf(
        "titleEn" to titleEn,
        "titleHi" to titleHi,
        "bodyEn" to bodyEn,
        "bodyHi" to bodyHi,
        "tag" to tag,
        "published" to published,
        "authorUid" to authorUid,
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )
}

@Keep
@IgnoreExtraProperties
data class ActivityLog(
    @DocumentId val id: String = "",
    val actorUid: String = "",
    val actorEmail: String = "",
    val actorRole: String = "",
    val action: String = "",
    val targetType: String = "",
    val targetId: String = "",
    val summary: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
) {
    fun toCreateMap(): Map<String, Any> = mapOf(
        "actorUid" to actorUid,
        "actorEmail" to actorEmail,
        "actorRole" to actorRole,
        "action" to action,
        "targetType" to targetType,
        "targetId" to targetId,
        "summary" to summary,
        "createdAt" to FieldValue.serverTimestamp()
    )
}
