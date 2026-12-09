package com.majlisengineer.engineering

/**
 * Fuse and relay references kept separate from confirmed vehicle configuration.
 * The official chart belongs to Ford's UK 2008 EU (C307) owner's-manual editions, not a
 * verified market/build configuration for the user's individual vehicle.
 */
enum class FusePanel(val labelAr: String) {
    ENGINE_COMPARTMENT("حجرة المحرك"),
    PASSENGER_COMPARTMENT("المقصورة")
}

enum class FuseRecordEvidence {
    OFFICIAL_OWNER_MANUAL_REFERENCE,
    UNAUTHENTICATED_WIRING_REHOST
}

data class FuseSpecification(
    val id: String,
    val panel: FusePanel,
    val position: Int,
    val rating: String,
    val protectedCircuits: String,
    val condition: String? = null,
    val isNotUsed: Boolean = false,
    val sourceId: String = FuseRelayCatalog.FORD_C307_MANUAL_SOURCE_ID,
    /** Multiple alternatives at one printed slot are kept as separate rows, never merged. */
    val alternativeGroup: String? = null,
    val verification: VerificationStatus = VerificationStatus.GENERAL_REFERENCE,
    val applicability: ApplicabilityStatus = ApplicabilityStatus.CONFIGURATION_UNVERIFIED
) {
    val designation: String get() = "F$position"
}

data class RelayReference(
    val id: String,
    val designation: String,
    val nameAr: String,
    val function: String,
    val sourceId: String,
    val sourceLocator: String,
    val sourceVehicleScope: String,
    val physicalLocation: String,
    val notes: String,
    val evidence: FuseRecordEvidence,
    val verification: VerificationStatus = VerificationStatus.CANDIDATE,
    val applicability: ApplicabilityStatus = ApplicabilityStatus.VARIANT_TITLE_ONLY
)

data class FuseRelaySource(
    val id: String,
    val title: String,
    val uri: String,
    val scope: String,
    val authorityLabel: String,
    val limitation: String
)

object FuseRelayCatalog {
    const val FORD_C307_MANUAL_SOURCE_ID = "SRC-FORD-UK-FOCUS-C307-2008-OWNERS-MANUAL"
    const val C307_WIRING_SOURCE_ID = "SRC-C307-WIRING-2008-25-UNVERIFIED-REHOST"

    val sources: List<FuseRelaySource> = listOf(
        FuseRelaySource(
            id = FORD_C307_MANUAL_SOURCE_ID,
            title = "Ford UK — Focus EU (C307) 2008 Owner's Manuals / Fuse Specification Chart",
            uri = "https://www.fordservicecontent.com/Ford_Content/vdirsnet/OwnerManual/Home/Content?variantid=1551&languageCode=en&countryCode=USA&moidRef=G539642&Uid=G979612&ProcUid=G876484&userMarket=GBR&div=f&vFilteringEnabled=False&buildtype=web",
            scope = "دليل O11875 الرسمي، مركبات بُنيت 4 فبراير–17 أغسطس 2008؛ جدول القواطع نفسه ظهر في إصداري 3 ديسمبر 2007–3 فبراير 2008 و18 أغسطس–30 نوفمبر 2008 أيضاً.",
            authorityLabel = "مصدر Ford رسمي مفتوح",
            limitation = "الدليل للسوق البريطاني/الأوروبي ولا يثبت سوق سيارة المستخدم أو تاريخ بنائها أو تجهيزاتها. يعرض خيارات متعددة في جدول واحد؛ لا يعني وجود كل بند في السيارة."
        ),
        FuseRelaySource(
            id = C307_WIRING_SOURCE_ID,
            title = "Focus C307 Wiring Diagrams 2008.25 — نسخة معاد نشرها على Scribd",
            uri = "https://www.scribd.com/document/403584484/FocusC307FAP-Wiring-pdf",
            scope = "عنوان صفحة 303-06A-00-2 يصف بدء الحركة لمحرك 1.6L Z6 وناقل أوتوماتيكي.",
            authorityLabel = "مرجع مرشح غير مصادق على أصله",
            limitation = "لم يُتحقق من أصل النسخة عبر Ford Service Info؛ لا يثبت رمز Z6 أو انطباق الصفحة على سيارة المستخدم، ولا يحدد موضع K22 الفيزيائي داخل العلبة."
        )
    )

    private fun engineFuse(
        position: Int,
        rating: String,
        circuits: String,
        condition: String? = null,
        alternative: String? = null
    ) = FuseSpecification(
        id = "engine-F$position-${alternative ?: "standard"}",
        panel = FusePanel.ENGINE_COMPARTMENT,
        position = position,
        rating = rating,
        protectedCircuits = circuits,
        condition = condition,
        alternativeGroup = if (alternative != null) "engine-F$position" else null
    )

    private fun cabinFuse(
        position: Int,
        rating: String,
        circuits: String,
        condition: String? = null,
        alternative: String? = null,
        notUsed: Boolean = false
    ) = FuseSpecification(
        id = "cabin-F$position-${alternative ?: "standard"}",
        panel = FusePanel.PASSENGER_COMPARTMENT,
        position = position,
        rating = rating,
        protectedCircuits = circuits,
        condition = condition,
        isNotUsed = notUsed,
        alternativeGroup = if (alternative != null) "cabin-F$position" else null
    )

    /** 40 printed rows, including alternatives shown for the same positions in Ford's chart. */
    val engineCompartmentFuses: List<FuseSpecification> = listOf(
        engineFuse(1, "40A", "مروحة التبريد"),
        engineFuse(2, "80A", "التوجيه المعزز"),
        engineFuse(3, "60A", "تغذية علبة فيوزات المقصورة 1"),
        engineFuse(4, "60A", "تغذية علبة فيوزات المقصورة 2"),
        engineFuse(5, "80A", "السخان الإضافي"),
        engineFuse(6, "60A", "شمعات التسخين", "ديزل فقط"),
        engineFuse(7, "30A", "مضخة ABS والتحكم بالثبات"),
        engineFuse(8, "20A", "صمامات ABS والتحكم بالثبات"),
        engineFuse(9, "20A", "وحدة التحكم بمنظومة الحركة PCM"),
        engineFuse(10, "30A", "مروحة منفاخ نظام المناخ"),
        engineFuse(11, "20A", "مفتاح الإشعال"),
        engineFuse(12, "40A", "ريليه الإشعال 15L"),
        engineFuse(13, "20A", "سولينويد بادئ الحركة"),
        engineFuse(14, "40A", "تسخين الزجاج الأمامي — الجهة اليمنى"),
        engineFuse(15, "30A", "ريليه مروحة التبريد", "محرك Sigma دون تكييف فقط"),
        engineFuse(16, "40A", "تسخين الزجاج الأمامي — الجهة اليسرى"),
        engineFuse(17, "30A", "السقف القابل للطي", "نسخة Convertible فقط"),
        engineFuse(18, "30A", "عاكس القدرة"),
        engineFuse(19, "10A", "وحدة ABS"),
        engineFuse(20, "15A", "البوق"),
        engineFuse(21, "20A", "السخان الإضافي"),
        engineFuse(22, "10A", "وحدة التوجيه المعزز"),
        engineFuse(23, "30A", "غسالات المصابيح الأمامية"),
        engineFuse(24, "15A", "السخان الإضافي", "ديزل فقط"),
        engineFuse(25, "10A", "الإشعال والريليات"),
        engineFuse(26, "15A", "ناقل الحركة الأوتوماتيكي", "للتجهيزات الأوتوماتيكية", "automatic-transmission"),
        engineFuse(26, "10A", "تغذية PCM المستمرة", "Focus ST وFocus RS فقط", "st-rs-pcm"),
        engineFuse(27, "10A", "قابض مكيف الهواء"),
        engineFuse(28, "10A", "مراقبة شمعات التسخين", "ديزل فقط"),
        engineFuse(29, "10A", "تحكم المناخ ثنائي المناطق"),
        engineFuse(30, "3A", "PCM وناقل الحركة الأوتوماتيكي"),
        engineFuse(31, "10A", "حساس البطارية للشحن الذكي"),
        engineFuse(32, "10A", "ناقل الحركة الأوتوماتيكي", "للتجهيزات الأوتوماتيكية", "automatic-transmission"),
        engineFuse(32, "10A", "تغذية حاقنات الوقود", "Focus ST وFocus RS فقط", "st-rs-injectors"),
        engineFuse(33, "10A", "حساسات الأكسجين المسخنة", "محركات البنزين" , "petrol-oxygen-sensors"),
        engineFuse(33, "10A", "صمام تجاوز مبرد الهواء البيني", "ديزل فقط", "diesel-intercooler-bypass"),
        engineFuse(33, "20A", "حساس الأكسجين المسخن", "Focus ST وFocus RS فقط", "st-rs-oxygen-sensor"),
        engineFuse(34, "10A", "الحاقنات ومحولات الإشعال"),
        engineFuse(35, "10A", "PCM والصمامات والملفات اللولبية"),
        engineFuse(36, "10A", "PCM")
    )

    /** 45 printed rows; F119 has two equipment-dependent alternatives. */
    val passengerCompartmentFuses: List<FuseSpecification> = listOf(
        cabinFuse(100, "10A", "تغذية إشعال الوحدات الإلكترونية"),
        cabinFuse(101, "20A", "وحدة فتحة السقف الكهربائية ومقعد السائق الكهربائي", "وحدة سقف Convertible فقط حيث تجهيزها موجود"),
        cabinFuse(102, "10A", "تحكم السخان وعمود التوجيه ومرشح جسيمات الديزل ومستقبل التحكم عن بعد"),
        cabinFuse(103, "10A", "تغذية البطارية لوحدة التحكم بالإنارة"),
        cabinFuse(104, "10A", "حفظ البطارية والإنارة الداخلية"),
        cabinFuse(105, "25A", "تسخين الزجاج الخلفي"),
        cabinFuse(106, "20A", "نظام الدخول دون مفتاح"),
        cabinFuse(107, "10A", "تغذية البطارية للعدادات وتشخيص OBD"),
        cabinFuse(108, "7.5A", "ملحقات مجموعة العدادات (الصوت والملاحة)"),
        cabinFuse(109, "20A", "ولاعة السجائر ومقبس الطاقة الخلفي الإضافي"),
        cabinFuse(110, "10A", "تغذية الإشعال لمصابيح النهار إلى مفتاح التحكم بالإنارة"),
        cabinFuse(111, "15A", "مضخة الوقود", "محرك بنزين فقط"),
        cabinFuse(112, "15A", "تغذية البطارية لوحدات الصوت"),
        cabinFuse(113, "10A", "مصابيح النهار (مصابيح الوقوف)"),
        cabinFuse(114, "10A", "تغذية الإشعال لمجموعة العدادات ومانع تشغيل المحرك"),
        cabinFuse(115, "7.5A", "تغذية الإشعال لوحدة التحكم بالإنارة"),
        cabinFuse(116, "20A", "مصابيح الضباب"),
        cabinFuse(117, "7.5A", "مصابيح لوحة التسجيل"),
        cabinFuse(118, "20A", "وحدة الباب الخلفي الأيسر"),
        cabinFuse(119, "15A", "مقبس الطاقة الإضافي في صندوق الأمتعة", alternative = "standard-socket"),
        cabinFuse(119, "25A", "مقبس الطاقة الإضافي في صندوق الأمتعة", "المركبات المزودة بوحدة سحب مقطورة", "trailer-tow-socket"),
        cabinFuse(120, "20A", "وحدة الباب الخلفي الأيمن"),
        cabinFuse(121, "20A", "تدفئة المقاعد الأمامية"),
        cabinFuse(122, "10A", "وحدة الوسائد الهوائية"),
        cabinFuse(123, "7.5A", "المرايا الخارجية المسخنة"),
        cabinFuse(124, "7.5A", "مصابيح الوقوف والجانبية والخلفية — الجانب الأيسر"),
        cabinFuse(125, "7.5A", "مصابيح الوقوف والجانبية والخلفية — الجانب الأيمن"),
        cabinFuse(126, "20A", "نظام الدخول دون مفتاح"),
        cabinFuse(127, "25A", "النوافذ الكهربائية"),
        cabinFuse(128, "—", "غير مستخدم حسب الجدول", notUsed = true),
        cabinFuse(129, "20A", "مساحات الزجاج الأمامي"),
        cabinFuse(130, "—", "غير مستخدم حسب الجدول", notUsed = true),
        cabinFuse(131, "15A", "مساحة الزجاج الخلفي"),
        cabinFuse(132, "15A", "مصابيح الفرامل"),
        cabinFuse(133, "25A", "ريليات القفل المركزي ووحدة باب الراكب"),
        cabinFuse(134, "20A", "القفل المركزي ووحدة باب السائق"),
        cabinFuse(135, "20A", "مصابيح النهار"),
        cabinFuse(136, "15A", "مضخة غسل الزجاج وفوهات الغسل المسخنة"),
        cabinFuse(137, "10A", "صفارة احتياط البطارية"),
        cabinFuse(138, "10A", "PCM ودواسة الوقود وناقل الحركة الأوتوماتيكي"),
        cabinFuse(139, "10A", "الضوء العالي — الجانب الأيمن"),
        cabinFuse(140, "10A", "الضوء العالي — الجانب الأيسر"),
        cabinFuse(141, "10A", "مصباح الرجوع للخلف والمرايا الكهربائية"),
        cabinFuse(142, "15A", "الضوء المنخفض — الجانب الأيمن"),
        cabinFuse(143, "15A", "الضوء المنخفض — الجانب الأيسر")
    )

    /** A candidate from the rehosted wiring-page index; it is not tied to the user's loose relay photo. */
    val relayReferences: List<RelayReference> = listOf(
        RelayReference(
            id = "starter-relay-k22-candidate",
            designation = "K22",
            nameAr = "ريليه بادئ الحركة",
            function = "Starter relay ضمن مخطط دائرة بدء الحركة.",
            sourceId = C307_WIRING_SOURCE_ID,
            sourceLocator = "303-06A-00-2 — Starting System, 1.6L (Z6), automatic transmission؛ كما ورد في الفهرس المحلي للصفحة.",
            sourceVehicleScope = "C307، 2008.25، محرك 1.6L Z6 وناقل أوتوماتيكي حسب عنوان الرسم؛ Z6 والسوق غير مثبتين لسيارة المستخدم.",
            physicalLocation = "موضع الريليه/رقم تجويفه في العلبة غير مثبت من المادة المفتوحة.",
            notes = "الصور المرسلة تُظهر ريليه منفصلاً، لكنها لا تثبت أن هذا هو K22 أو تحدد وظيفته/موضعه في السيارة.",
            evidence = FuseRecordEvidence.UNAUTHENTICATED_WIRING_REHOST
        )
    )

    val allFuses: List<FuseSpecification>
        get() = engineCompartmentFuses + passengerCompartmentFuses

    fun source(sourceId: String): FuseRelaySource? = sources.firstOrNull { it.id == sourceId }

    fun validationErrors(): List<String> {
        val errors = mutableListOf<String>()
        val knownSourceIds = sources.map { it.id }.toSet()
        if (allFuses.map { it.id }.toSet().size != allFuses.size) errors += "Fuse record IDs must be unique."
        if (relayReferences.map { it.id }.toSet().size != relayReferences.size) errors += "Relay record IDs must be unique."
        allFuses.forEach { fuse ->
            if (fuse.id.isBlank() || fuse.position <= 0) errors += "Fuse record has an invalid ID or position."
            if (fuse.sourceId !in knownSourceIds) errors += "Fuse ${fuse.id} cites a missing source."
            if (fuse.protectedCircuits.isBlank()) errors += "Fuse ${fuse.id} has no circuit description."
            if (!fuse.isNotUsed && fuse.rating.isBlank()) errors += "Fuse ${fuse.id} has no rating."
            if (fuse.verification != VerificationStatus.GENERAL_REFERENCE ||
                fuse.applicability != ApplicabilityStatus.CONFIGURATION_UNVERIFIED
            ) {
                errors += "Fuse ${fuse.id} must remain a general reference with unverified target configuration."
            }
        }
        allFuses.groupBy { it.panel to it.position }.filterValues { it.size > 1 }.forEach { (slot, rows) ->
            if (rows.any { it.alternativeGroup == null } || rows.mapNotNull { it.alternativeGroup }.toSet().size != 1) {
                errors += "Fuse slot ${slot.second} in ${slot.first} has unmarked or inconsistent alternatives."
            }
        }
        relayReferences.forEach { relay ->
            if (relay.sourceId !in knownSourceIds) errors += "Relay ${relay.id} cites a missing source."
            if (relay.designation.isBlank() || relay.function.isBlank() || relay.sourceLocator.isBlank()) {
                errors += "Relay ${relay.id} is missing its designation, function, or locator."
            }
            if (relay.physicalLocation.isBlank()) errors += "Relay ${relay.id} must state whether physical location is known."
            if (relay.evidence != FuseRecordEvidence.UNAUTHENTICATED_WIRING_REHOST) {
                errors += "Relay ${relay.id} must not be promoted from an unauthenticated rehost."
            }
            if (relay.verification != VerificationStatus.CANDIDATE ||
                relay.applicability != ApplicabilityStatus.VARIANT_TITLE_ONLY
            ) {
                errors += "Relay ${relay.id} must remain a candidate with title-only variant applicability."
            }
        }
        allFuses.filter { it.alternativeGroup != null }.groupBy { it.alternativeGroup }.forEach { (group, rows) ->
            if (rows.map { it.id }.toSet().size != rows.size) errors += "Alternative fuse group $group has duplicate row IDs."
        }
        return errors
    }
}
