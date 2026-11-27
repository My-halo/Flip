package com.example.data.repository

import com.example.data.model.BlindPostalRouting
import com.example.data.model.DamageInspectionRecord
import com.example.data.model.LegalAuthenticationCertificate
import com.example.data.model.SponsorAuthenticator
import com.example.data.model.SovereignVaultShipment
import com.example.data.model.TransportInsurancePolicy
import com.example.data.model.VaultShipmentStatus
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.UUID

class SovereignEscrowRepository {

    val sponsorAuthenticators: List<SponsorAuthenticator> = listOf(
        SponsorAuthenticator(
            id = "AUTH-GRAIL-01",
            name = "GrailGuard Legal Appraisals",
            guildTitle = "Chartered Guild of Streetwear & Vintage Couture",
            certifierName = "Arthur Pendelton, Esq. (Master Assayer)",
            notaryLicenseId = "USPAP-CERT #84920-NY",
            specialties = listOf("Vintage Band Tees", "Grail Denim", "Luxury Streetwear", "Rare Kicks"),
            baseFee = 55.00,
            platformCutPercentage = 15.0,
            rating = 4.98,
            totalCertifiedCount = 1420,
            turnaroundText = "Same Day • 12 Hours",
            bondGuaranteeAmount = 150_000.0
        ),
        SponsorAuthenticator(
            id = "AUTH-ANTIQUE-02",
            name = "Sovereign Curio & Glassware Assayers",
            guildTitle = "National Antiquarian & Pyrex Heritage Registry",
            certifierName = "Dame Eleanor Vance (Senior Notary)",
            notaryLicenseId = "ANT-REG #49281-MA",
            specialties = listOf("Pyrex Butterprint", "Mid-Century Glass", "Cast Iron Griswold", "Art Deco Pottery"),
            baseFee = 45.00,
            platformCutPercentage = 15.0,
            rating = 4.96,
            totalCertifiedCount = 2890,
            turnaroundText = "24 Hours",
            bondGuaranteeAmount = 100_000.0
        ),
        SponsorAuthenticator(
            id = "AUTH-HOROLOGY-03",
            name = "Vanguard Horology & Fine Leather Guild",
            guildTitle = "Master Watchmakers & Saddlecraft Syndicate",
            certifierName = "Marcus Sterling, Master Horologist",
            notaryLicenseId = "FGA-HORO #11930-CH",
            specialties = listOf("Rare Timepieces", "Heritage Leather Bags", "Handmade Custom Relics", "Jewelry"),
            baseFee = 85.00,
            platformCutPercentage = 15.0,
            rating = 5.0,
            totalCertifiedCount = 980,
            turnaroundText = "24 - 48 Hours",
            bondGuaranteeAmount = 250_000.0
        )
    )

    private val _shipments = MutableStateFlow<List<SovereignVaultShipment>>(initialSampleShipments())
    val shipments: StateFlow<List<SovereignVaultShipment>> = _shipments.asStateFlow()

    private fun initialSampleShipments(): List<SovereignVaultShipment> {
        val now = System.currentTimeMillis()
        val auth1 = sponsorAuthenticators[0]
        val auth2 = sponsorAuthenticators[1]

        val shipment1 = SovereignVaultShipment(
            id = "SHIP-SOV-88219",
            trackingNumber = "TRK-SOV-774921-US",
            itemName = "1993 Nirvana 'In Utero' Tour Giant Tag Single-Stitch Tee",
            declaredValue = 850.00,
            status = VaultShipmentStatus.IN_VAULT_TRANSIT,
            authenticator = auth1,
            certificate = LegalAuthenticationCertificate(
                certificateNumber = "COA-LEGAL-99381-VTG",
                notarySealHash = "SHA256:7f83b1657ff1fc53b92dc18148a1d65dfc2d4b1fa3d677284addd200126d9069",
                issueTimestamp = now - 86400000L,
                itemName = "1993 Nirvana 'In Utero' Tour Giant Tag Single-Stitch Tee",
                brandOrMaker = "Giant by Tultex / Brockum",
                era = "1993 Original Pressing",
                estimatedReplacementValue = 850.00,
                conditionGrade = "Grade 9.2 • Near Mint Vintage",
                authenticator = auth1
            ),
            damageRecord = DamageInspectionRecord(
                inspectionId = "INSP-44910",
                hasPreExistingDamage = true,
                preExistingDamageNotes = "Single 2mm pinhole on lower left hem; intentional vintage distress collar fade. Single stitch seam is 100% factory original without re-stitching.",
                structuralIntegrityGrade = "Grade 9.2 (Pre-Existing Wear Logged)",
                tamperEvidentSealNumber = "SEAL-VO-988341-X",
                senderSigned = true,
                senderSignatureName = "E. Vance (Customer ID: CUST-VAULT-7742)",
                senderSignedTimestamp = now - 90000000L,
                intakeOfficerSigned = true,
                intakeOfficerName = "Officer R. Hayes",
                intakeBadgeNumber = "USPS-VAULT-BADGE #408",
                intakeSignedTimestamp = now - 88000000L,
                carrierCourierSigned = true,
                carrierCourierName = "D. Miller (ParcelGuard Vault Custodian)",
                carrierSignedTimestamp = now - 84000000L,
                receiverSigned = false,
                receiverSignatureName = "",
                receiverSignedTimestamp = 0L
            ),
            routing = BlindPostalRouting(
                senderCustomerCodeId = "CUST-VAULT-7742-OR",
                senderLocalPostOffice = "USPS Main Postal Hub #97201 - Portland Vault Desk",
                senderZipCode = "97201",
                receiverCustomerCodeId = "CUST-VAULT-4190-TX",
                receiverLocalPostOffice = "USPS Regional Station #75001 - Dallas Lockbox Annex",
                receiverZipCode = "75001",
                buyerPickupBarcodeId = "BAR-4190-774921",
                privacyProtectionEnabled = true
            ),
            insurance = TransportInsurancePolicy(
                policyNumber = "POL-SOV-55102",
                declaredValue = 850.00,
                coverageAmount = 1000.00,
                premiumFee = 16.50,
                deductible = 0.0
            ),
            totalFeePaid = 55.00 + 16.50 + 22.00, // auth + insurance + blind shipping
            platformEarnedCut = 55.00 * 0.15, // 15% platform commission
            createdTimestamp = now - 90000000L,
            estimatedDeliveryTimestamp = now + 86400000L
        )

        val shipment2 = SovereignVaultShipment(
            id = "SHIP-SOV-99304",
            trackingNumber = "TRK-SOV-332910-US",
            itemName = "Pyrex Butterprint 444 Cinderella Mixing Bowl (Turquoise)",
            declaredValue = 280.00,
            status = VaultShipmentStatus.READY_AT_DESTINATION_PO,
            authenticator = auth2,
            certificate = LegalAuthenticationCertificate(
                certificateNumber = "COA-LEGAL-44120-GLS",
                notarySealHash = "SHA256:4b227777d4dd1fc61c6f884f48641d02b4d121d3fd328cb08b5531fcacdabf8a",
                issueTimestamp = now - 172800000L,
                itemName = "Pyrex Butterprint 444 Cinderella Mixing Bowl (Turquoise)",
                brandOrMaker = "Corning Glass Works",
                era = "Circa 1957",
                estimatedReplacementValue = 280.00,
                conditionGrade = "Grade 9.6 • Museum Pristine",
                authenticator = auth2
            ),
            damageRecord = DamageInspectionRecord(
                inspectionId = "INSP-88201",
                hasPreExistingDamage = false,
                preExistingDamageNotes = "Zero dishwasher hazing. Zero flea bites on handles. Pristine gloss and transfer luster.",
                structuralIntegrityGrade = "Grade 9.6 Pristine",
                tamperEvidentSealNumber = "SEAL-VO-112049-A",
                senderSigned = true,
                senderSignatureName = "M. Thornton (Customer ID: CUST-VAULT-2201)",
                senderSignedTimestamp = now - 180000000L,
                intakeOfficerSigned = true,
                intakeOfficerName = "Officer K. Jenkins",
                intakeBadgeNumber = "USPS-VAULT-BADGE #114",
                intakeSignedTimestamp = now - 178000000L,
                carrierCourierSigned = true,
                carrierCourierName = "T. Brooks (Vault Courier)",
                carrierSignedTimestamp = now - 175000000L,
                receiverSigned = false,
                receiverSignatureName = "",
                receiverSignedTimestamp = 0L
            ),
            routing = BlindPostalRouting(
                senderCustomerCodeId = "CUST-VAULT-2201-IL",
                senderLocalPostOffice = "USPS Chicago Loop Lockbox Facility #60601",
                senderZipCode = "60601",
                receiverCustomerCodeId = "CUST-VAULT-9981-CO",
                receiverLocalPostOffice = "USPS Denver Downtown Vault Desk #80202",
                receiverZipCode = "80202",
                buyerPickupBarcodeId = "BAR-9981-332910",
                privacyProtectionEnabled = true
            ),
            insurance = TransportInsurancePolicy(
                policyNumber = "POL-SOV-88390",
                declaredValue = 280.00,
                coverageAmount = 500.00,
                premiumFee = 9.50,
                deductible = 0.0
            ),
            totalFeePaid = 45.00 + 9.50 + 18.00,
            platformEarnedCut = 45.00 * 0.15,
            createdTimestamp = now - 180000000L,
            estimatedDeliveryTimestamp = now
        )

        return listOf(shipment1, shipment2)
    }

    /**
     * Creates a new legally certified, blind-routed shipment with optional privacy protection,
     * optional transport insurance, buyer pickup barcode ID, and drop-off inspection sign-off.
     */
    fun createShipment(
        itemName: String,
        declaredValue: Double,
        authenticator: SponsorAuthenticator,
        preExistingDamageNotes: String,
        senderSignature: String,
        intakeOfficerName: String,
        intakeBadge: String,
        senderPostOffice: String,
        receiverCustomerCode: String,
        receiverPostOffice: String,
        insuranceCoverage: Double,
        privacyProtectionEnabled: Boolean = true,
        insuranceEnabled: Boolean = insuranceCoverage > 0.0
    ): SovereignVaultShipment {
        val now = System.currentTimeMillis()
        val randomSuffix = (1000..9999).random()
        val trackingNo = "TRK-SOV-$randomSuffix${(10..99).random()}-US"
        val certNo = "COA-LEGAL-$randomSuffix-CERT"
        val sealNo = "SEAL-VO-${(100000..999999).random()}-X"
        val codeSuffix = receiverCustomerCode.filter { it.isLetterOrDigit() }.takeLast(4).ifBlank { "BARC" }
        val buyerBarcode = "BAR-$codeSuffix-$randomSuffix"

        val effectiveCoverage = if (insuranceEnabled) insuranceCoverage.coerceAtLeast(0.0) else 0.0
        val insurancePremium = if (insuranceEnabled && effectiveCoverage > 0.0) {
            (effectiveCoverage * 0.015).coerceAtLeast(8.00)
        } else {
            0.0
        }
        val shippingFee = 24.00
        val totalFee = authenticator.baseFee + insurancePremium + shippingFee
        val platformCut = authenticator.platformFee

        val newShipment = SovereignVaultShipment(
            id = "SHIP-${UUID.randomUUID().toString().take(8)}",
            trackingNumber = trackingNo,
            itemName = itemName,
            declaredValue = declaredValue,
            status = VaultShipmentStatus.DUAL_SIGNOFF_INSPECTED,
            authenticator = authenticator,
            certificate = LegalAuthenticationCertificate(
                certificateNumber = certNo,
                notarySealHash = "SHA256:${UUID.randomUUID().toString().replace("-", "")}",
                issueTimestamp = now,
                itemName = itemName,
                brandOrMaker = "Sovereign Authenticated Artisan / Brand",
                era = "Verified Certified Epoch",
                estimatedReplacementValue = declaredValue,
                conditionGrade = if (preExistingDamageNotes.isBlank()) "Grade 9.5 Pristine" else "Grade 8.8 (Baselined Wear)",
                authenticator = authenticator
            ),
            damageRecord = DamageInspectionRecord(
                inspectionId = "INSP-$randomSuffix",
                hasPreExistingDamage = preExistingDamageNotes.isNotBlank(),
                preExistingDamageNotes = if (preExistingDamageNotes.isBlank()) "No pre-existing flaws detected during intake scrutiny." else preExistingDamageNotes,
                structuralIntegrityGrade = "Baselined & Dual Signed at Local Post Office Drop-Off",
                tamperEvidentSealNumber = sealNo,
                senderSigned = true,
                senderSignatureName = senderSignature,
                senderSignedTimestamp = now,
                intakeOfficerSigned = true,
                intakeOfficerName = intakeOfficerName,
                intakeBadgeNumber = intakeBadge,
                intakeSignedTimestamp = now,
                carrierCourierSigned = true,
                carrierCourierName = "ParcelGuard Vault Custodian #42",
                carrierSignedTimestamp = now,
                receiverSigned = false,
                receiverSignatureName = "",
                receiverSignedTimestamp = 0L
            ),
            routing = BlindPostalRouting(
                senderCustomerCodeId = "CUST-VAULT-${(2000..8999).random()}-LOCAL",
                senderLocalPostOffice = senderPostOffice,
                senderZipCode = "Local P.O. Station",
                receiverCustomerCodeId = receiverCustomerCode,
                receiverLocalPostOffice = receiverPostOffice,
                receiverZipCode = "Destination P.O. Station",
                buyerPickupBarcodeId = buyerBarcode,
                privacyProtectionEnabled = privacyProtectionEnabled,
                isHomeAddressMasked = privacyProtectionEnabled
            ),
            insurance = TransportInsurancePolicy(
                policyNumber = if (insuranceEnabled) "POL-SOV-$randomSuffix" else "WAIVED",
                declaredValue = declaredValue,
                coverageAmount = effectiveCoverage,
                premiumFee = insurancePremium,
                insuranceEnabled = insuranceEnabled && effectiveCoverage > 0.0,
                deductible = 0.0
            ),
            totalFeePaid = totalFee,
            platformEarnedCut = platformCut,
            createdTimestamp = now,
            estimatedDeliveryTimestamp = now + (3L * 86400000L)
        )

        val updatedList = listOf(newShipment) + _shipments.value
        _shipments.value = updatedList
        return newShipment
    }

    /**
     * Completes destination Post Office pickup: verifies buyer ID, logs destination clerk cosign,
     * and records Buyer Barcode scan confirming receipt & condition approval for company protection.
     */
    fun signOffReceiver(
        shipmentId: String,
        receiverName: String,
        destinationPoOfficerName: String = "Destination P.O. Clerk Verified",
        scannedBarcode: String = "",
        idVerified: Boolean = true,
        conditionApproved: Boolean = true
    ) {
        val now = System.currentTimeMillis()
        val current = _shipments.value
        val updated = current.map { shipment ->
            if (shipment.id == shipmentId) {
                val barcodeMatches = scannedBarcode.isBlank() ||
                    scannedBarcode.trim().equals(shipment.routing.buyerPickupBarcodeId, ignoreCase = true)
                val updatedDamage = shipment.damageRecord.copy(
                    receiverSigned = true,
                    receiverSignatureName = receiverName,
                    receiverSignedTimestamp = now,
                    buyerIdVerifiedAtPickup = idVerified,
                    destinationPoOfficerSigned = destinationPoOfficerName.isNotBlank(),
                    destinationPoOfficerName = destinationPoOfficerName.ifBlank { "Counter Clerk Verified" },
                    barcodeScannedReceived = barcodeMatches,
                    conditionApprovedForCompanyProtection = conditionApproved && barcodeMatches
                )
                shipment.copy(
                    status = VaultShipmentStatus.COMPLETED_RELEASED,
                    damageRecord = updatedDamage
                )
            } else {
                shipment
            }
        }
        _shipments.value = updated
    }
}
