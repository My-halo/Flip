package com.example.data.model

import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Status of an item traveling through the blind postal vault with dual sign-off.
 */
enum class VaultShipmentStatus(val label: String, val badgeColorHex: Long) {
    AUTHENTICATION_PENDING("Pending Legal Appraisal", 0xFFD4AF37),
    CERTIFIED_AWAITING_INTAKE("Certified • Awaiting Postal Intake", 0xFFC29B38),
    DUAL_SIGNOFF_INSPECTED("Dual-Signed & Sealed (No Dispute)", 0xFF4CAF50),
    IN_VAULT_TRANSIT("In Armored Vault Transit", 0xFF81D4FA),
    READY_AT_DESTINATION_PO("Ready at Local P.O. Lockbox", 0xFFFFB74D),
    COMPLETED_RELEASED("Delivered & Dual-Signed Released", 0xFF81C784)
}

/**
 * Professional sponsor authenticators who certify high-value or custom items
 * and issue legal notarized documentation with surety bonds.
 */
data class SponsorAuthenticator(
    val id: String,
    val name: String,
    val guildTitle: String,
    val certifierName: String,
    val notaryLicenseId: String,
    val specialties: List<String>,
    val baseFee: Double,
    val platformCutPercentage: Double = 15.0, // Platform commission cut
    val rating: Double,
    val totalCertifiedCount: Int,
    val badgeLabel: String = "Sponsored Master Guild",
    val turnaroundText: String = "12 - 24 Hours",
    val bondGuaranteeAmount: Double = 100_000.0,
    val legalBondSummary: String = "Backed by a \$100,000 professional appraiser surety indemnity bond."
) {
    val platformFee: Double get() = baseFee * (platformCutPercentage / 100.0)
    val authenticatorNet: Double get() = baseFee - platformFee
}

/**
 * Pre-existing baseline vs in-transit damage log with dual sign-off signatures
 * to prevent lawsuits and protect both sender and receiver.
 */
data class DamageInspectionRecord(
    val inspectionId: String,
    val hasPreExistingDamage: Boolean,
    val preExistingDamageNotes: String,
    val structuralIntegrityGrade: String, // e.g., "Pristine / Grade 9.8", "Light Wear - Single Stitch Intact", "Minor Patina on Edge"
    val tamperEvidentSealNumber: String,
    val senderSigned: Boolean,
    val senderSignatureName: String,
    val senderSignedTimestamp: Long,
    val intakeOfficerSigned: Boolean,
    val intakeOfficerName: String,
    val intakeBadgeNumber: String,
    val intakeSignedTimestamp: Long,
    val carrierCourierSigned: Boolean,
    val carrierCourierName: String,
    val carrierSignedTimestamp: Long,
    val receiverSigned: Boolean,
    val receiverSignatureName: String,
    val receiverSignedTimestamp: Long,
    val buyerIdVerifiedAtPickup: Boolean = false,
    val destinationPoOfficerSigned: Boolean = false,
    val destinationPoOfficerName: String = "",
    val barcodeScannedReceived: Boolean = false,
    val conditionApprovedForCompanyProtection: Boolean = false,
    val disputeProtectionGuarantee: String = "Strict bilateral condition verification: drop-off condition notes, buyer photo ID, destination P.O. clerk cosign, and scanned barcode receipt activate full company & seller protection under UCC protocol."
)

/**
 * Optional Anonymous Postal Routing keeping sensitive sender/receiver home addresses private.
 * Buyer is represented solely by a scannable Buyer Pickup Barcode ID at their destination Post Office.
 */
data class BlindPostalRouting(
    val senderCustomerCodeId: String,
    val senderLocalPostOffice: String,
    val senderZipCode: String,
    val receiverCustomerCodeId: String,
    val receiverLocalPostOffice: String,
    val receiverZipCode: String,
    val buyerPickupBarcodeId: String = "BAR-$receiverCustomerCodeId",
    val privacyProtectionEnabled: Boolean = true,
    val isHomeAddressMasked: Boolean = privacyProtectionEnabled,
    val privacyDisclaimer: String = "Identity Shield: Counterparty home addresses stay hidden. Buyer identity on transit labels is strictly a scannable Post Office Barcode ID."
)

/**
 * Optional transport insurance coverage against loss, theft, or in-transit damage.
 */
data class TransportInsurancePolicy(
    val policyNumber: String,
    val declaredValue: Double,
    val coverageAmount: Double,
    val premiumFee: Double,
    val insuranceEnabled: Boolean = coverageAmount > 0.0,
    val deductible: Double = 0.0,
    val underwriterName: String = "Sovereign Maritime & Curio Syndicate",
    val instantClaimGuarantee: Boolean = true
)

/**
 * Official legally-binding certificate of authenticity (COA).
 */
data class LegalAuthenticationCertificate(
    val certificateNumber: String,
    val notarySealHash: String,
    val issueTimestamp: Long,
    val itemName: String,
    val brandOrMaker: String,
    val era: String,
    val estimatedReplacementValue: Double,
    val conditionGrade: String,
    val authenticator: SponsorAuthenticator,
    val legalSignoffVerdict: String = "VERIFIED AUTHENTIC & LAWFULLY APPRAISED",
    val notarizedClauses: List<String> = listOf(
        "Item examined under multi-point spectroscopic and material authenticity verification protocols.",
        "Condition baselined with cryptographic tamper-evident seal numbering.",
        "Surety guaranteed against counterfeit claims under bilateral escrow statutes."
    )
)

/**
 * A shipment traveling under the Sovereign Blind Escrow protocol.
 */
data class SovereignVaultShipment(
    val id: String,
    val trackingNumber: String,
    val itemName: String,
    val declaredValue: Double,
    val status: VaultShipmentStatus,
    val authenticator: SponsorAuthenticator,
    val certificate: LegalAuthenticationCertificate,
    val damageRecord: DamageInspectionRecord,
    val routing: BlindPostalRouting,
    val insurance: TransportInsurancePolicy,
    val carrierName: String = "ParcelGuard Sovereign Freight (Sponsored Courier)",
    val totalFeePaid: Double,
    val platformEarnedCut: Double,
    val createdTimestamp: Long,
    val estimatedDeliveryTimestamp: Long
) {
    fun formattedCreatedDate(): String {
        val sdf = SimpleDateFormat("MMM dd, yyyy • hh:mm a", Locale.US)
        return sdf.format(Date(createdTimestamp))
    }

    fun formattedDeliveryDate(): String {
        val sdf = SimpleDateFormat("MMM dd, yyyy", Locale.US)
        return sdf.format(Date(estimatedDeliveryTimestamp))
    }

    fun formattedDeclaredValue(): String {
        return NumberFormat.getCurrencyInstance(Locale.US).format(declaredValue)
    }

    fun formattedTotalFee(): String {
        return NumberFormat.getCurrencyInstance(Locale.US).format(totalFeePaid)
    }

    fun formattedPlatformCut(): String {
        return NumberFormat.getCurrencyInstance(Locale.US).format(platformEarnedCut)
    }
}
