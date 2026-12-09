package com.majlisengineer.engineering

import com.majlisengineer.VehiclePart
import com.majlisengineer.parts
import com.majlisengineer.subsystems
import com.majlisengineer.systems

/** The existing catalog remains the source of stable system, subsystem, and part IDs. */
enum class EngineeringNodeType {
    SYSTEM, SUBSYSTEM, COMPONENT
}

enum class VerificationStatus(val labelAr: String) {
    CONFIRMED("مؤكد بمصدر مطابق"),
    CANDIDATE("مرشح؛ غير متحقق للسيارة المستهدفة"),
    USER_SCOPE_ONLY("نطاق قدمه المستخدم فقط"),
    GENERAL_REFERENCE("مرجع عام غير مثبت المطابقة"),
    UNKNOWN("مجهول؛ يحتاج دليلاً"),
    EXCLUDED("مستبعد من تكوين الهدف")
}

enum class ApplicabilityStatus(val labelAr: String) {
    TARGET_CONFIRMED("مطابق للسيارة المستهدفة"),
    USER_SCOPE_ONLY("ضمن وصف النطاق فقط"),
    VARIANT_TITLE_ONLY("عنوان مرجع لنسخة محتملة فقط"),
    CONFIGURATION_UNVERIFIED("التكوين والسوق غير متحققين"),
    UNKNOWN("غير معروف"),
    NOT_APPLICABLE("غير منطبق")
}

enum class ConfidenceLevel {
    HIGH, MEDIUM, LOW, NONE
}

enum class SourceAuthority {
    OFFICIAL_MANUFACTURER,
    OFFICIAL_PORTAL,
    SECONDARY_ARCHIVE,
    UNVERIFIED_REHOST,
    INTERNAL_CANDIDATE
}

enum class SourceAccessStatus {
    ORIGINAL_NOT_AUTHENTICATED,
    INTERNAL_INDEX_REVIEWED,
    CONTENT_OPENED,
    PARTIAL_OR_INDEX_ONLY,
    LANDING_PAGE_ONLY
}

data class EngineeringSource(
    val id: String,
    val title: String,
    val uri: String,
    val publisher: String,
    val authority: SourceAuthority,
    val accessStatus: SourceAccessStatus,
    val applicability: ApplicabilityStatus,
    val internalReferencePath: String,
    val limitations: String
)

data class EvidenceReference(
    val sourceId: String,
    /** Page, diagram, figure, or other precise locator; never a guessed connector/pin. */
    val locator: String
)

data class EngineeringNode(
    /** Original ID from VehicleCatalog; it can repeat across entity types. */
    val id: String,
    val type: EngineeringNodeType,
    val name: String,
    val systemId: String,
    /** Original parent ID in the catalog; use [parentRef] as the graph key. */
    val parentId: String?,
    val verification: VerificationStatus,
    val applicability: ApplicabilityStatus,
    val confidence: ConfidenceLevel,
    val evidenceReferences: List<EvidenceReference> = emptyList(),
    val verificationNote: String
) {
    /** Type-qualified key for graph relations; the original catalog ID remains unchanged. */
    val nodeRef: String
        get() = VehicleEngineeringCatalog.nodeReferenceFor(type, id)

    /** Type-qualified parent key; hierarchical containment stays separate from component relations. */
    val parentRef: String?
        get() = when (type) {
            EngineeringNodeType.SYSTEM -> null
            EngineeringNodeType.SUBSYSTEM -> VehicleEngineeringCatalog.nodeReferenceFor(EngineeringNodeType.SYSTEM, systemId)
            EngineeringNodeType.COMPONENT -> parentId?.let {
                VehicleEngineeringCatalog.nodeReferenceFor(EngineeringNodeType.SUBSYSTEM, it)
            }
        }
}

data class PartEngineeringEvidence(
    val partId: String,
    val verification: VerificationStatus,
    val applicability: ApplicabilityStatus,
    val confidence: ConfidenceLevel,
    val references: List<EvidenceReference>,
    val rationale: String
)

enum class RelationshipType {
    MECHANICAL_CONNECTION,
    ELECTRICAL_CONNECTION,
    SUPPLIES,
    CONTROLLED_BY,
    DRIVES,
    MOUNTED_ON,
    CONTAINS,
    PROTECTS,
    INTERRUPTS,
    AFFECTS,
    INTERACTS_WITH
}

/** Relationship endpoints use type-qualified node references, not potentially colliding raw IDs. */
data class ComponentRelationship(
    val id: String,
    val sourceNodeId: String,
    val targetNodeId: String,
    val type: RelationshipType,
    val directionDescription: String,
    val effectDescription: String,
    val verification: VerificationStatus,
    val applicability: ApplicabilityStatus,
    val confidence: ConfidenceLevel,
    val evidenceReferences: List<EvidenceReference>,
    val condition: String? = null,
    val notes: String = ""
)

data class EngineeringVector3(
    val x: Double,
    val y: Double,
    val z: Double
)

data class EngineeringTransform3D(
    val position: EngineeringVector3,
    val rotationEulerDegrees: EngineeringVector3,
    val scale: EngineeringVector3
)

data class Model3DAsset(
    val id: String,
    val assetUri: String,
    val sourceId: String,
    val licenseOrRights: String,
    val version: String,
    val coordinateFrameId: String,
    val coordinateUnits: String,
    val axisDefinition: String,
    val verification: VerificationStatus,
    val applicability: ApplicabilityStatus
)

/** nodeId is a type-qualified EngineeringNode.nodeRef. */
data class Model3DLink(
    val nodeId: String,
    val assetId: String,
    val meshId: String,
    val referenceFrameId: String,
    val transform: EngineeringTransform3D,
    val explodedOrder: Int,
    val explodeOffset: EngineeringVector3,
    val visibilityGroup: String,
    val defaultVisible: Boolean,
    val verification: VerificationStatus,
    val evidenceReferences: List<EvidenceReference>
)

/**
 * Engineering metadata is an overlay over the app's existing catalog, not a parallel part catalog.
 * No component, relationship, or 3D placement is asserted as confirmed for the owner's vehicle.
 */
object VehicleEngineeringCatalog {
    private const val WIRING_SOURCE_ID = "SRC-C307-WIRING-2008-25"

    val sources: List<EngineeringSource> = listOf(
        EngineeringSource(
            id = WIRING_SOURCE_ID,
            title = "Focus C307 Wiring Diagrams 2008.25 — مرجع مرشح",
            uri = "https://www.scribd.com/document/403584484/FocusC307FAP-Wiring-pdf",
            publisher = "منسوب إلى Ford Motor Company Ltd / Ford Werke AG؛ النسخة المنشورة على Scribd",
            authority = SourceAuthority.UNVERIFIED_REHOST,
            accessStatus = SourceAccessStatus.INTERNAL_INDEX_REVIEWED,
            applicability = ApplicabilityStatus.VARIANT_TITLE_ONLY,
            internalReferencePath = "docs/technical-references/ford-focus-2008-25-wiring-index.md",
            limitations = "الفهرس الداخلي يذكر أن أصل النسخة لم يتحقق عبر Ford Service Info، وأن Z6 غير مثبت للسيارة. لا يثبت هذا المصدر مطابقة المركبة أو أرقام الأطراف أو ألوان الأسلاك."
        )
    )

    /** Unique graph key while preserving the catalog's original IDs on each node. */
    fun nodeReferenceFor(type: EngineeringNodeType, catalogId: String): String = when (type) {
        EngineeringNodeType.SYSTEM -> "system:$catalogId"
        EngineeringNodeType.SUBSYSTEM -> "subsystem:$catalogId"
        EngineeringNodeType.COMPONENT -> "component:$catalogId"
    }

    private val candidateDiagramLocators: Map<String, String> = mapOf(
        "starter" to "303-06A-00-2 — بدء الحركة، 1.6L Z6 أوتوماتيك كما في عنوان الرسم؛ Z6 غير مثبت للسيارة.",
        "alternator" to "303-06A-00-2 — بدء الحركة، 1.6L Z6 أوتوماتيك كما في عنوان الرسم؛ Z6 غير مثبت للسيارة.",
        "battery-junction-box" to "303-06A-00-2 — دائرة بدء الحركة؛ لا يثبت انطباقها على السيارة.",
        "starter-relay" to "303-06A-00-2 — دائرة بدء الحركة؛ لا يثبت انطباقها على السيارة.",
        "ignition-switch" to "303-06A-00-2 — دائرة بدء الحركة؛ لا يثبت انطباقها على السيارة.",
        "start-inhibit-switch" to "303-06A-00-2 و307-01-00-2 — محددات الدائرة كما في الفهرس؛ لا يثبت كود الناقل.",
        "pcm" to "303-06A-00-2 و307-01-00-1 — مراجع PCM كما في الفهرس؛ لا يثبت تكوين السيارة.",
        "tcm" to "307-01-00 — مجموعة مخططات الناقل؛ الصفحة الفرعية غير محددة في الفهرس.",
        "oss-sensor" to "307-01-00-3 — مرجع حساس OSS في الفهرس؛ لا يثبت تجهيز السيارة.",
        "tss-sensor" to "307-01-00-3 — مرجع حساس TSS في الفهرس؛ لا يثبت تجهيز السيارة.",
        "reverse-lamps" to "417-01-00-32 — دائرة الرجوع للخلف، أوتوماتيك و5 أبواب حسب عنوان الصفحة؛ ليست مخطط الناقل الكامل."
    )

    /**
     * Every node is derived from the existing catalog. Parent links encode containment only;
     * cross-component behavior belongs in [relationships], which is deliberately empty today.
     */
    val nodes: List<EngineeringNode>
        get() = buildList {
            systems.forEach { system ->
                add(
                    EngineeringNode(
                        id = system.id,
                        type = EngineeringNodeType.SYSTEM,
                        name = system.title,
                        systemId = system.id,
                        parentId = null,
                        verification = VerificationStatus.UNKNOWN,
                        applicability = ApplicabilityStatus.USER_SCOPE_ONLY,
                        confidence = ConfidenceLevel.NONE,
                        verificationNote = "عقدة تنظيمية موجودة في التطبيق؛ لا تمثل وحدها تأكيداً هندسياً على مكونات السيارة."
                    )
                )
            }
            subsystems.forEach { subsystem ->
                add(
                    EngineeringNode(
                        id = subsystem.id,
                        type = EngineeringNodeType.SUBSYSTEM,
                        name = subsystem.title,
                        systemId = subsystem.systemId,
                        parentId = subsystem.systemId,
                        verification = VerificationStatus.UNKNOWN,
                        applicability = ApplicabilityStatus.USER_SCOPE_ONLY,
                        confidence = ConfidenceLevel.NONE,
                        verificationNote = "تقسيم تصفح في الكتالوج الحالي؛ تفاصيل وتجهيز المجموعة غير مثبتة بمصدر مطابق."
                    )
                )
            }
            parts.forEach { part ->
                val evidence = evidenceFor(part)
                add(
                    EngineeringNode(
                        id = part.id,
                        type = EngineeringNodeType.COMPONENT,
                        name = part.name,
                        systemId = part.systemId,
                        parentId = part.subsystemId,
                        verification = evidence.verification,
                        applicability = evidence.applicability,
                        confidence = evidence.confidence,
                        evidenceReferences = evidence.references,
                        verificationNote = evidence.rationale
                    )
                )
            }
        }

    /** Relations are separate from the system/subsystem hierarchy. None is source-confirmed yet. */
    val relationships: List<ComponentRelationship> = emptyList()

    /** No licensed or vehicle-matched 3D asset is currently present in the project. */
    val model3dAssets: List<Model3DAsset> = emptyList()
    val model3dLinks: List<Model3DLink> = emptyList()

    fun source(sourceId: String): EngineeringSource? = sources.firstOrNull { it.id == sourceId }

    fun model3dLinkFor(partId: String): Model3DLink? {
        val componentRef = nodeReferenceFor(EngineeringNodeType.COMPONENT, partId)
        return model3dLinks.firstOrNull { it.nodeId == componentRef }
    }

    fun evidenceForPart(partId: String): PartEngineeringEvidence? {
        val part = parts.firstOrNull { it.id == partId } ?: return null
        return evidenceFor(part)
    }

    /**
     * Checks structural integrity only; passing this check is not proof of automotive correctness.
     */
    fun validationErrors(): List<String> {
        val errors = mutableListOf<String>()
        val nodeList = nodes
        val nodeByRef = nodeList.associateBy { it.nodeRef }
        val systemIds = systems.map { it.id }.toSet()
        val subsystemById = subsystems.associateBy { it.id }
        val sourceIds = sources.map { it.id }.toSet()

        if (nodeList.size != nodeList.map { it.nodeRef }.toSet().size) {
            errors += "Type-qualified engineering node references must be unique."
        }
        if (sources.size != sourceIds.size) {
            errors += "Engineering source IDs must be unique."
        }
        if (parts.map { it.id }.toSet() != nodeList.filter { it.type == EngineeringNodeType.COMPONENT }.map { it.id }.toSet()) {
            errors += "Every existing catalog part must have exactly one engineering component node."
        }

        nodeList.forEach { node ->
            if (node.systemId !in systemIds) errors += "Node ${node.id} references missing system ${node.systemId}."
            when (node.type) {
                EngineeringNodeType.SYSTEM -> if (node.parentId != null) errors += "System ${node.id} must not have a parent."
                EngineeringNodeType.SUBSYSTEM -> {
                    val subsystem = subsystemById[node.id]
                    if (subsystem == null || node.parentRef != nodeReferenceFor(EngineeringNodeType.SYSTEM, subsystem.systemId) ||
                        node.parentId != subsystem.systemId || node.systemId != subsystem.systemId
                    ) {
                        errors += "Subsystem ${node.id} has an invalid system parent."
                    }
                }
                EngineeringNodeType.COMPONENT -> {
                    val part = parts.firstOrNull { it.id == node.id }
                    val parent = node.parentRef?.let(nodeByRef::get)
                    if (part == null || parent?.type != EngineeringNodeType.SUBSYSTEM ||
                        node.parentRef != nodeReferenceFor(EngineeringNodeType.SUBSYSTEM, part.subsystemId) ||
                        part.subsystemId != node.parentId || part.systemId != node.systemId
                    ) {
                        errors += "Component ${node.id} has an invalid system/subsystem link."
                    }
                }
            }
            node.evidenceReferences.forEach { reference ->
                if (reference.sourceId !in sourceIds) errors += "Node ${node.id} references missing source ${reference.sourceId}."
                if (reference.locator.isBlank()) errors += "Node ${node.id} has an empty source locator."
            }
            if (node.verification == VerificationStatus.CONFIRMED && node.evidenceReferences.isEmpty()) {
                errors += "Confirmed node ${node.id} must have evidence references."
            }
        }

        if (relationships.map { it.id }.toSet().size != relationships.size) {
            errors += "Relationship IDs must be unique."
        }
        relationships.forEach { relation ->
            if (relation.sourceNodeId !in nodeByRef) errors += "Relationship ${relation.id} has a missing source node."
            if (relation.targetNodeId !in nodeByRef) errors += "Relationship ${relation.id} has a missing target node."
            if (relation.verification == VerificationStatus.CONFIRMED && relation.evidenceReferences.isEmpty()) {
                errors += "Confirmed relationship ${relation.id} must have evidence references."
            }
            relation.evidenceReferences.forEach { reference ->
                if (reference.sourceId !in sourceIds || reference.locator.isBlank()) {
                    errors += "Relationship ${relation.id} has an invalid evidence reference."
                }
            }
        }

        if (model3dAssets.map { it.id }.toSet().size != model3dAssets.size) {
            errors += "3D asset IDs must be unique."
        }
        val assetById = model3dAssets.associateBy { it.id }
        model3dAssets.forEach { asset ->
            if (asset.assetUri.isBlank() || asset.licenseOrRights.isBlank() || asset.version.isBlank() ||
                asset.coordinateFrameId.isBlank() || asset.coordinateUnits.isBlank() || asset.axisDefinition.isBlank() ||
                asset.sourceId !in sourceIds
            ) {
                errors += "3D asset ${asset.id} is missing provenance, rights, or coordinate metadata."
            }
        }
        if (model3dLinks.map { it.nodeId }.toSet().size != model3dLinks.size) {
            errors += "Each node may have at most one primary 3D link."
        }
        model3dLinks.forEach { link ->
            val asset = assetById[link.assetId]
            if (link.nodeId !in nodeByRef || asset == null || link.meshId.isBlank() ||
                link.referenceFrameId != asset.coordinateFrameId || link.explodedOrder < 0 ||
                link.visibilityGroup.isBlank() || link.evidenceReferences.isEmpty()
            ) {
                errors += "3D link for ${link.nodeId} is missing a valid node, asset, mesh, coordinate frame, or evidence."
            }
            link.evidenceReferences.forEach { reference ->
                if (reference.sourceId !in sourceIds || reference.locator.isBlank()) {
                    errors += "3D link for ${link.nodeId} has an invalid evidence reference."
                }
            }
        }
        return errors
    }

    private fun evidenceFor(part: VehiclePart): PartEngineeringEvidence {
        val locator = candidateDiagramLocators[part.id]
        if (locator != null) {
            return PartEngineeringEvidence(
                partId = part.id,
                verification = VerificationStatus.CANDIDATE,
                applicability = ApplicabilityStatus.VARIANT_TITLE_ONLY,
                confidence = ConfidenceLevel.LOW,
                references = listOf(EvidenceReference(WIRING_SOURCE_ID, locator)),
                rationale = "هذا تسجيل للمرجع الموجود في الفهرس الداخلي فقط. أصل الوثيقة ومطابقتها لسيارة المستخدم غير مثبتين؛ لا تُستنتج منه قطعة مركبة أو توصيل أو طرف أو لون سلك."
            )
        }
        if (part.status == "بيانات جزئية") {
            return PartEngineeringEvidence(
                partId = part.id,
                verification = VerificationStatus.USER_SCOPE_ONLY,
                applicability = ApplicabilityStatus.USER_SCOPE_ONLY,
                confidence = ConfidenceLevel.NONE,
                references = emptyList(),
                rationale = "القيمة المذكورة مستمدة من وصف نطاق السيارة فقط؛ لا تثبت رمز المحرك أو مواصفات القطعة."
            )
        }
        if (part.status == "يتطلب تأكيد") {
            return PartEngineeringEvidence(
                partId = part.id,
                verification = VerificationStatus.UNKNOWN,
                applicability = ApplicabilityStatus.UNKNOWN,
                confidence = ConfidenceLevel.NONE,
                references = emptyList(),
                rationale = "الكتالوج نفسه يطلب التأكيد، ولا يوجد لهذا السجل مصدر مطابق مهيكل في التطبيق."
            )
        }
        return PartEngineeringEvidence(
            partId = part.id,
            verification = VerificationStatus.GENERAL_REFERENCE,
            applicability = ApplicabilityStatus.CONFIGURATION_UNVERIFIED,
            confidence = ConfidenceLevel.NONE,
            references = emptyList(),
            rationale = "وصف عام موجود في الكتالوج؛ لم يُسجل له مصدر فني محدد يثبت انطباقه على تكوين السيارة المستهدفة."
        )
    }
}
