package com.majlisengineer

import com.majlisengineer.engineering.ApplicabilityStatus
import com.majlisengineer.engineering.FusePanel
import com.majlisengineer.engineering.FuseRelayCatalog
import com.majlisengineer.engineering.FuseRecordEvidence
import com.majlisengineer.engineering.VerificationStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FuseRelayCatalogTest {
    @Test
    fun fuseRowsKeepOfficialSourceScopeAndNeverClaimTargetMatch() {
        val source = FuseRelayCatalog.source(FuseRelayCatalog.FORD_C307_MANUAL_SOURCE_ID)
            ?: error("Official Ford manual source must exist")

        assertTrue(source.uri.contains("fordservicecontent.com"))
        assertTrue(source.scope.contains("4 فبراير"))
        assertTrue(source.scope.contains("17 أغسطس"))
        assertTrue(FuseRelayCatalog.allFuses.isNotEmpty())
        FuseRelayCatalog.allFuses.forEach { fuse ->
            assertEquals(FuseRelayCatalog.FORD_C307_MANUAL_SOURCE_ID, fuse.sourceId)
            assertEquals(VerificationStatus.GENERAL_REFERENCE, fuse.verification)
            assertEquals(ApplicabilityStatus.CONFIGURATION_UNVERIFIED, fuse.applicability)
        }
        assertTrue(FuseRelayCatalog.validationErrors().toString(), FuseRelayCatalog.validationErrors().isEmpty())
    }

    @Test
    fun officialChartRowsRemainSeparatedByPanelAndPosition() {
        assertEquals(40, FuseRelayCatalog.engineCompartmentFuses.size)
        assertEquals(45, FuseRelayCatalog.passengerCompartmentFuses.size)
        assertTrue(FuseRelayCatalog.engineCompartmentFuses.all { it.panel == FusePanel.ENGINE_COMPARTMENT })
        assertTrue(FuseRelayCatalog.passengerCompartmentFuses.all { it.panel == FusePanel.PASSENGER_COMPARTMENT })

        val engineF11 = FuseRelayCatalog.engineCompartmentFuses.single { it.designation == "F11" }
        assertEquals("20A", engineF11.rating)
        assertTrue(engineF11.protectedCircuits.contains("مفتاح الإشعال"))
        val engineF13 = FuseRelayCatalog.engineCompartmentFuses.single { it.designation == "F13" }
        assertEquals("20A", engineF13.rating)
        assertTrue(engineF13.protectedCircuits.contains("بادئ الحركة"))
    }

    @Test
    fun equipmentDependentAlternativesAndUnusedSlotsAreNotCollapsed() {
        listOf(26, 32, 33).forEach { position ->
            val alternatives = FuseRelayCatalog.engineCompartmentFuses.filter { it.position == position }
            assertTrue("F$position alternatives were lost", alternatives.size > 1)
            assertEquals(1, alternatives.map { it.alternativeGroup }.toSet().size)
            assertTrue(alternatives.all { it.condition != null })
        }
        val socketAlternatives = FuseRelayCatalog.passengerCompartmentFuses.filter { it.position == 119 }
        assertEquals(2, socketAlternatives.size)
        assertEquals(setOf("15A", "25A"), socketAlternatives.map { it.rating }.toSet())

        assertTrue(FuseRelayCatalog.passengerCompartmentFuses.single { it.position == 128 }.isNotUsed)
        assertTrue(FuseRelayCatalog.passengerCompartmentFuses.single { it.position == 130 }.isNotUsed)
    }

    @Test
    fun k22RemainsARehostedDiagramCandidateWithUnknownPhysicalPosition() {
        val relay = FuseRelayCatalog.relayReferences.single()
        val source = FuseRelayCatalog.source(relay.sourceId) ?: error("Relay source must exist")

        assertEquals("K22", relay.designation)
        assertTrue(relay.sourceLocator.startsWith("303-06A-00-2"))
        assertEquals(FuseRecordEvidence.UNAUTHENTICATED_WIRING_REHOST, relay.evidence)
        assertEquals(VerificationStatus.CANDIDATE, relay.verification)
        assertEquals(ApplicabilityStatus.VARIANT_TITLE_ONLY, relay.applicability)
        assertTrue(relay.sourceVehicleScope.contains("Z6"))
        assertTrue(relay.physicalLocation.contains("غير مثبت"))
        assertTrue(relay.notes.contains("لا تثبت"))
        assertTrue(source.limitation.contains("Ford Service Info"))
        assertFalse(relay.notes.contains("K22 في الصورة"))
    }
}
