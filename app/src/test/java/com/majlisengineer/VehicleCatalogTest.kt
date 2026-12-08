package com.majlisengineer

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class VehicleCatalogTest {

    @Test
    fun systemIdsAreUniqueAndSystemsHaveSubsections() {
        assertEquals(systems.size, systems.map { it.id }.toSet().size)
        assertTrue(systems.isNotEmpty())
        systems.forEach { system ->
            assertTrue(
                "System ${system.id} has no subsections",
                subsystems.any { it.systemId == system.id }
            )
        }
    }

    @Test
    fun subsystemIdsAreUniqueAndEverySubsystemHasParts() {
        assertEquals(subsystems.size, subsystems.map { it.id }.toSet().size)
        val systemIds = systems.map { it.id }.toSet()

        subsystems.forEach { subsystem ->
            assertTrue("Unknown parent system: ${subsystem.systemId}", subsystem.systemId in systemIds)
            assertTrue(
                "Subsystem ${subsystem.id} has no parts",
                parts.any { it.subsystemId == subsystem.id }
            )
        }
    }

    @Test
    fun everyPartReferencesAnExistingMatchingSystemAndSubsystem() {
        assertTrue(parts.isNotEmpty())
        val subsystemById = subsystems.associateBy { it.id }
        val systemIds = systems.map { it.id }.toSet()

        parts.forEach { part ->
            assertTrue("Unknown system for part ${part.id}", part.systemId in systemIds)
            val parent = subsystemById[part.subsystemId]
            assertNotNull("Unknown subsystem for part ${part.id}", parent)
            assertEquals("Part ${part.id} has inconsistent hierarchy", part.systemId, parent!!.systemId)
        }
    }

    @Test
    fun catalogIdsAreUniqueAcrossEachEntityTypeAndLabelsAreNotBlank() {
        assertEquals(parts.size, parts.map { it.id }.toSet().size)

        systems.forEach {
            assertFalse(it.id.isBlank())
            assertFalse(it.title.isBlank())
            assertFalse(it.subtitle.isBlank())
        }
        subsystems.forEach {
            assertFalse(it.id.isBlank())
            assertFalse(it.title.isBlank())
            assertFalse(it.description.isBlank())
        }
        parts.forEach {
            assertFalse(it.id.isBlank())
            assertFalse(it.name.isBlank())
            assertFalse(it.function.isBlank())
        }
    }


    @Test
    fun fordWiringReferenceEntriesAreVisibleAndClearlyUnconfirmed() {
        val referencedIds = setOf(
            "starter", "alternator", "battery-junction-box", "starter-relay",
            "ignition-switch", "start-inhibit-switch", "pcm", "tcm",
            "oss-sensor", "tss-sensor", "reverse-lamps"
        )
        val referencedParts = parts.filter { it.id in referencedIds }
        assertEquals(referencedIds, referencedParts.map { it.id }.toSet())
        referencedParts.forEach {
            assertTrue("Missing source reference for ${it.id}", it.reference.isNotBlank())
            assertEquals("يتطلب تأكيد", it.status)
        }
    }

    @Test
    fun starterAndReverseLampEntriesExposeTraceableDiagramElements() {
        val starter = parts.first { it.id == "starter" }
        val inhibit = parts.first { it.id == "start-inhibit-switch" }
        val reverse = parts.first { it.id == "reverse-lamps" }
        assertTrue(starter.circuitElements.contains("N278"))
        assertTrue(starter.circuitElements.contains("K22"))
        assertTrue(starter.circuitElements.contains("N397"))
        assertTrue(inhibit.circuitElements.contains("N93"))
        assertTrue(reverse.reference.contains("417-01-00-32"))
    }

    @Test
    fun hatchbackIdentityIsRepresentedWithoutAssumingSedanBodyParts() {
        assertTrue(subsystems.any { it.id == "body-rear" && it.title.contains("المؤخرة") })
        assertTrue(parts.any { it.id == "hatch" && it.name.contains("الصندوق") })
    }

    @Test
    fun documentationStatusesUseOnlyRecognizedValues() {
        val allowed = setOf("مرجع عام", "بيانات جزئية", "يتطلب تأكيد")
        parts.forEach { part ->
            assertTrue("Unrecognized status on ${part.id}: ${part.status}", part.status in allowed)
        }
    }
}
