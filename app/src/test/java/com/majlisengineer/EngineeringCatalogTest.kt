package com.majlisengineer

import com.majlisengineer.engineering.ApplicabilityStatus
import com.majlisengineer.engineering.ConfidenceLevel
import com.majlisengineer.engineering.EngineeringNodeType
import com.majlisengineer.engineering.SourceAccessStatus
import com.majlisengineer.engineering.SourceAuthority
import com.majlisengineer.engineering.VerificationStatus
import com.majlisengineer.engineering.VehicleEngineeringCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class EngineeringCatalogTest {
    @Test
    fun engineeringComponentsReuseEveryExistingCatalogPartId() {
        val catalogPartIds = parts.map { it.id }.toSet()
        val engineeringPartIds = VehicleEngineeringCatalog.nodes
            .filter { it.type == EngineeringNodeType.COMPONENT }
            .map { it.id }
            .toSet()

        assertEquals(catalogPartIds, engineeringPartIds)
    }

    @Test
    fun engineeringNodesPreserveExistingSystemAndSubsystemLinks() {
        val nodesByRef = VehicleEngineeringCatalog.nodes.associateBy { it.nodeRef }

        systems.forEach { system ->
            val node = nodesByRef[VehicleEngineeringCatalog.nodeReferenceFor(EngineeringNodeType.SYSTEM, system.id)]
            assertEquals(EngineeringNodeType.SYSTEM, node?.type)
            assertEquals(null, node?.parentRef)
        }
        subsystems.forEach { subsystem ->
            val node = nodesByRef[VehicleEngineeringCatalog.nodeReferenceFor(EngineeringNodeType.SUBSYSTEM, subsystem.id)]
            assertEquals(EngineeringNodeType.SUBSYSTEM, node?.type)
            assertEquals(subsystem.systemId, node?.parentId)
            assertEquals(subsystem.systemId, node?.systemId)
        }
        parts.forEach { part ->
            val node = nodesByRef[VehicleEngineeringCatalog.nodeReferenceFor(EngineeringNodeType.COMPONENT, part.id)]
            assertEquals(EngineeringNodeType.COMPONENT, node?.type)
            assertEquals(part.subsystemId, node?.parentId)
            assertEquals(part.systemId, node?.systemId)
        }
        assertEquals(VehicleEngineeringCatalog.nodes.size, nodesByRef.size)
    }

    @Test
    fun typeQualifiedRefsPreserveExistingIdsThatCollideAcrossEntityKinds() {
        listOf("cooling-fan", "wheel-hubs").forEach { catalogId ->
            val nodes = VehicleEngineeringCatalog.nodes.filter { it.id == catalogId }
            assertEquals(2, nodes.size)
            assertEquals(2, nodes.map { it.nodeRef }.toSet().size)
            assertTrue(nodes.any { it.type == EngineeringNodeType.SUBSYSTEM })
            assertTrue(nodes.any { it.type == EngineeringNodeType.COMPONENT })
        }
    }

    @Test
    fun candidateWiringReferencesRemainUnverifiedAndPreciselyLocated() {
        val starter = VehicleEngineeringCatalog.evidenceForPart("starter") ?: error("starter must exist in the catalog")
        assertEquals(VerificationStatus.CANDIDATE, starter.verification)
        assertEquals(ApplicabilityStatus.VARIANT_TITLE_ONLY, starter.applicability)
        assertEquals("303-06A-00-2 — بدء الحركة، 1.6L Z6 أوتوماتيك كما في عنوان الرسم؛ Z6 غير مثبت للسيارة.", starter.references.single().locator)

        val source = VehicleEngineeringCatalog.source(starter.references.single().sourceId)
        assertEquals(SourceAuthority.UNVERIFIED_REHOST, source?.authority)
        assertEquals(SourceAccessStatus.INTERNAL_INDEX_REVIEWED, source?.accessStatus)
        assertFalse(starter.rationale.contains("مؤكد للسيارة"))
    }

    @Test
    fun everyExistingWiringReferenceIsMappedAsCandidateToTheSameUnverifiedSource() {
        val referencedIds = setOf(
            "starter", "alternator", "battery-junction-box", "starter-relay",
            "ignition-switch", "start-inhibit-switch", "pcm", "tcm",
            "oss-sensor", "tss-sensor", "reverse-lamps"
        )
        referencedIds.forEach { partId ->
            val evidence = VehicleEngineeringCatalog.evidenceForPart(partId) ?: error("Missing evidence for $partId")
            assertEquals(VerificationStatus.CANDIDATE, evidence.verification)
            assertEquals(ApplicabilityStatus.VARIANT_TITLE_ONLY, evidence.applicability)
            assertEquals(ConfidenceLevel.LOW, evidence.confidence)
            assertEquals("SRC-C307-WIRING-2008-25", evidence.references.single().sourceId)
            assertTrue(evidence.references.single().locator.isNotBlank())
        }
        assertEquals(SourceAuthority.UNVERIFIED_REHOST, VehicleEngineeringCatalog.source("SRC-C307-WIRING-2008-25")?.authority)
    }

    @Test
    fun eachPartHasAnExplicitEvidenceProfileAndNoPartIsPromotedByDefault() {
        parts.forEach { part ->
            val evidence = VehicleEngineeringCatalog.evidenceForPart(part.id)
            assertEquals(part.id, evidence?.partId)
            assertTrue("Unreviewed part promoted: ${part.id}", evidence?.verification != VerificationStatus.CONFIRMED)
        }
        assertEquals(VerificationStatus.USER_SCOPE_ONLY, VehicleEngineeringCatalog.evidenceForPart("engine-assembly")?.verification)
        assertEquals(VerificationStatus.UNKNOWN, VehicleEngineeringCatalog.evidenceForPart("maf-sensor")?.verification)
    }

    @Test
    fun currentCatalogDoesNotInventMechanicalElectricalRelationshipsOr3dAssets() {
        assertTrue(VehicleEngineeringCatalog.relationships.isEmpty())
        assertTrue(VehicleEngineeringCatalog.model3dAssets.isEmpty())
        assertTrue(VehicleEngineeringCatalog.model3dLinks.isEmpty())
        assertEquals(null, VehicleEngineeringCatalog.model3dLinkFor("starter"))
    }

    @Test
    fun structuralValidationPassesWithoutClaimingTechnicalCorrectness() {
        assertTrue(VehicleEngineeringCatalog.validationErrors().toString(), VehicleEngineeringCatalog.validationErrors().isEmpty())
    }
}
